package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.player.InventoryUtil;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationStrategy;
import evil.hatred.api.utils.rotation.rotations.SmoothRotation;
import evil.hatred.api.utils.task.TaskPriority;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Vector3f;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

@ModuleRegister(name = "Auto Farm", category = Category.PLAYER)
public class AutoFarm extends Module {
    private static final AutoFarm INSTANCE = new AutoFarm();
    private static final String WHEAT = "Wheat";
    private static final long SCAN_INTERVAL_MS = 750L;
    private static final long PLANT_AUDIT_INTERVAL_MS = 3000L;
    private static final long REPATH_INTERVAL_MS = 1000L;
    private static final long ACTION_DELAY_MS = 150L;

    private final ModeSetting crop = new ModeSetting("Crop").value(WHEAT).values(WHEAT);
    private final SliderSetting searchDistance = new SliderSetting("Search Distance").value(120.0F).range(8.0F, 200.0F).step(1.0F);
    private final PathfinderBridge pathfinder = new PathfinderBridge();

    private Target target;
    private BlockPos pendingReplant;
    private long lastScanTime;
    private long lastPlantAuditTime;
    private long lastPathTime;
    private long lastActionTime;
    private boolean warnedMissingPathfinder;
    private boolean waiting;

    private AutoFarm() {
        this.addSettings(this.crop, this.searchDistance);
    }

    @Override
    public void onEnable() {
        this.target = null;
        this.pendingReplant = null;
        this.lastScanTime = 0L;
        this.lastPlantAuditTime = 0L;
        this.lastPathTime = 0L;
        this.lastActionTime = 0L;
        this.warnedMissingPathfinder = false;
        this.waiting = false;
    }

    @Override
    public void onDisable() {
        this.target = null;
        this.pendingReplant = null;
        this.waiting = false;
        RotationManager.getInstance().clearProvider(this);
        this.pathfinder.cancel();
    }

    @Override
    public void onEvent() {
        EventListener update = UpdateEvent.getInstance().subscribe(new Listener<UpdateEvent>(event -> this.onUpdate()));
        this.addEvents(update);
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || !this.crop.is(WHEAT)) {
            return;
        }

        if (!this.pathfinder.available()) {
            if (!this.warnedMissingPathfinder) {
                this.print("Auto Farm: pathfinder is not loaded.");
                this.warnedMissingPathfinder = true;
            }
            return;
        }

        long now = System.currentTimeMillis();
        if (this.target == null || !this.target.isValid(this)) {
            Target replant = this.findPendingReplantTarget(true);
            if (replant != null) {
                this.target = replant;
                this.waiting = false;
                this.lastPathTime = 0L;
            } else if (this.pendingReplant != null && this.findSeedsSlot() != -1) {
                this.pathfinder.cancel();
                return;
            } else {
            if (now - this.lastScanTime < SCAN_INTERVAL_MS) {
                return;
            }
            this.lastScanTime = now;
            this.target = this.findTarget(now);

            if (this.target == null) {
                if (!this.waiting) {
                    this.pathfinder.cancel();
                    this.waiting = true;
                }
                return;
            }

            this.waiting = false;
            this.lastPathTime = 0L;
            }
        }

        if (this.target.isInteractable(this)) {
            this.pathfinder.cancel();
            this.handleTarget(now);
            return;
        }

        if (now - this.lastPathTime >= REPATH_INTERVAL_MS) {
            this.pathfinder.pathTo(this.target.goalPos());
            this.lastPathTime = now;
        }
    }

    private void handleTarget(long now) {
        if (now - this.lastActionTime < ACTION_DELAY_MS) {
            this.rotateTo(this.target.aimPos());
            return;
        }

        this.rotateTo(this.target.aimPos());

        if (this.target.type == TargetType.PICKUP) {
            this.target = null;
            this.lastScanTime = 0L;
            return;
        }

        if (this.target.type == TargetType.HARVEST) {
            BlockPos cropPos = this.target.pos;
            if (this.breakCrop(this.target.pos)) {
                this.lastActionTime = now;
                this.target = this.createReplantTarget(cropPos);
                this.lastScanTime = 0L;
            }
            return;
        }

        if (this.target.type == TargetType.PLANT) {
            if (this.plantWheat(this.target.pos)) {
                if (this.target.pos.equals(this.pendingReplant)) {
                    this.pendingReplant = null;
                }
                this.lastActionTime = now;
                this.target = null;
                this.lastScanTime = 0L;
            }
        }
    }

    private Target findTarget(long now) {
        Target replant = this.findPendingReplantTarget(false);
        if (replant != null) {
            return replant;
        }

        if (this.findSeedsSlot() != -1 && now - this.lastPlantAuditTime >= PLANT_AUDIT_INTERVAL_MS) {
            this.lastPlantAuditTime = now;
            Target plant = this.scanBlocks(TargetType.PLANT);
            if (plant != null) {
                return plant;
            }
        }

        Target pickup = this.findDroppedWheat();
        if (pickup != null) {
            return pickup;
        }

        Target harvest = this.scanBlocks(TargetType.HARVEST);
        if (harvest != null) {
            return harvest;
        }

        if (this.findSeedsSlot() != -1) {
            return this.scanBlocks(TargetType.PLANT);
        }

        return null;
    }

    private Target createReplantTarget(BlockPos cropPos) {
        BlockPos farmlandPos = cropPos.down().toImmutable();
        if (!mc.world.getBlockState(farmlandPos).isOf(Blocks.FARMLAND)) {
            return null;
        }

        this.pendingReplant = farmlandPos;
        return new Target(TargetType.PLANT, farmlandPos, null);
    }

    private Target findPendingReplantTarget(boolean requirePlantable) {
        if (this.pendingReplant == null) {
            return null;
        }

        BlockState farmlandState = mc.world.getBlockState(this.pendingReplant);
        BlockState cropState = mc.world.getBlockState(this.pendingReplant.up());
        if (!farmlandState.isOf(Blocks.FARMLAND)) {
            this.pendingReplant = null;
            return null;
        }
        if (cropState.isOf(Blocks.WHEAT) && !this.isMatureWheat(cropState)) {
            this.pendingReplant = null;
            return null;
        }
        if (cropState.isOf(Blocks.WHEAT)) {
            return new Target(TargetType.HARVEST, this.pendingReplant.up().toImmutable(), null);
        }
        if (this.findSeedsSlot() == -1) {
            return null;
        }
        if (requirePlantable && !this.canPlantAt(this.pendingReplant)) {
            return null;
        }

        return new Target(TargetType.PLANT, this.pendingReplant, null);
    }

    private Target findDroppedWheat() {
        double range = this.searchDistance.getValue();
        double rangeSq = range * range;
        Box box = mc.player.getBoundingBox().expand(range);
        Target best = null;
        double bestDistanceSq = Double.MAX_VALUE;

        for (Entity entity : mc.world.getOtherEntities(mc.player, box, entity -> entity instanceof ItemEntity)) {
            ItemEntity item = (ItemEntity) entity;
            if (!this.isWheatDrop(item) || !item.isOnGround()) {
                continue;
            }

            double distanceSq = mc.player.squaredDistanceTo(item);
            if (distanceSq > rangeSq || distanceSq >= bestDistanceSq) {
                continue;
            }

            bestDistanceSq = distanceSq;
            best = Target.pickup(item);
        }

        return best;
    }

    private Target scanBlocks(TargetType type) {
        ClientWorld world = mc.world;
        BlockPos center = mc.player.getBlockPos();
        int radius = Math.round(this.searchDistance.getValue());
        int radiusSq = radius * radius;
        int minChunkX = Math.floorDiv(center.getX() - radius, 16);
        int maxChunkX = Math.floorDiv(center.getX() + radius, 16);
        int minChunkZ = Math.floorDiv(center.getZ() - radius, 16);
        int maxChunkZ = Math.floorDiv(center.getZ() + radius, 16);
        int minY = center.getY() - radius;
        int maxY = center.getY() + radius;

        Target best = null;
        double bestDistanceSq = Double.MAX_VALUE;

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                WorldChunk chunk = world.getChunkManager().getWorldChunk(chunkX, chunkZ, false);
                if (chunk == null || chunk.isEmpty()) {
                    continue;
                }

                ChunkSection[] sections = chunk.getSectionArray();
                int bottomY = chunk.getBottomY();
                for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                    ChunkSection section = sections[sectionIndex];
                    int sectionBottomY = bottomY + sectionIndex * 16;
                    int sectionTopY = sectionBottomY + 15;
                    if (section == null || section.isEmpty() || sectionTopY < minY || sectionBottomY > maxY) {
                        continue;
                    }
                    if (!section.hasAny(state -> this.isPotentialBlock(type, state))) {
                        continue;
                    }

                    for (int localY = 0; localY < 16; localY++) {
                        int y = sectionBottomY + localY;
                        if (y < minY || y > maxY) {
                            continue;
                        }

                        for (int localX = 0; localX < 16; localX++) {
                            int x = (chunkX << 4) + localX;
                            int dx = x - center.getX();
                            for (int localZ = 0; localZ < 16; localZ++) {
                                int z = (chunkZ << 4) + localZ;
                                int dz = z - center.getZ();
                                int dy = y - center.getY();
                                int distanceSq = dx * dx + dy * dy + dz * dz;
                                if (distanceSq > radiusSq || distanceSq >= bestDistanceSq) {
                                    continue;
                                }

                                BlockState state = section.getBlockState(localX, localY, localZ);
                                BlockPos pos = new BlockPos(x, y, z);
                                if (!this.matchesTarget(type, pos, state)) {
                                    continue;
                                }

                                bestDistanceSq = distanceSq;
                                best = new Target(type, pos.toImmutable(), null);
                            }
                        }
                    }
                }
            }
        }

        return best;
    }

    private boolean isPotentialBlock(TargetType type, BlockState state) {
        if (type == TargetType.HARVEST) {
            return state.isOf(Blocks.WHEAT);
        }
        if (type == TargetType.PLANT) {
            return state.isOf(Blocks.FARMLAND);
        }
        return false;
    }

    private boolean matchesTarget(TargetType type, BlockPos pos, BlockState state) {
        if (type == TargetType.HARVEST) {
            return this.isMatureWheat(state);
        }
        if (type == TargetType.PLANT) {
            return state.isOf(Blocks.FARMLAND) && this.canPlantAt(pos);
        }
        return false;
    }

    private boolean isMatureWheat(BlockState state) {
        return state.isOf(Blocks.WHEAT) && ((CropBlock) Blocks.WHEAT).isMature(state);
    }

    private boolean canPlantAt(BlockPos farmlandPos) {
        BlockPos cropPos = farmlandPos.up();
        if (!mc.world.isInBuildLimit(cropPos)) {
            return false;
        }

        BlockState above = mc.world.getBlockState(cropPos);
        return above.isAir() || above.isReplaceable();
    }

    private boolean breakCrop(BlockPos pos) {
        if (!this.isMatureWheat(mc.world.getBlockState(pos))) {
            return false;
        }

        BlockHitResult hit = this.rawRaycast();
        Direction side = hit != null && hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)
                ? hit.getSide()
                : Direction.UP;

        boolean started = mc.interactionManager.attackBlock(pos, side);
        mc.interactionManager.updateBlockBreakingProgress(pos, side);
        mc.player.swingHand(Hand.MAIN_HAND);
        return started || !this.isMatureWheat(mc.world.getBlockState(pos));
    }

    private boolean plantWheat(BlockPos farmlandPos) {
        if (this.findSeedsSlot() == -1 || !this.canPlantAt(farmlandPos)) {
            return false;
        }

        InventoryUtil.swapToSlot(this.findSeedsSlot());
        BlockHitResult hit = this.rawRaycast();
        if (hit == null
                || hit.getType() != HitResult.Type.BLOCK
                || !hit.getBlockPos().equals(farmlandPos)
                || hit.getSide() != Direction.UP) {
            return false;
        }

        ActionResult result = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        if (result.isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
        return result.isAccepted() || mc.world.getBlockState(farmlandPos.up()).isOf(Blocks.WHEAT);
    }

    private int findSeedsSlot() {
        return InventoryUtil.findItem(Items.WHEAT_SEEDS, true);
    }

    private boolean isWheatDrop(ItemEntity item) {
        return item != null
                && !item.isRemoved()
                && (item.getStack().isOf(Items.WHEAT) || item.getStack().isOf(Items.WHEAT_SEEDS));
    }

    private void rotateTo(Vec3d hitVec) {
        Rotation rotation = RotationUtil.rotationAt(hitVec);
        RotationStrategy strategy = new RotationStrategy(new SmoothRotation(), true)
                .ticksUntilReset(2)
                .clientLook(true);
        RotationManager.getInstance().addRotation(rotation, strategy, TaskPriority.REQUIRED, this);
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

    public static AutoFarm getInstance() {
        return INSTANCE;
    }

    private enum TargetType {
        HARVEST,
        PICKUP,
        PLANT
    }

    private static final class Target {
        private final TargetType type;
        private final BlockPos pos;
        private final ItemEntity item;

        private Target(TargetType type, BlockPos pos, ItemEntity item) {
            this.type = type;
            this.pos = pos;
            this.item = item;
        }

        private static Target pickup(ItemEntity item) {
            return new Target(TargetType.PICKUP, item.getBlockPos().toImmutable(), item);
        }

        private BlockPos goalPos() {
            if (this.type == TargetType.PICKUP && this.item != null) {
                return this.item.getBlockPos().toImmutable();
            }
            if (this.type == TargetType.PLANT) {
                return this.pos.up();
            }
            return this.pos;
        }

        private Vec3d aimPos() {
            if (this.type == TargetType.PICKUP && this.item != null) {
                return this.item.getBoundingBox().getCenter();
            }
            if (this.type == TargetType.PLANT) {
                return new Vec3d(this.pos.getX() + 0.5D, this.pos.getY() + 0.94D, this.pos.getZ() + 0.5D);
            }
            return Vec3d.ofCenter(this.pos);
        }

        private boolean isInteractable(AutoFarm module) {
            if (this.type == TargetType.PICKUP && this.item != null) {
                return module.mc.player.squaredDistanceTo(this.item) <= 1.3D;
            }

            double range = module.mc.player.getBlockInteractionRange();
            Vec3d aim = this.aimPos();
            return module.mc.player.getEyePos().squaredDistanceTo(aim) <= range * range;
        }

        private boolean isValid(AutoFarm module) {
            if (module.mc.player == null || module.mc.world == null) {
                return false;
            }

            double range = module.searchDistance.getValue();
            if (this.type == TargetType.PICKUP) {
                return this.item != null
                        && module.isWheatDrop(this.item)
                        && module.mc.player.squaredDistanceTo(this.item) <= range * range;
            }

            if (this.pos == null || module.mc.player.getBlockPos().getSquaredDistance(this.pos) > range * range) {
                return false;
            }

            BlockState state = module.mc.world.getBlockState(this.pos);
            if (this.type == TargetType.HARVEST) {
                return module.isMatureWheat(state);
            }
            if (this.type == TargetType.PLANT) {
                return state.isOf(Blocks.FARMLAND)
                        && !module.mc.world.getBlockState(this.pos.up()).isOf(Blocks.WHEAT)
                        && module.findSeedsSlot() != -1;
            }
            return false;
        }
    }

    private static final class PathfinderBridge {
        private boolean initialized;
        private boolean available;
        private Object customGoalProcess;
        private Object pathingBehavior;
        private Class<?> goalClass;
        private Constructor<?> goalGetToBlockConstructor;
        private Method setGoalAndPath;
        private Method cancelEverything;

        private boolean available() {
            if (!this.initialized) {
                this.initialize();
            }
            return this.available;
        }

        private void pathTo(BlockPos pos) {
            if (!this.available()) {
                return;
            }

            try {
                Object goal = this.goalGetToBlockConstructor.newInstance(pos);
                this.setGoalAndPath.invoke(this.customGoalProcess, goal);
            } catch (ReflectiveOperationException ignored) {
                this.available = false;
            }
        }

        private void cancel() {
            if (!this.available()) {
                return;
            }

            try {
                this.cancelEverything.invoke(this.pathingBehavior);
            } catch (ReflectiveOperationException ignored) {
                this.available = false;
            }
        }

        private void initialize() {
            this.initialized = true;
            try {
                Class<?> apiClass = Class.forName("baritone.api.BaritoneAPI");
                Object provider = apiClass.getMethod("getProvider").invoke(null);
                Object primaryInstance = provider.getClass().getMethod("getPrimaryBaritone").invoke(provider);

                this.customGoalProcess = primaryInstance.getClass().getMethod("getCustomGoalProcess").invoke(primaryInstance);
                this.pathingBehavior = primaryInstance.getClass().getMethod("getPathingBehavior").invoke(primaryInstance);
                this.goalClass = Class.forName("baritone.api.pathing.goals.Goal");
                Class<?> goalGetToBlockClass = Class.forName("baritone.api.pathing.goals.GoalGetToBlock");
                this.goalGetToBlockConstructor = goalGetToBlockClass.getConstructor(BlockPos.class);
                this.setGoalAndPath = this.customGoalProcess.getClass().getMethod("setGoalAndPath", this.goalClass);
                this.cancelEverything = this.pathingBehavior.getClass().getMethod("cancelEverything");
                this.available = true;
            } catch (ReflectiveOperationException | LinkageError ignored) {
                this.available = false;
            }
        }
    }
}
