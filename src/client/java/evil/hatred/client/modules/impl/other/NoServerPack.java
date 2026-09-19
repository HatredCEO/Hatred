package evil.hatred.client.modules.impl.other;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;

@ModuleRegister(name = "No Server Pack", category = Category.OTHER, description = "Блокирует принудительную загрузку серверного ресурс-пака")
public final class NoServerPack extends Module {
    private static final NoServerPack INSTANCE = new NoServerPack();

    private NoServerPack() {
    }

    @Override
    public void onEvent() {
    }

    public static NoServerPack getInstance() {
        return INSTANCE;
    }
}
