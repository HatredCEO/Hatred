package evil.hatred.client.ui.mainmenu;

import net.minecraft.util.Identifier;

public enum MainMenuTheme {
    TROPICAL_SHORE(Season.SUMMER, "Tropical Shore", "summer.png", 1672, 941),
    GOLDEN_HARBOR(Season.SUMMER, "Golden Harbor", "golden_harbor.png", 1672, 941),
    COASTAL_DRIVE(Season.SUMMER, "Coastal Drive", "coastal_drive.png", 1672, 940),
    CHRISTMAS_VILLAGE(Season.WINTER, "Christmas Village", "christmas_village.png", 1672, 941),
    FROZEN_HOMESTEAD(Season.WINTER, "Frozen Homestead", "frozen_homestead.png", 1672, 941),
    ALPINE_SUNSET(Season.WINTER, "Alpine Sunset", "alpine_sunset.png", 1672, 941),
    HOLIDAY_MISCHIEF(Season.WINTER, "Holiday Mischief", "holiday_mischief.png", 1920, 1080),
    CRAFTED_CHRISTMAS(Season.WINTER, "Crafted Christmas", "crafted_christmas.png", 1683, 935);

    private static MainMenuTheme selected = TROPICAL_SHORE;
    private final Season season;
    private final String displayName;
    private final Identifier background;
    private final int textureWidth;
    private final int textureHeight;

    MainMenuTheme(Season season, String displayName, String fileName, int textureWidth, int textureHeight) {
        this.season = season;
        this.displayName = displayName;
        this.background = Identifier.of("hatred", "textures/mainmenu/" + fileName);
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    public Season getSeason() {
        return season;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Identifier getBackground() {
        return background;
    }

    public int getTextureWidth() {
        return textureWidth;
    }

    public int getTextureHeight() {
        return textureHeight;
    }

    public static MainMenuTheme getSelected() {
        return selected;
    }

    public static void setSelected(MainMenuTheme theme) {
        selected = theme;
    }

    public enum Season {
        SPRING("Spring"),
        SUMMER("Summer"),
        AUTUMN("Autumn"),
        WINTER("Winter");

        private final String displayName;

        Season(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
