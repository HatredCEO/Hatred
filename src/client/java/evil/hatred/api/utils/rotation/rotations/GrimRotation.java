package evil.hatred.api.utils.rotation.rotations;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationMode;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Random;

public class GrimRotation extends RotationMode {

    private static final float YAW_SPEED_MIN = 18.0f;
    private static final float YAW_SPEED_MAX = 45.0f;
    private static final float PITCH_SPEED_MIN = 12.0f;
    private static final float PITCH_SPEED_MAX = 30.0f;

    private final Random random = new Random();
    private float lastYawSpeed = 0.0f;
    private float lastPitchSpeed = 0.0f;
    private float fatigue = 0.0f;
    private int ticksSinceLastTarget = 0;

    public GrimRotation() {
        super("Grim test");
    }

    @Compile
    public void reset() {
        lastYawSpeed = 0.0f;
        lastPitchSpeed = 0.0f;
        fatigue = 0.0f;
        ticksSinceLastTarget = 0;
    }

    @Override
    @Compile
    public Rotation process(Rotation current, Rotation target, Vec3d vec3d, Entity entity) {
        float deltaYaw = MathHelper.wrapDegrees(target.getYaw() - current.getYaw());
        float deltaPitch = MathHelper.wrapDegrees(target.getPitch() - current.getPitch());
        float totalDelta = (float) Math.hypot(deltaYaw, deltaPitch);

        this.updateFatigue(totalDelta);

        float t = this.smoothStepHuman(3.0f, 35.0f, totalDelta);

        float targetYawSpeed = this.lerp(YAW_SPEED_MIN, YAW_SPEED_MAX, t);
        float targetPitchSpeed = this.lerp(PITCH_SPEED_MIN, PITCH_SPEED_MAX, t);

        float fatigueMultiplier = 1.0f - (this.fatigue * 0.15f);
        targetYawSpeed *= fatigueMultiplier;
        targetPitchSpeed *= fatigueMultiplier;

        float yawSpeed = this.smoothAcceleration(this.lastYawSpeed, targetYawSpeed, 0.35f);
        float pitchSpeed = this.smoothAcceleration(this.lastPitchSpeed, targetPitchSpeed, 0.35f);

        yawSpeed += this.gaussianJitter(0.8f);
        pitchSpeed += this.gaussianJitter(0.5f);

        this.lastYawSpeed = yawSpeed;
        this.lastPitchSpeed = pitchSpeed;

        float stepYaw = MathHelper.clamp(deltaYaw, -yawSpeed, yawSpeed);
        float stepPitch = MathHelper.clamp(deltaPitch, -pitchSpeed, pitchSpeed);

        if (Math.abs(deltaYaw) <= yawSpeed) {
            stepYaw = deltaYaw;
        }
        if (Math.abs(deltaPitch) <= pitchSpeed) {
            stepPitch = deltaPitch;
        }

        if (Math.abs(deltaYaw) < 3.0f && Math.abs(deltaPitch) < 3.0f) {
            stepYaw += this.gaussianJitter(0.12f);
            stepPitch += this.gaussianJitter(0.08f);
        }

        float newYaw = current.getYaw() + stepYaw;
        float newPitch = MathHelper.clamp(current.getPitch() + stepPitch, -90.0f, 90.0f);

        if (!Float.isFinite(newYaw)) newYaw = current.getYaw();
        if (!Float.isFinite(newPitch)) newPitch = current.getPitch();

        return new Rotation(newYaw, newPitch);
    }

    @Compile
    private void updateFatigue(float totalDelta) {
        if (totalDelta > 20.0f) {
            this.fatigue = Math.min(1.0f, this.fatigue + 0.04f);
            this.ticksSinceLastTarget = 0;
        } else {
            this.ticksSinceLastTarget++;
            if (this.ticksSinceLastTarget > 5) {
                this.fatigue = Math.max(0.0f, this.fatigue - 0.06f);
            }
        }
    }

    @Compile
    private float smoothStepHuman(float lo, float hi, float x) {
        float t = MathHelper.clamp((x - lo) / (hi - lo), 0.0f, 1.0f);
        return t < 0.5f
                ? 2.0f * t * t
                : 1.0f - (-2.0f * t + 2.0f) * (-2.0f * t + 2.0f) / 2.0f;
    }

    @Compile
    private float smoothAcceleration(float current, float target, float factor) {
        return current + (target - current) * factor;
    }

    @Compile
    private float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    @Compile
    private float gaussianJitter(float stddev) {
        return (float) (this.random.nextGaussian() * stddev);
    }
}
