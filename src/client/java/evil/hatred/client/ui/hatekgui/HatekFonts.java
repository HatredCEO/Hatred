package evil.hatred.client.ui.hatekgui;

import evil.hatred.client.ui.interface2.Interface2Font;
import net.minecraft.util.Identifier;

final class HatekFonts {
    private static Interface2Font bottomIcons;
    private static Interface2Font keyboard;
    private static Interface2Font generalIcons;
    private static Interface2Font categoryIcons;
    private static Interface2Font mincedIcons;

    private HatekFonts() {}

    static Interface2Font text() {
        return evil.hatred.client.ui.interface2.Interface2Fonts.text();
    }

    static Interface2Font bottomIcons() {
        if (bottomIcons == null) bottomIcons = font("bottom_icons");
        return bottomIcons;
    }

    static Interface2Font keyboard() {
        if (keyboard == null) keyboard = font("custom_keyboard");
        return keyboard;
    }

    static Interface2Font generalIcons() {
        if (generalIcons == null) generalIcons = font("icons");
        return generalIcons;
    }

    static Interface2Font categoryIcons() {
        if (categoryIcons == null) categoryIcons = font("hatred/category_icons");
        return categoryIcons;
    }

    static Interface2Font mincedIcons() {
        if (mincedIcons == null) mincedIcons = font("hatred/iconsminced");
        return mincedIcons;
    }

    private static Interface2Font font(String path) {
        return new Interface2Font(
                Identifier.of("modid", "fonts/msdf/" + path + "/font.png"),
                Identifier.of("modid", "fonts/msdf/" + path + "/font.json")
        );
    }
}
