package org.figuramc.figura.mixin.fabric;

import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.gui.ActionWheel;
import org.figuramc.figura.gui.FiguraGui;
import org.figuramc.figura.lua.api.RendererAPI;
import org.figuramc.figura.math.vector.FiguraVec2;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_329.class})
public class GuiMixin {
   @Shadow
   @Final
   private class_310 field_2035;
   @Unique
   private FiguraVec2 crosshairOffset;

   @Inject(
      at = {@At("HEAD")},
      method = {"render"},
      cancellable = true
   )
   private void onRender(class_332 guiGraphics, class_9779 deltaTracker, CallbackInfo ci) {
      FiguraGui.onRender(guiGraphics, deltaTracker.method_60637(false), ci);
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"render"}
   )
   private void afterRender(class_332 guiGraphics, class_9779 deltaTracker, CallbackInfo ci) {
      if (!AvatarManager.panic) {
         FiguraGui.renderOverlays(guiGraphics);
      }
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"renderCrosshair"},
      cancellable = true
   )
   private void renderCrosshair(class_332 guiGraphics, class_9779 deltaTracker, CallbackInfo ci) {
      this.crosshairOffset = null;
      if (ActionWheel.isEnabled()) {
         ci.cancel();
      } else {
         class_1297 entity = this.field_2035.method_1560();
         Avatar avatar;
         if (entity != null && (avatar = AvatarManager.getAvatar(entity)) != null && avatar.luaRuntime != null) {
            RendererAPI renderer = avatar.luaRuntime.renderer;
            if (!renderer.renderCrosshair) {
               ci.cancel();
            } else {
               this.crosshairOffset = renderer.crosshairOffset;
            }
         }
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIII)V"
      )},
      method = {"renderCrosshair"}
   )
   private void blitRenderCrosshair(class_332 guiGraphics, class_9779 deltaTracker, CallbackInfo ci) {
      if (this.crosshairOffset != null) {
         guiGraphics.method_51448().method_22903();
         guiGraphics.method_51448().method_22904(this.crosshairOffset.x, this.crosshairOffset.y, 0.0);
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIII)V",
         shift = Shift.AFTER
      )},
      method = {"renderCrosshair"}
   )
   private void afterBlitRenderCrosshair(class_332 guiGraphics, class_9779 deltaTracker, CallbackInfo ci) {
      if (this.crosshairOffset != null) {
         guiGraphics.method_51448().method_22909();
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V"
      )},
      method = {"renderCrosshair"}
   )
   private void blitRenderCrosshairSliced(class_332 guiGraphics, class_9779 deltaTracker, CallbackInfo ci) {
      if (this.crosshairOffset != null) {
         guiGraphics.method_51448().method_22903();
         guiGraphics.method_51448().method_22904(this.crosshairOffset.x, this.crosshairOffset.y, 0.0);
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V",
         shift = Shift.AFTER
      )},
      method = {"renderCrosshair"}
   )
   private void afterBlitRenderCrosshairSliced(class_332 guiGraphics, class_9779 deltaTracker, CallbackInfo ci) {
      if (this.crosshairOffset != null) {
         guiGraphics.method_51448().method_22909();
      }
   }
}
