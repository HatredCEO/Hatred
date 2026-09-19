package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

@ModuleRegister(name = "Swing Animations", category = Category.RENDER)
public class SwingAnimations extends Module {
    private static final SwingAnimations INSTANCE = new SwingAnimations();
    private static final long HIT_START_WINDOW_MS = 1000L;

    private final ModeSetting mode = new ModeSetting("Mode")
            .value("None")
            .values("None", "Smooth", "Self", "Self 2", "Down", "Forward", "Touch", "BlockHit", "Pander", "Curt");
    private final SliderSetting power = new SliderSetting("Power")
            .value(3.0f)
            .range(0.0f, 10.0f)
            .step(1.0f)
            .setVisible(() -> !mode.is("Pander") && !mode.is("BlockHit") && !mode.is("Forward") && !mode.is("Curt") && !mode.is("None"));
    public final SliderSetting speed = new SliderSetting("Speed")
            .value(7.0f)
            .range(0.0f, 10.0f)
            .step(1.0f);
    private final BooleanSetting onlyOnHit = new BooleanSetting("Only Hit")
            .value(false);
    private final BooleanSetting onlyWithAura = new BooleanSetting("Only Aura")
            .value(false);
    private final SliderSetting angle = new SliderSetting("Angle")
            .value(90.0f)
            .range(0.0f, 360.0f)
            .step(5.0f)
            .setVisible(() -> mode.is("Self") || mode.is("Self 2"));
    private long lastHitTime;
    private long lastAuraHitTime;
    private boolean filteredSwingActive;
    private boolean filteredAuraSwingActive;
    private boolean filteredSwingHold;
    private boolean filteredAuraSwingHold;

    private SwingAnimations() {
        this.addSettings(mode, power, speed, onlyOnHit, onlyWithAura, angle);
    }

    public void markHit() {
        lastHitTime = System.currentTimeMillis();
        filteredSwingActive = true;
    }

    public void markAuraHit() {
        lastAuraHitTime = System.currentTimeMillis();
        filteredAuraSwingActive = true;
    }

    public boolean shouldAnimate(Arm arm, float swingProgress) {
        if (!isEnabled()) {
            resetFilteredSwing();
            return false;
        }

        if (!isMainArm(arm)) {
            return false;
        }

        if (onlyWithAura.getValue()) {
            return shouldAnimateFilteredSwing(true, swingProgress);
        }

        if (onlyOnHit.getValue()) {
            return shouldAnimateFilteredSwing(false, swingProgress);
        }

        resetFilteredSwing();
        return true;
    }

    public boolean shouldModifySwingDuration() {
        if (!isEnabled()) {
            return false;
        }

        if (onlyWithAura.getValue()) {
            return filteredAuraSwingActive || isRecentAuraHit();
        }

        if (onlyOnHit.getValue()) {
            return filteredSwingActive || isRecentHit();
        }

        return true;
    }

    private boolean isRecentHit() {
        return System.currentTimeMillis() - lastHitTime <= getFilteredSwingDurationMillis();
    }

    private boolean isRecentAuraHit() {
        return System.currentTimeMillis() - lastAuraHitTime <= getFilteredSwingDurationMillis();
    }

    private boolean shouldAnimateFilteredSwing(boolean aura, float swingProgress) {
        boolean active = aura ? filteredAuraSwingActive : filteredSwingActive;
        boolean hold = aura ? filteredAuraSwingHold : filteredSwingHold;

        if (!active) {
            if (hold) {
                if (swingProgress > 0.01f) {
                    return true;
                }

                if (aura) {
                    filteredAuraSwingHold = false;
                } else {
                    filteredSwingHold = false;
                }
            }

            return mode.is("Smooth") || mode.is("Forward");
        }

        if (getFilteredSwingProgress(aura) >= 1.0f) {
            return true;
        }

        return true;
    }

    public float getRenderSwingProgress(float vanillaSwingProgress) {
        if (onlyWithAura.getValue() && filteredAuraSwingActive) {
            float progress = getFilteredSwingProgress(true);
            if (progress >= 1.0f) {
                filteredAuraSwingActive = false;
                filteredAuraSwingHold = true;
            }
            return progress;
        }

        if (onlyOnHit.getValue() && filteredSwingActive) {
            float progress = getFilteredSwingProgress(false);
            if (progress >= 1.0f) {
                filteredSwingActive = false;
                filteredSwingHold = true;
            }
            return progress;
        }

        if (onlyWithAura.getValue() && filteredAuraSwingHold) {
            return 1.0f;
        }

        if (onlyOnHit.getValue() && filteredSwingHold) {
            return 1.0f;
        }

        if ((onlyWithAura.getValue() || onlyOnHit.getValue()) && (mode.is("Smooth") || mode.is("Forward"))) {
            return 0.0f;
        }

        return vanillaSwingProgress;
    }

    private float getFilteredSwingProgress(boolean aura) {
        long startTime = aura ? lastAuraHitTime : lastHitTime;
        if (startTime == 0L) {
            return 0.0f;
        }

        float progress = (float) (System.currentTimeMillis() - startTime) / getFilteredSwingDurationMillis();
        return MathHelper.clamp(progress, 0.0f, 1.0f);
    }

    private long getFilteredSwingDurationMillis() {
        int durationTicks = Math.max(1, 25 - (int) speed.getValue().floatValue() * 2);
        return durationTicks * 50L;
    }

    private void resetFilteredSwing() {
        filteredSwingActive = false;
        filteredAuraSwingActive = false;
        filteredSwingHold = false;
        filteredAuraSwingHold = false;
    }

    private boolean isMainArm(Arm arm) {
        return mc.player != null && arm == mc.player.getMainArm();
    }

    public void renderSwordAnimation(MatrixStack matrices, float swingProgress, float equipProgress, Arm arm) {
        float anim = (float) Math.sin(swingProgress * Math.PI);
        float sin2 = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);

        switch (mode.getValue()) {
            case "None" -> {
                matrices.translate(0.56F, -0.52F + equipProgress * -0.6F, -0.72F);
                float f = -0.4F * MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                float g = 0.2F * MathHelper.sin(MathHelper.sqrt(swingProgress) * ((float) Math.PI * 2.0F));
                float h = -0.2F * MathHelper.sin(swingProgress * (float) Math.PI);
                matrices.translate(f, g, h);
                int i = arm == Arm.RIGHT ? 1 : -1;
                float f2 = MathHelper.sin(swingProgress * swingProgress * (float) Math.PI);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * (45.0F + f2 * -20.0F)));
                float g2 = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * g2 * -20.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(g2 * -80.0F));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * -45.0F));
            }
            case "Smooth" -> {
                matrices.translate(0.56F, -0.52F, -0.72F);
                float swingPower = power.getValue() * 10.0F;
                float f = MathHelper.sin(swingProgress * swingProgress * (float) Math.PI);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F + f * (-swingPower / 4.0F)));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sin2 * -(swingPower / 4.0F)));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * -swingPower));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-45.0F));
            }
            case "Self 2" -> {
                matrices.translate(0.56F, -0.52F, -0.72F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-30.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-angle.getValue() - power.getValue() * 10.0F * anim));
            }
            case "Forward" -> {
                matrices.translate(0.56F, -0.52F, -0.72F);
                matrices.translate(0.0F, 0.0F, -0.3F * sin2);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(sin2 * -35.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sin2 * 35.0F));
            }
            case "Self" -> {
                matrices.translate(0.56F, -0.52F, -0.72F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-60.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-angle.getValue() - power.getValue() * 10.0F * anim));
            }
            case "Down" -> {
                matrices.translate(0.56F, -0.52F - anim * power.getValue() / 24.0F, -0.72F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-30.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
            }
            case "Touch" -> {
                matrices.translate(0.56F, -0.52F, -0.72F);
                matrices.scale(1.0F, 1.0F, 1.0F + anim * power.getValue() / 4.0F);
                matrices.translate(0.0F, 0.0F, -0.265F);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-100.0F));
            }
            case "Curt" -> {
                matrices.translate(0.56F, -0.52F, -0.72F);
                float sqrtSwing = MathHelper.sqrt(swingProgress);
                float sinMain = MathHelper.sin(sqrtSwing * (float) Math.PI);
                float sinExtra = MathHelper.sin(swingProgress * (float) Math.PI);
                matrices.translate(0.4F - sinMain * 0.2F, -0.2F + sinMain * 0.3F, -0.5F - sinExtra * 0.2F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(91.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-40.0F + sinMain * -100.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60.0F));
            }
            case "Pander" -> {
                matrices.translate(0.56F, -0.52F, -0.72F);
                matrices.scale(0.8F, 0.8F, 0.8F);
                float tickDelta = mc.getRenderTickCounter().getTickDelta(true);
                float equipAnim = 1.0F - MathHelper.lerp(tickDelta, mc.gameRenderer.firstPersonRenderer.prevEquipProgressMainHand, mc.gameRenderer.firstPersonRenderer.equipProgressMainHand);
                matrices.translate(0.3F - anim * 0.15F, 0.2F - equipAnim * 0.12F, -0.15F - anim * 0.13F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(76.0F - 10.0F * anim));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-16.0F - 8.0F * anim));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-83.0F - 26.0F * anim));
            }
            case "BlockHit" -> {
                matrices.translate(0.56F, -0.52F, -0.72F);
                float f = MathHelper.sin(swingProgress * swingProgress * (float) Math.PI);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F));
                float g = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f * -20.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(g * -20.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(g * -80.0F));
                matrices.translate(0.4F, 0.2F, 0.2F);
                matrices.translate(-0.5F, 0.08F, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(20.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(20.0F));
            }
        }
    }

    @Override
    public void onEvent() {
    }

    public static SwingAnimations getInstance() {
        return INSTANCE;
    }
}
