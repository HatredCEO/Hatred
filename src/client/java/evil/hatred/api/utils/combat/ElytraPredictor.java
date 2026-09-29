package evil.hatred.api.utils.combat;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class ElytraPredictor {
    private static final int SIMULATION_TICKS = 8;
    private static final double MIN_VELOCITY_SQUARED = 1.0E-4;
    private Vec3d predictedPosition = Vec3d.ZERO;

    public record FlightPhysics(
            double lookDirectionX,
            double lookDirectionZ,
            boolean hasHorizontalLook,
            double normalGravityAcceleration,
            double slowFallingGravityAcceleration,
            boolean slowFallingActive,
            double descentLiftCoefficient,
            boolean lookingUpward,
            double upwardPitchLiftCoefficient
    ) {}

    private FlightPhysics createFlightPhysics(LivingEntity livingEntity) {
        float yaw = livingEntity.getYaw();
        float pitch = livingEntity.getPitch();
        Vec3d viewVec = livingEntity.getRotationVector(pitch, yaw);
        float pitchRad = pitch * ((float) Math.PI / 180.0F);
        double horizontalDist = Math.sqrt(viewVec.x * viewVec.x + viewVec.z * viewVec.z);
        double cosPitchSq = MathHelper.square((double) MathHelper.cos(pitchRad));
        boolean hasLook = horizontalDist > 0.0;
        double effectiveGravity = livingEntity.getFinalGravity();
        boolean slowFalling = livingEntity.hasStatusEffect(StatusEffects.SLOW_FALLING);
        double d4 = -1.0 + cosPitchSq * 0.75;
        return new FlightPhysics(
                hasLook ? viewVec.x / horizontalDist : 0.0,
                hasLook ? viewVec.z / horizontalDist : 0.0,
                hasLook,
                effectiveGravity * d4,
                Math.min(effectiveGravity, 0.01) * d4,
                slowFalling,
                -0.1 * cosPitchSq,
                pitchRad < 0.0F && hasLook,
                ((double) (-MathHelper.sin(pitchRad))) * 0.04
        );
    }

    public Vec3d predictFromLookDirection(LivingEntity livingEntity, float strength, float speed) {
        if (livingEntity == null) {
            this.predictedPosition = Vec3d.ZERO;
            return Vec3d.ZERO;
        }
        Vec3d eyePos = livingEntity.getEyePos();
        Vec3d lookVec = livingEntity.getRotationVector(livingEntity.getPitch(), livingEntity.getYaw()).normalize();
        return this.storePrediction(eyePos, lookVec, strength, speed);
    }

    public Vec3d getPredictedPosition() {
        return this.predictedPosition;
    }

    public Vec3d predictFromVelocity(LivingEntity livingEntity, float strength, float speed) {
        if (livingEntity == null) {
            this.predictedPosition = Vec3d.ZERO;
            return Vec3d.ZERO;
        }
        Vec3d eyePos = livingEntity.getEyePos();
        Vec3d simulatedDisplacement = this.simulateDisplacement(livingEntity);
        if (simulatedDisplacement.lengthSquared() < MIN_VELOCITY_SQUARED) {
            Vec3d lookVec = livingEntity.getRotationVector(livingEntity.getPitch(), livingEntity.getYaw()).normalize();
            return this.storePrediction(eyePos, lookVec, 0.0F, 0.0F);
        }
        double length = simulatedDisplacement.length();
        Vec3d normalized = simulatedDisplacement.multiply(1.0 / length);
        float factor = (float) (length / 8.0);
        return this.storePrediction(eyePos, normalized, strength * factor, speed * factor);
    }

    public void reset() {
        this.predictedPosition = Vec3d.ZERO;
    }

    private Vec3d storePrediction(Vec3d basePos, Vec3d direction, float f1, float f2) {
        this.predictedPosition = basePos.add(direction.multiply((double) f1));
        return basePos.add(direction.multiply((double) f2));
    }

    private Vec3d simulateFlightTick(Vec3d currentVelocity, FlightPhysics physics) {
        double vx = currentVelocity.x;
        double vy = currentVelocity.y;
        double vz = currentVelocity.z;
        double horizontalSpeed = Math.sqrt(vx * vx + vz * vz);

        vy += (physics.slowFallingActive() && vy <= 0.0)
                ? physics.slowFallingGravityAcceleration()
                : physics.normalGravityAcceleration();

        if (physics.hasHorizontalLook() && vy < 0.0) {
            double lift = vy * physics.descentLiftCoefficient();
            vx += physics.lookDirectionX() * lift;
            vy += lift;
            vz += physics.lookDirectionZ() * lift;
        }

        if (physics.lookingUpward()) {
            double lift = horizontalSpeed * physics.upwardPitchLiftCoefficient();
            vx -= physics.lookDirectionX() * lift;
            vy += lift * 3.2;
            vz -= physics.lookDirectionZ() * lift;
        }

        if (physics.hasHorizontalLook()) {
            vx += (physics.lookDirectionX() * horizontalSpeed - vx) * 0.1;
            vz += (physics.lookDirectionZ() * horizontalSpeed - vz) * 0.1;
        }

        return new Vec3d(vx * 0.99, vy * 0.98, vz * 0.99);
    }

    private Vec3d simulateDisplacement(LivingEntity livingEntity) {
        FlightPhysics physics = this.createFlightPhysics(livingEntity);
        Vec3d currentPos = livingEntity.getPos();
        Vec3d simulatedPos = currentPos;
        Vec3d velocity = livingEntity.getVelocity();

        for (int i = 0; i < SIMULATION_TICKS; ++i) {
            velocity = this.simulateFlightTick(velocity, physics);
            simulatedPos = simulatedPos.add(velocity);
        }

        return simulatedPos.subtract(currentPos);
    }
}
