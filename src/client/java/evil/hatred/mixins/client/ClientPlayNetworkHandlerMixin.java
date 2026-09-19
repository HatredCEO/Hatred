package evil.hatred.mixins.client;

import evil.hatred.api.command.CommandManager;
import evil.hatred.client.modules.impl.other.NoSignGUI;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.SignEditorOpenS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
	@Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
	private void sendChatMessage(String content, CallbackInfo ci) {
		CommandManager.getInstance().executeCommands(content, ci);
	}

	@Inject(method = "onSignEditorOpen", at = @At("HEAD"), cancellable = true)
	private void hatred$noSignGui(SignEditorOpenS2CPacket packet, CallbackInfo ci) {
		if (!NoSignGUI.getInstance().isEnabled()) {
			return;
		}

		MinecraftClient client = MinecraftClient.getInstance();
		if (client.currentScreen instanceof AbstractSignEditScreen) {
			client.setScreen(null);
		}
		ci.cancel();
	}
}
