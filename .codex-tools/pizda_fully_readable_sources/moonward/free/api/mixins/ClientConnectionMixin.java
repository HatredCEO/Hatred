package moonward.free.api.mixins;

import io.netty.channel.ChannelHandlerContext;
import moonward.free.Moonward;
import moonward.free.api.events.impl.PacketReceiveEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.utils.network.PacketUtil;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientConnection.class})
public abstract class ClientConnectionMixin {
   @Inject(
      method = {"channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void channelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
      PacketSendEvent var4 = new PacketSendEvent(packet, PacketSendEvent.Inner01.VALUE_2);
      Moonward.instance.eventHandler.post(var4);
      if (var4.isCancelled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"send(Lnet/minecraft/network/packet/Packet;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void send(Packet<?> packet, CallbackInfo ci) {
      if (PacketUtil.getSilentPacketQueue().contains(packet)) {
         PacketUtil.getSilentPacketQueue().remove(packet);
      } else {
         PacketSendEvent var3 = new PacketSendEvent(packet, PacketSendEvent.Inner01.VALUE_1);
         Moonward.instance.eventHandler.post(var3);
         if (var3.isCancelled()) {
            ci.cancel();
         }

      }
   }

   @Inject(
      method = {"channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void channelRead0Return(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
      PacketReceiveEvent var4 = new PacketReceiveEvent(packet, PacketReceiveEvent.Inner01.VALUE_2);
      Moonward.instance.eventHandler.post(var4);
      if (var4.isCancelled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"send(Lnet/minecraft/network/packet/Packet;)V"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void sendReturn(Packet<?> packet, CallbackInfo ci) {
      if (PacketUtil.getSilentPacketQueue().contains(packet)) {
         PacketUtil.getSilentPacketQueue().remove(packet);
      } else {
         PacketReceiveEvent var3 = new PacketReceiveEvent(packet, PacketReceiveEvent.Inner01.VALUE_1);
         Moonward.instance.eventHandler.post(var3);
         if (var3.isCancelled()) {
            ci.cancel();
         }

      }
   }
}
