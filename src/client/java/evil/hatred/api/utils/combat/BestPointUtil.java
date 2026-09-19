package evil.hatred.api.utils.combat;

import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class BestPointUtil implements QuickImports {
    private BestPointUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Vec3d getNearestPoint(Entity entity) {
        Vec3d point = BestPoint.getNearestPoint(entity);
        return point != null ? point : RotationUtil.getSpot(entity);
    }

    public static Vec3d getNearestVisiblePoint(Entity target, Vec3d preferredPoint, double range) {
        return BestPoint.getNearestVisiblePoint(target, preferredPoint, range);
    }

    public static boolean rayTraceBox(Vec3d direction, double range, Box box) {
        return evil.hatred.api.utils.player.combat.RaytraceUtil.rayTrace(direction, range, box);
    }

    public static Rotation rotationToVisiblePoint(Entity target, double range) {
        Vec3d nearestPoint = getNearestPoint(target);
        Vec3d visiblePoint = getNearestVisiblePoint(target, nearestPoint, range);
        return new Rotation(RotationUtil.calculate(visiblePoint));
    }
}
