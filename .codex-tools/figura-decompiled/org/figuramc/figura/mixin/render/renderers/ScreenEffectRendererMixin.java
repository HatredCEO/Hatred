package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_1058;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4603;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.utils.RenderUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_4603.class})
public class ScreenEffectRendererMixin {
   @Unique
   private static Avatar avatar;

   @Inject(
      method = {"renderFire"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void renderFire(class_4587 matrices, class_4597 vertexConsumers, CallbackInfo ci) {
      Avatar a = AvatarManager.getAvatar(class_310.method_1551().method_1560());
      if (RenderUtils.vanillaModelAndScript(a)) {
         if (!a.luaRuntime.renderer.renderFire) {
            ci.cancel();
         } else {
            avatar = a;
         }
      }
   }

   @ModifyVariable(
      method = {"renderFire"},
      at = @At("STORE"),
      ordinal = 0
   )
   private static class_1058 secondFireTexture(class_1058 sprite) {
      class_1058 s = RenderUtils.secondFireLayer(avatar);
      avatar = null;
      return s != null ? s : sprite;
   }
}
