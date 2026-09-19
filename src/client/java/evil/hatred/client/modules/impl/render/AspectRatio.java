package evil.hatred.client.modules.impl.render;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;

@ModuleRegister(name = "Aspect Ratio", category = Category.RENDER, description = "Изменяет соотношение сторон экрана")
public final class AspectRatio extends Module {
    private static final AspectRatio INSTANCE = new AspectRatio();
    private static final String CUSTOM = "Custom";

    private final ModeSetting ratioMode = new ModeSetting("Ratio Mode")
            .value(CUSTOM)
            .values(CUSTOM, "4:3", "16:9", "1:1", "16:10");
    private final SliderSetting ratio = new SliderSetting("Ratio")
            .value(1.9f)
            .range(0.1f, 5.0f)
            .step(0.1f)
            .setVisible(() -> ratioMode.is(CUSTOM));

    private AspectRatio() {
        addSettings(ratioMode, ratio);
    }

    @Override
    public void onEvent() {
    }

    public float getRatio() {
        return switch (ratioMode.getValue()) {
            case "4:3" -> 4.0f / 3.0f;
            case "16:9" -> 16.0f / 9.0f;
            case "1:1" -> 1.0f;
            case "16:10" -> 16.0f / 10.0f;
            default -> ratio.getValue();
        };
    }

    public static AspectRatio getInstance() {
        return INSTANCE;
    }
}
