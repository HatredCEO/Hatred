package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.network.packet.Packet;

public class PacketReceiveEvent extends Event {
   public final Packet<?> packet;
   public final Inner01 inner01;

   @Generated
   public PacketReceiveEvent(Packet<?> packet, Inner01 type) {
      this.packet = packet;
      this.inner01 = type;
   }

   @Generated
   public Packet<?> getPacket() {
      return this.packet;
   }

   @Generated
   public Inner01 getInner01() {
      return this.inner01;
   }

   public static enum Inner01 {
      VALUE_1,
      VALUE_2;
   }
}
