package evil.hatred.mixins.client;

import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.utils.other.NetworkUtil;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class ConnectionMixin {
	@Inject(method = "send(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/PacketCallbacks;Z)V", at = @At("HEAD"), cancellable = true)
	private void onSend(Packet<?> packet, PacketCallbacks listener, boolean flush, CallbackInfo ci) {
		MinecraftClient minecraft = MinecraftClient.getInstance();
		if (minecraft.player == null || minecraft.world == null || NetworkUtil.silentPacket()) {
			return;
		}

		if (PacketEvent.getInstance().call(new PacketEvent.PacketEventData(packet, PacketEvent.PacketEventData.PacketType.SEND))) {
			ci.cancel();
		}
	}

	@Inject(method = "channelRead0", at = @At("HEAD"), cancellable = true)
	private void onReceive(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
		MinecraftClient minecraft = MinecraftClient.getInstance();
		if (minecraft.player == null || minecraft.world == null) {
			return;
		}

		if (packet instanceof BundleS2CPacket bundlePacket) {
			for (Packet<?> innerPacket : bundlePacket.getPackets()) {
				if (this.handleSinglePacket(innerPacket)) {
					ci.cancel();
					return;
				}
			}
		} else if (this.handleSinglePacket(packet)) {
			ci.cancel();
		}
	}

	@Unique
	private boolean handleSinglePacket(Packet<?> packet) {
		return PacketEvent.getInstance().call(new PacketEvent.PacketEventData(packet, PacketEvent.PacketEventData.PacketType.RECEIVE));
	}
}


