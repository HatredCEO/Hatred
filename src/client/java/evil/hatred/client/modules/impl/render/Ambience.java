package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.color.ColorUtil;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.FogShape;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;

@ModuleRegister(name = "Ambience", category = Category.RENDER, description = "Настраивает атмосферу и окружение игрового мира")
public final class Ambience extends Module {
    private static final Ambience INSTANCE = new Ambience();
    private static final String NO_CHANGE = "No Change";
    private static final String SUNNY = "Sunny";
    private static final String RAIN = "Rain";
    private static final String SNOW = "Snow";
    private static final String THUNDER = "Thunder";

    private final ModeSetting worldTime = new ModeSetting("World Time")
            .value(NO_CHANGE)
            .values(NO_CHANGE, "Sunrise", "Day", "Noon", "Sunset", "Night", "Midnight");
    private final ModeSetting weather = new ModeSetting("World Weather")
            .value(NO_CHANGE)
            .values(NO_CHANGE, SUNNY, RAIN, SNOW, THUNDER);
    private final BooleanSetting customFog = new BooleanSetting("Custom Fog").value(false);
    private final SliderSetting fogDistance = new SliderSetting("Fog Distance")
            .value(-8.0f)
            .range(-8.0f, 25.0f)
            .step(1.0f)
            .setVisible(customFog::getValue);
    private final SliderSetting fogDensity = new SliderSetting("Fog Density")
            .value(100.0f)
            .range(0.0f, 100.0f)
            .step(1.0f)
            .setVisible(customFog::getValue);
    private final SliderSetting fogThickness = new SliderSetting("Fog Thickness")
            .value(0.0f)
            .range(0.0f, 100.0f)
            .step(1.0f)
            .setVisible(customFog::getValue);

    private Ambience() {
        addSettings(worldTime, weather, customFog, fogDistance, fogDensity, fogThickness);
    }

    @Override
    public void onEvent() {
    }

    public long modifyTimeOfDay(long original) {
        if (!isEnabled()) {
            return original;
        }

        return switch (worldTime.getValue()) {
            case "Sunrise" -> 23041L;
            case "Day" -> 1000L;
            case "Noon" -> 6000L;
            case "Sunset" -> 12610L;
            case "Night" -> 13000L;
            case "Midnight" -> 18000L;
            default -> original;
        };
    }

    public float modifyRainGradient(float original) {
        if (!isEnabled()) {
            return original;
        }

        return switch (weather.getValue()) {
            case SUNNY -> 0.0f;
            case RAIN, THUNDER -> 1.0f;
            case SNOW -> 0.9f;
            default -> original;
        };
    }

    public float modifyThunderGradient(float original) {
        if (!isEnabled()) {
            return original;
        }

        return switch (weather.getValue()) {
            case SUNNY, RAIN, SNOW -> 0.0f;
            case THUNDER -> 1.0f;
            default -> original;
        };
    }

    public float modifyPrecipitationParticles(float original) {
        if (isEnabled() && weather.is(SNOW)) {
            return 0.0f;
        }
        return original;
    }

    public Biome.Precipitation modifyPrecipitation(Biome.Precipitation original) {
        if (isEnabled() && weather.is(SNOW)) {
            return Biome.Precipitation.SNOW;
        }
        return original;
    }

    public boolean isCustomFog() {
        return isEnabled() && customFog.getValue();
    }

    public float[] fogColorComponents() {
        return ColorUtil.normalize(Themes.getAccentColor(255));
    }

    public float shaderSkyFogMix() {
        if (!isCustomFog()) {
            return 0.0F;
        }

        // Keep the procedural sky visible behind the ambience veil. Density and
        // thickness strengthen that veil, but never flatten the entire sky into
        // one solid color; the fragment shader separately makes the horizon opaque.
        float density = fogDensity.getValue() / 100.0F;
        float thickness = fogThickness.getValue() / 100.0F;
        return MathHelper.clamp(0.12F + density * 0.38F + thickness * 0.20F, 0.12F, 0.70F);
    }

    public Fog modifyFog(Camera camera, float viewDistance, Fog original) {
        if (!isCustomFog()) {
            return original;
        }

        FogShape shape = original.shape();
        if (camera.getSubmersionType() == CameraSubmersionType.NONE) {
            shape = FogShape.SPHERE;
        }

        float[] rgba = fogColorComponents();
        float start = MathHelper.clamp(fogDistance.getValue(), -8.0f, viewDistance);
        float thickness = fogThickness.getValue() / 100.0f;
        float fogSpan = fogDensity.getValue() * (1.0f - thickness * 0.95f);
        float end = MathHelper.clamp(fogDistance.getValue() + fogSpan, 0.0f, viewDistance);
        return new Fog(start, end, shape, rgba[0], rgba[1], rgba[2], rgba[3]);
    }

    public static Ambience getInstance() {
        return INSTANCE;
    }
}
