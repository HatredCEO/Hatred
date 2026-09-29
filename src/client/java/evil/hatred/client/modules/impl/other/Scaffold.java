package evil.hatred.client.modules.impl.other;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.math.MouseUtil;
import evil.hatred.api.utils.player.MoveUtil;
import evil.hatred.api.utils.rotation.RotationComponent;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.block.*;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@ModuleRegister(name = "Scaffold", category = Category.OTHER, description = "automatically places blocks under the feet")
public class Scaffold extends Module {
    private static final Scaffold INSTANCE = new Scaffold();

    private final BooleanSetting rotation = new BooleanSetting("Rotation")
            .value(true);

    private final BooleanSetting clientLook = new BooleanSetting("Client Look")
            .value(false);

    private final BooleanSetting autoSwitch = new BooleanSetting("Auto Switch")
            .value(true);

    private final BooleanSetting sprint = new BooleanSetting("Sprint")
            .value(false);

    private final SliderSetting delay = new SliderSetting("Delay")
            .value(0.0F)
            .range(0.0F, 5.0F)
            .step(1.0F);

    private Rotation targetRotation;
    private int delayTimer;
    private BlockPos towerPillar;
    private Placement lastPlacement;
    private float lastPlacedDeltaX = -1.0F;

    private Scaffold() {
        this.addSettings(
                this.rotation,
                this.clientLook,
                this.autoSwitch,
                this.sprint,
                this.delay
        );
    }

    @Override
    public void onEnable() {
        this.targetRotation = null;
        this.delayTimer = 0;
        this.towerPillar = null;
        this.lastPlacement = null;
        this.lastPlacedDeltaX = -1.0F;
    }

    @Override
    public void onDisable() {
        RotationComponent.getInstance().stopRotation();
        this.targetRotation = null;
        this.delayTimer = 0;
        this.towerPillar = null;
        this.lastPlacement = null;
        this.lastPlacedDeltaX = -1.0F;
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> this.onUpdate()));
        this.addEvents(updateEvent);
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            this.resetState();
            return;
        }

        if (!sprint.getValue() && mc.player.isSprinting()) {
            mc.player.setSprinting(false);
        }

        Hand hand = this.getPlacingHand();
        if (hand == null) {
            this.resetState();
            return;
        }

        if (this.delayTimer > 0) {
            this.delayTimer--;
            return;
        }

        Placement placement = this.findPlacement();
        if (placement != null) {
            this.lastPlacement = placement;

            if (this.rotation.getValue() && isSolid(placement.neighbor)) {
                Vec3d bestPoint = getHitVec(placement.neighbor, placement.face);
                Rotation rot = RotationUtil.rotationAt(bestPoint);

                float gcd = MouseUtil.getGCDValue();
                if (gcd > 0.0001F) {
                    float rawDelta = MathHelper.wrapDegrees(rot.getYaw() - mc.player.getYaw());
                    int dots = Math.round(rawDelta / gcd);
                    float deltaX = Math.abs(dots * gcd);

                    if (deltaX > 2.0F && this.lastPlacedDeltaX > 0.0F) {
                        float xDiff = Math.abs(deltaX - this.lastPlacedDeltaX);
                        if (xDiff < 0.001F) {
                            int jitter = (ThreadLocalRandom.current().nextBoolean() ? 1 : -1) * (1 + ThreadLocalRandom.current().nextInt(2));
                            if (dots < 0) {
                                dots -= jitter;
                            } else {
                                dots += jitter;
                            }
                            float fixedYaw = mc.player.getYaw() + (dots * gcd);
                            rot = new Rotation(fixedYaw, rot.getPitch());
                            deltaX = Math.abs(dots * gcd);
                        }
                    }
                    this.lastPlacedDeltaX = deltaX;
                }

                this.targetRotation = rot;
                RotationComponent.update(rot, 360.0F, 360.0F, 360.0F, 360.0F, 3, 15, this.clientLook.getValue());
            }

            this.placeBlock(placement, hand);
        } else if (this.rotation.getValue()) {
            if (this.lastPlacement != null && isSolid(this.lastPlacement.neighbor)) {
                Vec3d bestPoint = getHitVec(this.lastPlacement.neighbor, this.lastPlacement.face);
                Rotation rot = RotationUtil.rotationAt(bestPoint);
                this.targetRotation = rot;
                RotationComponent.update(rot, 360.0F, 360.0F, 360.0F, 360.0F, 3, 15, this.clientLook.getValue());
            } else if (!MoveUtil.isMoving() && !mc.options.jumpKey.isPressed()) {
                this.resetState();
            }
        }
    }

    private Hand getPlacingHand() {
        if (mc.player == null) return null;

        if (isValidBlock(mc.player.getMainHandStack())) {
            return Hand.MAIN_HAND;
        }

        if (isValidBlock(mc.player.getOffHandStack())) {
            return Hand.OFF_HAND;
        }

        int slot = findBlockInHotbar();
        if (slot != -1) {
            if (autoSwitch.getValue()) {
                mc.player.getInventory().selectedSlot = slot;
                return Hand.MAIN_HAND;
            }
        }

        return null;
    }

    private void placeBlock(Placement placement, Hand hand) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }

        boolean shiftSent = false;
        Block neighborBlock = mc.world.getBlockState(placement.neighbor).getBlock();
        if (this.isInteractive(neighborBlock) && !mc.player.isSneaking() && mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));
            shiftSent = true;
        }

        BlockHitResult hitResult = new BlockHitResult(placement.hitVec, placement.face, placement.neighbor, false);
        ActionResult result = mc.interactionManager.interactBlock(mc.player, hand, hitResult);

        if (shiftSent && mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
        }

        if (result.isAccepted()) {
            mc.player.swingHand(hand);
            this.delayTimer = Math.round(delay.getValue());
        }
    }

    private Placement findPlacement() {
        if (mc.player == null || mc.world == null) return null;

        Vec3d eyePos = mc.player.getEyePos();
        boolean isJumping = mc.options.jumpKey.isPressed() || mc.player.input.playerInput.jump();
        boolean isMoving = MoveUtil.isMoving();
        double hSpeedSq = mc.player.getVelocity().x * mc.player.getVelocity().x
                        + mc.player.getVelocity().z * mc.player.getVelocity().z;

        boolean isTowering = isJumping && !isMoving && hSpeedSq < 0.005;
        if (isTowering) {
            return this.findTowerPlacement();
        }
        this.towerPillar = null;

        int targetY;
        if (isJumping) {
            if (mc.player.getY() - Math.floor(mc.player.getY()) > 0.05) {
                targetY = (int) Math.floor(mc.player.getY());
            } else {
                targetY = (int) Math.floor(mc.player.getY() - 0.5);
            }
        } else {
            targetY = (int) Math.floor(mc.player.getY() - 0.5);
        }

        while (targetY + 0.85 > mc.player.getY()) {
            targetY--;
        }

        BlockPos underFeet = BlockPos.ofFloored(mc.player.getX(), targetY, mc.player.getZ());

        if (isReplaceable(underFeet)) {
            Placement directPlacement = this.findSupportFor(underFeet, eyePos);
            if (directPlacement != null) {
                return directPlacement;
            }

            Placement diagPlacement = this.findDiagonalPlacement(underFeet, eyePos);
            if (diagPlacement != null) {
                return diagPlacement;
            }
        }

        if (isMoving && hSpeedSq > 0.001) {
            Vec3d vel = mc.player.getVelocity();
            BlockPos ahead = BlockPos.ofFloored(mc.player.getX() + vel.x * 1.5, targetY, mc.player.getZ() + vel.z * 1.5);
            if (!ahead.equals(underFeet) && isReplaceable(ahead)) {
                Placement aheadPlacement = this.findSupportFor(ahead, eyePos);
                if (aheadPlacement != null) {
                    return aheadPlacement;
                }

                Placement diagAhead = this.findDiagonalPlacement(ahead, eyePos);
                if (diagAhead != null) {
                    return diagAhead;
                }
            }
        }

        if (isSolid(underFeet)) {
            return null;
        }

        if (!mc.player.isOnGround() && mc.player.getVelocity().y < 0) {
            List<Placement> validPlacements = this.collectValidPlacements(eyePos);
            if (!validPlacements.isEmpty()) {
                Vec3d targetCenter = Vec3d.ofCenter(underFeet);
                final int finalTargetY = targetY;
                validPlacements.sort(Comparator.comparingDouble(p -> {
                    Vec3d pCenter = Vec3d.ofCenter(p.targetPos);
                    double distSq = pCenter.squaredDistanceTo(targetCenter);
                    double eyeDistSq = p.hitVec.squaredDistanceTo(eyePos);
                    double yDiff = Math.abs(p.targetPos.getY() - finalTargetY);
                    return distSq * 5.0 + eyeDistSq + yDiff * 3.0;
                }));

                return validPlacements.getFirst();
            }
        }

        return null;
    }

    private Placement findDiagonalPlacement(BlockPos target, Vec3d eyePos) {
        if (!isReplaceable(target)) {
            return null;
        }

        int[][] diagonalOffsets = {
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
        };

        List<Placement> candidates = new ArrayList<>();

        for (int[] offset : diagonalOffsets) {
            BlockPos diagSolid = target.add(offset[0], 0, offset[1]);
            if (!isSolid(diagSolid)) {
                continue;
            }

            BlockPos bridgeA = new BlockPos(target.getX(), target.getY(), diagSolid.getZ());
            BlockPos bridgeB = new BlockPos(diagSolid.getX(), target.getY(), target.getZ());

            if (isReplaceable(bridgeA)) {
                Placement pA = this.findSupportFor(bridgeA, eyePos);
                if (pA != null) {
                    candidates.add(pA);
                }
            }

            if (isReplaceable(bridgeB)) {
                Placement pB = this.findSupportFor(bridgeB, eyePos);
                if (pB != null) {
                    candidates.add(pB);
                }
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        Vec3d playerPos = mc.player != null ? mc.player.getPos() : eyePos;
        candidates.sort(Comparator.comparingDouble(p -> Vec3d.ofCenter(p.targetPos).squaredDistanceTo(playerPos)));

        return candidates.getFirst();
    }

    private Placement findSupportFor(BlockPos target, Vec3d eyePos) {
        if (!isReplaceable(target)) {
            return null;
        }

        if (isIntersectingPlayer(target)) {
            return null;
        }

        Direction[] directions = {
                Direction.DOWN,
                Direction.NORTH,
                Direction.SOUTH,
                Direction.WEST,
                Direction.EAST,
                Direction.UP
        };

        List<Direction> sorted = new ArrayList<>(List.of(directions));
        sorted.sort(Comparator.comparingDouble(d -> {
            BlockPos neighbor = target.offset(d);
            if (!isSolid(neighbor)) return Double.MAX_VALUE;
            Direction face = d.getOpposite();
            if (!isGrimValid(neighbor, face, eyePos)) return Double.MAX_VALUE;
            Vec3d hitVec = getHitVec(neighbor, face);
            return eyePos.squaredDistanceTo(hitVec);
        }));

        for (Direction dir : sorted) {
            BlockPos neighbor = target.offset(dir);
            if (!isSolid(neighbor)) {
                continue;
            }

            Direction face = dir.getOpposite();

            if (!isGrimValid(neighbor, face, eyePos)) {
                continue;
            }

            Vec3d hitVec = getHitVec(neighbor, face);
            if (eyePos.squaredDistanceTo(hitVec) > 4.2 * 4.2) {
                continue;
            }

            return new Placement(neighbor, face, hitVec, target);
        }

        return null;
    }

    private Placement findTowerPlacement() {
        if (mc.player == null || mc.world == null) return null;

        Vec3d eyePos = mc.player.getEyePos();
        int checkY = (int) Math.floor(mc.player.getY() - 0.1);

        if (this.towerPillar == null) {
            BlockPos centerBelow = BlockPos.ofFloored(mc.player.getX(), checkY, mc.player.getZ());
            if (isSolid(centerBelow)) {
                this.towerPillar = centerBelow;
            } else {
                Box box = mc.player.getBoundingBox();
                BlockPos[] corners = {
                        BlockPos.ofFloored(box.minX, checkY, box.minZ),
                        BlockPos.ofFloored(box.minX, checkY, box.maxZ),
                        BlockPos.ofFloored(box.maxX, checkY, box.minZ),
                        BlockPos.ofFloored(box.maxX, checkY, box.maxZ)
                };
                for (BlockPos c : corners) {
                    if (isSolid(c)) {
                        this.towerPillar = c;
                        break;
                    }
                }
            }
        }

        if (this.towerPillar == null) {
            return null;
        }

        int pillarX = this.towerPillar.getX();
        int pillarZ = this.towerPillar.getZ();
        int topSolidY = Integer.MIN_VALUE;

        for (int y = checkY; y >= checkY - 3; y--) {
            BlockPos testPos = new BlockPos(pillarX, y, pillarZ);
            if (isSolid(testPos)) {
                topSolidY = y;
                break;
            }
        }

        if (topSolidY == Integer.MIN_VALUE) {
            this.towerPillar = null;
            return null;
        }

        BlockPos neighbor = new BlockPos(pillarX, topSolidY, pillarZ);
        BlockPos target = neighbor.up();

        if (!isReplaceable(target)) {
            return null;
        }

        if (mc.player.getY() < target.getY() + 0.85) {
            return null;
        }

        Direction face = Direction.UP;
        if (!isGrimValid(neighbor, face, eyePos)) {
            return null;
        }

        Vec3d hitVec = getHitVec(neighbor, face);
        if (eyePos.squaredDistanceTo(hitVec) > 4.2 * 4.2) {
            return null;
        }

        return new Placement(neighbor, face, hitVec, target);
    }
    
    private List<Placement> collectValidPlacements(Vec3d eyePos) {
        List<Placement> placements = new ArrayList<>();
        if (mc.world == null || mc.player == null) return placements;

        BlockPos eyeBlock = BlockPos.ofFloored(eyePos);
        int radius = 4;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos neighbor = eyeBlock.add(dx, dy, dz);
                    if (eyePos.squaredDistanceTo(Vec3d.ofCenter(neighbor)) > 5.5 * 5.5) {
                        continue;
                    }
                    if (!isSolid(neighbor)) continue;

                    for (Direction face : Direction.values()) {
                        BlockPos target = neighbor.offset(face);
                        if (!isReplaceable(target)) continue;

                        if (isIntersectingPlayer(target)) {
                            continue;
                        }

                        if (!isGrimValid(neighbor, face, eyePos)) {
                            continue;
                        }

                        Vec3d hitVec = getHitVec(neighbor, face);
                        if (eyePos.squaredDistanceTo(hitVec) > 4.2 * 4.2) {
                            continue;
                        }

                        placements.add(new Placement(neighbor, face, hitVec, target));
                    }
                }
            }
        }

        return placements;
    }

    private boolean isIntersectingPlayer(BlockPos pos) {
        if (mc.player == null) return false;
        Box blockBox = new Box(pos);
        Box playerBox = mc.player.getBoundingBox();
        if (!playerBox.intersects(blockBox)) {
            return false;
        }
        return mc.player.getY() < pos.getY() + 0.85;
    }

    private boolean isGrimValid(BlockPos neighbor, Direction face, Vec3d eyePos) {
        if (mc.world == null) return false;
        BlockState state = mc.world.getBlockState(neighbor);
        VoxelShape shape = state.getOutlineShape(mc.world, neighbor);
        Box box = shape.isEmpty() ? new Box(neighbor) : shape.getBoundingBox().offset(neighbor);

        return switch (face) {
            case NORTH -> eyePos.z <= box.minZ;
            case SOUTH -> eyePos.z >= box.maxZ;
            case EAST  -> eyePos.x >= box.maxX;
            case WEST  -> eyePos.x <= box.minX;
            case UP    -> eyePos.y >= box.maxY;
            case DOWN  -> eyePos.y <= box.minY;
        };
    }

    private Vec3d getHitVec(BlockPos neighbor, Direction face) {
        if (mc.world == null) return Vec3d.ofCenter(neighbor);
        BlockState state = mc.world.getBlockState(neighbor);
        VoxelShape shape = state.getOutlineShape(mc.world, neighbor);
        Box box = shape.isEmpty() ? new Box(neighbor) : shape.getBoundingBox().offset(neighbor);

        Vec3d eyePos = mc.player != null ? mc.player.getEyePos() : Vec3d.ofCenter(neighbor);

        double jitterA = (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.06;
        double jitterB = (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.06;

        double x = MathHelper.clamp(eyePos.x + jitterA, box.minX + 0.08, box.maxX - 0.08);
        double y = MathHelper.clamp(eyePos.y + jitterB, box.minY + 0.08, box.maxY - 0.08);
        double z = MathHelper.clamp(eyePos.z + jitterA, box.minZ + 0.08, box.maxZ - 0.08);

        switch (face) {
            case NORTH -> z = box.minZ;
            case SOUTH -> z = box.maxZ;
            case WEST  -> x = box.minX;
            case EAST  -> x = box.maxX;
            case UP    -> y = box.maxY;
            case DOWN  -> y = box.minY;
        }

        return new Vec3d(x, y, z);
    }

    private boolean isSolid(BlockPos pos) {
        if (mc.world == null) return false;
        BlockState state = mc.world.getBlockState(pos);
        if (state.isAir() || state.isReplaceable()) return false;
        if (state.getBlock() instanceof FluidBlock) return false;
        return !state.getCollisionShape(mc.world, pos).isEmpty();
    }

    private boolean isReplaceable(BlockPos pos) {
        if (mc.world == null) return false;
        return mc.world.getBlockState(pos).isReplaceable();
    }

    private boolean isValidBlock(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
            return false;
        }
        Block block = blockItem.getBlock();
        BlockState state = block.getDefaultState();
        if (state.isAir()) {
            return false;
        }
        if (mc.world != null && state.getCollisionShape(mc.world, mc.player.getBlockPos()).isEmpty()) {
            return false;
        }
        if (block == Blocks.SAND || block == Blocks.GRAVEL || block == Blocks.RED_SAND
                || block == Blocks.SUSPICIOUS_SAND || block == Blocks.SUSPICIOUS_GRAVEL
                || block == Blocks.ANVIL || block == Blocks.CHIPPED_ANVIL || block == Blocks.DAMAGED_ANVIL) {
            return false;
        }
        if (this.isInteractive(block) || block == Blocks.TNT) {
            return false;
        }
        return true;
    }

    private boolean isInteractive(Block block) {
        return block instanceof ChestBlock
                || block instanceof EnderChestBlock
                || block instanceof CraftingTableBlock
                || block instanceof AbstractFurnaceBlock
                || block instanceof AnvilBlock
                || block instanceof DoorBlock
                || block instanceof TrapdoorBlock
                || block instanceof FenceGateBlock
                || block instanceof ButtonBlock
                || block instanceof LeverBlock
                || block instanceof BedBlock
                || block instanceof ShulkerBoxBlock
                || block instanceof HopperBlock
                || block instanceof DispenserBlock
                || block == Blocks.NOTE_BLOCK
                || block == Blocks.JUKEBOX
                || block == Blocks.ENCHANTING_TABLE
                || block == Blocks.BEACON;
    }

    private int findBlockInHotbar() {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (isValidBlock(stack)) {
                return i;
            }
        }
        return -1;
    }

    private void resetState() {
        RotationComponent.getInstance().stopRotation();
        this.targetRotation = null;
        this.towerPillar = null;
        this.lastPlacement = null;
        this.lastPlacedDeltaX = -1.0F;
    }

    public static Scaffold getInstance() {
        return INSTANCE;
    }

    private static class Placement {
        final BlockPos neighbor;
        final Direction face;
        final Vec3d hitVec;
        final BlockPos targetPos;

        Placement(BlockPos neighbor, Direction face, Vec3d hitVec, BlockPos targetPos) {
            this.neighbor = neighbor;
            this.face = face;
            this.hitVec = hitVec;
            this.targetPos = targetPos;
        }
    }
}
