package evil.hatred.api.system.backend;

import net.fabricmc.loader.api.FabricLoader;

import java.io.File;

public final class ClientInfo {
    public static final String NAME = "Hatred";
    public static final String VERSION = FabricLoader.getInstance()
        .getModContainer("modid")
        .orElseThrow()
        .getMetadata()
        .getVersion()
        .getFriendlyString();

    public static final String GAME_PATH = new File(System.getProperty("user.dir")).getAbsolutePath();
    public static final String CONFIG_PATH_AI_MODELS = new File(System.getProperty("user.dir"), NAME + "/ai_models").getAbsolutePath();
    public static final String CONFIG_PATH_OTHER = new File(System.getProperty("user.dir"), NAME + "/other").getAbsolutePath();
    public static final String CONFIG_PATH_THEMES = new File(System.getProperty("user.dir"), NAME + "/themes").getAbsolutePath();
    public static final String CONFIG_PATH_MAIN = new File(System.getProperty("user.dir"), NAME + "/main").getAbsolutePath();

    private ClientInfo() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
