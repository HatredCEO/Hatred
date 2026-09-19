package evil.hatred.api.event.events.client;

import evil.hatred.api.event.events.Event;
import lombok.Generated;
import net.minecraft.network.packet.Packet;

public class PacketEvent
extends Event<PacketEvent.PacketEventData> {
    private static final PacketEvent instance = new PacketEvent();

    @Generated
    public static PacketEvent getInstance() {
        return instance;
    }

    public record PacketEventData(Packet<?> packet, PacketType packetType) {
        public boolean isReceive() {
            return this.packetType == PacketType.RECEIVE;
        }

        public boolean isSend() {
            return this.packetType == PacketType.SEND;
        }

        public static enum PacketType {
            SEND,
            RECEIVE;

        }
    }
}
