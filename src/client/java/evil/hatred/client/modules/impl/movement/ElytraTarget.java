package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.player.combat.PredictUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

@ModuleRegister(name = "ElytraTarget", category = Category.MOVEMENT, description = "Наводит на врага в полёте на элитре и ускоряется фейерверком из второй руки")
public final class ElytraTarget extends Module {
    private static final ElytraTarget INSTANCE = new ElytraTarget();

    private static final double MIN_HORIZONTAL_VELOCITY_SQUARED = 0.0064;
    private static final double TARGET_HEIGHT_FACTOR = 0.5;
    private static final double MIN_TARGET_DISTANCE_SQUARED = 1.0E-6;
    private static final double BEHIND_DOT_THRESHOLD = -0.1;
    private static final double MIN_TARGET_SPEED = 5.0;

    public final ModeSetting targetPriority = new ModeSetting("Target Priority")
            .value("Default")
            .values("Default", "Elytra First");
    public final BooleanSetting chase = new BooleanSetting("Chase").value(true);
    public final BooleanSetting bravoFfa = new BooleanSetting("BravoFFA")
            .value(false)
            .setVisible(chase::getValue);
    public final SliderSetting predictionStrength = new SliderSetting("Prediction Strength")
            .value(3.0f)
            .range(1.0f, 5.0f)
            .step(0.1f);

    private ElytraTarget() {
        addSettings(targetPriority, chase, bravoFfa, predictionStrength);
    }

    @Override
    public void onEvent() {
    }

    public boolean isChaseEnabled() {
        return isEnabled() && chase.getValue();
    }

    public boolean isBehindFlightDirection(LivingEntity target) {
        if (mc.player == null || target == null) {
            return false;
        }

        Vec3d velocity = mc.player.getVelocity();
        Vec3d horizontalVelocity = new Vec3d(velocity.x, 0.0, velocity.z);
        if (horizontalVelocity.lengthSquared() < MIN_HORIZONTAL_VELOCITY_SQUARED) {
            return false;
        }

        Vec3d targetOffset = target.getPos()
                .add(0.0, target.getHeight() * TARGET_HEIGHT_FACTOR, 0.0)
                .subtract(mc.player.getEyePos());
        Vec3d horizontalOffset = new Vec3d(targetOffset.x, 0.0, targetOffset.z);
        if (horizontalOffset.lengthSquared() < MIN_TARGET_DISTANCE_SQUARED) {
            return false;
        }

        return horizontalVelocity.normalize().dotProduct(horizontalOffset.normalize()) < BEHIND_DOT_THRESHOLD;
    }

    public boolean isValidTarget(Entity entity) {
        return isChaseEnabled()
                && entity instanceof LivingEntity living
                && living.isGliding()
                && getHorizontalSpeed(living) > MIN_TARGET_SPEED;
    }

    public boolean isBravoFfaModeEnabled() {
        return isEnabled() && bravoFfa.getValue() && chase.getValue();
    }

    public boolean shouldPredict(LivingEntity target) {
        return isValidTarget(target);
    }

    public boolean shouldPredictIgnoringTurnaround(LivingEntity target) {
        return isValidTarget(target);
    }

    public Vec3d predict(LivingEntity target) {
        if (target == null) {
            return Vec3d.ZERO;
        }
        return PredictUtils.predict(target, predictionStrength.getValue());
    }

    public Vec3d predict(LivingEntity target, float additionalStrength) {
        if (target == null) {
            return Vec3d.ZERO;
        }
        return PredictUtils.predict(target, predictionStrength.getValue() + additionalStrength);
    }

    /*
     * These methods keep KillAura source-compatible after removal of the old
     * slowdown, turnaround and resolver implementation.
     */
    public void updateSlowdownState(LivingEntity target, int ticksToAttack) {
    }

    public void updateTurnaroundState(LivingEntity target) {
    }

    public boolean shouldHitAfterOvertake(LivingEntity target) {
        return false;
    }

    public boolean updateResolverRotation(boolean clientLook) {
        return false;
    }

    public void startResolver() {
    }

    public void resetState() {
    }

    public boolean isTurnaroundActive() {
        return false;
    }

    public float getOvertakeDistance() {
        return 2.7f;
    }

    public float getAssistElytraSpeed() {
        return 2.0f;
    }

    private static double getHorizontalSpeed(LivingEntity entity) {
        Vec3d velocity = entity.getVelocity();
        return Math.hypot(velocity.x, velocity.z) * 20.0;
    }

    public static ElytraTarget getInstance() {
        return INSTANCE;
    }
}
