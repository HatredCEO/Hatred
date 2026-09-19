package evil.hatred.mixins.other;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.other.ReplaceUtil;
import evil.hatred.client.modules.impl.other.ChatHelper;
import evil.hatred.client.modules.impl.other.NameProtect;

@Mixin(ChatHud.class)
public class MixinChatHud {
    @ModifyArgs(
            method = "render(Lnet/minecraft/client/gui/DrawContext;IIIZ)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"
            ),
            require = 0
    )
    private void fitBackgroundToMessage(Args args, @Local ChatHudLine.Visible line) {
        if (!ChatHelper.getInstance().shouldFitBackgroundToMessage()
                || (((Integer) args.get(4)).intValue() & 0xFFFFFF) != 0) {
            return;
        }

        int left = ((Integer) args.get(0)).intValue();
        int textWidth = SharedClass.mc.textRenderer.getWidth(line.content());
        args.set(2, left + textWidth + 5);
    }

    @ModifyVariable(
            method = "addMessage(Lnet/minecraft/text/Text;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private Text addMessageSimple(Text message) {
        return protect(message);
    }

    @ModifyVariable(
            method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private Text addMessageSigned(Text message) {
        return protect(message);
    }

    private Text protect(Text message) {
        if (message == null || !NameProtect.getInstance().isEnabled() || SharedClass.player() == null) {
            return message;
        }
        return ReplaceUtil.protectChatText(message);
    }
}
