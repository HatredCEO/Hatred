package moonward.free.utils.network;

import java.util.List;
import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.network.packet.Packet;

public final class PacketUtil implements MinecraftAccess {
   public static final List<Packet<?>> list;

   public static native void sendPacket(Packet<?> packet);

   public static native void sendPacketFromCreator(SequencedPacketCreator packetCreator);

   public static native void sendPacketSilently(Packet<?> packet);

   @Generated
   public PacketUtil() {
      throw new UnsupportedOperationException(decryptString("zPHz6Lz07b/xsefn/fn/4/Gp6eft/v2v4e/mo+fk6OnXzZrZ2Z3X0cPF093A3NfDzc0=", '谷' + 609));
   }

   @Generated
   public static native List<Packet<?>> getSilentPacketQueue();

   static {
      Loader.registerNativesForClass(5, PacketUtil.class);
      Hidden0.special_clinit_5_50(PacketUtil.class);
   }
}
