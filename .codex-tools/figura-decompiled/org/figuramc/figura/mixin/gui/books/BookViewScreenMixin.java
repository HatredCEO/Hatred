package org.figuramc.figura.mixin.gui.books;

import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3872;
import net.minecraft.class_5481;
import org.figuramc.figura.font.Emojis;
import org.figuramc.figura.utils.TextUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {class_3872.class},
   priority = 1100
)
public class BookViewScreenMixin {
   @Redirect(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I"
      )
   )
   public int render(class_332 graphics, class_327 font, class_5481 formattedCharSequence, int x, int y, int color, boolean shadowed) {
      return graphics.method_51439(font, Emojis.applyEmojis(TextUtils.charSequenceToText(formattedCharSequence)), x, y, color, shadowed);
   }
}
