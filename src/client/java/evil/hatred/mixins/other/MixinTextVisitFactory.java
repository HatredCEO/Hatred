package evil.hatred.mixins.other;

import net.minecraft.text.TextVisitFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.other.ReplaceUtil;
import evil.hatred.client.modules.impl.other.NameProtect;

@Mixin(TextVisitFactory.class)
public class MixinTextVisitFactory {
    @ModifyVariable(method = "visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static String visitFormattedHead(String string) {
        return protect(string);
    }

    @ModifyVariable(method = "visitFormatted(Ljava/lang/String;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static String visitFormattedNoOffset(String string) {
        return protect(string);
    }

    @ModifyVariable(method = "visitForwards(Ljava/lang/String;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static String visitForwards(String string) {
        return protect(string);
    }

    @ModifyVariable(method = "visitBackwards(Ljava/lang/String;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static String visitBackwards(String string) {
        return protect(string);
    }

    @ModifyArg(at = @At(value = "INVOKE", target = "Lnet/minecraft/text/TextVisitFactory;visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z", ordinal = 0), method = "visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z", index = 0)
    private static String visitFormatted(String string) {
        return protect(string);
    }

    private static String protect(String string) {
        if (!NameProtect.getInstance().isEnabled() || SharedClass.player() == null) {
            return string;
        }

        return ReplaceUtil.protectedString(string);
    }
}

