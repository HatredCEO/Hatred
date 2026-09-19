package org.figuramc.figura.mixin.gui;

import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_8519;
import org.figuramc.figura.FiguraMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_8519.class})
public class SplashRendererMixin {
   @Unique
   private static class_332 gui;

   @Inject(
      at = {@At("HEAD")},
      method = {"render"}
   )
   private void render(class_332 graphics, int i, class_327 textRenderer, int j, CallbackInfo ci) {
      gui = graphics;
   }

   @ModifyArg(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"
      )
   )
   private String getSplashWidth(String text) {
      return FiguraMod.splashText == null ? text : FiguraMod.splashText.getString();
   }

   @ModifyArg(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;drawCenteredString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V"
      )
   )
   private String drawSplashText(class_327 font, String text, int centerX, int y, int color) {
      if (FiguraMod.splashText != null && gui != null) {
         gui.method_27534(font, FiguraMod.splashText, centerX, y, color);
         return "";
      } else {
         return text;
      }
   }
}
