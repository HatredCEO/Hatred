package evil.hatred.api.utils.rotation.rotations;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.utils.player.combat.RaytraceUtil;
import evil.hatred.api.utils.rotation.MathAngle;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.Turns;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationMode;
import evil.hatred.client.modules.impl.combat.KillAura;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.security.SecureRandom;
import java.util.concurrent.atomic.AtomicLong;

public class MatrixRotation extends RotationMode {
    private final SecureRandom r = new SecureRandom();
    private final AtomicLong время = new AtomicLong(0);

    public MatrixRotation() {
        super("Matrix");
    }

    @Override
    @Compile
    public Rotation process(Rotation currentRotation, Rotation targetRotation, Vec3d vec3d, Entity entity) {
        KillAura aura = KillAura.getInstance();
        LivingEntity target = entity instanceof LivingEntity living ? living : (aura != null ? aura.getTarget() : null);

        if (target == null) {
            Turns currentAngle = new Turns(currentRotation.getYaw(), currentRotation.getPitch());
            Turns targetAngle = new Turns(targetRotation.getYaw(), targetRotation.getPitch());
            Turns result = limitAngleChange(currentAngle, targetAngle, vec3d, null);
            return new Rotation(result.getYaw(), result.getPitch());
        }

        Turns currentAngle = new Turns(currentRotation.getYaw(), currentRotation.getPitch());
        Vec3d aimPoint = getMatrixCircleAimPoint(target);
        Turns targetAngle = MathAngle.calculateAngle(aimPoint);
        Turns moveAngle = limitAngleChange(currentAngle, targetAngle, aimPoint, target);

        return keepMatrixRotationInsideHitbox(target, moveAngle.getYaw(), moveAngle.getPitch(), aimPoint);
    }

    public Vec3d getMatrixCircleAimPoint(LivingEntity target) {
        Box box = target.getBoundingBox();
        Vec3d center = new Vec3d(
                (box.minX + box.maxX) * 0.5,
                box.minY + (box.maxY - box.minY) * 0.52,
                (box.minZ + box.maxZ) * 0.5
        );

        if (mc.player == null) {
            return center;
        }

        Vec3d eyePos = mc.player.getEyePos();
        Vec3d toTarget = center.subtract(eyePos);
        double dist = toTarget.length();
        if (dist < 0.01) {
            return center;
        }

        Vec3d dir = toTarget.normalize();
        Vec3d worldUp = new Vec3d(0.0, 1.0, 0.0);
        Vec3d right = dir.crossProduct(worldUp);
        if (right.lengthSquared() < 1e-4) {
            right = new Vec3d(1.0, 0.0, 0.0);
        } else {
            right = right.normalize();
        }
        Vec3d up = right.crossProduct(dir).normalize();

        double boxWidth = Math.min(box.getLengthX(), box.getLengthZ());
        double boxHeight = box.getLengthY();
        double radiusX = Math.min(0.12, boxWidth * 0.22);
        double radiusY = Math.min(0.15, boxHeight * 0.16);

        double time = System.currentTimeMillis() / 70.0;
        double circleX = Math.cos(time) * radiusX;
        double circleY = Math.sin(time) * radiusY;

        Vec3d circlePos = center.add(right.multiply(circleX)).add(up.multiply(circleY));

        double marginX = Math.max(boxWidth * 0.15, 0.04);
        double marginY = Math.max(boxHeight * 0.15, 0.06);
        double marginZ = Math.max(boxWidth * 0.15, 0.04);

        return new Vec3d(
                MathHelper.clamp(circlePos.x, box.minX + marginX, box.maxX - marginX),
                MathHelper.clamp(circlePos.y, box.minY + marginY, box.maxY - marginY),
                MathHelper.clamp(circlePos.z, box.minZ + marginZ, box.maxZ - marginZ)
        );
    }

    private Rotation keepMatrixRotationInsideHitbox(LivingEntity target, float yaw, float pitch, Vec3d aimPoint) {
        Rotation candidate = new Rotation(yaw, pitch);
        KillAura aura = KillAura.getInstance();
        double range = aura != null ? aura.getAttackDistance() + aura.getPreDistance() + 1.0 : 6.0;
        Box box = target.getBoundingBox();

        Box strictBox = box.expand(-0.02, -0.02, -0.02);
        if (RaytraceUtil.rayTrace(candidate.toVector(), range, strictBox)) {
            return candidate;
        }

        Rotation aimRotation = new Rotation(RotationUtil.calculate(mc.player.getEyePos(), aimPoint));
        if (RaytraceUtil.rayTrace(aimRotation.toVector(), range, strictBox)) {
            return aimRotation;
        }

        return new Rotation(RotationUtil.calculate(mc.player.getEyePos(), box.getCenter()));
    }

    public Turns limitAngleChange(Turns currentAngle, Turns targetAngle, Vec3d vec3d, Entity entity) {
        Turns angleDelta = MathAngle.calculateDelta(currentAngle, targetAngle);
        float yawDelta = angleDelta.getYaw(), pitchDelta = angleDelta.getPitch();
        float rotationDifference = (float) Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));

        KillAura aura = KillAura.getInstance();
        boolean атака = lolikbypass(0);
        boolean pa = aura != null && aura.getTarget() != null && MathAngle.rayTrace(
                currentAngle.getYaw(),
                currentAngle.getPitch(),
                aura.getAttackDistance(),
                aura.getAttackDistance() + aura.getPreDistance(),
                aura.getTarget()
        );

        if (aura == null || aura.getTarget() == null) {
            if (время.get() == 0) {
                время.set(System.currentTimeMillis());
            }

            if (System.currentTimeMillis() - время.get() < 1500) {
                float pitch = (float) (0 * Math.cos(System.currentTimeMillis() / 10F));
                float yaw = (float) (0 * Math.sin(System.currentTimeMillis() / 10F));

                Turns moveAngle = new Turns(currentAngle.getYaw(), currentAngle.getPitch());
                moveAngle.setYaw(currentAngle.getYaw() + yaw);
                moveAngle.setPitch(MathHelper.clamp(currentAngle.getPitch() + pitch, -90.0f, 90.0f));
                return moveAngle;
            }
        } else {
            время.set(0);
        }

        float скорост = атака ? 67F : (lolikbypass(0) ? 1F : 0.7F);
        if (атака && !pa) {
            скорост = 67F;
        }

        float lineYaw = rotationDifference < 1.0E-4F ? 0.0F : (Math.abs(yawDelta / rotationDifference) * 180.0F);
        float linePitch = (Math.abs(pitchDelta) * 180.0F);
        float moveYaw = MathHelper.clamp(yawDelta, -lineYaw, lineYaw);
        float movePitch = MathHelper.clamp(pitchDelta, -linePitch, linePitch);
        float targetYaw = currentAngle.getYaw() + moveYaw;

        Turns moveAngle = new Turns(currentAngle.getYaw(), currentAngle.getPitch());
        moveAngle.setYaw(MathHelper.lerp(MathHelper.clamp(randomLerp(скорост, скорост), 0f, 1f), currentAngle.getYaw(), targetYaw));

        float calculatedPitch = MathHelper.lerp(
                MathHelper.clamp(randomLerp(скорост, скорост), 0f, 1f),
                currentAngle.getPitch(),
                currentAngle.getPitch() + movePitch
        );

        float clampedPitch = MathHelper.clamp(calculatedPitch, -90.0f, 90.0f);
        moveAngle.setPitch(clampedPitch);

        return moveAngle;
    }

    private boolean lolikbypass(int ticks) {
        KillAura aura = KillAura.getInstance();
        return aura != null && aura.getTarget() != null && aura.canAttack();
    }

    private float randomLerp(float min, float max) {
        return MathHelper.lerp(r.nextFloat(), min, max);
    }

    public Vec3d randomValue() {
        return new Vec3d(0, 0, 0);
    }
}
