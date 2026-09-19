package evil.hatred.api.utils.rotation;

import net.minecraft.util.math.MathHelper;

public final class FreeLookComponent {
    private static boolean active;
    private static float freeYaw;
    private static float freePitch;

    private FreeLookComponent() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static boolean onLook(double yaw, double pitch) {
        if (!active) {
            return false;
        }

        rotateTowards(yaw, pitch);
        return true;
    }

    public static float[] onCameraRotation(float yaw, float pitch) {
        if (active) {
            return new float[]{freeYaw, freePitch};
        }

        freeYaw = yaw;
        freePitch = pitch;
        return new float[]{yaw, pitch};
    }

    public static void syncToPlayer(float yaw, float pitch) {
        freeYaw = yaw;
        freePitch = pitch;
    }

    public static void rotateTowards(double targetYaw, double targetPitch) {
        freePitch = MathHelper.clamp((float) (freePitch + targetPitch * 0.15D), -90.0F, 90.0F);
        freeYaw = (float) (freeYaw + targetYaw * 0.15D);
    }

    public static boolean isActive() {
        return active;
    }

    public static void setActive(boolean active) {
        FreeLookComponent.active = active;
    }

    public static float getFreeYaw() {
        return freeYaw;
    }

    public static float getFreePitch() {
        return freePitch;
    }

    public static void setFreeYaw(float freeYaw) {
        FreeLookComponent.freeYaw = freeYaw;
    }

    public static void setFreePitch(float freePitch) {
        FreeLookComponent.freePitch = freePitch;
    }
}
