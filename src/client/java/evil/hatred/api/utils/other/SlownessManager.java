package evil.hatred.api.utils.other;

import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.player.MoveUtil;
import evil.hatred.client.modules.impl.movement.InventoryMove;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import java.util.ArrayList;
import java.util.List;

public final class SlownessManager implements QuickImports {
	private static final List<Entry> entries = new ArrayList<>(4);
	public static boolean slowed = false;

	private SlownessManager() {
		throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
	}

	public static boolean isEnabled() {
		return InventoryMove.getInstance().isLegit() || InventoryMove.getInstance().isLegit2();
	}

	public static void applySlowness(long totalMs, long delayMs, Runnable action) {
		long now = System.nanoTime();
		long execNs = now + delayMs * 1_000_000L;
		long endNs = now + totalMs * 1_000_000L;
		entries.add(new Entry(execNs, endNs, action));
		if (!slowed) {
			enforceStationaryState();
			slowed = true;
		}
	}

	public static void applySlowness(long totalMs, Runnable action) {
		SlownessManager.applySlowness(totalMs, 1L, action);
	}

	public static void tick() {
		if (!slowed && entries.isEmpty()) {
			return;
		}

		if (slowed) {
			enforceStationaryState();
		}

		long now = System.nanoTime();
		ArrayList<Entry> toExecute = null;
		for (Entry entry : entries) {
			if (entry.executed || now < entry.execNs) {
				continue;
			}
			if (toExecute == null) {
				toExecute = new ArrayList<>(4);
			}
			toExecute.add(entry);
		}

		if (toExecute != null) {
			for (Entry entry : toExecute) {
				try {
					if (entry.action != null) {
						entry.action.run();
					}
				} catch (Throwable throwable) {
					throwable.printStackTrace();
				} finally {
					entry.executed = true;
				}
			}
		}

		for (int i = entries.size() - 1; i >= 0; --i) {
			Entry entry = entries.get(i);
			if (entry.executed && now >= entry.endNs) {
				entries.remove(i);
			}
		}

		if (entries.isEmpty() && slowed) {
			resetKeys();
		}
	}

	private static void resetKeys() {
		if (mc.player == null || mc.world == null) {
			entries.clear();
			slowed = false;
			return;
		}

		long handle = mc.getWindow().getHandle();
		for (KeyBinding key : MoveUtil.getMovementKeys()) {
			key.setPressed(InputUtil.isKeyPressed(handle, key.getDefaultKey().getCode()));
		}
		slowed = false;
	}

	private static void enforceStationaryState() {
		for (KeyBinding key : MoveUtil.getMovementKeys()) {
			key.setPressed(false);
		}

		if (mc.player == null) {
			return;
		}

		mc.player.input.movementForward = 0.0F;
		mc.player.input.movementSideways = 0.0F;
		mc.player.setSprinting(false);
	}

	private static final class Entry {
		final long execNs;
		final long endNs;
		final Runnable action;
		boolean executed;

		Entry(long execNs, long endNs, Runnable action) {
			this.execNs = execNs;
			this.endNs = endNs;
			this.action = action;
		}
	}
}
