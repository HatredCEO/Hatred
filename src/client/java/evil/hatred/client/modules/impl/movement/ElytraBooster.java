package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render2DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.render.fonts.Fonts;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.Color;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@ModuleRegister(name = "ElytraBooster", category = Category.MOVEMENT, description = "Increases elytra flight speed with fireworks")
public class ElytraBooster extends Module {
    private static final ElytraBooster INSTANCE = new ElytraBooster();

    public final ModeSetting mode = new ModeSetting("Mode").values("Custom").value("Custom");
    public final ModeSetting customMode = new ModeSetting("Custom Mode").values("Normal", "Super Custom").value("Normal");
    private final BooleanSetting debug = new BooleanSetting("Debug").value(false);

    private final Map<String, SliderSetting> sliders = new HashMap<>();

    public record ActiveBands(int yawFrom, int yawTo, String yawBand, int pitchFrom, int pitchTo, String pitchBand) {}

    private ElytraBooster() {
        this.addSettings(this.mode, this.customMode, this.debug);

        for (int i = 0; i < 45; i += 5) {
            final int from = i;
            SliderSetting slider = new SliderSetting("Yaw " + from + "-" + (from + 5))
                    .value(1.5f)
                    .range(1.5f, 2.3f)
                    .step(0.01f)
                    .setVisible(() -> this.customMode.is("Normal"));
            this.addSettings(slider);
            this.sliders.put(slider.getName(), slider);
        }

        for (int i = 0; i < 90; i += 5) {
            final int from = i;
            SliderSetting slider = new SliderSetting("Pitch " + from + "-" + (from + 5))
                    .value(1.5f)
                    .range(1.5f, 2.3f)
                    .step(0.01f)
                    .setVisible(() -> this.customMode.is("Normal"));
            this.addSettings(slider);
            this.sliders.put(slider.getName(), slider);
        }

        for (int i = 0; i < 45; i += 1) {
            final int from = i;
            SliderSetting slider = new SliderSetting("Yaw " + from + "-" + (from + 1))
                    .value(1.5f)
                    .range(1.5f, 2.3f)
                    .step(0.01f)
                    .setVisible(() -> this.customMode.is("Super Custom"));
            this.addSettings(slider);
            this.sliders.put(slider.getName(), slider);
        }

        for (int i = 0; i < 90; i += 1) {
            final int from = i;
            SliderSetting slider = new SliderSetting("Pitch " + from + "-" + (from + 1))
                    .value(1.5f)
                    .range(1.5f, 2.3f)
                    .step(0.01f)
                    .setVisible(() -> this.customMode.is("Super Custom"));
            this.addSettings(slider);
            this.sliders.put(slider.getName(), slider);
        }
    }

    @Override
    public void onEvent() {
        EventListener render2DListener = Render2DEvent.INSTANCE.subscribe(new Listener<>(this::onRender2D));
        this.addEvents(render2DListener);
    }

    public ActiveBands getActiveBands() {
        if (mc.player == null) {
            return new ActiveBands(0, 5, "0-5", 0, 5, "0-5");
        }

        float step = this.customMode.is("Super Custom") ? 1.0f : 5.0f;

        float yaw = wrapDegrees(mc.player.getYaw());
        float[] centers = {45.0f, 135.0f, 225.0f, 315.0f};
        float minDelta = 180.0f;
        for (float center : centers) {
            float delta = Math.abs(wrapDegrees(yaw - center));
            if (delta < minDelta) {
                minDelta = delta;
            }
        }
        minDelta = Math.clamp(minDelta, 0.0f, 45.0f);
        float yawValue = Math.clamp(45.0f - minDelta, 0.0f, 44.999f);
        int yawFrom = (int) (Math.floor(yawValue / step) * step);
        int yawTo = Math.min(45, yawFrom + (int) step);

        float absPitch = Math.clamp(Math.abs(mc.player.getPitch()), 0.0f, 89.999f);
        int pitchFrom = (int) (Math.floor(absPitch / step) * step);
        int pitchTo = Math.min(90, pitchFrom + (int) step);

        return new ActiveBands(yawFrom, yawTo, yawFrom + "-" + yawTo, pitchFrom, pitchTo, pitchFrom + "-" + pitchTo);
    }

    private void onRender2D(Render2DEvent.Data event) {
        if (!this.debug.getValue() || mc.player == null) {
            return;
        }

        float centerX = mc.getWindow().getScaledWidth() / 2.0f;
        float centerY = mc.getWindow().getScaledHeight() / 2.0f + 16.0f;

        ActiveBands bands = this.getActiveBands();
        float speed = this.getSpeed() + 0.0000001f;

        String textSpeed = "Speed: " + String.format(Locale.US, "%.2f", speed);
        String textYaw = "Yaw: " + bands.yawBand();
        String textPitch = "Pitch: " + bands.pitchBand();

        MatrixStack matrices = event.graphics().getMatrices();
        Fonts.SF_SEMIBOLD.drawText(matrices, textSpeed, centerX - Fonts.SF_SEMIBOLD.getWidth(textSpeed, 8.75f) / 2.0f, centerY, 8.75f, Color.WHITE, 0.05f);
        Fonts.SF_SEMIBOLD.drawText(matrices, textYaw, centerX - Fonts.SF_SEMIBOLD.getWidth(textYaw, 8.75f) / 2.0f, centerY + 10.0f, 8.75f, Color.WHITE, 0.05f);
        Fonts.SF_SEMIBOLD.drawText(matrices, textPitch, centerX - Fonts.SF_SEMIBOLD.getWidth(textPitch, 8.75f) / 2.0f, centerY + 20.0f, 8.75f, Color.WHITE, 0.05f);
    }

    public float getSpeed() {
        return this.getCustomSpeed();
    }

    public float getCustomSpeed() {
        if (mc.player == null) {
            return 1.5f;
        }

        ActiveBands bands = this.getActiveBands();

        SliderSetting yawSlider = this.sliders.get("Yaw " + bands.yawBand());
        float yawMultiplier = yawSlider != null ? yawSlider.getValue() : 1.5f;

        SliderSetting pitchSlider = this.sliders.get("Pitch " + bands.pitchBand());
        float pitchMultiplier = pitchSlider != null ? pitchSlider.getValue() : 1.5f;

        if (bands.pitchFrom() > bands.yawFrom()) return pitchMultiplier;
        if (bands.yawFrom() > bands.pitchFrom()) return yawMultiplier;

        return Math.max(yawMultiplier, pitchMultiplier);
    }

    private static float wrapDegrees(float value) {
        value %= 360.0f;
        if (value >= 180.0f) value -= 360.0f;
        if (value < -180.0f) value += 360.0f;
        return value;
    }

    public static ElytraBooster getInstance() {
        return INSTANCE;
    }
}
