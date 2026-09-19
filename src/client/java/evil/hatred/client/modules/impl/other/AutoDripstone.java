package evil.hatred.client.modules.impl.other;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.player.InventoryUtil;
import evil.hatred.api.utils.player.combat.RaytraceUtil;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Vector3f;

@ModuleRegister(name = "Auto Dripstone", category = Category.OTHER)
public class AutoDripstone extends Module {
    private static final AutoDripstone INSTANCE = new AutoDripstone();
    private static final Direction[] PLACE_SIDES = {
            Direction.NORTH,
            Direction.SOUTH,
            Direction.EAST,
            Direction.WEST
    };

    private final ModeSetting mode = new ModeSetting("Mode").value("Normal").values("Normal", "Instant");
    private final SliderSetting range = new SliderSetting("Range").value(4.5F).range(1.0F, 6.0F).step(0.5F);
    private final SliderSetting speed = new SliderSetting("Speed").value(4.0F).range(1.0F, 20.0F).step(1.0F);

    private final TimerUtil actionTimer = new TimerUtil();

    private BlockPos trapdoorPos;
    private BlockHitResult trapdoorHit;
    private PlacementData pendingPlacement;
    private Stage stage = Stage.AIM_PLACE;
    private boolean internalInteract;
    private int rotationWaitTicks;
    private boolean closeTrapdoorPoint;

    private AutoDripstone() {
        this.addSettings(this.mode, this.range, this.speed);
    }

    @Override
    public void onEnable() {
        this.reset();
        this.actionTimer.reset();
    }

    @Override
    public void onDisable() {
        this.reset();
    }

    @Override
    public void onEvent() {
        EventListener update = UpdateEvent.getInstance().subscribe(new Listener<UpdateEvent>(event -> this.onUpdate()));
        this.addEvents(update);
    }

    public ActionResult onUseBlock(ClientPlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!this.isEnabled() || this.internalInteract) {
            return ActionResult.PASS;
        }
        if (mc.player == null || mc.world == null || hand != Hand.MAIN_HAND || hit == null) {
            return ActionResult.PASS;
        }
        if (this.trapdoorPos != null && mc.options.useKey.isPressed()) {
            return ActionResult.SUCCESS;
        }
        if (!this.isTrapdoor(hit.getBlockPos()) || !this.inRange(hit.getBlockPos())) {
            return ActionResult.PASS;
        }
        if (this.findDripstoneSlot() == -1) {
            return ActionResult.PASS;
        }
        if (this.mode.is("Instant")) {
            return this.onInstantUseBlock(player, hand, hit);
        }

        this.trapdoorPos = hit.getBlockPos().toImmutable();
        this.trapdoorHit = new BlockHitResult(hit.getPos(), hit.getSide(), hit.getBlockPos().toImmutable(), hit.isInsideBlock());
        this.stage = Stage.AIM_PLACE;
        this.rotationWaitTicks = 0;
        this.actionTimer.setMillis(0L);
        return ActionResult.SUCCESS;
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (!this.mode.is("Normal")) {
            this.reset();
            return;
        }
        if (this.trapdoorPos == null) {
            return;
        }
        if (!mc.options.useKey.isPressed()) {
            this.reset();
            return;
        }
        if (!this.isTrapdoor(this.trapdoorPos) || !this.inRange(this.trapdoorPos)) {
            this.reset();
            return;
        }
        if (this.rotationWaitTicks > 0) {
            this.rotationWaitTicks--;
            return;
        }

        long delay = this.actionDelay();
        if (this.isActionStage() && !this.actionTimer.finished(delay)) {
            return;
        }

        BlockState trapdoorState = mc.world.getBlockState(this.trapdoorPos);
        BlockPos dripstonePos = this.trapdoorPos.down();
        BlockState dripstoneState = mc.world.getBlockState(dripstonePos);
        if (this.findDripstoneSlot() == -1) {
            this.reset();
            return;
        }

        if (this.stage == Stage.AIM_PLACE) {
            this.holdDripstone();
            if (trapdoorState.get(TrapdoorBlock.OPEN)) {
                this.rotateToTrapdoor(this.trapdoorPos);
                this.stage = Stage.CLOSE_BEFORE_PLACE;
                return;
            }

            PlacementData placementData = this.buildPlacementData(dripstonePos);
            if (placementData == null && !dripstoneState.isOf(Blocks.POINTED_DRIPSTONE)) {
                this.actionTimer.reset();
                return;
            }

            this.pendingPlacement = placementData;
            this.rotateTo(placementData != null ? placementData.hitVec() : Vec3d.ofCenter(dripstonePos));
            this.stage = Stage.PLACE;
            return;
        }

        if (this.stage == Stage.CLOSE_BEFORE_PLACE) {
            if (this.toggleTrapdoor(this.trapdoorPos)) {
                this.stage = Stage.AIM_PLACE;
                this.actionTimer.reset();
            } else {
                this.stage = Stage.AIM_CLOSE_BEFORE_PLACE;
                this.actionTimer.reset();
            }
            return;
        }

        if (this.stage == Stage.AIM_CLOSE_BEFORE_PLACE) {
            this.rotateToTrapdoor(this.trapdoorPos);
            this.stage = Stage.CLOSE_BEFORE_PLACE;
            return;
        }

        if (this.stage == Stage.PLACE) {
            if (trapdoorState.get(TrapdoorBlock.OPEN)) {
                this.stage = Stage.AIM_PLACE;
                return;
            }

            if (dripstoneState.isOf(Blocks.POINTED_DRIPSTONE)
                    || this.canPlaceDripstone(dripstonePos) && this.placeDripstone(dripstonePos, this.pendingPlacement)) {
                this.pendingPlacement = null;
                this.stage = Stage.AIM_OPEN;
                this.actionTimer.reset();
            } else {
                this.stage = Stage.AIM_PLACE;
            }
            return;
        }

        if (this.stage == Stage.AIM_OPEN) {
            this.closeTrapdoorPoint = false;
            this.rotateToTrapdoor(this.trapdoorPos);
            this.stage = Stage.OPEN;
            return;
        }

        if (this.stage == Stage.OPEN) {
            if (trapdoorState.get(TrapdoorBlock.OPEN)) {
                this.stage = Stage.AIM_CLOSE;
                return;
            }
            if (this.toggleTrapdoor(this.trapdoorPos)) {
                this.stage = Stage.AIM_CLOSE;
                this.actionTimer.reset();
            } else {
                this.stage = Stage.AIM_OPEN;
                this.actionTimer.reset();
            }
            return;
        }

        if (this.stage == Stage.AIM_CLOSE) {
            this.closeTrapdoorPoint = true;
            this.rotateToTrapdoor(this.trapdoorPos);
            this.stage = Stage.CLOSE;
            return;
        }

        if (this.stage == Stage.CLOSE) {
            if (!trapdoorState.get(TrapdoorBlock.OPEN)) {
                this.stage = Stage.AIM_PLACE;
                return;
            }
            if (this.toggleTrapdoor(this.trapdoorPos)) {
                this.stage = Stage.AIM_PLACE;
                this.actionTimer.reset();
            } else {
                this.stage = Stage.AIM_CLOSE;
                this.actionTimer.reset();
            }
            return;
        }

        this.stage = Stage.AIM_PLACE;
    }

    private void reset() {
        this.trapdoorPos = null;
        this.trapdoorHit = null;
        this.pendingPlacement = null;
        this.stage = Stage.AIM_PLACE;
        this.internalInteract = false;
        this.rotationWaitTicks = 0;
        this.closeTrapdoorPoint = false;
    }

    private boolean isTrapdoor(BlockPos pos) {
        return mc.world != null && mc.world.getBlockState(pos).getBlock() instanceof TrapdoorBlock;
    }

    private boolean inRange(BlockPos pos) {
        double rangeSq = this.range.getValue() * this.range.getValue();
        return mc.player.squaredDistanceTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= rangeSq;
    }

    private boolean canPlaceDripstone(BlockPos pos) {
        if (!mc.world.isInBuildLimit(pos)) {
            return false;
        }

        BlockState state = mc.world.getBlockState(pos);
        return (state.isAir() || state.isReplaceable()) && this.buildPlacementData(pos) != null;
    }

    private boolean placeDripstone(BlockPos dripstonePos, PlacementData placementData) {
        if (placementData == null) {
            placementData = this.buildPlacementData(dripstonePos);
        }
        if (placementData == null) {
            return false;
        }

        BlockHitResult currentHit = this.currentPlacementHit(placementData);
        if (currentHit == null) {
            return false;
        }

        this.holdDripstone();
        ActionResult result = this.interactBlock(currentHit);
        mc.player.swingHand(Hand.MAIN_HAND);

        return result.isAccepted() || mc.world.getBlockState(dripstonePos).isOf(Blocks.POINTED_DRIPSTONE);
    }

    private boolean toggleTrapdoor(BlockPos trapdoorPos) {
        BlockHitResult hitResult = this.currentTrapdoorHit(trapdoorPos);
        if (hitResult == null) {
            return false;
        }

        ActionResult result = this.interactBlock(hitResult);
        if (result.isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
        return result.isAccepted();
    }

    private ActionResult onInstantUseBlock(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult) {
        if (mc.world == null || mc.interactionManager == null || mc.getNetworkHandler() == null) {
            return ActionResult.PASS;
        }
        if (!player.getMainHandStack().isOf(Items.POINTED_DRIPSTONE)) {
            return ActionResult.PASS;
        }

        BlockPos blockPos = hitResult.getBlockPos();
        BlockState blockState = mc.world.getBlockState(blockPos);
        if (!(blockState.getBlock() instanceof TrapdoorBlock) || blockState.get(TrapdoorBlock.OPEN)) {
            return ActionResult.PASS;
        }
        if (!mc.world.getBlockState(blockPos.down()).isAir()) {
            return ActionResult.PASS;
        }

        this.internalInteract = true;
        try {
            boolean pressedSneak = false;
            if (!player.isSneaking()) {
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(player, ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));
                player.setSneaking(true);
                pressedSneak = true;
            }

            double hitY = blockState.get(TrapdoorBlock.HALF) == BlockHalf.TOP
                    ? blockPos.getY() + 1.0D - 0.001D
                    : blockPos.getY() + 0.001D;
            Vec3d downHitPos = new Vec3d(blockPos.getX() + 0.5D, hitY, blockPos.getZ() + 0.5D);
            BlockHitResult downHit = new BlockHitResult(downHitPos, Direction.DOWN, blockPos, false);
            ActionResult placeResult = mc.interactionManager.interactBlock(player, hand, downHit);

            if (pressedSneak) {
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
                player.setSneaking(false);
            }

            ActionResult originalResult = mc.interactionManager.interactBlock(player, hand, hitResult);
            if (placeResult.isAccepted() || originalResult.isAccepted()) {
                player.swingHand(hand);
            }
            return ActionResult.SUCCESS;
        } finally {
            this.internalInteract = false;
        }
    }

    private ActionResult interactBlock(BlockHitResult hitResult) {
        this.internalInteract = true;
        try {
            return mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
        } finally {
            this.internalInteract = false;
        }
    }

    private boolean isActionStage() {
        return this.stage == Stage.PLACE
                || this.stage == Stage.OPEN
                || this.stage == Stage.CLOSE
                || this.stage == Stage.CLOSE_BEFORE_PLACE;
    }

    private long actionDelay() {
        if (this.isMaxSpeed()) {
            return 0L;
        }

        return Math.max(50L, Math.round(1000.0F / Math.max(1.0F, this.speed.getValue())));
    }

    private boolean isMaxSpeed() {
        return this.speed.getValue() >= this.speed.getMax();
    }

    private void rotateToTrapdoor(BlockPos trapdoorPos) {
        Vec3d hitVec = this.trapdoorAimVec(trapdoorPos);
        this.rotateTo(hitVec);
    }

    private Vec3d trapdoorAimVec(BlockPos trapdoorPos) {
        Vec3d base = this.trapdoorHit != null ? this.trapdoorHit.getPos() : Vec3d.ofCenter(trapdoorPos);
        Direction side = this.trapdoorHit != null ? this.trapdoorHit.getSide() : Direction.UP;
        double offset = this.closeTrapdoorPoint ? -0.18D : 0.18D;

        Vec3d shifted = switch (side.getAxis()) {
            case X -> base.add(0.0D, 0.0D, offset);
            case Z -> base.add(offset, 0.0D, 0.0D);
            case Y -> base.add(offset, 0.0D, offset);
        };

        return new Vec3d(
                clampToBlock(shifted.x, trapdoorPos.getX()),
                clampToBlock(shifted.y, trapdoorPos.getY()),
                clampToBlock(shifted.z, trapdoorPos.getZ())
        );
    }

    private static double clampToBlock(double value, int blockCoord) {
        return Math.max(blockCoord + 0.12D, Math.min(blockCoord + 0.88D, value));
    }

    private PlacementData buildPlacementData(BlockPos placePos) {
        Direction first = this.preferredPlaceSide(placePos);

        for (Direction direction : this.orderedPlaceSides(first)) {
            BlockPos neighbor = placePos.offset(direction);
            Direction face = direction.getOpposite();
            if (!mc.world.isInBuildLimit(neighbor)) {
                continue;
            }

            BlockState neighborState = mc.world.getBlockState(neighbor);
            if (!neighborState.isSideSolidFullSquare(mc.world, neighbor, face)) {
                continue;
            }

            Vec3d hitVec = new Vec3d(
                    neighbor.getX() + 0.5D + face.getOffsetX() * 0.5D,
                    neighbor.getY() + 0.5D,
                    neighbor.getZ() + 0.5D + face.getOffsetZ() * 0.5D
            );
            BlockHitResult hitResult = new BlockHitResult(hitVec, face, neighbor, false);
            if (!this.isReachablePlacement(hitResult)) {
                continue;
            }
            return new PlacementData(hitResult, hitVec);
        }

        return null;
    }

    private boolean isReachablePlacement(BlockHitResult targetHit) {
        Rotation rotation = RotationUtil.rotationAt(targetHit.getPos());
        double range = mc.player.getBlockInteractionRange();
        BlockHitResult raycast = RaytraceUtil.raycast(range, rotation, false);
        if (raycast == null || raycast.getType() != HitResult.Type.BLOCK) {
            return false;
        }

        return raycast.getBlockPos().equals(targetHit.getBlockPos())
                && raycast.getSide() == targetHit.getSide();
    }

    private BlockHitResult currentPlacementHit(PlacementData placementData) {
        BlockHitResult hit = this.rawRaycast();
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }

        return hit.getBlockPos().equals(placementData.hitResult().getBlockPos())
                && hit.getSide() == placementData.hitResult().getSide()
                ? hit
                : null;
    }

    private BlockHitResult currentTrapdoorHit(BlockPos trapdoorPos) {
        BlockHitResult hit = this.rawRaycast();
        if (hit == null || hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(trapdoorPos)) {
            return null;
        }
        return hit;
    }

    private Direction preferredPlaceSide(BlockPos placePos) {
        double dx = mc.player.getX() - (placePos.getX() + 0.5D);
        double dz = mc.player.getZ() - (placePos.getZ() + 0.5D);

        if (Math.abs(dx) > Math.abs(dz)) {
            return dx > 0.0D ? Direction.EAST : Direction.WEST;
        }
        return dz > 0.0D ? Direction.SOUTH : Direction.NORTH;
    }

    private Direction[] orderedPlaceSides(Direction first) {
        Direction opposite = first.getOpposite();
        Direction clockwise = first.rotateYClockwise();
        Direction counterClockwise = first.rotateYCounterclockwise();
        return new Direction[]{first, clockwise, counterClockwise, opposite};
    }

    private int findDripstoneSlot() {
        return InventoryUtil.findItem(Items.POINTED_DRIPSTONE, true);
    }

    private void holdDripstone() {
        int dripstoneSlot = this.findDripstoneSlot();
        if (dripstoneSlot != -1) {
            InventoryUtil.swapToSlot(dripstoneSlot);
        }
    }

    private void rotateTo(Vec3d hitVec) {
        Rotation rotation = RotationUtil.rotationAt(hitVec);
        mc.player.setYaw(rotation.getYaw());
        mc.player.setPitch(rotation.getPitch());
        mc.player.setHeadYaw(rotation.getYaw());
        mc.player.setBodyYaw(rotation.getYaw());
        this.rotationWaitTicks = this.isMaxSpeed() ? 0 : 2;
    }

    private BlockHitResult rawRaycast() {
        Vec3d start = mc.player.getEyePos();
        Vector3f rawDirection = RotationUtil.getDirectionVector(mc.player.getYaw(), mc.player.getPitch());
        Vec3d direction = new Vec3d(rawDirection.x, rawDirection.y, rawDirection.z);
        Vec3d end = start.add(direction.multiply(mc.player.getBlockInteractionRange()));
        return mc.world.raycast(new RaycastContext(
                start,
                end,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        ));
    }

    public static AutoDripstone getInstance() {
        return INSTANCE;
    }

    private enum Stage {
        AIM_PLACE,
        PLACE,
        AIM_CLOSE_BEFORE_PLACE,
        CLOSE_BEFORE_PLACE,
        AIM_OPEN,
        OPEN,
        AIM_CLOSE,
        CLOSE
    }

    private record PlacementData(BlockHitResult hitResult, Vec3d hitVec) {
    }
}
