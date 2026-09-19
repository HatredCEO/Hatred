package evil.hatred.client.modules.impl.other;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

@ModuleRegister(name = "No Server Desync", category = Category.OTHER, description = "Не даёт серверу принудительно сбрасывать поворот вашей камеры")
public final class NoServerDesync extends Module {
    private static final NoServerDesync INSTANCE = new NoServerDesync();

    private NoServerDesync() {
    }

    @Override
    public void onEvent() {
        EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<>(this::onPacket));
        addEvents(packetEvent);
    }

    private void onPacket(PacketEvent.PacketEventData event) {
        if (!event.isReceive() || !(event.packet() instanceof PlayerPositionLookS2CPacket packet)) {
            return;
        }

        if (packet.change().pitch() != 0.0f && packet.change().yaw() != 0.0f) {
            PacketEvent.getInstance().setCancel(true);
        }
    }

    public static NoServerDesync getInstance() {
        return INSTANCE;
    }
}
