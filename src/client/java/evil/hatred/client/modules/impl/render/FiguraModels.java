package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.RunSetting;
import evil.hatred.client.cosmetics.HeadCosmetics;
import evil.hatred.client.figura.FiguraBridge;
import evil.hatred.client.ui.mainmenu.FiguraModelsScreen;
import net.minecraft.client.gui.screen.Screen;

@ModuleRegister(name = "Cosmetics", category = Category.RENDER, bind = -999)
public final class FiguraModels extends Module {
    private static final FiguraModels INSTANCE = new FiguraModels();

    private final RunSetting openMenu = new RunSetting("Open Menu").value(this::openMenu);

    private FiguraModels() {
        addSettings(openMenu);
    }

    private void openMenu() {
        Screen parent = mc.currentScreen;
        mc.setScreen(new FiguraModelsScreen(parent));
    }

    @Override
    public void onEvent() {
    }

    @Override
    public void onDisable() {
        FiguraBridge.clear();
        HeadCosmetics.clear();
        FiguraModelsScreen.clearRememberedSelection();
    }

    public static FiguraModels getInstance() {
        return INSTANCE;
    }
}
