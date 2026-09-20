/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.util.InputUtil
 */
package evil.hatred.api.utils.player;

import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import lombok.Generated;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class MoveUtil
implements QuickImports {
    public static KeyBinding[] getMovementKeys() {
        return new KeyBinding[]{MoveUtil.mc.options.sprintKey, MoveUtil.mc.options.forwardKey, MoveUtil.mc.options.backKey, MoveUtil.mc.options.leftKey, MoveUtil.mc.options.rightKey, MoveUtil.mc.options.jumpKey};
    }

    public static void updateMovementKeys() {
        for (KeyBinding movementKey : MoveUtil.getMovementKeys()) {
            movementKey.setPressed(InputUtil.isKeyPressed((long)mc.getWindow().getHandle(), (int)movementKey.getDefaultKey().getCode()));
        }
    }

    public static void releaseMovementKeys() {
        for (KeyBinding movementKey : MoveUtil.getMovementKeys()) {
            movementKey.setPressed(false);
        }
        if (mc.player != null && mc.player.input != null) {
            mc.player.input.movementForward = 0.0f;
            mc.player.input.movementSideways = 0.0f;
        }
    }

    public static boolean w() {
        return MoveUtil.mc.options.forwardKey.isPressed();
    }

    public static boolean s() {
        return MoveUtil.mc.options.backKey.isPressed();
    }

    public static boolean a() {
        return MoveUtil.mc.options.leftKey.isPressed();
    }

    public static boolean d() {
        return MoveUtil.mc.options.rightKey.isPressed();
    }

    public static boolean isMoving() {
        return MoveUtil.mc.player.forwardSpeed != 0.0f || MoveUtil.mc.player.sidewaysSpeed != 0.0f;
    }

    public static double direction(float rotationYaw, float moveForward, float moveStrafing) {
        if (moveForward < 0.0f) {
            rotationYaw += 180.0f;
        }
        float forward = 1.0f;
        if (moveForward < 0.0f) {
            forward = -0.5f;
        }
        if (moveForward > 0.0f) {
            forward = 0.5f;
        }
        if (moveStrafing > 0.0f) {
            rotationYaw -= 90.0f * forward;
        }
        if (moveStrafing < 0.0f) {
            rotationYaw += 90.0f * forward;
        }
        return Math.toRadians(rotationYaw);
    }

    public static double[] forward(double speed) {
        float yaw;
        RotationManager rotationManager = RotationManager.getInstance();
        Rotation rotation = rotationManager.getRotation();
        RotationPlan currentRotationPlan = rotationManager.getCurrentRotationPlan();
        float forward = MoveUtil.mc.player.input.movementForward;
        float strafe = MoveUtil.mc.player.input.movementSideways;
        float f = yaw = currentRotationPlan == null ? MoveUtil.mc.player.getYaw() : rotation.getYaw();
        if (forward != 0.0f) {
            if (strafe > 0.0f) {
                yaw += (float)(forward > 0.0f ? -45 : 45);
            } else if (strafe < 0.0f) {
                yaw += (float)(forward > 0.0f ? 45 : -45);
            }
            strafe = 0.0f;
            if (forward > 0.0f) {
                forward = 1.0f;
            } else if (forward < 0.0f) {
                forward = -1.0f;
            }
        }
        double cosStrafe = Math.sin(Math.toRadians(yaw + 90.0f));
        double sinStrafe = Math.cos(Math.toRadians(yaw + 90.0f));
        double x = (double)forward * speed * sinStrafe + (double)strafe * speed * cosStrafe;
        double z = (double)forward * speed * cosStrafe - (double)strafe * speed * sinStrafe;
        return new double[]{x, z};
    }

    public static void setSpeed(double speed) {
        double[] forward = MoveUtil.forward(speed);
        MoveUtil.mc.player.setVelocity(forward[0], MoveUtil.mc.player.getVelocity().y, forward[1]);
    }

    public static Vec3d movementInputToVelocity(Vec3d movementInput, float speed, float yaw) {
        double lengthSquared = movementInput.lengthSquared();
        if (lengthSquared < 1.0E-7) {
            return Vec3d.ZERO;
        }

        Vec3d normalizedInput = (lengthSquared > 1.0) ? movementInput.normalize() : movementInput;
        Vec3d scaledInput = normalizedInput.multiply(speed);
        float sin = MathHelper.sin(yaw * ((float)Math.PI / 180.0f));
        float cos = MathHelper.cos(yaw * ((float)Math.PI / 180.0f));
        return new Vec3d(
                scaledInput.x * (double)cos - scaledInput.z * (double)sin,
                scaledInput.y,
                scaledInput.z * (double)cos + scaledInput.x * (double)sin
        );
    }

    @Generated
    private MoveUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
