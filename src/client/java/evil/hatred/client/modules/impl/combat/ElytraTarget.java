package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.event.events.player.world.AttackEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.color.ColorUtil;
import evil.hatred.api.utils.color.UIColors;
import evil.hatred.api.utils.combat.CombatTargetUtil;
import evil.hatred.api.utils.combat.ElytraPredictor;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.player.BlinkUtils;
import evil.hatred.api.utils.player.ElytraUtil;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.display.BoxRender;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.ArrayList;
import java.util.List;

@ModuleRegister(name = "Elytra Target", category = Category.COMBAT, description = "Помощь в бою и преследование целей на элитрах")
public class ElytraTarget extends Module {
    private static final ElytraTarget INSTANCE = new ElytraTarget();

    private static final String BLINK_KEY = "target";
    private static final double MIN_OVERTAKE_DISTANCE = 5.0;
    private static final double MIN_RECOVERY_DISTANCE = 2.0;
    private static final double PATH_SAMPLE_STEP = 0.4;
    private static final double POINT_REACHED_DISTANCE = 2.5;
    private static final double BLOCKED_PATH_EXTRA_DISTANCE = 4.0;
    private static final double FALLBACK_SEARCH_DISTANCE = 7.0;
    private static final double ATTACK_REENTRY_DISTANCE_FACTOR = 0.6;
    private static final long FIREWORK_COOLDOWN_MS = 250L;
    private static final long FALLBACK_RECALCULATION_MS = 300L;
    private static final long BLINK_REFRESH_MS = 250L;
    private static final long BLINK_RECOVERY_MS = 1000L;

    public final SliderSetting detectionRange = new SliderSetting("Дистанция обнаружения")
            .value(30.0f).range(5.0f, 100.0f).step(5.0f);
    public final BooleanSetting elytraLag = new BooleanSetting("Элитра лаг").value(false);
    public final SliderSetting lagDistance = new SliderSetting("Дистанция залагивания")
            .value(7.0f).range(3.0f, 15.0f).step(0.5f).setVisible(elytraLag::getValue);
    public final BooleanSetting overtakeEnabled = new BooleanSetting("Элитра перегон").value(false);
    public final ModeSetting predictionMode = new ModeSetting("Режима предикта")
            .values("От скорости", "От ротации").value("От скорости").setVisible(overtakeEnabled::getValue);
    public final SliderSetting predictionBpsThreshold = new SliderSetting("Предиктить от бпс")
            .value(15.0f).range(5.0f, 30.0f).step(1.0f);
    public final SliderSetting predictionStrength = new SliderSetting("Сила предикта")
            .value(3.0f).range(0.0f, 10.0f).step(0.5f).setVisible(overtakeEnabled::getValue);
    public final ModeSetting overtakeMode = new ModeSetting("Мод перегона")
            .values("Легитный", "Полный рейдж", "Полу рейдж").value("Легитный").setVisible(overtakeEnabled::getValue);
    private final BooleanSetting renderPrediction = new BooleanSetting("Рендерить предикт")
            .value(false).setVisible(overtakeEnabled::getValue);

    public enum State {
        ATTACK,
        LEAVING
    }

    private State phase = State.LEAVING;
    public Vec3d targetPoint = null;
    public Vec3d predictedTargetPoint = null;
    private boolean collisionRecoveryActive = false;
    private boolean forceRecalculate = false;
    private int strafeDirection = 1;
    private final TimerUtil fireworkTimer = new TimerUtil();
    private final TimerUtil fallbackRecalculationTimer = new TimerUtil();
    private final TimerUtil blinkRefreshTimer = new TimerUtil();
    private final TimerUtil blinkRecoveryTimer = new TimerUtil();
    private final List<Vec3d> candidateOffsets = new ArrayList<>();
    private final ElytraPredictor elytraPredictor = new ElytraPredictor();

    private ElytraTarget() {
        this.addSettings(
                this.detectionRange,
                this.elytraLag,
                this.lagDistance,
                this.overtakeEnabled,
                this.predictionMode,
                this.predictionBpsThreshold,
                this.predictionStrength,
                this.overtakeMode,
                this.renderPrediction
        );
    }

    public static ElytraTarget getInstance() {
        return INSTANCE;
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> this.onUpdate()));
        EventListener attackEvent = AttackEvent.getInstance().subscribe(new Listener<>(event -> this.onAttack()));
        EventListener renderEvent = Render3DEvent.getInstance().subscribe(new Listener<>(this::onRender3D));
        this.addEvents(updateEvent, attackEvent, renderEvent);
    }

    @Override
    public void onDisable() {
        this.resetTargetingState();
        super.onDisable();
    }

    private void enableBlink() {
        BlinkUtils.getInstance().startSession(BLINK_KEY);
    }

    private void disableBlink() {
        BlinkUtils.getInstance().stopSessionAndFlush(BLINK_KEY);
    }

    private void addCandidateOffsets(Vec3d dir, Vec3d perp, double dist) {
        double sideDist = dist * 0.5;
        double verticalOffset = MathHelper.clamp(dist * 0.3, -1.5, 1.5);
        this.candidateOffsets.add(dir.multiply(dist).add(0.0, verticalOffset, 0.0));
        this.candidateOffsets.add(dir.multiply(dist).add(perp.multiply(sideDist)).add(0.0, verticalOffset, 0.0));
        this.candidateOffsets.add(dir.multiply(dist).add(perp.multiply(-sideDist)).add(0.0, verticalOffset, 0.0));
        this.candidateOffsets.add(perp.multiply(dist).add(0.0, verticalOffset, 0.0));
        this.candidateOffsets.add(perp.multiply(-dist).add(0.0, verticalOffset, 0.0));
    }

    private boolean isPositionSafe(Vec3d pos) {
        if (mc.player == null || mc.world == null) {
            return false;
        }
        double dx = pos.x - mc.player.getX();
        double dy = pos.y - mc.player.getEyeY();
        double dz = pos.z - mc.player.getZ();
        Box box = mc.player.getBoundingBox().offset(dx, dy, dz).expand(0.3);
        if (!mc.world.isSpaceEmpty(mc.player, box) || mc.world.containsFluid(box)) {
            return false;
        }
        return !this.containsBlockingMaterial(box);
    }

    private boolean containsBlockingMaterial(Box box) {
        if (mc.world == null) {
            return false;
        }
        BlockPos min = BlockPos.ofFloored(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ);
        for (BlockPos pos : BlockPos.iterate(min, max)) {
            BlockState state = mc.world.getBlockState(pos);
            if (this.isBlockingMaterial(state)) {
                return true;
            }
        }
        return false;
    }

    private boolean isBlockingMaterial(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        if (state.isIn(BlockTags.LEAVES)) {
            return true;
        }
        String path = Registries.BLOCK.getId(state.getBlock()).getPath();
        return path.contains("glass");
    }

    private boolean checkLineOfSight(Vec3d pos) {
        if (mc.world == null || mc.player == null) {
            return false;
        }
        return mc.world.raycast(new RaycastContext(
                mc.player.getEyePos(),
                pos,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        )).getType() == HitResult.Type.MISS;
    }

    private Vec3d findOvertakePoint(Vec3d playerEye, Vec3d targetEye, LivingEntity target) {
        Vec3d escapeDir = this.getEscapeDirection(target, playerEye, targetEye);
        Vec3d perpDir = this.perpendicularHorizontal(escapeDir);
        double dist = Math.max(MIN_OVERTAKE_DISTANCE, (double) this.lagDistance.getValue());
        this.candidateOffsets.clear();
        this.addCandidateOffsets(escapeDir, perpDir, dist);
        this.addCandidateOffsets(escapeDir, perpDir, dist + 2.5);
        this.addCandidateOffsets(escapeDir, perpDir, dist + 5.0);

        float playerYaw = mc.player.getYaw();
        float playerPitch = mc.player.getPitch();
        Vec3d bestCandidate = null;
        Vec3d bestBackupCandidate = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        double bestBackupScore = Double.NEGATIVE_INFINITY;

        for (Vec3d offset : this.candidateOffsets) {
            double horizontalDist = Math.hypot(offset.x, offset.z);
            if (horizontalDist < MIN_OVERTAKE_DISTANCE) {
                continue;
            }
            Vec3d candidatePos = targetEye.add(offset);
            if (candidatePos.distanceTo(playerEye) < 4.0) {
                continue;
            }
            if (!this.isPositionSafe(candidatePos) || !this.checkLineOfSight(candidatePos) || !this.isPathClear(playerEye, candidatePos)) {
                continue;
            }

            double ascentRatio = Math.max(0.0, offset.y) / Math.max(0.5, horizontalDist);
            double ascentPenalty = Math.max(0.0, ascentRatio - 0.3) * 6.0;
            double alignment = Math.max(0.0, (offset.x * escapeDir.x + offset.z * escapeDir.z) / horizontalDist);
            double rotDiff = this.rotationDifference(playerEye, candidatePos, playerYaw, playerPitch);
            double score = -rotDiff + alignment * 6.0 + horizontalDist * 0.2 - ascentPenalty;
            double sideDot = offset.x * perpDir.x + offset.z * perpDir.z;

            if (sideDot * (double) this.strafeDirection > 0.0) {
                if (score > bestScore) {
                    bestScore = score;
                    bestCandidate = offset;
                }
            } else {
                if (score > bestBackupScore) {
                    bestBackupScore = score;
                    bestBackupCandidate = offset;
                }
            }
        }

        Vec3d chosenOffset = bestCandidate != null ? bestCandidate : bestBackupCandidate;
        if (chosenOffset == null) {
            return this.findFallbackPoint(playerEye, targetEye, target, dist + 5.0);
        }
        return targetEye.add(chosenOffset);
    }

    private Vec3d findFallbackPoint(Vec3d playerEye, Vec3d targetEye, LivingEntity target, double searchDist) {
        Vec3d escapeDir = this.getEscapeDirection(target, playerEye, targetEye);
        Vec3d perpDir = this.perpendicularHorizontal(escapeDir);
        Vec3d bestReachable = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (Vec3d dir : this.buildDirectionCandidates(escapeDir, perpDir)) {
            Vec3d reachable = this.traceReachablePoint(playerEye, dir, searchDist);
            if (reachable == null) {
                continue;
            }
            double d = reachable.distanceTo(playerEye);
            if (d < 1.0) {
                continue;
            }
            Vec3d normalizedDir = dir.normalize();
            double score = scoreCandidate(d, normalizedDir.dotProduct(escapeDir), normalizedDir.y);
            if (score > bestScore) {
                bestScore = score;
                bestReachable = reachable;
            }
        }
        if (bestReachable != null) {
            return bestReachable;
        }

        Vec3d fallbackHorizontal = new Vec3d(escapeDir.x, 0.0, escapeDir.z);
        if (fallbackHorizontal.lengthSquared() < 0.001) {
            fallbackHorizontal = new Vec3d(targetEye.x - playerEye.x, 0.0, targetEye.z - playerEye.z);
        }
        if (fallbackHorizontal.lengthSquared() < 0.001) {
            fallbackHorizontal = new Vec3d(1.0, 0.0, 0.0);
        }
        return playerEye.add(fallbackHorizontal.normalize().multiply(2.0));
    }

    private boolean isPathClear(Vec3d from, Vec3d to) {
        Vec3d diff = to.subtract(from);
        double length = diff.length();
        if (length < 0.001) {
            return true;
        }
        int samples = getSampleCount(length, PATH_SAMPLE_STEP);
        for (int i = 1; i <= samples; ++i) {
            double ratio = (double) i / (double) samples;
            Vec3d samplePos = from.add(diff.multiply(ratio));
            if (!this.isPositionSafe(samplePos)) {
                return false;
            }
        }
        return true;
    }

    private Vec3d traceReachablePoint(Vec3d from, Vec3d dir, double maxDist) {
        if (dir.lengthSquared() < 0.001) {
            return null;
        }
        Vec3d stepDir = dir.normalize();
        Vec3d lastSafe = null;
        int samples = getSampleCount(maxDist, PATH_SAMPLE_STEP);
        for (int i = 1; i <= samples; ++i) {
            Vec3d point = from.add(stepDir.multiply(maxDist * (double) i / (double) samples));
            if (!this.isPositionSafe(point)) {
                break;
            }
            lastSafe = point;
        }
        return lastSafe;
    }

    private void updateFallbackPoint(Vec3d playerEye, Vec3d targetEye, LivingEntity target) {
        if (!this.collisionRecoveryActive || this.targetPoint == null || this.fallbackRecalculationTimer.finished(FALLBACK_RECALCULATION_MS)) {
            Vec3d fallback = this.findFallbackPoint(playerEye, targetEye, target, FALLBACK_SEARCH_DISTANCE);
            if (fallback != null) {
                this.targetPoint = fallback;
            }
            this.fallbackRecalculationTimer.reset();
        }
    }

    private static int getSampleCount(double dist, double step) {
        return Math.max(2, (int) Math.ceil(dist / step));
    }

    private List<Vec3d> buildDirectionCandidates(Vec3d forward, Vec3d side) {
        List<Vec3d> list = new ArrayList<>();
        list.add(forward);
        list.add(forward.add(side).normalize());
        list.add(forward.subtract(side).normalize());
        list.add(side);
        list.add(side.negate());
        list.add(forward.add(0.0, -0.5, 0.0).normalize());
        list.add(side.add(0.0, -0.5, 0.0).normalize());
        list.add(side.negate().add(0.0, -0.5, 0.0).normalize());
        list.add(new Vec3d(0.0, -1.0, 0.0));
        list.add(forward.add(0.0, 0.7, 0.0).normalize());
        list.add(new Vec3d(0.0, 1.0, 0.0));
        return list;
    }

    private static double scoreCandidate(double dist, double alignment, double y) {
        double d4 = Math.max(0.0, alignment);
        double d5 = Math.max(0.0, y) * 4.0;
        return dist * 1.5 + d4 * 2.0 - d5;
    }

    private void onAttack() {
        this.strafeDirection = -this.strafeDirection;
        this.phase = State.LEAVING;
        this.forceRecalculate = true;
    }

    private void onRender3D(Render3DEvent.Data event) {
        if (!this.renderPrediction.getValue() || mc.player == null) {
            return;
        }
        Vec3d pointToRender = (this.overtakeEnabled.getValue() && this.predictedTargetPoint != null)
                ? this.predictedTargetPoint
                : this.targetPoint;
        if (pointToRender == null) {
            return;
        }
        RenderUtil.BOX.drawBox(
                (float) (pointToRender.x - 0.35),
                (float) (pointToRender.y - 0.35),
                (float) (pointToRender.z - 0.35),
                (float) (pointToRender.x + 0.35),
                (float) (pointToRender.y + 0.35),
                (float) (pointToRender.z + 0.35),
                1.5f,
                ColorUtil.setAlpha(UIColors.primary(), 255),
                BoxRender.Render.OUTLINE,
                0.0f
        );
    }

    private void updateBlinkState(double dist) {
        if (dist > (double) this.lagDistance.getValue() && this.blinkRefreshTimer.finished(BLINK_REFRESH_MS)) {
            this.disableBlink();
            this.enableBlink();
            this.blinkRefreshTimer.reset();
            this.blinkRecoveryTimer.reset();
        }
        if (this.blinkRecoveryTimer.finished(BLINK_RECOVERY_MS)) {
            this.enableBlink();
            this.disableBlink();
        }
    }

    private void updateLeavingPhase(Vec3d playerEye, Vec3d targetEye, LivingEntity target, double dist) {
        boolean needsRecalc = this.forceRecalculate
                || this.targetPoint == null
                || playerEye.distanceTo(this.targetPoint) < POINT_REACHED_DISTANCE
                || !this.isTargetPointValid(playerEye, targetEye, this.targetPoint);
        if (needsRecalc) {
            this.targetPoint = this.findOvertakePoint(playerEye, targetEye, target);
            this.forceRecalculate = false;
        }
        if (dist > (double) this.lagDistance.getValue()) {
            this.phase = State.ATTACK;
            this.tryTriggerFirework();
        }
    }

    private Vec3d perpendicularHorizontal(Vec3d vec) {
        Vec3d perp = new Vec3d(-vec.z, 0.0, vec.x);
        if (perp.lengthSquared() < 0.001) {
            return new Vec3d(1.0, 0.0, 0.0);
        }
        return perp.normalize();
    }

    private Vec3d getEscapeDirection(LivingEntity target, Vec3d playerEye, Vec3d targetEye) {
        Vec3d vel = target.getVelocity();
        Vec3d dir = new Vec3d(vel.x, 0.0, vel.z);
        if (dir.lengthSquared() < 0.001) {
            dir = new Vec3d(target.getX() - target.prevX, 0.0, target.getZ() - target.prevZ);
        }
        if (dir.lengthSquared() < 0.001) {
            Vec3d look = target.getRotationVector(target.getPitch(), target.getYaw());
            dir = new Vec3d(look.x, 0.0, look.z);
        }
        if (dir.lengthSquared() < 0.001) {
            Vec3d diff = targetEye.subtract(playerEye);
            dir = new Vec3d(diff.x, 0.0, diff.z);
        }
        if (dir.lengthSquared() < 0.001) {
            return new Vec3d(0.0, 0.0, 1.0);
        }
        return dir.normalize().negate();
    }

    private boolean isTargetPointValid(Vec3d playerEye, Vec3d targetEye, Vec3d point) {
        if (point == null) {
            return false;
        }
        double d = Math.hypot(point.x - targetEye.x, point.z - targetEye.z);
        if (d < POINT_REACHED_DISTANCE) {
            return false;
        }
        return this.isPositionSafe(point) && this.checkLineOfSight(point) && this.isPathClear(playerEye, point);
    }

    private double calculateBps(LivingEntity entity) {
        double dx = entity.getX() - entity.prevX;
        double dy = entity.getY() - entity.prevY;
        double dz = entity.getZ() - entity.prevZ;
        return Math.sqrt(dx * dx + dy * dy + dz * dz) * 20.0;
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null) {
            this.resetTargetingState();
            return;
        }

        LivingEntity target = KillAura.getInstance().getTarget();
        if (target == null) {
            target = this.findNearestTarget();
        }

        if (target != null && this.overtakeEnabled.getValue()) {
            this.updateElytraPrediction(target);
        } else {
            this.predictedTargetPoint = null;
        }

        if (!this.elytraLag.getValue()
                || !mc.player.isGliding()
                || target == null
                || this.calculateBps(target) >= 15.0
                || target.isGliding()) {
            this.resetTargetingState();
            return;
        }

        Vec3d playerEye = mc.player.getEyePos();
        Vec3d targetEye = target.getEyePos();
        double horizontalDist = Math.hypot(targetEye.x - playerEye.x, targetEye.z - playerEye.z);
        double dist = playerEye.distanceTo(targetEye);

        if (this.hasHorizontalCollision()) {
            this.disableBlink();
            this.blinkRecoveryTimer.reset();
            this.phase = State.LEAVING;
            this.updateFallbackPoint(playerEye, targetEye, target);
            this.tryTriggerFirework();
            this.collisionRecoveryActive = true;
            return;
        }
        this.collisionRecoveryActive = false;

        if (this.phase == State.ATTACK) {
            this.updateAttackPhase(playerEye, targetEye, horizontalDist);
        } else {
            this.updateLeavingPhase(playerEye, targetEye, target, horizontalDist);
        }
        this.updateBlinkState(dist);
    }

    private LivingEntity findNearestTarget() {
        if (mc.world == null || mc.player == null) {
            return null;
        }
        LivingEntity closest = null;
        double closestDist = (double) this.detectionRange.getValue();
        Vec3d eyePos = mc.player.getEyePos();

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || entity == mc.player || !living.isAlive()) {
                continue;
            }
            if (CombatTargetUtil.isFriend(entity)) {
                continue;
            }
            double dist = eyePos.distanceTo(living.getEyePos());
            if (dist < closestDist) {
                closestDist = dist;
                closest = living;
            }
        }
        return closest;
    }

    private void updateElytraPrediction(LivingEntity target) {
        if (target == null) {
            this.predictedTargetPoint = null;
            this.elytraPredictor.reset();
            return;
        }
        float strength = this.predictionStrength.getValue();
        float speed = strength < 4.0f ? 0.0f : strength - 3.0f;
        if (this.predictionMode.is("От скорости")) {
            this.elytraPredictor.predictFromVelocity(target, strength, speed);
        } else {
            this.elytraPredictor.predictFromLookDirection(target, strength + 2.0f, speed);
        }
        this.predictedTargetPoint = this.elytraPredictor.getPredictedPosition();
    }

    private double rotationDifference(Vec3d from, Vec3d to, float yaw, float pitch) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        if (horizontalDist < 1.0E-4) {
            return (double) Math.abs(pitch) + 180.0;
        }
        float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float targetPitch = (float) Math.toDegrees(-Math.atan2(dy, horizontalDist));
        double diffYaw = Math.abs(MathHelper.wrapDegrees(targetYaw - yaw));
        double diffPitch = Math.abs(targetPitch - pitch);
        return diffYaw + diffPitch;
    }

    private void updateAttackPhase(Vec3d playerEye, Vec3d targetEye, double dist) {
        boolean clear = this.checkLineOfSight(targetEye) && this.isPathClear(playerEye, targetEye);
        if (clear) {
            this.targetPoint = targetEye;
            if (dist <= (double) this.lagDistance.getValue() * ATTACK_REENTRY_DISTANCE_FACTOR) {
                this.phase = State.LEAVING;
            }
            return;
        }
        Vec3d diff = targetEye.subtract(playerEye);
        double maxDist = Math.min(diff.length(), (double) this.lagDistance.getValue() + BLOCKED_PATH_EXTRA_DISTANCE);
        Vec3d reachable = this.traceReachablePoint(playerEye, diff, maxDist);
        if (reachable != null && reachable.distanceTo(playerEye) >= MIN_RECOVERY_DISTANCE) {
            this.targetPoint = reachable;
        } else {
            this.phase = State.LEAVING;
        }
    }

    private void resetTargetingState() {
        this.targetPoint = null;
        this.phase = State.LEAVING;
        this.collisionRecoveryActive = false;
        this.forceRecalculate = false;
        this.disableBlink();
    }

    private boolean hasHorizontalCollision() {
        if (mc.player == null || mc.world == null) {
            return false;
        }
        if (mc.player.horizontalCollision) {
            return true;
        }
        Box box = mc.player.getBoundingBox().expand(0.02);
        return !mc.world.isSpaceEmpty(mc.player, box);
    }

    private void triggerFirework() {
        ElytraUtil.swapAndUseHvH(Items.FIREWORK_ROCKET);
    }

    private void tryTriggerFirework() {
        if (this.fireworkTimer.finished(FIREWORK_COOLDOWN_MS)) {
            this.triggerFirework();
            this.fireworkTimer.reset();
        }
    }

    public State getPhase() {
        return this.phase;
    }
}
