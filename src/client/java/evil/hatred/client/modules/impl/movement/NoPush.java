package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;

@ModuleRegister(name = "NoPush", category = Category.MOVEMENT)
public class NoPush extends Module {
	private static final NoPush INSTANCE = new NoPush();

	private final BooleanSetting block = new BooleanSetting("Block").value(true);
	private final BooleanSetting liquids = new BooleanSetting("Liquids").value(true);
	private final BooleanSetting entity = new BooleanSetting("Entity").value(true);
	private final BooleanSetting fishingRod = new BooleanSetting("Fishing rod").value(true);

	private NoPush() {
		this.addSettings(this.block, this.liquids, this.entity, this.fishingRod);
	}

	@Override
	public void onEvent() {
		EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<PacketEvent.PacketEventData>(event -> {
			if (!event.isReceive()) {
				return;
			}

			Packet<?> packet = event.packet();
			if (this.fishingRod.getValue()
				&& packet instanceof EntityStatusS2CPacket statusPacket
				&& statusPacket.getStatus() == 31) {
				Entity entity = statusPacket.getEntity(mc.world);
				if (entity instanceof FishingBobberEntity hook && hook.getHookedEntity() == mc.player) {
					PacketEvent.getInstance().setCancel(true);
				}
			}
		}));
		this.addEvents(packetEvent);
	}

	public boolean cancelBlock() {
		return this.isEnabled() && this.block.getValue();
	}

	public boolean cancelLiquids() {
		return this.isEnabled() && this.liquids.getValue();
	}

	public boolean cancelEntity() {
		return this.isEnabled() && this.entity.getValue();
	}

	public boolean cancelFishingRod() {
		return this.isEnabled() && this.fishingRod.getValue();
	}

	public static NoPush getInstance() {
		return INSTANCE;
	}
}

