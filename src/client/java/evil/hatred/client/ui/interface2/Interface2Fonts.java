package evil.hatred.client.ui.interface2;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

public final class Interface2Fonts {
    private static final Identifier INTER_TEXTURE = Identifier.of("modid", "fonts/msdf/inter/font.png");
    private static final Identifier INTER_DATA = Identifier.of("modid", "fonts/msdf/inter/font.json");
    private static final Identifier GEIST_TEXTURE = Identifier.of("modid", "fonts/msdf/geist/font.png");
    private static final Identifier GEIST_DATA = Identifier.of("modid", "fonts/msdf/geist/font.json");

    private static Interface2Font inter;
    private static Interface2Font geist;
    private static boolean useGeist;

    private Interface2Fonts() {
    }

    public static void select(String name) {
        useGeist = "Geist".equalsIgnoreCase(name);
    }

    public static Interface2Font text() {
        if (MinecraftClient.getInstance().getResourceManager() == null) {
            return null;
        }
        evil.hatred.client.modules.impl.render.Interface ui = evil.hatred.client.modules.impl.render.Interface.getInstance();
        if (ui != null) {
            select(ui.getInterface2Font());
        }
        if (useGeist) {
            if (geist == null) {
                geist = create(GEIST_TEXTURE, GEIST_DATA);
            }
            return geist;
        }
        if (inter == null) {
            inter = create(INTER_TEXTURE, INTER_DATA);
        }
        return inter;
    }

    private static Interface2Font create(Identifier texture, Identifier data) {
        try {
            return new Interface2Font(texture, data);
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
