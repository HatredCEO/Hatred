package evil.hatred.api.utils.math;

import evil.hatred.api.system.interfaces.QuickImports;

public final class MouseUtil implements QuickImports {
    private MouseUtil() {
    }

    public static float getFixRotate(float rotation) {
        return getDeltaMouse(rotation) * getGCDValue();
    }

    public static float getGCDValue() {
        return getGCD() * 0.15f;
    }

    public static float getGCD() {
        double normalizedSensitivity = mc.options.getMouseSensitivity().getValue() / 0.15f / 8.0;
        double cubicRoot = Math.cbrt(normalizedSensitivity);
        float f = (float) ((cubicRoot - 0.2f) / 0.6f * 0.6f + 0.2f);
        return f * f * f * 8.0f;
    }

    public static float getDeltaMouse(float delta) {
        return Math.round(delta / getGCDValue());
    }
}
