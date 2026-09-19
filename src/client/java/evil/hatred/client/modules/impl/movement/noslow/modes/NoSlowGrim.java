package evil.hatred.client.modules.impl.movement.noslow.modes;

import evil.hatred.client.modules.impl.movement.noslow.NoSlowMode;
import net.minecraft.util.Hand;

public class NoSlowGrim extends NoSlowMode {
	private int ticks = 0;
	public BypassType bypassType = BypassType.TICK;
	public boolean sprint = true;

	@Override
	public String getName() {
		return "Grim";
	}

	@Override
	public void onUpdate() {
		if (this.bypassType == BypassType.OLD && this.slowingCancel() && mc.player.isUsingItem()) {
			if (this.sprint) {
				mc.player.setSprinting(mc.player.canSprint()
					&& mc.player.isWalking()
					&& !mc.player.isBlind()
					&& !mc.player.isGliding()
					&& (!mc.player.shouldSlowDown() || mc.player.isSubmergedInWater()));
			}

			Hand hand = mc.player.getActiveHand() == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
			mc.interactionManager.interactItem(mc.player, hand);
		}
	}

	@Override
	public void onTick() {
		this.ticks = mc.player.isUsingItem() ? ++this.ticks : 0;
	}

	@Override
	public boolean slowingCancel() {
		boolean tickRule = this.ticks >= 2;
		if (tickRule) {
			this.ticks = 0;
		}

		return switch (this.bypassType) {
			case TICK -> tickRule;
			case OLD -> true;
		};
	}

	public enum BypassType {
		TICK,
		OLD
	}
}
