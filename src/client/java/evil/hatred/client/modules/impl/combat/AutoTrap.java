package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.combat.CombatTargetUtil;
import evil.hatred.api.utils.math.MouseUtil;
import evil.hatred.api.utils.rotation.RotationComponent;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@ModuleRegister(name = "AutoTrap", category = Category.COMBAT, description = "Traps the nearest player with webs or blocks")
public final class AutoTrap extends Module {
    private static final AutoTrap INSTANCE = new AutoTrap();
    private static final String BLOCK_COBWEB = "Web";
    private static final String BLOCK_OBSIDIAN = "Obsidian";
    private static final String BLOCK_BOTH = "Both";
    private static final double HIT_OFFSET = 0.5D;
    private static final Direction[] HORIZONTAL_DIRECTIONS = {
            Direction.NORTH,
            Direction.SOUTH,
            Direction.EAST,
            Direction.WEST
    };

    private final ModeSetting blockMode = new ModeSetting("Blocks")
            .value(BLOCK_COBWEB)
            .values(BLOCK_COBWEB, BLOCK_OBSIDIAN, BLOCK_BOTH);
    private final SliderSetting range = new SliderSetting("Range")
            .value(4.0F)
            .range(1.0F, 8.0F)
            .step(0.5F);
    private final SliderSetting bpt = new SliderSetting("B/T")
            .value(1.0F)
            .range(0.5F, 12.0F)
            .step(0.5F);
    public final BooleanSetting clientLook = new BooleanSetting("Client Look")
            .value(true);
    private final BooleanSetting useInventory = new BooleanSetting("Use Inventory")
            .value(false);

    private final List<BlockPos> placedPositions = new ArrayList<>();
    private final List<BlockPos> placementQueue = new ArrayList<>();
    private int placementIndex;
    private float blockAccumulator;
    private Rotation targetRotation;
    private float lastPlacedDeltaYaw;
    private int serverSlot = -1;

    private AutoTrap() {
        this.addSettings(this.blockMode, this.range, this.bpt, this.clientLook, this.useInventory);
    }

    @Override
    public void onEnable() {
        this.resetPlacementState();
        this.targetRotation = null;
        this.lastPlacedDeltaYaw = 0.0F;
        this.serverSlot = mc.player == null ? -1 : mc.player.getInventory().selectedSlot;
    }

    @Override
    public void onDisable() {
        this.restoreSilentSlot();
        this.resetPlacementState();
        RotationComponent.getInstance().stopRotation();
        this.targetRotation = null;
        this.lastPlacedDeltaYaw = 0.0F;
        this.serverSlot = -1;
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<UpdateEvent>(event -> this.onUpdate()));
        EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<>(event -> {
            if (event.isSend() && event.packet() instanceof UpdateSelectedSlotC2SPacket packet) {
                this.serverSlot = packet.getSelectedSlot();
            }
        }));
        this.addEvents(updateEvent, packetEvent);
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            this.resetPlacementState();
            RotationComponent.getInstance().stopRotation();
            this.targetRotation = null;
            return;
        }

        if (!this.hasRequiredBlocks()) {
            this.restoreSilentSlot();
            this.resetPlacementState();
            RotationComponent.getInstance().stopRotation();
            this.targetRotation = null;
            return;
        }

        List<PlayerEntity> targets = this.findTargets();
        if (targets.isEmpty()) {
            this.restoreSilentSlot();
            this.resetPlacementState();
            RotationComponent.getInstance().stopRotation();
            this.targetRotation = null;
            return;
        }

        if (this.targetRotation != null) {
            RotationComponent.update(
                    this.targetRotation,
                    360.0F,
                    360.0F,
                    360.0F,
                    360.0F,
                    5,
                    1,
                    this.clientLook.getValue()
            );
        }

        if (this.placementQueue.isEmpty() || this.placementIndex >= this.placementQueue.size()) {
            this.placementQueue.clear();
            this.placedPositions.clear();
            this.placementIndex = 0;
            PlayerEntity target = targets.getFirst();
            for (BlockPos pos : this.collectTrapPositions(target)) {
                if (!this.placementQueue.contains(pos)) {
                    this.placementQueue.add(pos);
                }
            }
            if (this.placementQueue.isEmpty()) {
                this.restoreSilentSlot();
                return;
            }
        }

        if (this.targetRotation == null && !this.placementQueue.isEmpty()) {
            for (int i = this.placementIndex; i < this.placementQueue.size(); ++i) {
                BlockPos nextPos = this.placementQueue.get(i);
                if (!this.isReplaceable(nextPos) || this.placedPositions.contains(nextPos)) {
                    continue;
                }
                Direction sup = this.findSupportDirection(nextPos);
                if (sup == null) {
                    BlockPos supPos = this.findPlacementSupport(nextPos);
                    if (supPos != null) {
                        sup = this.findSupportDirection(supPos);
                        if (sup != null) {
                            nextPos = supPos;
                        }
                    }
                }
                if (sup != null) {
                    BlockPos neighbor = nextPos.offset(sup);
                    Vec3d hitVec = this.calculateHitVec(neighbor, sup);
                    this.rotateTo(hitVec);
                    break;
                }
            }
        }

        this.blockAccumulator += this.bpt.getValue();
        int blocksToPlace = (int) this.blockAccumulator;
        if (blocksToPlace <= 0) {
            return;
        }
        this.blockAccumulator -= blocksToPlace;

        int placedThisTick = 0;
        while (placedThisTick < blocksToPlace && this.placementIndex < this.placementQueue.size()) {
            BlockPos pos = this.placementQueue.get(this.placementIndex);
            if (!this.isReplaceable(pos) || this.placedPositions.contains(pos)) {
                ++this.placementIndex;
                continue;
            }

            boolean targetBlock = this.intersectsTarget(pos, targets);
            boolean useCobweb = targetBlock
                    && (this.blockMode.is(BLOCK_COBWEB) || this.blockMode.is(BLOCK_BOTH))
                    && this.hasCobweb();
            Direction support = this.findSupportDirection(pos);

            if (support == null) {
                BlockPos supportPos = this.findPlacementSupport(pos);
                if (supportPos != null) {
                    Direction supportDirection = this.findSupportDirection(supportPos);
                    if (supportDirection != null) {
                        if (this.place(supportPos, supportDirection, false)) {
                            this.placedPositions.add(supportPos);
                            placedThisTick++;
                        }
                        break;
                    }
                }

                ++this.placementIndex;
                continue;
            }

            if (this.place(pos, support, useCobweb)) {
                this.placedPositions.add(pos);
                placedThisTick++;
            } else {
                break;
            }
            ++this.placementIndex;
        }

        if (this.placementIndex >= this.placementQueue.size()) {
            this.placementQueue.clear();
            this.placedPositions.clear();
            this.placementIndex = 0;
        }
    }

    private boolean place(BlockPos pos, Direction direction, boolean cobweb) {
        BlockPos neighbor = pos.offset(direction);
        Vec3d hitVec = this.calculateHitVec(neighbor, direction);
        this.rotateTo(hitVec);
        return this.placeBlock(pos, direction, hitVec, cobweb);
    }

    private Vec3d calculateHitVec(BlockPos neighbor, Direction direction) {
        Direction opposite = direction.getOpposite();
        double baseOffsetX = opposite.getOffsetX() * HIT_OFFSET;
        double baseOffsetY = opposite.getOffsetY() * HIT_OFFSET;
        double baseOffsetZ = opposite.getOffsetZ() * HIT_OFFSET;

        double randomU = (ThreadLocalRandom.current().nextDouble() - 0.5D) * 0.3D;
        double randomV = (ThreadLocalRandom.current().nextDouble() - 0.5D) * 0.3D;

        double offX = baseOffsetX;
        double offY = baseOffsetY;
        double offZ = baseOffsetZ;

        switch (opposite.getAxis()) {
            case Y -> {
                offX += randomU;
                offZ += randomV;
            }
            case Z -> {
                offX += randomU;
                offY += randomV;
            }
            case X -> {
                offY += randomU;
                offZ += randomV;
            }
        }

        return Vec3d.ofCenter(neighbor).add(offX, offY, offZ);
    }

    private boolean placeBlock(BlockPos pos, Direction direction, Vec3d hitVec, boolean cobweb) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return false;
        }

        int previousSlot = mc.player.getInventory().selectedSlot;
        int blockSlot;
        int inventorySlot = -1;
        int temporarySlot = -1;
        boolean swappedFromInventory = false;

        if (cobweb) {
            blockSlot = this.findCobwebInHotbar();
            if (blockSlot == -1) {
                if (!this.useInventory.getValue()) {
                    return false;
                }
                inventorySlot = this.findCobwebInInventory();
                if (inventorySlot == -1) {
                    return false;
                }
                temporarySlot = this.getTemporaryHotbarSlot(previousSlot);
                this.swapInventorySlot(inventorySlot, temporarySlot);
                blockSlot = temporarySlot;
                swappedFromInventory = true;
            }
        } else {
            blockSlot = this.findObsidianInHotbar();
            if (blockSlot == -1) {
                if (!this.useInventory.getValue()) {
                    return false;
                }
                inventorySlot = this.findObsidianInInventory();
                if (inventorySlot == -1) {
                    return false;
                }
                temporarySlot = this.getTemporaryHotbarSlot(previousSlot);
                this.swapInventorySlot(inventorySlot, temporarySlot);
                blockSlot = temporarySlot;
                swappedFromInventory = true;
            }
        }

        BlockPos neighbor = pos.offset(direction);
        BlockHitResult hit = new BlockHitResult(hitVec, direction.getOpposite(), neighbor, false);
        boolean accepted = this.interactBlockSilently(hit, blockSlot, previousSlot);

        if (swappedFromInventory && inventorySlot != -1 && temporarySlot != -1) {
            this.swapInventorySlot(inventorySlot, temporarySlot);
        }
        if (accepted) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
        return accepted;
    }

    private boolean interactBlockSilently(BlockHitResult hit, int blockSlot, int restoreSlot) {
        if (mc.player == null || mc.interactionManager == null) {
            return false;
        }

        mc.player.getInventory().selectedSlot = blockSlot;
        try {
            return mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit).isAccepted();
        } finally {
            mc.player.getInventory().selectedSlot = restoreSlot;
        }
    }

    private void restoreSilentSlot() {
        if (mc.player == null) {
            return;
        }
        this.switchServerSlot(mc.player.getInventory().selectedSlot);
    }

    private void switchServerSlot(int slot) {
        if (mc.player == null || mc.player.networkHandler == null || slot < 0 || slot > 8 || this.serverSlot == slot) {
            return;
        }

        this.serverSlot = slot;
        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
    }

    private void rotateTo(Vec3d pos) {
        if (mc.player == null) {
            return;
        }

        Rotation calculated = RotationUtil.rotationAt(pos);
        float currentYaw = mc.player.getYaw();
        float deltaYaw = Math.abs(MathHelper.wrapDegrees(calculated.getYaw() - currentYaw));

        if (deltaYaw > 2.0F && Math.abs(deltaYaw - this.lastPlacedDeltaYaw) < 0.01F) {
            float gcd = MouseUtil.getGCDValue();
            if (gcd <= 0.0F) {
                gcd = 0.15F;
            }
            float nudge = (ThreadLocalRandom.current().nextBoolean() ? 1.0F : -1.0F)
                    * gcd * (1 + ThreadLocalRandom.current().nextInt(2));
            calculated = new Rotation(calculated.getYaw() + nudge, calculated.getPitch());
            deltaYaw = Math.abs(MathHelper.wrapDegrees(calculated.getYaw() - currentYaw));
        }

        if (deltaYaw > 2.0F) {
            this.lastPlacedDeltaYaw = deltaYaw;
        }

        this.targetRotation = calculated;
        RotationComponent.update(
                this.targetRotation,
                360.0F,
                360.0F,
                360.0F,
                360.0F,
                5,
                1,
                this.clientLook.getValue()
        );
    }

    private List<PlayerEntity> findTargets() {
        Vec3d playerPos = mc.player.getPos();
        double targetRange = this.range.getValue();
        Box searchBox = new Box(
                playerPos.x - targetRange,
                playerPos.y - targetRange,
                playerPos.z - targetRange,
                playerPos.x + targetRange,
                playerPos.y + targetRange,
                playerPos.z + targetRange
        );

        List<PlayerEntity> targets = mc.world.getEntitiesByClass(
                PlayerEntity.class,
                searchBox,
                player -> player.isAlive()
                        && player != mc.player
                        && !CombatTargetUtil.isFriend(player)
        );
        targets.sort(Comparator.comparingDouble(player -> player.squaredDistanceTo(playerPos)));
        return targets.isEmpty() ? List.of() : List.of(targets.getFirst());
    }

    private List<BlockPos> collectTrapPositions(LivingEntity target) {
        BlockPos feet = target.getBlockPos();
        BlockPos head = feet.up();
        BlockPos roof = feet.up(2);
        List<BlockPos> positions = new ArrayList<>();

        List<Direction> sortedDirections = new ArrayList<>(List.of(HORIZONTAL_DIRECTIONS));
        if (mc.player != null) {
            Vec3d playerEye = mc.player.getEyePos();
            sortedDirections.sort(Comparator.comparingDouble((Direction d) ->
                    playerEye.squaredDistanceTo(Vec3d.ofCenter(feet.offset(d)))
            ).reversed());
        }

        Direction behindDirection = sortedDirections.getFirst();
        BlockPos roofSupport = roof.offset(behindDirection);

        if (this.blockMode.is(BLOCK_OBSIDIAN) || this.blockMode.is(BLOCK_BOTH)) {
            // 1. Behind wall first (farthest from player)
            Direction behind = sortedDirections.get(0);
            this.addIfReplaceable(positions, feet.offset(behind));
            this.addIfReplaceable(positions, head.offset(behind));

            // 2. Side walls (intermediate distance)
            Direction side1 = sortedDirections.get(1);
            this.addIfReplaceable(positions, feet.offset(side1));
            this.addIfReplaceable(positions, head.offset(side1));

            Direction side2 = sortedDirections.get(2);
            this.addIfReplaceable(positions, feet.offset(side2));
            this.addIfReplaceable(positions, head.offset(side2));

            // 3. Roof support and roof
            this.addIfReplaceable(positions, roofSupport);
            this.addIfReplaceable(positions, roof);
        }

        // 4. Cobwebs inside target while front is open
        if (this.blockMode.is(BLOCK_COBWEB) || this.blockMode.is(BLOCK_BOTH)) {
            this.addIfReplaceable(positions, feet);
            this.addIfReplaceable(positions, head);
        }

        // 5. Front wall last (closest to player), sealing the target
        if (this.blockMode.is(BLOCK_OBSIDIAN) || this.blockMode.is(BLOCK_BOTH)) {
            Direction front = sortedDirections.get(3);
            this.addIfReplaceable(positions, feet.offset(front));
            this.addIfReplaceable(positions, head.offset(front));
        }

        return positions;
    }

    private void addIfReplaceable(List<BlockPos> positions, BlockPos pos) {
        if (this.isReplaceable(pos) && !positions.contains(pos)) {
            positions.add(pos);
        }
    }

    private Direction chooseRoofSupportDirection(BlockPos targetPos) {
        if (mc.player == null) {
            return Direction.NORTH;
        }
        Vec3d playerPos = mc.player.getEyePos();
        Direction bestDirection = Direction.NORTH;
        double bestDistance = Double.NEGATIVE_INFINITY;
        for (Direction direction : HORIZONTAL_DIRECTIONS) {
            double distance = playerPos.squaredDistanceTo(Vec3d.ofCenter(targetPos.up(2).offset(direction)));
            if (distance > bestDistance) {
                bestDistance = distance;
                bestDirection = direction;
            }
        }
        return bestDirection;
    }

    private BlockPos findPlacementSupport(BlockPos pos) {
        BlockPos below = pos.down();
        if (this.canUseAsIntermediateSupport(below)) {
            return below;
        }

        for (Direction direction : HORIZONTAL_DIRECTIONS) {
            BlockPos side = pos.offset(direction);
            if (this.canUseAsIntermediateSupport(side)) {
                return side;
            }
        }

        return null;
    }

    private boolean canUseAsIntermediateSupport(BlockPos pos) {
        return this.isReplaceable(pos)
                && !this.placedPositions.contains(pos)
                && !this.placementQueue.contains(pos)
                && !this.isInsideCurrentTarget(pos);
    }

    private Direction findSupportDirection(BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.offset(direction);
            BlockState state = mc.world.getBlockState(neighbor);
            if (state.isAir() || (!state.isSolidBlock(mc.world, neighbor) && !state.isOf(Blocks.COBWEB))) {
                continue;
            }
            return direction;
        }

        return null;
    }

    private boolean intersectsTarget(BlockPos pos, List<PlayerEntity> targets) {
        for (PlayerEntity target : targets) {
            BlockPos targetPos = target.getBlockPos();
            if (pos.equals(targetPos) || pos.equals(targetPos.up())) {
                return true;
            }
        }
        return false;
    }

    private boolean isInsideCurrentTarget(BlockPos pos) {
        if (mc.world == null || mc.player == null) {
            return false;
        }

        double targetRange = this.range.getValue();
        Box searchBox = mc.player.getBoundingBox().expand(targetRange);
        List<PlayerEntity> targets = mc.world.getEntitiesByClass(
                PlayerEntity.class,
                searchBox,
                player -> player.isAlive()
                        && player != mc.player
                        && !CombatTargetUtil.isFriend(player)
        );
        targets.sort(Comparator.comparingDouble(player -> player.squaredDistanceTo(mc.player)));
        if (targets.isEmpty()) {
            return false;
        }

        PlayerEntity target = targets.getFirst();
        BlockPos targetPos = target.getBlockPos();
        return pos.equals(targetPos) || pos.equals(targetPos.up());
    }

    private boolean hasRequiredBlocks() {
        if (this.blockMode.is(BLOCK_COBWEB)) {
            return this.hasCobweb();
        }
        if (this.blockMode.is(BLOCK_OBSIDIAN)) {
            return this.hasObsidian();
        }
        return this.hasCobweb() || this.hasObsidian();
    }

    private boolean hasCobweb() {
        return this.findCobwebInHotbar() != -1 || this.findCobwebInInventory() != -1;
    }

    private boolean hasObsidian() {
        return this.findObsidianInHotbar() != -1 || this.findObsidianInInventory() != -1;
    }

    private int findCobwebInHotbar() {
        for (int i = 0; i < 9; ++i) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && this.isCobweb(stack.getItem())) {
                return i;
            }
        }
        return -1;
    }

    private int findCobwebInInventory() {
        for (int i = 9; i < 36; ++i) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && this.isCobweb(stack.getItem())) {
                return i;
            }
        }
        return -1;
    }

    private int findObsidianInHotbar() {
        for (int i = 0; i < 9; ++i) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && this.isObsidian(stack.getItem())) {
                return i;
            }
        }
        return -1;
    }

    private int findObsidianInInventory() {
        for (int i = 9; i < 36; ++i) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && this.isObsidian(stack.getItem())) {
                return i;
            }
        }
        return -1;
    }

    private boolean isCobweb(Item item) {
        return item == Items.COBWEB;
    }

    private boolean isObsidian(Item item) {
        return item == Items.OBSIDIAN || item == Items.CRYING_OBSIDIAN;
    }

    private boolean isReplaceable(BlockPos pos) {
        return mc.world != null && mc.world.getBlockState(pos).isReplaceable();
    }

    private int getTemporaryHotbarSlot(int currentSlot) {
        return (currentSlot + 1) % 9;
    }

    private void swapInventorySlot(int inventorySlot, int hotbarSlot) {
        if (mc.player == null || mc.interactionManager == null) {
            return;
        }

        int syncId = mc.player.currentScreenHandler.syncId;
        int slotId = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
        mc.interactionManager.clickSlot(syncId, slotId, hotbarSlot, SlotActionType.SWAP, mc.player);
    }

    private void resetPlacementState() {
        this.placementQueue.clear();
        this.placedPositions.clear();
        this.placementIndex = 0;
        this.blockAccumulator = 0.0F;
    }

    public static AutoTrap getInstance() {
        return INSTANCE;
    }
}
