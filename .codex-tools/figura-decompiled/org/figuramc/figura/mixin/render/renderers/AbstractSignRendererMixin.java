package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_10529;
import net.minecraft.class_2561;
import net.minecraft.class_5348;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.font.Emojis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({class_10529.class})
public class AbstractSignRendererMixin {
   @ModifyArg(
      method = {"method_65819"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Font;split(Lnet/minecraft/network/chat/FormattedText;I)Ljava/util/List;",
         remap = true
      ),
      remap = true
   )
   private class_5348 modifyText(class_5348 charSequence) {
      return (class_5348)(Configs.EMOJIS.value > 0 && charSequence instanceof class_2561 text ? Emojis.applyEmojis(text) : charSequence);
   }
}
