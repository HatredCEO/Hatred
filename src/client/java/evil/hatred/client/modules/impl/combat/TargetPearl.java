package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.combat.CombatTargetUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.Locale;

@ModuleRegister(name = "Target Pearl", category = Category.COMBAT)
public class TargetPearl extends Module {
    private static final TargetPearl INSTANCE = new TargetPearl();
    private static final long TARGET_MEMORY_DURATION_MS = 10000L;
    private static final int PEARL_SCAN_INTERVAL_MS = 70;
    private static final int THROW_COOLDOWN_MS = 2000;
    private static final int MAX_SIMULATION_TICKS = 160;
    private static final double PEARL_INITIAL_SPEED = 1.5;

    private final BooleanSetting followKillAuraTargetOnly = new BooleanSetting("Only Aura Target").value(false);
    private final BooleanSetting friends = new BooleanSetting("Friends").value(true);
    private final BooleanSetting combatSafe = new BooleanSetting("Combat Safe").value(true);
    private final SliderSetting minimumLandingDistance = new SliderSetting("Min Distance").value(10.0F).range(8.0F, 32.0F).step(1.0F);

    private EnderPearlEntity trackedPearl;
    private Vec3d predictedLandingPosition;
    private long lastPearlScanTime;
    private long lastThrowTime;
    private boolean rotationActive;
    private Vec2f targetRotation;
    private Entity rememberedCombatTarget;
    private long rememberedTargetTime;
    private int pendingRestoreSlot = -1;
    private int restoreSlotTicks;

    private TargetPearl() {
        addSettings(followKillAuraTargetOnly, friends, combatSafe, minimumLandingDistance);
    }

    @Override
    public void onDisable() {
        rotationActive = false;
        trackedPearl = null;
        predictedLandingPosition = null;
        targetRotation = null;
        rememberedCombatTarget = null;
        rememberedTargetTime = 0L;
        pendingRestoreSlot = -1;
        restoreSlotTicks = 0;
    }

    @Override
    public void onEvent() {
        EventListener update = UpdateEvent.getInstance().subscribe(new Listener<>(event -> onUpdate()));
        addEvents(update);
    }

    public boolean isRotationActive() {
        return isEnabled() && rotationActive && targetRotation != null;
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.player.isGliding()) {
            return;
        }
        if (mc.player.getHealth() <= 1.0F) {
            return;
        }

        handlePendingSlotRestore();
        updatePearlTargeting();
    }

    private void updatePearlTargeting() {
        if (shouldWaitForAuraQuietTick()) {
            return;
        }

        if (System.currentTimeMillis() - lastThrowTime < THROW_COOLDOWN_MS || !isPearlReady()) {
            return;
        }

        refreshTrackedPearl();
        if (predictedLandingPosition == null) {
            return;
        }

        float[] rotation = findPreciseRotation(predictedLandingPosition);
        if (rotation == null) {
            rotation = findFallbackRotation(predictedLandingPosition);
            if (rotation == null) {
                return;
            }
        }

        Vec3d predicted = simulateLanding(rotation[0], rotation[1]);
        if (predicted != null) {
            double distToTarget = predictedLandingPosition.distanceTo(predicted);
            Vec3d eye = mc.player.getEyePos();
            double distToCached = eye.distanceTo(predictedLandingPosition);
            double heightDiff = predictedLandingPosition.y - eye.y;
            boolean highTarget = heightDiff > 5.0;
            double maxAllowedError = distToCached > 60.0 ? 3.0 : 2.25;
            if (highTarget) {
                maxAllowedError = 4.5;
            }
            if (hasBlockObstruction(eye, predictedLandingPosition)) {
                maxAllowedError = highTarget ? 6.0 : 3.75;
            }
            if (distToTarget > maxAllowedError) {
                rotation = findFallbackRotation(predictedLandingPosition);
                if (rotation == null) {
                    return;
                }
            }
        }

        rotationActive = true;
        targetRotation = new Vec2f(rotation[0], rotation[1]);
        sendRotationPacket(rotation[0], rotation[1], mc.player.isOnGround());

        int pearlSlot = findItemSlot(Items.ENDER_PEARL, false);
        if (!mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(Items.ENDER_PEARL)) && pearlSlot != -1) {
            if (isCombatSafeActive() && pearlSlot >= 9) {
                return;
            }

            if (!requiresPacketBasedPearlThrow()) {
                throwPearlFromInventory(rotation[0], rotation[1]);
            } else {
                throwPearlPacketBased(rotation[0], rotation[1]);
            }
            lastThrowTime = System.currentTimeMillis();
        }

        rotationActive = false;
        targetRotation = null;
    }

    private boolean isPearlReady() {
        return !mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(Items.ENDER_PEARL));
    }

    private boolean requiresPacketBasedPearlThrow() {
        if (mc.getCurrentServerEntry() == null || mc.getCurrentServerEntry().address == null) {
            return false;
        }

        String address = mc.getCurrentServerEntry().address.toLowerCase(Locale.ROOT);
        return address.contains("funtime") || address.contains("spooky");
    }

    private void throwPearlFromInventory(float yaw, float pitch) {
        int slot = findItemSlot(Items.ENDER_PEARL, false);
        if (slot == -1) {
            return;
        }

        int current = mc.player.getInventory().selectedSlot;
        if (slot < 9) {
            mc.player.getInventory().selectedSlot = slot;
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
            usePearl(yaw, pitch);
            scheduleSlotRestore(current);
            return;
        }

        if (!canSwapInventorySlot(slot)) {
            return;
        }

        int syncId = mc.player.currentScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, slot, current, SlotActionType.SWAP, mc.player);
        usePearl(yaw, pitch);
        mc.interactionManager.clickSlot(syncId, slot, current, SlotActionType.SWAP, mc.player);
    }

    private void throwPearlPacketBased(float yaw, float pitch) {
        int hotbarSlot = findItemSlot(Items.ENDER_PEARL, true);
        int inventorySlot = findItemSlot(Items.ENDER_PEARL, false);
        int originalSlot = mc.player.getInventory().selectedSlot;

        if (hotbarSlot != -1) {
            mc.player.getInventory().selectedSlot = hotbarSlot;
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(hotbarSlot));
            usePearl(yaw, pitch);
            scheduleSlotRestore(originalSlot);
            return;
        }

        if (inventorySlot != -1) {
            if (isCombatSafeActive()) {
                return;
            }

            if (!canSwapInventorySlot(inventorySlot)) {
                return;
            }

            int syncId = mc.player.currentScreenHandler.syncId;
            mc.interactionManager.clickSlot(syncId, inventorySlot, originalSlot, SlotActionType.SWAP, mc.player);
            usePearl(yaw, pitch);
            mc.interactionManager.clickSlot(syncId, inventorySlot, originalSlot, SlotActionType.SWAP, mc.player);
        }
    }

    private boolean canSwapInventorySlot(int slot) {
        return mc.currentScreen == null
                && mc.player != null
                && mc.player.currentScreenHandler != null
                && slot >= 0
                && slot < mc.player.currentScreenHandler.slots.size();
    }

    private boolean isCombatSafeActive() {
        return combatSafe.getValue()
                && KillAura.getInstance().isEnabled()
                && KillAura.lastTarget != null
                && KillAura.lastTarget.isAlive();
    }

    private boolean shouldWaitForAuraQuietTick() {
        if (!isCombatSafeActive()) {
            return false;
        }

        int ticksToAttack = KillAura.getInstance().ticksToAttack;
        return ticksToAttack <= 2 || ticksToAttack >= 8 || pendingRestoreSlot != -1;
    }

    private void scheduleSlotRestore(int slot) {
        if (slot < 0 || slot > 8) {
            return;
        }

        pendingRestoreSlot = slot;
        restoreSlotTicks = isCombatSafeActive() ? 3 : 1;
    }

    private void handlePendingSlotRestore() {
        if (pendingRestoreSlot == -1 || mc.player == null || mc.player.networkHandler == null) {
            return;
        }

        if (restoreSlotTicks-- > 0) {
            return;
        }

        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(pendingRestoreSlot));
        mc.player.getInventory().selectedSlot = pendingRestoreSlot;
        pendingRestoreSlot = -1;
        restoreSlotTicks = 0;
    }

    private void refreshTrackedPearl() {
        long now = System.currentTimeMillis();
        if (now - lastPearlScanTime < PEARL_SCAN_INTERVAL_MS) {
            return;
        }

        lastPearlScanTime = now;
        predictedLandingPosition = null;
        trackedPearl = findBestPearl();
        if (trackedPearl == null || !trackedPearl.isAlive()) {
            return;
        }

        predictedLandingPosition = predictPearlLanding(trackedPearl);
        if (predictedLandingPosition == null) {
            return;
        }

        BlockPos pos = BlockPos.ofFloored(predictedLandingPosition);
        if (mc.world.getBlockState(pos.down()).getCollisionShape(mc.world, pos.down()).isEmpty()
                && mc.world.getBlockState(pos.down(2)).getCollisionShape(mc.world, pos.down(2)).isEmpty()) {
            predictedLandingPosition = null;
        }
    }

    private EnderPearlEntity findBestPearl() {
        List<Entity> entities = mc.world.getEntitiesByClass(Entity.class, mc.player.getBoundingBox().expand(130.0), entity -> true);
        EnderPearlEntity best = null;
        double bestDist = Double.MAX_VALUE;
        double minDist = minimumLandingDistance.getValue();
        Entity targetToUse = getTargetToUse();

        for (Entity entity : entities) {
            if (!(entity instanceof EnderPearlEntity pearl) || !pearl.isAlive()) {
                continue;
            }
            Entity owner = pearl.getOwner();
            if (friends.getValue() && owner != null && CombatTargetUtil.isFriend(owner)) {
                continue;
            }
            if (followKillAuraTargetOnly.getValue() && (targetToUse == null || owner == null || !owner.equals(targetToUse))) {
                continue;
            }

            Vec3d landing = predictPearlLanding(pearl);
            if (landing == null) {
                continue;
            }

            double dist = mc.player.getPos().distanceTo(landing);
            if (dist >= minDist && dist <= 120.0 && dist < bestDist) {
                best = pearl;
                bestDist = dist;
            }
        }

        return best;
    }

    private Entity getTargetToUse() {
        if (!followKillAuraTargetOnly.getValue()) {
            return null;
        }

        Entity currentAuraTarget = KillAura.lastTarget;
        long currentTime = System.currentTimeMillis();
        if (currentAuraTarget != null && currentAuraTarget.isAlive()) {
            rememberedCombatTarget = currentAuraTarget;
            rememberedTargetTime = currentTime;
            return currentAuraTarget;
        }

        if (rememberedCombatTarget != null) {
            if (rememberedCombatTarget.isAlive() && !rememberedCombatTarget.isRemoved()) {
                long timeSinceRemembered = currentTime - rememberedTargetTime;
                if (timeSinceRemembered < TARGET_MEMORY_DURATION_MS) {
                    return rememberedCombatTarget;
                }
            }

            rememberedCombatTarget = null;
            rememberedTargetTime = 0L;
        }

        return null;
    }

    private Vec3d predictPearlLanding(EnderPearlEntity pearl) {
        Vec3d pos = pearl.getPos();
        Vec3d velocity = pearl.getVelocity();

        for (int i = 0; i < MAX_SIMULATION_TICKS; i++) {
            Vec3d next = pos.add(velocity);
            velocity = velocity.multiply(0.99).subtract(0.0, 0.03, 0.0);
            if (next.y <= 0.0) {
                return snapToBlockCenter(next);
            }

            BlockPos blockPos = BlockPos.ofFloored(next);
            if (!mc.world.getBlockState(blockPos).getCollisionShape(mc.world, blockPos).isEmpty()) {
                return snapToBlockCenter(next);
            }

            pos = next;
        }

        return null;
    }

    private Vec3d snapToBlockCenter(Vec3d position) {
        return new Vec3d(MathHelper.floor(position.x) + 0.5, MathHelper.floor(position.y), MathHelper.floor(position.z) + 0.5);
    }

    private boolean hasBlockObstruction(Vec3d start, Vec3d end) {
        Vec3d direction = end.subtract(start);
        double dist = direction.length();
        if (dist <= 0.0) {
            return false;
        }

        Vec3d normalized = direction.normalize();
        int steps = (int) (dist / 0.5) + 1;
        for (int i = 1; i < steps; i++) {
            Vec3d checkPos = start.add(normalized.multiply(i * 0.5));
            BlockPos blockPos = BlockPos.ofFloored(checkPos);
            if (!mc.world.getBlockState(blockPos).getCollisionShape(mc.world, blockPos).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    private float[] findPreciseRotation(Vec3d target) {
        Vec3d eye = mc.player.getEyePos();
        double dx = target.x - eye.x;
        double dz = target.z - eye.z;
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        double dist = eye.distanceTo(target);
        double heightDiff = target.y - eye.y;
        boolean highTarget = heightDiff > 5.0;
        float maxPitch = highTarget ? 89.0F : 85.0F;
        float minPitch = dist > 60.0 ? -50.0F : -30.0F;
        if (highTarget) {
            minPitch = -80.0F;
        }

        float step = dist > 60.0 ? 0.5F : 0.42F;
        if (highTarget) {
            step = 0.3F;
        }

        float bestPitch = 0.0F;
        int bestTicks = Integer.MAX_VALUE;
        double bestError = Double.MAX_VALUE;
        double maxError = highTarget ? 4.0 : 2.0;

        for (float pitch = maxPitch; pitch >= minPitch; pitch -= step) {
            TrajectoryResult result = simulateTrajectoryToTarget(yaw, pitch, target);
            if (result != null && result.error <= maxError && (result.ticks < bestTicks || result.ticks == bestTicks && result.error < bestError)) {
                bestTicks = result.ticks;
                bestPitch = pitch;
                bestError = result.error;
            }
        }

        return bestTicks != Integer.MAX_VALUE ? new float[]{yaw, MathHelper.clamp(bestPitch, -90.0F, 90.0F)} : null;
    }

    private float[] findFallbackRotation(Vec3d target) {
        Vec3d eye = mc.player.getEyePos();
        double dx = target.x - eye.x;
        double dz = target.z - eye.z;
        float baseYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        double dist = eye.distanceTo(target);
        double heightDiff = target.y - eye.y;
        boolean highTarget = heightDiff > 5.0;
        float maxPitch = highTarget ? 89.0F : 85.0F;
        float minPitch = dist > 60.0 ? -70.0F : -50.0F;
        if (highTarget) {
            minPitch = -85.0F;
        }

        float step = dist > 60.0 ? 1.2F : 1.5F;
        if (highTarget) {
            step = 1.0F;
        }

        float yawRange = dist > 60.0 ? 30.0F : 20.0F;
        if (highTarget) {
            yawRange = 40.0F;
        }

        float yawStep = dist > 60.0 ? 3.0F : 2.5F;
        if (highTarget) {
            yawStep = 2.0F;
        }

        double baseMaxError = dist > 60.0 ? 3.0 : 2.25;
        if (highTarget) {
            baseMaxError = 4.5;
        }

        for (float pitch = maxPitch; pitch >= minPitch; pitch -= step) {
            Vec3d landing = simulateLanding(baseYaw, pitch);
            if (landing != null && target.distanceTo(landing) <= baseMaxError) {
                return new float[]{baseYaw, MathHelper.clamp(pitch, -90.0F, 90.0F)};
            }
        }

        for (float yawOffset = -yawRange; yawOffset <= yawRange; yawOffset += yawStep) {
            if (yawOffset == 0.0F) {
                continue;
            }
            float yaw = baseYaw + yawOffset;
            for (float pitch = maxPitch; pitch >= minPitch; pitch -= step) {
                Vec3d landing = simulateLanding(yaw, pitch);
                if (landing != null && target.distanceTo(landing) <= baseMaxError) {
                    return new float[]{yaw, MathHelper.clamp(pitch, -90.0F, 90.0F)};
                }
            }
        }

        if (highTarget) {
            for (float pitch = 89.0F; pitch >= 75.0F; pitch -= 1.5F) {
                for (float yawOffset = -yawRange; yawOffset <= yawRange; yawOffset += yawStep) {
                    float yaw = baseYaw + yawOffset;
                    Vec3d landing = simulateLanding(yaw, pitch);
                    if (landing != null && target.distanceTo(landing) <= baseMaxError * 1.5) {
                        return new float[]{yaw, MathHelper.clamp(pitch, -90.0F, 90.0F)};
                    }
                }
            }
        }

        for (float pitch = maxPitch; pitch >= 70.0F; pitch -= 2.0F) {
            for (float yawOffset = -yawRange; yawOffset <= yawRange; yawOffset += yawStep * 2.0F) {
                float yaw = baseYaw + yawOffset;
                Vec3d landing = simulateLanding(yaw, pitch);
                double maxError = highTarget ? 6.0 : 3.75;
                if (landing != null && target.distanceTo(landing) <= maxError) {
                    return new float[]{yaw, MathHelper.clamp(pitch, -90.0F, 90.0F)};
                }
            }
        }

        return null;
    }

    private TrajectoryResult simulateTrajectoryToTarget(float yaw, float pitch, Vec3d target) {
        Vec3d pos = getPearlSpawnPosition(yaw);
        Vec3d motion = getPearlInitialVelocity(yaw, pitch);

        for (int tick = 0; tick < MAX_SIMULATION_TICKS; tick++) {
            pos = pos.add(motion);
            motion = motion.multiply(0.99).subtract(0.0, 0.03, 0.0);
            if (pos.y <= 0.0) {
                return new TrajectoryResult(snapToBlockCenter(pos).distanceTo(target), tick + 1);
            }

            BlockPos blockPos = BlockPos.ofFloored(pos);
            if (!mc.world.getBlockState(blockPos).getCollisionShape(mc.world, blockPos).isEmpty()) {
                return new TrajectoryResult(snapToBlockCenter(pos).distanceTo(target), tick + 1);
            }
        }

        return null;
    }

    private Vec3d simulateLanding(float yaw, float pitch) {
        Vec3d pos = getPearlSpawnPosition(yaw);
        Vec3d motion = getPearlInitialVelocity(yaw, pitch);

        for (int i = 0; i < MAX_SIMULATION_TICKS; i++) {
            pos = pos.add(motion);
            motion = motion.multiply(0.99).subtract(0.0, 0.03, 0.0);
            if (pos.y <= 0.0) {
                return snapToBlockCenter(pos);
            }

            BlockPos blockPos = BlockPos.ofFloored(pos);
            if (!mc.world.getBlockState(blockPos).getCollisionShape(mc.world, blockPos).isEmpty()) {
                return snapToBlockCenter(pos);
            }
        }

        return null;
    }

    private Vec3d getPearlSpawnPosition(float yaw) {
        float yawRadians = (float) Math.toRadians(yaw);
        double x = mc.player.getX() - MathHelper.cos(yawRadians) * 0.16;
        double y = mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()) - 0.1;
        double z = mc.player.getZ() - MathHelper.sin(yawRadians) * 0.16;
        return new Vec3d(x, y, z);
    }

    private Vec3d getPearlInitialVelocity(float yaw, float pitch) {
        float yawRadians = (float) Math.toRadians(yaw);
        float pitchRadians = (float) Math.toRadians(pitch);
        double velocityX = -MathHelper.sin(yawRadians) * MathHelper.cos(pitchRadians) * PEARL_INITIAL_SPEED;
        double velocityY = -MathHelper.sin(pitchRadians) * PEARL_INITIAL_SPEED;
        double velocityZ = MathHelper.cos(yawRadians) * MathHelper.cos(pitchRadians) * PEARL_INITIAL_SPEED;
        velocityY += mc.player.getVelocity().y;
        return new Vec3d(velocityX, velocityY, velocityZ);
    }

    private void sendRotationPacket(float yaw, float pitch, boolean onGround) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, onGround, mc.player.horizontalCollision));
        }
    }

    private void usePearl(float yaw, float pitch) {
        if (mc.player == null || mc.interactionManager == null || !mc.player.getInventory().getMainHandStack().isOf(Items.ENDER_PEARL)) {
            return;
        }

        float previousYaw = mc.player.getYaw();
        float previousPitch = mc.player.getPitch();
        float previousHeadYaw = mc.player.headYaw;
        float previousBodyYaw = mc.player.bodyYaw;

        try {
            mc.player.setYaw(yaw);
            mc.player.setPitch(MathHelper.clamp(pitch, -90.0F, 90.0F));
            mc.player.setHeadYaw(yaw);
            mc.player.setBodyYaw(yaw);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
        } finally {
            mc.player.setYaw(previousYaw);
            mc.player.setPitch(previousPitch);
            mc.player.setHeadYaw(previousHeadYaw);
            mc.player.setBodyYaw(previousBodyYaw);
        }
    }

    private int findItemSlot(Item item, boolean hotbarOnly) {
        int first = hotbarOnly ? 0 : 0;
        int last = hotbarOnly ? 9 : 36;
        for (int i = first; i < last; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.isOf(item)) {
                return i;
            }
        }

        return -1;
    }

    public static TargetPearl getInstance() {
        return INSTANCE;
    }

    private static class TrajectoryResult {
        final double error;
        final int ticks;

        TrajectoryResult(double error, int ticks) {
            this.error = error;
            this.ticks = ticks;
        }
    }
}
