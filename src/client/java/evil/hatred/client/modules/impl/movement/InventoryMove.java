package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.client.PostTickEvent;
import evil.hatred.api.event.events.player.other.CloseScreenEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.system.client.ThreadManager;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.other.SlownessManager;
import evil.hatred.api.utils.player.MoveUtil;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.AbstractCommandBlockScreen;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.gui.screen.ingame.StructureBlockScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.network.packet.c2s.play.SlotChangedStateC2SPacket;

import java.util.LinkedList;

@ModuleRegister(name = "Inventory Move", category = Category.MOVEMENT)
public class InventoryMove extends Module {
	private static final InventoryMove INSTANCE = new InventoryMove();
	private static final long LEGIT2_TOTAL_MS = 180L;
	private static final long LEGIT2_DELAY_MS = 85L;

	public final ModeSetting swapMode = new ModeSetting("Swap mode").value("Legit").values("Basic", "Legit", "Legit 2");
	private final LinkedList<Packet<?>> packet = new LinkedList<>();
	private final TimerUtil timerUtil = new TimerUtil();
	private boolean slowed = false;
	private volatile CloseHandledScreenC2SPacket pendingClose;
	private boolean preparingClose;

	public InventoryMove() {
		this.addSettings(this.swapMode);
	}

	public boolean isLegit() {
		return this.swapMode.is("Legit");
	}

	public boolean isLegit2() {
		return this.swapMode.is("Legit 2");
	}

	public boolean isBasic() {
		return this.swapMode.is("Basic");
	}

	@Override
	public void onEvent() {
		EventListener closeScreenEvent = CloseScreenEvent.INSTANCE.subscribe(new Listener<>(event -> this.closeScreenEvent()));
		EventListener updateEvent = UpdateEvent.INSTANCE.subscribe(new Listener<>(event -> this.updateEvent()));
		EventListener postTickEvent = PostTickEvent.getInstance().subscribe(new Listener<>(event -> this.postTickEvent()));
		EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<>(this::packetEvent));
		this.addEvents(closeScreenEvent, updateEvent, postTickEvent, packetEvent);
	}

	private void closeScreenEvent() {
		if (mc.currentScreen instanceof InventoryScreen && !this.packet.isEmpty() && this.isLegit()) {
			ThreadManager.run(() -> {
				this.slowed = true;
				this.timerUtil.reset();
				try {
					Thread.sleep(100L);
				} catch (InterruptedException exception) {
					throw new RuntimeException(exception);
				}
				while (!this.packet.isEmpty()) {
					Packet<?> queuedPacket = this.packet.removeLast();
					if (queuedPacket instanceof CloseHandledScreenC2SPacket closePacket) {
						this.sendCloseSafely(closePacket);
					} else {
						this.sendSilentPacket(queuedPacket);
					}
				}
				this.slowed = false;
			});
			CloseScreenEvent.INSTANCE.setCancel(true);
		}
	}

	private void updateEvent() {
		if (!this.timerUtil.finished(100L) && this.isLegit()) {
			this.slowed = true;
			for (KeyBinding keyBinding : MoveUtil.getMovementKeys()) {
				keyBinding.setPressed(false);
			}
			this.slowed = false;
			return;
		}

		if (mc.currentScreen instanceof ChatScreen
			|| mc.currentScreen instanceof SignEditScreen
			|| mc.currentScreen instanceof AnvilScreen
			|| mc.currentScreen instanceof AbstractCommandBlockScreen
			|| mc.currentScreen instanceof StructureBlockScreen
			|| this.slowed
			|| SlownessManager.slowed) {
			return;
		}
		MoveUtil.updateMovementKeys();
	}

	private void packetEvent(PacketEvent.PacketEventData event) {
		if (!event.isSend()) {
			return;
		}

		Packet<?> packet = event.packet();
		if (packet instanceof CloseHandledScreenC2SPacket closePacket) {
			if (this.isLegit() && (MoveUtil.isMoving() || mc.options.jumpKey.isPressed())) {
				this.packet.add(closePacket);
			} else {
				this.sendCloseSafely(closePacket);
			}
			PacketEvent.getInstance().setCancel(true);
			return;
		}

		if ((!this.isLegit() && !this.isLegit2()) || (!MoveUtil.isMoving() && !mc.options.jumpKey.isPressed())) {
			return;
		}

		if (!this.isInventoryActionPacket(packet) || !(mc.currentScreen instanceof InventoryScreen)) {
			return;
		}

		if (this.isLegit()) {
			this.packet.add(packet);
			PacketEvent.getInstance().setCancel(true);
			return;
		}

		if (this.isLegit2()) {
			PacketEvent.getInstance().setCancel(true);
			SlownessManager.applySlowness(LEGIT2_TOTAL_MS, LEGIT2_DELAY_MS, () -> this.sendSilentPacket(packet));
		}
	}

	private void sendCloseSafely(CloseHandledScreenC2SPacket closePacket) {
		this.preparingClose = false;
		this.pendingClose = closePacket;
	}

	private void postTickEvent() {
		CloseHandledScreenC2SPacket closePacket = this.pendingClose;
		if (closePacket == null) {
			this.preparingClose = false;
			return;
		}

		if (!this.preparingClose) {
			SlownessManager.applySlowness(LEGIT2_TOTAL_MS, 1L, () -> {
			});
			this.preparingClose = true;
			return;
		}

		this.pendingClose = null;
		this.preparingClose = false;
		this.sendSilentPacket(closePacket);
	}

	private boolean isInventoryActionPacket(Packet<?> packet) {
		return packet instanceof ClickSlotC2SPacket
			|| packet instanceof ButtonClickC2SPacket
			|| packet instanceof CreativeInventoryActionC2SPacket
			|| packet instanceof SlotChangedStateC2SPacket;
	}

	public static InventoryMove getInstance() {
		return INSTANCE;
	}
}

