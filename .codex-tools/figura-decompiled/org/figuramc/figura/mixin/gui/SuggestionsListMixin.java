package org.figuramc.figura.mixin.gui;

import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_768;
import net.minecraft.class_4717.class_464;
import org.figuramc.figura.ducks.SuggestionsListAccessor;
import org.figuramc.figura.font.Emojis;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_464.class})
public class SuggestionsListMixin implements SuggestionsListAccessor {
   @Shadow
   @Final
   private class_768 field_2771;
   @Unique
   private boolean figuraList;
   @Unique
   private static class_332 gui;

   @Inject(
      at = {@At("HEAD")},
      method = {"render"}
   )
   private void onRender(class_332 graphics, int mouseX, int mouseY, CallbackInfo ci) {
      gui = graphics;
   }

   @ModifyArg(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)I"
      ),
      index = 2
   )
   private int voidTextDraw(class_327 font, String text, int x, int y, int color) {
      if (this.figuraList && gui != null) {
         class_2561 emoji = Emojis.applyEmojis(class_2561.method_43470(text));
         if (emoji.getString().equals(text)) {
            return x;
         } else {
            gui.method_27535(font, emoji, x + 4 - font.method_27525(emoji) / 2, y, color);
            return x + 8 + font.method_1727(" ");
         }
      } else {
         return x;
      }
   }

   @Intrinsic
   @Override
   public void figura$setFiguraList(boolean bool) {
      this.figuraList = bool;
      if (bool) {
         this.field_2771.method_35782(this.field_2771.method_3319() + 8 + class_310.method_1551().field_1772.method_1727(" "));
      }
   }
}
