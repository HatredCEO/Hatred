package evil.hatred.api.utils.player.combat;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class PredictUtils {
    private PredictUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Vec3d predict(LivingEntity target, double ticksAhead) {
        if (Math.hypot(target.prevX - target.getX(), target.prevZ - target.getZ()) * 20 <= 1 && (target.prevY - target.getY()) <= 1) {
            return target.getPos().add(0, target.getHeight() / 2, 0);
        }

        Vec3d forward = Vec3d.fromPolar(target.getPitch() + (target.getPitch() - target.prevPitch), target.getYaw() + (target.getYaw() - target.prevYaw))
                .multiply(new Vec3d(target.getX() - target.prevX, target.getY() - target.prevY, target.getZ() - target.prevZ).length() * ticksAhead);

        Vec3d rotationVec = target.getRotationVector(target.getPitch() + (target.getPitch() - target.prevPitch), target.getYaw() + (target.getYaw() - target.prevYaw));
        float pitch = target.getPitch() * 0.017453292F;
        double horizontalRotation = Math.sqrt(rotationVec.x * rotationVec.x + rotationVec.z * rotationVec.z);
        double horizontalForward = forward.horizontalLength();
        boolean falling = target.getVelocity().y <= 0.0;
        double gravity = falling && target.hasStatusEffect(StatusEffects.SLOW_FALLING) ? Math.min(target.getFinalGravity(), 0.01) : target.getFinalGravity();
        double pitchCosSquared = MathHelper.square(Math.cos(pitch));
        forward = forward.add(0.0, gravity * (-1.0 + pitchCosSquared * 0.75), 0.0);

        if (forward.y < 0.0 && horizontalRotation > 0.0) {
            double correction = forward.y * -0.1 * pitchCosSquared;
            forward = forward.add(rotationVec.x * correction / horizontalRotation, correction, rotationVec.z * correction / horizontalRotation);
        }

        if (pitch < 0.0F && horizontalRotation > 0.0) {
            double correction = horizontalForward * -MathHelper.sin(pitch) * 0.04;
            forward = forward.add(-rotationVec.x * correction / horizontalRotation, correction * 2.2f, -rotationVec.z * correction / horizontalRotation);
        }

        if (horizontalRotation > 0.0) {
            forward = forward.add((rotationVec.x / horizontalRotation * horizontalForward - forward.x) * 0.1, 0.0, (rotationVec.z / horizontalRotation * horizontalForward - forward.z) * 0.1);
        }

        return target.getPos().add(forward);
    }
}
