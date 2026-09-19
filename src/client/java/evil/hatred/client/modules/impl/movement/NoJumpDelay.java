package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.system.interfaces.IJumpingCooldown;

@ModuleRegister(name = "No Jump Delay", category = Category.MOVEMENT)
public class NoJumpDelay extends Module {
	private static final NoJumpDelay INSTANCE = new NoJumpDelay();

	private NoJumpDelay() {
	}

	@Override
	public void onEvent() {
		EventListener updateEvent = UpdateEvent.INSTANCE.subscribe(new Listener<>(event -> {
			if (mc.player == null || mc.world == null) {
				return;
			}

			((IJumpingCooldown) mc.player).hatred$setJumpingCooldown(0);
		}));
		this.addEvents(updateEvent);
	}

	public static NoJumpDelay getInstance() {
		return INSTANCE;
	}
}
