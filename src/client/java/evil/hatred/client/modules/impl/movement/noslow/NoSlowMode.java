package evil.hatred.client.modules.impl.movement.noslow;

import evil.hatred.api.system.backend.Choice;

public abstract class NoSlowMode extends Choice {
	public abstract void onUpdate();

	public abstract void onTick();

	public abstract boolean slowingCancel();
}
