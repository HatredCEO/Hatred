/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.RunSetting;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;

@ModuleRegister(name="Themes", category=Category.RENDER, bind=-999)
public class Themes
extends Module {
    public record Preset(String name, Color accent, Color disabled, Color enabled, Color background) {
    }
    private static final Color DEFAULT_ACCENT_COLOR = new Color(196, 196, 196);
    private static final Color DEFAULT_OFF_COLOR = new Color(35, 34, 35);
    private static final Color DEFAULT_ON_COLOR = new Color(172, 172, 172);
    private static final Color DEFAULT_GUI_BG_COLOR = new Color(0, 0, 0);
    private static final Themes instance = new Themes();
    private final ModeSetting themeMode = new ModeSetting("Theme Mode").values("Ready", "Custom").value("Custom").onAction(this::onThemeModeChanged);
    private final ModeSetting readyTheme = ((ModeSetting)new ModeSetting("Ready Theme").values(ReadyTheme.values()).value(ReadyTheme.SILVER).setVisible(() -> this.themeMode.is("Ready"))).onAction(this::applyReadyThemeIfNeeded);
    private final ColorSetting accentColor = new ColorSetting("Accent Color").value(DEFAULT_ACCENT_COLOR).setVisible(() -> this.themeMode.is("Custom"));
    private final ColorSetting disabledModulesColor = new ColorSetting("Disabled Modules").value(DEFAULT_OFF_COLOR).setVisible(() -> this.themeMode.is("Custom"));
    private final ColorSetting enabledModulesColor = new ColorSetting("Enabled Modules").value(DEFAULT_ON_COLOR).setVisible(() -> this.themeMode.is("Custom"));
    private final ColorSetting guiBackgroundColor = new ColorSetting("GUI Background").value(DEFAULT_GUI_BG_COLOR).setVisible(() -> this.themeMode.is("Custom"));
    private final RunSetting reset = new RunSetting("Reset").value(this::resetDefaults);

    public Themes() {
        this.addSettings(this.themeMode, this.readyTheme, this.accentColor, this.disabledModulesColor, this.enabledModulesColor, this.guiBackgroundColor, this.reset);
    }

    @Override
    public void onEvent() {
    }

    @Override
    public void toggle() {
    }

    @Override
    public void setEnabled(boolean newState) {
    }

    @Override
    public void setEnabled(boolean newState, boolean config) {
    }

    private void resetDefaults() {
        this.themeMode.setValue("Custom");
        this.readyTheme.setValue(ReadyTheme.SILVER.getName());
        this.accentColor.setValue(DEFAULT_ACCENT_COLOR);
        this.disabledModulesColor.setValue(DEFAULT_OFF_COLOR);
        this.enabledModulesColor.setValue(DEFAULT_ON_COLOR);
        this.guiBackgroundColor.setValue(DEFAULT_GUI_BG_COLOR);
    }

    private void onThemeModeChanged() {
        if (this.themeMode.is("Ready")) {
            this.applyReadyTheme();
        }
    }

    private void applyReadyThemeIfNeeded() {
        if (this.themeMode.is("Ready")) {
            this.applyReadyTheme();
        }
    }

    private void applyReadyTheme() {
        ReadyTheme preset = ReadyTheme.byName((String)this.readyTheme.getValue());
        if (preset == null) {
            return;
        }
        this.accentColor.setValue(preset.accentColor);
        this.disabledModulesColor.setValue(preset.disabledColor);
        this.enabledModulesColor.setValue(preset.enabledColor);
        this.guiBackgroundColor.setValue(preset.backgroundColor);
    }

    public void applyReadyTheme(String name) {
        ReadyTheme preset = ReadyTheme.byName(name);
        if (preset == null) {
            return;
        }
        this.themeMode.setValue("Ready");
        this.readyTheme.setValue(preset.getName());
        this.applyReadyTheme();
    }

    public static final class AnimatedColor {
        private float r, g, b;
        private long lastNanos = System.nanoTime();

        public AnimatedColor(Color initial) {
            this.r = initial.getRed();
            this.g = initial.getGreen();
            this.b = initial.getBlue();
        }

        public synchronized Color get(Color target, int alpha) {
            long now = System.nanoTime();
            float dt = Math.min(0.2f, (now - lastNanos) / 1_000_000_000.0f);
            lastNanos = now;
            if (dt > 0.00001f && target != null) {
                float tr = target.getRed();
                float tg = target.getGreen();
                float tb = target.getBlue();
                float factor = 1.0f - (float) Math.exp(-14.0 * dt);
                this.r += (tr - this.r) * factor;
                this.g += (tg - this.g) * factor;
                this.b += (tb - this.b) * factor;
            }
            int ir = Math.max(0, Math.min(255, Math.round(this.r)));
            int ig = Math.max(0, Math.min(255, Math.round(this.g)));
            int ib = Math.max(0, Math.min(255, Math.round(this.b)));
            int ia = Math.max(0, Math.min(255, alpha));
            return new Color(ir, ig, ib, ia);
        }
    }

    private static final AnimatedColor animAccent = new AnimatedColor(DEFAULT_ACCENT_COLOR);
    private static final AnimatedColor animPanelBg = new AnimatedColor(DEFAULT_GUI_BG_COLOR);
    private static final AnimatedColor animDisabled = new AnimatedColor(DEFAULT_OFF_COLOR);
    private static final AnimatedColor animEnabled = new AnimatedColor(DEFAULT_ON_COLOR);

    public static List<Preset> getReadyThemes() {
        return Arrays.stream(ReadyTheme.values())
                .map(value -> new Preset(value.name, value.accentColor, value.disabledColor,
                        value.enabledColor, value.backgroundColor))
                .toList();
    }

    private static Color fallback(Color actual, Color fallback) {
        return actual != null ? actual : fallback;
    }

    public static Color getAccentColor(int alpha) {
        Color target = Themes.fallback((Color)Themes.getInstance().accentColor.getValue(), DEFAULT_ACCENT_COLOR);
        return animAccent.get(target, alpha);
    }

    public static Color getPanelBackgroundColor(int alpha) {
        Color target = Themes.fallback((Color)Themes.getInstance().guiBackgroundColor.getValue(), DEFAULT_GUI_BG_COLOR);
        return animPanelBg.get(target, alpha);
    }

    public static Color getModuleBaseColor(int alpha) {
        Color target = Themes.fallback((Color)Themes.getInstance().disabledModulesColor.getValue(), DEFAULT_OFF_COLOR);
        return animDisabled.get(target, alpha);
    }

    public static Color getModuleEnabledColor(int alpha) {
        Color target = Themes.fallback((Color)Themes.getInstance().enabledModulesColor.getValue(), DEFAULT_ON_COLOR);
        return animEnabled.get(target, alpha);
    }

    public static Themes getInstance() {
        return instance;
    }

    private static enum ReadyTheme implements ModeSetting.NamedChoice
    {
        SILVER("Silver", new Color(196, 196, 196), new Color(35, 34, 35), new Color(172, 172, 172), new Color(0, 0, 0)),
        OCEAN("Ocean", new Color(120, 185, 255), new Color(23, 31, 42), new Color(120, 149, 176), new Color(7, 13, 20)),
        FOREST("Forest", new Color(122, 182, 120), new Color(23, 31, 25), new Color(124, 158, 123), new Color(8, 13, 9)),
        SUNSET("Sunset", new Color(255, 154, 102), new Color(42, 27, 23), new Color(188, 134, 107), new Color(20, 9, 7)),
        ICE("Ice", new Color(177, 226, 255), new Color(29, 34, 40), new Color(173, 188, 204), new Color(10, 13, 18)),
        AMBER("Amber", new Color(255, 188, 92), new Color(43, 33, 20), new Color(194, 155, 100), new Color(19, 13, 5)),
        RUBY("Ruby", new Color(255, 105, 129), new Color(44, 22, 29), new Color(195, 122, 138), new Color(20, 7, 12)),
        SAPPHIRE("Sapphire", new Color(108, 162, 255), new Color(20, 29, 46), new Color(116, 144, 190), new Color(6, 11, 22)),
        EMERALD("Emerald", new Color(96, 214, 170), new Color(20, 40, 34), new Color(115, 173, 151), new Color(6, 18, 14)),
        ROSE("Rose", new Color(255, 161, 196), new Color(44, 28, 38), new Color(192, 140, 164), new Color(16, 10, 14)),
        MINT("Mint", new Color(150, 239, 201), new Color(26, 38, 34), new Color(149, 188, 173), new Color(9, 14, 12)),
        LAVENDER("Lavender", new Color(189, 176, 255), new Color(31, 29, 46), new Color(161, 153, 204), new Color(11, 9, 19)),
        PEACH("Peach", new Color(255, 182, 150), new Color(46, 33, 28), new Color(197, 153, 133), new Color(20, 11, 8)),
        SKY("Sky", new Color(145, 214, 255), new Color(24, 36, 45), new Color(144, 177, 198), new Color(8, 15, 20)),
        CYBER("Cyber", new Color(108, 242, 255), new Color(18, 36, 40), new Color(111, 176, 183), new Color(4, 16, 18)),
        NEON("Neon", new Color(126, 255, 146), new Color(25, 42, 27), new Color(118, 182, 128), new Color(8, 17, 9)),
        VOLT("Volt", new Color(214, 255, 95), new Color(36, 43, 19), new Color(163, 183, 100), new Color(15, 18, 5)),
        CHERRY("Cherry", new Color(255, 121, 121), new Color(43, 23, 23), new Color(191, 124, 124), new Color(18, 7, 7)),
        MONO("Mono", new Color(210, 210, 210), new Color(29, 29, 29), new Color(155, 155, 155), new Color(8, 8, 8)),
        LATTE("Latte", new Color(212, 179, 145), new Color(45, 38, 31), new Color(171, 151, 132), new Color(20, 14, 10)),
        OBSIDIAN("Obsidian", new Color(169, 169, 178), new Color(30, 30, 35), new Color(124, 124, 136), new Color(5, 5, 8)),
        POLAR("Polar", new Color(198, 232, 244), new Color(32, 40, 45), new Color(164, 182, 190), new Color(10, 14, 17)),
        TANGERINE("Tangerine", new Color(255, 164, 82), new Color(49, 31, 20), new Color(194, 141, 102), new Color(23, 11, 5)),
        MIDNIGHT("Midnight", new Color(138, 162, 255), new Color(18, 24, 39), new Color(109, 125, 181), new Color(4, 7, 15));

        private final String name;
        private final Color accentColor;
        private final Color disabledColor;
        private final Color enabledColor;
        private final Color backgroundColor;

        private ReadyTheme(String name, Color accentColor, Color disabledColor, Color enabledColor, Color backgroundColor) {
            this.name = name;
            this.accentColor = accentColor;
            this.disabledColor = disabledColor;
            this.enabledColor = enabledColor;
            this.backgroundColor = backgroundColor;
        }

        @Override
        public String getName() {
            return this.name;
        }

        private static ReadyTheme byName(String name) {
            for (ReadyTheme value : ReadyTheme.values()) {
                if (!value.name.equalsIgnoreCase(name)) continue;
                return value;
            }
            return null;
        }
    }
}
