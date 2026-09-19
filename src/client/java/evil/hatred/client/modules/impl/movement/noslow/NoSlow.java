package evil.hatred.client.modules.impl.movement.noslow;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.system.backend.Choice;
import evil.hatred.client.modules.impl.movement.noslow.modes.NoSlowCancel;
import evil.hatred.client.modules.impl.movement.noslow.modes.NoSlowGrim;

@ModuleRegister(name = "No Slow", category = Category.MOVEMENT)
public class NoSlow extends Module {
	private static final NoSlow INSTANCE = new NoSlow();
	private final NoSlowCancel noSlowCancel = new NoSlowCancel();
	private final NoSlowGrim noSlowGrim = new NoSlowGrim();
	private final NoSlowMode[] modes = new NoSlowMode[] {this.noSlowCancel, this.noSlowGrim};
	private NoSlowMode currentMode = this.noSlowCancel;
	private final ModeSetting mode = new ModeSetting("Mode").value("Cancel").values(Choice.getValues(this.modes)).onAction(() -> {
		this.currentMode = (NoSlowMode) Choice.getChoiceByName(this.getMode().getValue(), this.modes);
	});
	private final ModeSetting grimMode = ((ModeSetting) new ModeSetting("Grim mode").value("Tick").values("Tick", "Old").setVisible(() -> this.mode.is("Grim"))).onAction(() -> {
		this.noSlowGrim.bypassType = switch (this.getGrimMode().getValue()) {
			case "Tick" -> NoSlowGrim.BypassType.TICK;
			default -> NoSlowGrim.BypassType.OLD;
		};
	});
	private final BooleanSetting grimOldSprint = new BooleanSetting("Sprint").value(true)
		.setVisible(() -> this.mode.is("Grim") && this.grimMode.is("Old"))
		.onAction(() -> this.noSlowGrim.sprint = this.grimOldSprint.getValue());

	public NoSlow() {
		this.noSlowGrim.sprint = this.grimOldSprint.getValue();
		this.addSettings(this.mode, this.grimMode, this.grimOldSprint);
	}

	public boolean doUseNoSlow() {
		return this.isEnabled() && mc.player.isUsingItem() && this.currentMode.slowingCancel();
	}

	@Override
	public void onEvent() {
		EventListener updateEvent = UpdateEvent.INSTANCE.subscribe(new Listener<>(event -> this.currentMode.onUpdate()));
		EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> this.currentMode.onTick()));
		this.addEvents(updateEvent, tickEvent);
	}

	public static NoSlow getInstance() {
		return INSTANCE;
	}

	public ModeSetting getMode() {
		return this.mode;
	}

	public ModeSetting getGrimMode() {
		return this.grimMode;
	}
}
