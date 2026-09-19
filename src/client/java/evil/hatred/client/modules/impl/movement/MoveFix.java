package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;

@ModuleRegister(name = "Move Fix", category = Category.MOVEMENT)
public class MoveFix extends Module {
	private static final MoveFix INSTANCE = new MoveFix();

	private final ModeSetting mode = new ModeSetting("Mode").value("Focus").values("Focus", "Free");
	public final BooleanSetting targeting = new BooleanSetting("Targeting").value(true);

	public MoveFix() {
		this.addSettings(this.mode, this.targeting);
	}

	@Override
	public void onEvent() {
	}

	public static boolean isTargeting() {
		return INSTANCE.isEnabled() && INSTANCE.targeting.getValue();
	}

	public static boolean enabled() {
		return INSTANCE.isEnabled();
	}

	public static boolean isFree() {
		return INSTANCE.isEnabled() && INSTANCE.mode.is("Free");
	}

	public static boolean isFocus() {
		return INSTANCE.isEnabled() && INSTANCE.mode.is("Focus");
	}

	public static MoveFix getInstance() {
		return INSTANCE;
	}
}
