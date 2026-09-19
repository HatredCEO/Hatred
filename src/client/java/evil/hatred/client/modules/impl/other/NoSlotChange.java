package evil.hatred.client.modules.impl.other;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;

@ModuleRegister(name = "No Slot Change", category = Category.OTHER, description = "Не даёт серверу принудительно менять активный слот в хотбаре")
public final class NoSlotChange extends Module {
    private static final NoSlotChange INSTANCE = new NoSlotChange();

    private NoSlotChange() {
    }

    @Override
    public void onEvent() {
        EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<>(this::onPacket));
        addEvents(packetEvent);
    }

    private void onPacket(PacketEvent.PacketEventData event) {
        if (!event.isReceive() || !(event.packet() instanceof UpdateSelectedSlotS2CPacket) || mc.player == null) {
            return;
        }

        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot));
        PacketEvent.getInstance().setCancel(true);
    }

    public static NoSlotChange getInstance() {
        return INSTANCE;
    }
}
