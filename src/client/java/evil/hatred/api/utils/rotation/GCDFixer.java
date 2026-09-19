package evil.hatred.api.utils.rotation;

import evil.hatred.api.utils.math.MouseUtil;

public final class GCDFixer {
    private GCDFixer() {
    }

    public static float getFixRotate(float rotation) {
        return MouseUtil.getFixRotate(rotation);
    }

    public static float getGCDValue() {
        return MouseUtil.getGCDValue();
    }

    public static float getGCD() {
        return MouseUtil.getGCD();
    }

    public static float getDeltaMouse(float delta) {
        return MouseUtil.getDeltaMouse(delta);
    }
}
