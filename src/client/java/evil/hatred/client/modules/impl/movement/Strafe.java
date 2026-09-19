package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.other.RotationUpdateEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.utils.player.MoveUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import evil.hatred.api.utils.rotation.manager.RotationStrategy;
import evil.hatred.api.utils.task.TaskPriority;

@ModuleRegister(name = "Strafe", category = Category.MOVEMENT)
public class Strafe extends Module {
	private static final Strafe INSTANCE = new Strafe();

	private Strafe() {
	}

	@Override
	public void onEvent() {
		EventListener rotationUpdateEvent = RotationUpdateEvent.getInstance().subscribe(new Listener<>(event ->
			RotationManager.getInstance().addRotation(
				new Rotation(mc.player.getYaw() + this.dony(), mc.player.getPitch()),
				RotationStrategy.TARGET,
				TaskPriority.LOWEST,
				this
			)
		));
		EventListener movementInputEvent = MovementInputEvent.getInstance().subscribe(new Listener<MovementInputEvent.MovementInputEventData>(event -> {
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
		this.addEvents(rotationUpdateEvent, movementInputEvent);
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

