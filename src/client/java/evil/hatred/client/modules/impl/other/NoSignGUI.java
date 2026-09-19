package evil.hatred.client.modules.impl.other;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;

@ModuleRegister(name = "No Sign GUI", category = Category.OTHER)
public class NoSignGUI extends Module {
    private static final NoSignGUI INSTANCE = new NoSignGUI();

    private NoSignGUI() {
    }

    @Override
    public void onEvent() {
    }

    public static NoSignGUI getInstance() {
        return INSTANCE;
    }
}
