package evil.hatred.api.utils.color;

import evil.hatred.client.modules.impl.render.Themes;

import java.awt.Color;

public final class UIColors {
    private UIColors() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static Color getColor(Color color, int alpha) {
        int finalAlpha = (int) (color.getAlpha() / 255.0f * alpha);
        return ColorUtil.setAlpha(color, finalAlpha);
    }

    public static Color primary() {
        return primary(255);
    }

    public static Color primary(int alpha) {
        return getColor(Themes.getAccentColor(255), alpha);
    }

    public static Color secondary() {
        return secondary(255);
    }

    public static Color secondary(int alpha) {
        return getColor(Themes.getModuleEnabledColor(255), alpha);
    }
}
