package evil.hatred.api.utils.math;

import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.entity.Entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MathUtil implements QuickImports {
    private MathUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static float interpolate(double oldValue, double newValue) {
        return (float) (oldValue + (newValue - oldValue) * mc.getRenderTickCounter().getTickDelta(false));
    }

    public static double getEntityBPS(Entity entity) {
        return Math.hypot(entity.getX() - entity.prevX, entity.getZ() - entity.prevZ) * 20.0;
    }

    public static double interpolate(double start, double end, double delta) {
        return start + (end - start) * delta;
    }

    public static float interpolate(float start, float end, float delta) {
        return start + (end - start) * delta;
    }

    public static int interpolate(int oldValue, int newValue, float interpolationValue) {
        return (int) (oldValue + (newValue - oldValue) * interpolationValue);
    }

    public static double round(double value, double step) {
        double rounded = Math.round(value / step) * step;
        return BigDecimal.valueOf(rounded).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static float round(float value, float step) {
        double rounded = Math.round(value / step) * step;
        return BigDecimal.valueOf(rounded).setScale(2, RoundingMode.HALF_UP).floatValue();
    }

    public static float randomInRange(float min, float max) {
        return min + (float) Math.random() * (max - min);
    }

    public static float random(float min, float max) {
        return min + (float) Math.random() * (max - min);
    }

    public static int randomInRange(int min, int max) {
        return min + (int) (Math.random() * ((max - min) + 1));
    }

    public static int random(int min, int max) {
        return min + (int) (Math.random() * ((max - min) + 1));
    }
}
