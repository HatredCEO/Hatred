package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.system.configs.FriendManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.awt.Color;

@ModuleRegister(name = "Chams", category = Category.RENDER,
        description = "Colors living entities and displays their outline through walls")
public final class Chams extends Module {
    private static final Chams INSTANCE = new Chams();

    private final BooleanSetting themeColor = new BooleanSetting("Theme Color").value(true);
    private final ColorSetting visibleColor = new ColorSetting("Visible Color").value(new Color(0, 255, 64));
    private final ColorSetting hiddenColor = new ColorSetting("Hidden Color").value(new Color(255, 13, 5));
    private final SliderSetting visibleIntensity = new SliderSetting("Visible Intensity").value(45F).range(0F, 100F).step(1F);
    private final SliderSetting hiddenIntensity = new SliderSetting("Hidden Intensity").value(55F).range(0F, 100F).step(1F);
    private final BooleanSetting armorThroughWalls = new BooleanSetting("Armor Through Walls").value(true);
    private final BooleanSetting outline = new BooleanSetting("Outline").value(true);
    private final SliderSetting outlineWidth = new SliderSetting("Outline Width")
            .value(1.65f)
            .range(0.5f, 5.0f)
            .step(0.05f)
            .setVisible(() -> outline.getValue());
    private final SliderSetting outlineRadius = new SliderSetting("Outline Radius")
            .value(9.0f)
            .range(2.0f, 25.0f)
            .step(0.5f)
            .setVisible(() -> outline.getValue());
    private final SliderSetting outlineStrength = new SliderSetting("Outline Strength")
            .value(1.15f)
            .range(0.2f, 3.0f)
            .step(0.05f)
            .setVisible(() -> outline.getValue());
    private final BooleanSetting glow = new BooleanSetting("Glow").value(false);
    private final BooleanSetting fullBright = new BooleanSetting("Full Bright").value(true);
    private final BooleanSetting noColor = new BooleanSetting("No Color").value(false);
    private final MultiBooleanSetting targets = new MultiBooleanSetting("Targets").value(
            new BooleanSetting("Players").value(true),
            new BooleanSetting("Friends").value(true),
            new BooleanSetting("Mobs").value(true),
            new BooleanSetting("Animals").value(true));

    private Chams() {
        visibleColor.setVisible(() -> !themeColor.getValue() && !noColor.getValue());
        hiddenColor.setVisible(() -> !themeColor.getValue() && !noColor.getValue());
        visibleIntensity.setVisible(() -> !noColor.getValue());
        hiddenIntensity.setVisible(() -> !noColor.getValue());
        addSettings(themeColor, visibleColor, hiddenColor, visibleIntensity, hiddenIntensity,
                armorThroughWalls, outline, outlineWidth, outlineRadius, outlineStrength, glow, fullBright, noColor, targets);
    }

    @Override
    public void onEvent() {
    }

    public boolean shouldRender(Entity entity) {
        if (!isEnabled() || !(entity instanceof LivingEntity living) || !living.isAlive()) return false;
        if (entity == mc.player && mc.options.getPerspective().isFirstPerson()) return false;
        if (entity instanceof PlayerEntity player) {
            boolean friend = FriendManager.getInstance().contains(player.getName().getString());
            return friend ? targets.isEnabled("Friends") : targets.isEnabled("Players");
        }
        if (entity instanceof AnimalEntity) return targets.isEnabled("Animals");
        if (entity instanceof HostileEntity) return targets.isEnabled("Mobs");
        return false;
    }

    public boolean isBehindWall(Entity entity) {
        return mc.player != null && entity != null && entity != mc.player && !mc.player.canSee(entity);
    }

    public boolean armorThroughWalls() {
        return armorThroughWalls.getValue();
    }

    public boolean outlineEnabled() {
        return outline.getValue();
    }

    public float outlineWidth() {
        return outlineWidth.getValue();
    }

    public float outlineRadius() {
        return outlineRadius.getValue();
    }

    public float outlineStrength() {
        return outlineStrength.getValue();
    }

    public boolean glowEnabled() {
        return glow.getValue();
    }

    public boolean fullBright() {
        return isEnabled() && fullBright.getValue();
    }

    public int visibleArgb() {
        return color(themeColor.getValue() ? Themes.getAccentColor(255) : visibleColor.getValue()).getRGB();
    }

    public int hiddenRgb() {
        Color base = themeColor.getValue() ? Themes.getAccentColor(255) : hiddenColor.getValue();
        return base.getRGB() & 0xFFFFFF;
    }

    public int visibleColor() {
        return visibleArgb();
    }

    public int hiddenColor() {
        return 0xFF000000 | hiddenRgb();
    }

    public float visibleIntensity() {
        return noColor.getValue() ? 0.0F : visibleIntensity.getValue() / 100.0F;
    }

    public float hiddenIntensity() {
        return noColor.getValue() ? 0.0F : hiddenIntensity.getValue() / 100.0F;
    }

    public boolean noColor() {
        return noColor.getValue();
    }

    public int applyVisibleColor(int original) {
        if (noColor.getValue()) return original;
        int target = visibleArgb();
        float amount = visibleIntensity.getValue() / 100.0F;
        int a = original >>> 24;
        int r = mix((original >>> 16) & 255, (target >>> 16) & 255, amount);
        int g = mix((original >>> 8) & 255, (target >>> 8) & 255, amount);
        int b = mix(original & 255, target & 255, amount);
        return a << 24 | r << 16 | g << 8 | b;
    }

    private static int mix(int from, int to, float amount) {
        return Math.max(0, Math.min(255, Math.round(from + (to - from) * amount)));
    }

    private static Color color(Color value) {
        return value != null ? value : Color.WHITE;
    }

    public static Chams getInstance() {
        return INSTANCE;
    }
}
