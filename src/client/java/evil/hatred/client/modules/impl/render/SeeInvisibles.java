package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.SliderSetting;

@ModuleRegister(name = "See Invisibles", category = Category.RENDER, description = "Делает невидимых игроков видимыми")
public final class SeeInvisibles extends Module {
    private static final SeeInvisibles INSTANCE = new SeeInvisibles();

    private final SliderSetting transparency = new SliderSetting("Transparency")
            .value(0.5f)
            .range(0.1f, 1.0f)
            .step(0.1f);

    private SeeInvisibles() {
        addSettings(transparency);
    }

    @Override
    public void onEvent() {
    }

    public float getTransparency() {
        return transparency.getValue();
    }

    public static SeeInvisibles getInstance() {
        return INSTANCE;
    }
}
