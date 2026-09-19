package org.figuramc.figura.gui;

import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class FiguraGui {
   public static void onRender(class_332 guiGraphics, float tickDelta, CallbackInfo ci) {
      if (!AvatarManager.panic) {
         FiguraMod.pushProfiler("figura");
         FiguraMod.pushProfiler("popupMenu");
         PopupMenu.render(guiGraphics);
         FiguraMod.popProfiler();
         class_1297 entity = class_310.method_1551().method_1560();
         Avatar avatar = entity == null ? null : AvatarManager.getAvatar(entity);
         if (avatar != null) {
            avatar.hudRender(guiGraphics.method_51448(), class_310.method_1551().method_22940().method_23000(), entity, tickDelta);
            if (avatar.luaRuntime != null && !avatar.luaRuntime.renderer.renderHUD) {
               renderOverlays(guiGraphics);
               ci.cancel();
            }
         }

         FiguraMod.popProfiler();
      }
   }

   public static void renderOverlays(class_332 guiGraphics) {
      FiguraMod.pushProfiler("figura");
      FiguraMod.pushProfiler("paperdoll");
      PaperDoll.render(guiGraphics, false);
      FiguraMod.popPushProfiler("actionWheel");
      ActionWheel.render(guiGraphics);
      FiguraMod.popProfiler(2);
   }
}
