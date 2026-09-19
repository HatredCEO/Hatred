package evil.hatred.api.utils.rotation;

import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public final class RotationUtil implements QuickImports {
    private RotationUtil() {
        throw new UnsupportedOperationException("Hatred Booost");
    }

    public static boolean inFov(Vec3d vec3d, float fov) {
        Rotation rotation = rotationAt(vec3d);
        float deltaYaw = MathHelper.wrapDegrees(rotation.getYaw() - mc.player.getYaw());
        float deltaPitch = MathHelper.wrapDegrees(rotation.getPitch() - mc.player.getPitch());
        return Math.abs(deltaYaw) <= fov && Math.abs(deltaPitch) <= fov;
    }

    public static Rotation rotationAt(Vec3d position) {
        if (position == null) {
            return Rotation.DEFAULT;
        }
        Vec2f calculated = calculate(position);
        return new Rotation(calculated.x, calculated.y);
    }

    public static Vec2f calculate(Vec3d fromVec, Vec3d toVec) {
        final double toDegrees = 180.0 / Math.PI;
        Vec3d diff = toVec.subtract(fromVec);
        double distance = Math.hypot(diff.x, diff.z);
        float yaw = (float) (MathHelper.atan2(diff.z, diff.x) * toDegrees) - 90.0f;
        float pitch = (float) (-(MathHelper.atan2(diff.y, distance) * toDegrees));
        return new Vec2f(yaw, pitch);
    }

    public static Vec2f calculate(Entity entity) {
        return calculate(entity.getPos().add(0.0, entity.getEyeHeight(entity.getPose()), 0.0));
    }

    public static Vec2f calculate(Vec3d toVec) {
        Vec3d eyePos = mc.player.getPos().add(0.0, mc.player.getEyeHeight(mc.player.getPose()), 0.0);
        return calculate(eyePos, toVec);
    }

    public static Rotation fromVec2f(Vec2f vector2f) {
        return new Rotation(vector2f.y, vector2f.x);
    }

    public static Rotation fromVec3d(Vec3d vector) {
        return new Rotation(
                (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(vector.z, vector.x)) - 90.0),
                (float) MathHelper.wrapDegrees(Math.toDegrees(-Math.atan2(vector.y, Math.hypot(vector.x, vector.z))))
        );
    }

    public static Rotation calculateDelta(Rotation start, Rotation end) {
        float deltaYaw = MathHelper.wrapDegrees(end.getYaw() - start.getYaw());
        float deltaPitch = MathHelper.wrapDegrees(end.getPitch() - start.getPitch());
        return new Rotation(deltaYaw, deltaPitch);
    }

    public static float getAngleDifference(float dir, float yaw) {
        float difference = Math.abs(yaw - dir) % 360.0f;
        return difference > 180.0f ? 360.0f - difference : difference;
    }

    public static Vec3d getEyesPos(Entity entity) {
        return entity.getPos().add(0.0, entity.getEyeHeight(entity.getPose()), 0.0);
    }

    public static float[] calculateAngle(Vec3d to) {
        return calculateAngle(getEyesPos(mc.player), to);
    }

    public static float[] calculateAngle(Vec3d from, Vec3d to) {
        double difX = to.x - from.x;
        double difY = (to.y - from.y) * -1.0;
        double difZ = to.z - from.z;
        double dist = MathHelper.sqrt((float) (difX * difX + difZ * difZ));
        float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(difZ, difX)) - 90.0);
        float pitch = (float) MathHelper.clamp(MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(difY, dist))), -90.0f, 90.0f);
        return new float[]{yaw, pitch};
    }

    public static Vector3f getDirectionVector(float yaw, float pitch) {
        float yawRadians = (float) Math.toRadians(yaw);
        float pitchRadians = (float) Math.toRadians(pitch);
        float x = -MathHelper.cos(pitchRadians) * MathHelper.sin(yawRadians);
        float y = -MathHelper.sin(pitchRadians);
        float z = MathHelper.cos(pitchRadians) * MathHelper.cos(yawRadians);
        return new Vector3f(x, y, z);
    }

    public static float calculateFov(float cameraYaw, float cameraPitch, float targetYaw, float targetPitch) {
        Vector3f cameraDirection = getDirectionVector(cameraYaw, cameraPitch);
        Vector3f targetDirection = getDirectionVector(targetYaw, targetPitch);
        float dotProduct = MathHelper.clamp(cameraDirection.dot(targetDirection), -1.0f, 1.0f);
        return (float) Math.toDegrees(Math.acos(dotProduct));
    }

    public static Vec3d getSpot(Entity entity) {
        Vec3d eye = mc.player.getEyePos();
        Box box = entity.getBoundingBox();
        return new Vec3d(
                MathHelper.clamp(eye.x, box.minX, box.maxX),
                MathHelper.clamp(eye.y, box.minY, box.maxY),
                MathHelper.clamp(eye.z, box.minZ, box.maxZ)
        );
    }

    public static Vec3d rayCastBox(Entity entity, Vec3d end) {
        Box box = entity.getBoundingBox();
        Vec3d start = mc.getCameraEntity().getCameraPosVec(1.0f);
        Vec3d min = new Vec3d(box.minX, box.minY, box.minZ);
        Vec3d max = new Vec3d(box.maxX, box.maxY, box.maxZ);
        double tMin = -Double.MAX_VALUE;
        double tMax = Double.MAX_VALUE;
        Vec3d direction = end.normalize();

        for (int axis = 0; axis < 3; axis++) {
            double d;
            double minVal;
            double maxVal;
            double startVal;
            switch (axis) {
                case 0 -> {
                    d = direction.x;
                    minVal = min.x;
                    maxVal = max.x;
                    startVal = start.x;
                }
                case 1 -> {
                    d = direction.y;
                    minVal = min.y;
                    maxVal = max.y;
                    startVal = start.y;
                }
                case 2 -> {
                    d = direction.z;
                    minVal = min.z;
                    maxVal = max.z;
                    startVal = start.z;
                }
                default -> {
                    continue;
                }
            }

            if (Math.abs(d) < 1.0E-7) {
                if (startVal < minVal || startVal > maxVal) {
                    return end;
                }
                continue;
            }

            double t1 = (minVal - startVal) / d;
            double t2 = (maxVal - startVal) / d;
            if (t1 > t2) {
                double temp = t1;
                t1 = t2;
                t2 = temp;
            }

            tMin = Math.max(tMin, t1);
            tMax = Math.min(tMax, t2);
            if (tMin > tMax) {
                return end;
            }
        }

        double distance = start.distanceTo(end);
        if (tMin > distance || tMin < 0.0) {
            return end;
        }
        return start.add(direction.multiply(tMin));
    }
}
