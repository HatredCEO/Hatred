package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.other.RotationUpdateEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.player.MoveUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import evil.hatred.api.utils.rotation.manager.RotationStrategy;
import evil.hatred.api.utils.task.TaskPriority;
import evil.hatred.client.modules.impl.combat.KillAura;

@ModuleRegister(name = "Strafe", category = Category.MOVEMENT, description = "Стабилизирует движение при стрейфах")
public class Strafe extends Module {
	private static final Strafe INSTANCE = new Strafe();

	private final ModeSetting mode = new ModeSetting("Mode").value("Matrix").values("Matrix", "Grim");
	private final SliderSetting speed = new SliderSetting("Speed").value(0.32f).range(0.05f, 1.0f).step(0.01f);

	private Strafe() {
		speed.setVisible(() -> mode.is("Matrix"));
		addSettings(mode, speed);
	}

	@Override
	public void onEvent() {
		EventListener rotationUpdateEvent = RotationUpdateEvent.getInstance().subscribe(new Listener<>(event -> {
			if (!mode.is("Grim") || !isMoving()) {
				return;
			}
			if (KillAura.getInstance().getTarget() == null) {
				RotationManager.getInstance().addRotation(
					new Rotation(mc.player.getYaw() + this.dony(), mc.player.getPitch()),
					RotationStrategy.TARGET,
					TaskPriority.LOWEST,
					this
				);
			}
		}));

		EventListener movementInputEvent = MovementInputEvent.getInstance().subscribe(new Listener<MovementInputEvent.MovementInputEventData>(event -> {
			if (!mode.is("Grim")) {
				return;
			}
			RotationPlan currentPlan = RotationManager.getInstance().getCurrentRotationPlan();
			if (currentPlan != null && currentPlan.provider() != this) {
				return;
			}

			boolean w = MoveUtil.w();
			boolean s = MoveUtil.s();
			boolean a = MoveUtil.a();
			boolean d = MoveUtil.d();
			if (w && s) {
				s = false;
				w = false;
			}
			if (a && d) {
				d = false;
				a = false;
			}

			event.getDirectionalInput().setLeft(false);
			event.getDirectionalInput().setRight(false);
			event.getDirectionalInput().setBackwards(false);
			event.getDirectionalInput().setForwards(w || s || a || d);
		}));

		EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> {
			if (mc.player == null || mc.world == null) {
				return;
			}
			if (mode.is("Matrix")) {
				handleMatrixMode(isMoving());
			}
		}));

		this.addEvents(rotationUpdateEvent, movementInputEvent, tickEvent);
	}

	private void handleMatrixMode(boolean moving) {
		if (!moving || mc.player == null) {
			if (mc.player != null) {
				mc.player.setVelocity(0.0, mc.player.getVelocity().y, 0.0);
			}
			return;
		}

		RotationPlan currentPlan = RotationManager.getInstance().getCurrentRotationPlan();
		float baseYaw = currentPlan != null ? RotationManager.getInstance().getRotation().getYaw() : mc.player.getYaw();
		float yaw = baseYaw + this.dony();
		double targetSpeed = (double) this.speed.getValue() * 1.5;
		double radians = Math.toRadians(yaw);
		mc.player.setVelocity(
			-Math.sin(radians) * targetSpeed,
			mc.player.getVelocity().y,
			Math.cos(radians) * targetSpeed
		);
	}

	private boolean isMoving() {
		return MoveUtil.w() || MoveUtil.s() || MoveUtil.a() || MoveUtil.d();
	}

	private float dony() {
		boolean w = MoveUtil.w();
		boolean s = MoveUtil.s();
		boolean a = MoveUtil.a();
		boolean d = MoveUtil.d();
		if (w && s) {
			w = false;
			s = false;
		}
		if (a && d) {
			a = false;
			d = false;
		}
		if (w) {
			if (a) {
				return -45.0F;
			}
			if (d) {
				return 45.0F;
			}
			return 0.0F;
		}
		if (s) {
			if (a) {
				return -135.0F;
			}
			if (d) {
				return 135.0F;
			}
			return 180.0F;
		}
		if (a) {
			return -90.0F;
		}
		if (d) {
			return 90.0F;
		}
		return 0.0F;
	}

	public static Strafe getInstance() {
		return INSTANCE;
	}
}
