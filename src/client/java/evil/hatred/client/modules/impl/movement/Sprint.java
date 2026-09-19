package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.move.SprintEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import net.minecraft.util.math.MathHelper;

@ModuleRegister(name = "Sprint", category = Category.MOVEMENT, description = "Автоматически включает спринт при движении")
public class Sprint extends Module {
	private static final Sprint INSTANCE = new Sprint();

	public final ModeSetting mode = new ModeSetting("Mode").value("Legit").values("Legit", "Packet", "None");

	private Sprint() {
		this.addSettings((Setting<?>[]) new Setting[]{this.mode});
		this.setEnabled(true);
	}

	@Override
	public void onEvent() {
		EventListener sprintEvent = SprintEvent.getInstance().subscribe(new Listener<SprintEvent.SprintEventData>(1, event -> {
			if (!this.isSprintAllowed()) {
				event.setSprint(true);
			}
		}));
		this.addEvents(sprintEvent);
	}

	public boolean isSprintAllowed() {
		return !(mc.options.sprintKey.isPressed() && mc.player.input.movementForward == 0.0F || !this.hasForwardMovement());
	}

	public boolean hasForwardMovement() {
		RotationManager rotationManager = RotationManager.getInstance();
		RotationPlan plan = rotationManager.getCurrentRotationPlan();
		if (plan == null || plan.provider() instanceof Strafe || plan.moveCorrection() || this.mode.is("None")) {
			return false;
		}

		Rotation currentRotation = rotationManager.getCurrentRotation() != null
			? rotationManager.getCurrentRotation()
			: new Rotation(mc.player.getYaw(), mc.player.getPitch());
		float deltaYaw = mc.player.getYaw() - currentRotation.getYaw();
		float forward = mc.player.input.movementForward;
		float sideways = mc.player.input.movementSideways;
		boolean hasForwardMovement = forward * MathHelper.cos(deltaYaw * ((float) Math.PI / 180.0F))
			+ sideways * MathHelper.sin(deltaYaw * ((float) Math.PI / 180.0F)) > 1.0E-5F;
		return !hasForwardMovement;
	}

	public static Sprint getInstance() {
		return INSTANCE;
	}
}

