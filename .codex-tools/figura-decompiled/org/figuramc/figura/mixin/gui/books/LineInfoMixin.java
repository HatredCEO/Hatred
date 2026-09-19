package org.figuramc.figura.mixin.gui.books;

import net.minecraft.class_2583;
import net.minecraft.class_5250;
import net.minecraft.class_473.class_475;
import org.figuramc.figura.font.Emojis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({class_475.class})
public class LineInfoMixin {
   @Redirect(
      method = {"<init>"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/chat/MutableComponent;setStyle(Lnet/minecraft/network/chat/Style;)Lnet/minecraft/network/chat/MutableComponent;"
      )
   )
   public class_5250 test(class_5250 instance, class_2583 style) {
      return Emojis.applyEmojis(instance.method_10862(style));
   }
}
