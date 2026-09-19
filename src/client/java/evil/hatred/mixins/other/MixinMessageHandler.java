package evil.hatred.mixins.other;

import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.other.ReplaceUtil;
import evil.hatred.client.modules.impl.other.NameProtect;
import net.minecraft.client.network.message.MessageHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(MessageHandler.class)
public class MixinMessageHandler {
    @ModifyArg(
            method = "onGameMessage(Lnet/minecraft/text/Text;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/hud/ChatHud;addMessage(Lnet/minecraft/text/Text;)V"
            ),
            index = 0,
            require = 0
    )
    private Text protectGameMessage(Text message) {
        return protect(message);
    }

    @ModifyArg(
            method = "method_45745(Lnet/minecraft/network/message/MessageType$Parameters;Lnet/minecraft/text/Text;Ljava/time/Instant;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/hud/ChatHud;addMessage(Lnet/minecraft/text/Text;)V"
            ),
            index = 0,
            require = 0
    )
    private Text protectProfilelessMessage(Text message) {
        return protect(message);
    }

    @ModifyArg(
            method = "method_53489(Ljava/util/UUID;Lnet/minecraft/network/message/MessageType$Parameters;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/hud/ChatHud;addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"
            ),
            index = 0,
            require = 0
    )
    private Text protectUnverifiedMessage(Text message) {
        return protect(message);
    }

    @ModifyArg(
            method = "method_45749(Lnet/minecraft/network/message/MessageType$Parameters;Lnet/minecraft/network/message/SignedMessage;Lnet/minecraft/text/Text;Lcom/mojang/authlib/GameProfile;ZLjava/time/Instant;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/hud/ChatHud;addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"
            ),
            index = 0,
            require = 0
    )
    private Text protectSignedChatMessage(Text message) {
        return protect(message);
    }

    private Text protect(Text message) {
        if (message == null || !NameProtect.getInstance().isEnabled() || SharedClass.player() == null) {
            return message;
        }
        return ReplaceUtil.protectChatText(message);
    }
}
