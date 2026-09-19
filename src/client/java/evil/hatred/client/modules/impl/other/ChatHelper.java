package evil.hatred.client.modules.impl.other;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;

@ModuleRegister(name = "Chat Helper", category = Category.OTHER, description = "Расширяет возможности чата и его настройки")
public class ChatHelper extends Module {
    private static final ChatHelper INSTANCE = new ChatHelper();

    private final BooleanSetting messageWidth = new BooleanSetting("Message Width").value(false);

    private ChatHelper() {
        this.addSettings(this.messageWidth);
    }

    public boolean shouldFitBackgroundToMessage() {
        return this.isEnabled() && this.messageWidth.getValue();
    }

    @Override
    public void onEvent() {
    }

    public static ChatHelper getInstance() {
        return INSTANCE;
    }
}
