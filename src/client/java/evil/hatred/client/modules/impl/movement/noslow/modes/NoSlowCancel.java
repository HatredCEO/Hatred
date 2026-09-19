package evil.hatred.client.modules.impl.movement.noslow.modes;

import evil.hatred.client.modules.impl.movement.noslow.NoSlowMode;

public class NoSlowCancel extends NoSlowMode {
	@Override
	public String getName() {
		return "Cancel";
	}

	@Override
	public void onUpdate() {
	}

	@Override
	public void onTick() {
	}

	@Override
	public boolean slowingCancel() {
		return true;
	}
}
