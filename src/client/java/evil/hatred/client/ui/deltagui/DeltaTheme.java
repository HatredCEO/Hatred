package evil.hatred.client.ui.deltagui;

import evil.hatred.api.utils.clickgui.IMinecraft;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;

import java.io.File;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class DeltaTheme implements IMinecraft {
    private static final int DARK_BACKGROUND_GUI = ColorProvider.rgba(8, 8, 8, 255);
    private static final int LIGHT_BACKGROUND_GUI = ColorProvider.rgba(253, 254, 255, 255);
    private static final int DARK_OUTLINE_SMALL = ColorProvider.rgba(255, 255, 255, 5);
    private static final int LIGHT_OUTLINE_SMALL = ColorProvider.rgba(17, 18, 22, 5);
    private static final int DARK_OUTLINE_MEDIUM = ColorProvider.rgba(255, 255, 255, 10);
    private static final int LIGHT_OUTLINE_MEDIUM = ColorProvider.rgba(17, 18, 22, 5);
    private static final int DARK_TEXT = ColorProvider.rgba(198, 199, 204, 255);
    private static final int LIGHT_TEXT = ColorProvider.rgba(17, 18, 22, 255);
    private static final int DARK_TEXT_DISABLED = ColorProvider.rgba(67, 70, 81, 255);
    private static final int LIGHT_TEXT_DISABLED = ColorProvider.rgba(160, 174, 192, 255);
    private static final int DEFAULT_PRIMARY = ColorProvider.rgba(255, 255, 255, 75);
    private static final Pattern PRIMARY_PATTERN = Pattern.compile("\"primary\"\\s*:\\s*([-+0-9.Ee]+)");
    private static final Pattern TYPE_PATTERN = Pattern.compile("\"type\"\\s*:\\s*\"([^\"]+)\"");

    private static long lastRead;
    private static boolean light;
    private static int primary = DEFAULT_PRIMARY;

    private DeltaTheme() {
    }

    static void refresh() {
        if (System.currentTimeMillis() - lastRead < 1000L) {
            return;
        }
        lastRead = System.currentTimeMillis();
        File file = new File(new File(new File(mc.runDirectory, "configs"), "general"), "theme.json");
        if (!file.exists()) {
            file = new File("C:\\Users\\marde\\Downloads\\DeltaClient-main\\run\\configs\\general\\theme.json");
        }
        if (!file.exists()) {
            primary = DEFAULT_PRIMARY;
            light = false;
            return;
        }
        try {
            String json = Files.readString(file.toPath());
            Matcher typeMatcher = TYPE_PATTERN.matcher(json);
            light = typeMatcher.find() && "LIGHT".equalsIgnoreCase(typeMatcher.group(1));
            Matcher primaryMatcher = PRIMARY_PATTERN.matcher(json);
            if (primaryMatcher.find()) {
                primary = (int) Double.parseDouble(primaryMatcher.group(1));
            }
        } catch (Exception ignored) {
            primary = DEFAULT_PRIMARY;
            light = false;
        }
    }

    static int primary() {
        refresh();
        return primary;
    }

    static int backgroundGui() {
        refresh();
        return light ? LIGHT_BACKGROUND_GUI : DARK_BACKGROUND_GUI;
    }

    static int panelBackground() {
        int primary = primary();
        return withAlpha(lerp(backgroundGui(), primary, alphaFloat(primary) / 4.0f), 232);
    }

    static int outlineSmall() {
        refresh();
        return light ? LIGHT_OUTLINE_SMALL : DARK_OUTLINE_SMALL;
    }

    static int outlineMedium() {
        refresh();
        return light ? LIGHT_OUTLINE_MEDIUM : DARK_OUTLINE_MEDIUM;
    }

    static int text() {
        refresh();
        return light ? LIGHT_TEXT : DARK_TEXT;
    }

    static int textDisabled() {
        refresh();
        return light ? LIGHT_TEXT_DISABLED : DARK_TEXT_DISABLED;
    }

    static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    static int applyAlpha(int color, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(Math.max(0.0f, Math.min(1.0f, alpha)) * 255.0f)));
        return withAlpha(color, a);
    }

    static float alphaFloat(int color) {
        return ((color >>> 24) & 0xFF) / 255.0f;
    }

    static int lerp(int from, int to, float value) {
        value = Math.max(0.0f, Math.min(1.0f, value));
        int a = (int) (((from >>> 24) & 0xFF) + ((((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * value));
        int r = (int) (((from >>> 16) & 0xFF) + ((((to >>> 16) & 0xFF) - ((from >>> 16) & 0xFF)) * value));
        int g = (int) (((from >>> 8) & 0xFF) + ((((to >>> 8) & 0xFF) - ((from >>> 8) & 0xFF)) * value));
        int b = (int) ((from & 0xFF) + (((to & 0xFF) - (from & 0xFF)) * value));
        return ColorProvider.rgba(r, g, b, a);
    }
}
