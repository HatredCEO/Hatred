package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;

@ModuleRegister(name = "Hats", category = Category.RENDER)
public final class Hats extends Module {
    private static final Hats INSTANCE = new Hats();

    private final ModeSetting mode = new ModeSetting("Hat")
            .values("Santa", "Crown", "Halo", "Devil Horns", "Cat Ears", "China Hat")
            .value("Santa");

    // Santa settings (Color removed, always Classic):
    private final ModeSetting santaPhysics = new ModeSetting("Physics")
            .values("Realistic", "Bouncy", "Smooth")
            .value("Realistic")
            .setVisible(() -> this.mode.is("Santa"));

    // Crown settings:
    private final ModeSetting crownStyle = new ModeSetting("Crown Style")
            .values("Gold", "Amethyst", "Ruby", "Dark", "Theme")
            .value("Gold")
            .setVisible(() -> this.mode.is("Crown"));

    private final BooleanSetting crownFloat = new BooleanSetting("Floating")
            .value(true)
            .setVisible(() -> this.mode.is("Crown"));

    // Halo settings:
    private final ModeSetting haloStyle = new ModeSetting("Halo Style")
            .values("Gold", "Celestial", "Theme")
            .value("Gold")
            .setVisible(() -> this.mode.is("Halo"));

    // Devil Horns settings:
    private final ModeSetting hornsStyle = new ModeSetting("Horns Style")
            .values("Crimson", "Obsidian", "Theme")
            .value("Crimson")
            .setVisible(() -> this.mode.is("Devil Horns"));

    // Cat Ears settings:
    private final ModeSetting earsColor = new ModeSetting("Ears Color")
            .values("White", "Black", "Theme")
            .value("White")
            .setVisible(() -> this.mode.is("Cat Ears"));

    private final BooleanSetting earTwitch = new BooleanSetting("Twitch")
            .value(true)
            .setVisible(() -> this.mode.is("Cat Ears"));

    // China Hat settings:
    private final ModeSetting chinaStyle = new ModeSetting("China Style")
            .values("Bamboo", "Dark", "Theme")
            .value("Bamboo")
            .setVisible(() -> this.mode.is("China Hat"));

    private Hats() {
        this.addSettings(
                this.mode,
                this.santaPhysics,
                this.crownStyle,
                this.crownFloat,
                this.haloStyle,
                this.hornsStyle,
                this.earsColor,
                this.earTwitch,
                this.chinaStyle
        );
    }

    @Override
    public void onEvent() {
    }

    public ModeSetting getMode() {
        return this.mode;
    }

    public ModeSetting getSantaPhysics() {
        return this.santaPhysics;
    }

    public ModeSetting getCrownStyle() {
        return this.crownStyle;
    }

    public BooleanSetting getCrownFloat() {
        return this.crownFloat;
    }

    public ModeSetting getHaloStyle() {
        return this.haloStyle;
    }

    public ModeSetting getHornsStyle() {
        return this.hornsStyle;
    }

    public ModeSetting getEarsColor() {
        return this.earsColor;
    }

    public BooleanSetting getEarTwitch() {
        return this.earTwitch;
    }

    public ModeSetting getChinaStyle() {
        return this.chinaStyle;
    }

    public static Hats getInstance() {
        return INSTANCE;
    }
}
