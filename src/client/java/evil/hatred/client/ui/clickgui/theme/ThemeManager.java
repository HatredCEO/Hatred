package evil.hatred.client.ui.clickgui.theme;

public class ThemeManager {
    private static ThemeManager instance;


    // Default theme: name, first color, second color in ARGB hex.
    private final Theme defaultTheme = new Theme("Default", 0xFF4A90E2, 0xFF9013FE);

    private ThemeManager() {
    }

    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    public Theme getCurrentTheme() {
        return defaultTheme;
    }

}