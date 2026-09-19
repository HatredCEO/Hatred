package evil.hatred.api.utils.combat;

import evil.hatred.api.utils.player.combat.RaytraceUtil;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.concurrent.ThreadLocalRandom;

public final class BestPoint {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static Vec3d rotationPoint = Vec3d.ZERO;
    private static Vec3d rotationMotion = Vec3d.ZERO;

    private BestPoint() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Vec3d getRotationPoint() {
        return rotationPoint;
    }

    public static Vec3d getNearestPoint(Entity entity) {
        Box box = entity.getBoundingBox();
        double step = 0.1;
        Vec3d bestVec = null;
        double closestDistance = Double.MAX_VALUE;

        for (double x = box.minX; x <= box.maxX; x += step) {
            for (double y = box.minY; y <= box.maxY; y += step) {
                for (double z = box.minZ; z <= box.maxZ; z += step) {
                    Vec3d sample = new Vec3d(x, y, z);
                    double dist = mc.player.getEyePos().distanceTo(sample);
                    if (dist < closestDistance) {
                        closestDistance = dist;
                        bestVec = sample;
                    }
                }
            }
        }
        return bestVec;
    }

    public static Vec3d getPoint(Entity target) {
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double time = System.currentTimeMillis() / 50.0;
        int id = target.getId();
        return new Vec3d(
                box.minX + width / 2.0 + Math.sin(time + id) * (width * 0.45),
                box.minY + height * 0.7 + Math.cos(time * 0.8 + id) * (height * 0.1),
                box.minZ + depth / 2.0 + Math.cos(time * 1.2 + id) * (depth * 0.45)
        );
    }

    public static Vec3d getPoint2(Entity target) {
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double time = System.currentTimeMillis() / 65.0;
        int id = target.getId();
        return new Vec3d(
                box.minX + width / 2.0 + Math.sin(time + id) * (width * 0.7),
                box.minY + height * 0.65 + Math.cos(time * 0.8 + id) * (height * 0.4),
                box.minZ + depth / 2.0 + Math.cos(time * 1.2 + id) * (depth * 0.7)
        );
    }

    public static Vec3d getNearestVisiblePoint(Entity target, Vec3d preferredPoint, double range) {
        if (preferredPoint == null || mc.player == null || mc.world == null) {
            return preferredPoint;
        }
        if (isPointVisible(target, preferredPoint, range)) {
            return preferredPoint;
        }

        Box box = target.getBoundingBox();
        double step = 0.12;
        Vec3d bestPoint = null;
        double bestDistance = Double.MAX_VALUE;
        for (double x = box.minX; x <= box.maxX; x += step) {
            for (double y = box.minY; y <= box.maxY; y += step) {
                for (double z = box.minZ; z <= box.maxZ; z += step) {
                    Vec3d sample = new Vec3d(x, y, z);
                    if (!isPointVisible(target, sample, range)) continue;
                    double distance = sample.squaredDistanceTo(preferredPoint);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        bestPoint = sample;
                    }
                }
            }
        }
        return bestPoint != null ? bestPoint : preferredPoint;
    }

    private static boolean isPointVisible(Entity target, Vec3d point, double range) {
        Vec3d eyePos = mc.player.getEyePos();
        double distance = eyePos.distanceTo(point);
        if (distance > range) return false;
        Vec3d direction = point.subtract(eyePos).normalize();
        if (!RaytraceUtil.rayTrace(direction, distance + 0.2, target.getBoundingBox())) return false;
        var blockHit = RaytraceUtil.raycast(eyePos, point, RaycastContext.ShapeType.COLLIDER, mc.player);
        return blockHit.getType() == HitResult.Type.MISS || eyePos.squaredDistanceTo(blockHit.getPos()) >= eyePos.squaredDistanceTo(point) - 1e-4;
    }

    public static Vec3d getMultipoint(Entity target, double distance) {
        double lengthX = target.getBoundingBox().getLengthX();
        double lengthY = target.getBoundingBox().getLengthY();
        double lengthZ = target.getBoundingBox().getLengthZ();

        if (rotationMotion.equals(Vec3d.ZERO)) {
            rotationMotion = new Vec3d(random(-0.02f, 0.02f), random(-0.02f, 0.02f), random(-0.02f, 0.02f));
        }
        if (rotationPoint.equals(Vec3d.ZERO)) {
            rotationPoint = new Vec3d(0, lengthY * 0.5, 0);
        }

        rotationPoint = rotationPoint.add(rotationMotion);
        double safeX = (lengthX - 0.1) / 2f;
        double safeZ = (lengthZ - 0.1) / 2f;

        if (rotationPoint.x >= safeX) rotationMotion = new Vec3d(-random(0.005f, 0.015f), rotationMotion.y, rotationMotion.z);
        else if (rotationPoint.x <= -safeX) rotationMotion = new Vec3d(random(0.005f, 0.015f), rotationMotion.y, rotationMotion.z);

        if (rotationPoint.y >= lengthY * 0.75) rotationMotion = new Vec3d(rotationMotion.x, -random(0.0015f, 0.015f), rotationMotion.z);
        else if (rotationPoint.y <= lengthY * 0.3) rotationMotion = new Vec3d(rotationMotion.x, random(0.0015f, 0.015f), rotationMotion.z);

        if (rotationPoint.z >= safeZ) rotationMotion = new Vec3d(rotationMotion.x, rotationMotion.y, -random(0.005f, 0.015f));
        else if (rotationPoint.z <= -safeZ) rotationMotion = new Vec3d(rotationMotion.x, rotationMotion.y, random(0.005f, 0.015f));

        if (!RaytraceUtil.rayTrace(mc.player.getRotationVector(), distance, target.getBoundingBox())) {
            float halfBox = (float) (lengthX / 2f) * 0.8f;
            for (float x = -halfBox; x <= halfBox; x += 0.1f) {
                for (float z = -halfBox; z <= halfBox; z += 0.1f) {
                    for (float y = (float) (lengthY * 0.9); y >= lengthY * 0.3; y -= 0.1f) {
                        Vec3d point = new Vec3d(target.getX() + x, target.getY() + y, target.getZ() + z);
                        Rotation rotation = new Rotation(RotationUtil.calculate(point));
                        if (RaytraceUtil.rayTrace(rotation.toVector(), distance, target.getBoundingBox())) {
                            rotationPoint = new Vec3d(x, y, z);
                            return target.getPos().add(rotationPoint);
                        }
                    }
                }
            }
        }
        return target.getPos().add(rotationPoint);
    }

    private static double random(float min, float max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }
}
