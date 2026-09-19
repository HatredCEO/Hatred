package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;

@ModuleRegister(name = "Santa Hat", category = Category.RENDER)
public final class SantaHat extends Module {
    private static final SantaHat INSTANCE = new SantaHat();

    private SantaHat() {
    }

    @Override
    public void onEvent() {
    }

    public static SantaHat getInstance() {
        return INSTANCE;
    }
}
