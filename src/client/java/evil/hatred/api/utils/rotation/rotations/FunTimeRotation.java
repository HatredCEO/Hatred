package evil.hatred.api.utils.rotation.rotations;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.utils.math.MathUtil;
import evil.hatred.api.utils.player.MoveUtil;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationMode;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class FunTimeRotation
extends RotationMode {
    public static boolean attack;
    public static int attackedTicks;
    public static int attackCount;
    public static int idAttack;
    public static long lastAttack;
    public static float jitterUniquePower;
    public static boolean firstAttack;

    public FunTimeRotation() {
        super("FunTime");
    }

    @Compile
    public static void updateAttackState(boolean attack) {
        FunTimeRotation.attack = attack;
        if (attack) {
            if (firstAttack && ++attackCount >= 2) {
                firstAttack = false;
                attackCount = 0;
            }
            jitterUniquePower = MathUtil.randomInRange(5.0f, 15.0f);
            lastAttack = System.currentTimeMillis();
            idAttack = MathUtil.randomInRange(0, 1);
            attackedTicks = MathUtil.randomInRange(12, 16) * 3;
        }
    }

    @Override
    @Compile
    public Rotation process(Rotation currentRotation, Rotation targetRotation, Vec3d vec3d, Entity entity) {
        if (attackedTicks > 0) {
            attackedTicks = Math.max(attackedTicks - 1, 0);
        }
        boolean intensiveAttack = System.currentTimeMillis() - lastAttack < 500L;
        boolean lateAttack = System.currentTimeMillis() - lastAttack > 800L;
        float prevPitch = targetRotation.getPitch();
        if (!MoveUtil.isMoving() && !attack && attackedTicks > 27) {
            float prevYaw = targetRotation.getYaw();
            float jitterPower = 45.0f + jitterUniquePower;
            float jitter = firstAttack ? 0.0f : (idAttack == 0 ? -jitterPower : jitterPower);
            targetRotation = new Rotation(prevYaw + jitter, prevPitch);
        }
        float swing = (float)(Math.sin((float)FunTimeRotation.mc.player.age * 0.9f) * (double)MathUtil.randomInRange(16.8f, 17.1f));
        float yawSpeed = 23.0f;
        float pitchSpeed = 5.0f;
        if (lateAttack) {
            firstAttack = true;
            targetRotation = new Rotation(FunTimeRotation.mc.player.getYaw(), prevPitch);
            yawSpeed *= 0.2f;
        }
        Rotation delta = RotationUtil.calculateDelta(currentRotation, targetRotation);
        float yawDelta = delta.getYaw();
        float pitchDelta = delta.getPitch();
        boolean glitchDelta = !attack && intensiveAttack && MoveUtil.isMoving();
        float finalDeltaYaw = glitchDelta ? swing / 3.0f : yawDelta + swing;
        float finalDeltaPitch = glitchDelta ? 0.0f : pitchDelta;
        float finalYaw = currentRotation.getYaw() + MathHelper.clamp((float)finalDeltaYaw, (float)(-yawSpeed), (float)yawSpeed);
        float finalPitch = currentRotation.getPitch() + MathHelper.clamp((float)finalDeltaPitch, (float)(-pitchSpeed), (float)pitchSpeed);
        return new Rotation(finalYaw, finalPitch);
    }

    static {
        attackedTicks = 0;
        attackCount = 0;
        idAttack = 0;
        lastAttack = 0L;
        jitterUniquePower = 0.0f;
        firstAttack = true;
    }
}

