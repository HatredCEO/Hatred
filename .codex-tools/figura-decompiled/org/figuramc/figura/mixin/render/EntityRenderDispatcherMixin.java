package org.figuramc.figura.mixin.render;

import net.minecraft.class_10017;
import net.minecraft.class_1058;
import net.minecraft.class_1297;
import net.minecraft.class_4184;
import net.minecraft.class_4538;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_7833;
import net.minecraft.class_897;
import net.minecraft.class_898;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.utils.RenderUtils;
import org.figuramc.figura.utils.ui.UIHelper;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_898.class})
public class EntityRenderDispatcherMixin {
   @Shadow
   public class_4184 field_4686;
   @Unique
   private Avatar avatar;

   @Inject(
      method = {"renderFlame"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void renderFlame(class_4587 matrices, class_4597 vertexConsumers, class_10017 entity, Quaternionf quaternionf, CallbackInfo ci) {
      Avatar a = AvatarManager.getAvatar(entity);
      if (RenderUtils.vanillaModelAndScript(a)) {
         if (!a.luaRuntime.renderer.renderFire) {
            ci.cancel();
         } else {
            this.avatar = a;
         }
      }
   }

   @ModifyVariable(
      method = {"renderFlame"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private Quaternionf renderFlameRot(Quaternionf f) {
      return UIHelper.paperdoll ? class_7833.field_40716.rotationDegrees(UIHelper.fireRot) : f;
   }

   @ModifyVariable(
      method = {"renderFlame"},
      at = @At("STORE"),
      ordinal = 0
   )
   private class_1058 firstFireTexture(class_1058 sprite) {
      class_1058 s = RenderUtils.firstFireLayer(this.avatar);
      return s != null ? s : sprite;
   }

   @ModifyVariable(
      method = {"renderFlame"},
      at = @At("STORE"),
      ordinal = 1
   )
   private class_1058 secondFireTexture(class_1058 sprite) {
      class_1058 s = RenderUtils.secondFireLayer(this.avatar);
      this.avatar = null;
      return s != null ? s : sprite;
   }

   @ModifyVariable(
      method = {"renderShadow"},
      at = @At("HEAD"),
      ordinal = 2,
      argsOnly = true
   )
   private static float modifyShadowSize(
      float h, class_4587 poseStack, class_4597 multiBufferSource, class_10017 entity, float f, float g, class_4538 levelReader
   ) {
      Avatar avatar = AvatarManager.getAvatar(entity);
      return RenderUtils.vanillaModelAndScript(avatar) && avatar.luaRuntime.renderer.shadowRadius != null ? avatar.luaRuntime.renderer.shadowRadius : h;
   }

   @Inject(
      method = {"render(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/EntityRenderer;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private <E extends class_1297, S extends class_10017> void render(
      E entity,
      double d,
      double e,
      double f,
      float g,
      class_4587 poseStack,
      class_4597 multiBufferSource,
      int light,
      class_897<? super E, S> entityRenderer,
      CallbackInfo ci
   ) {
      if (this.field_4686 == null) {
         ci.cancel();
      }

      class_1297 owner = entity.method_31483();
      if (owner != null) {
         Avatar avatar = AvatarManager.getAvatar(owner);
         if (RenderUtils.vanillaModelAndScript(avatar) && !avatar.luaRuntime.renderer.renderVehicle) {
            ci.cancel();
         }
      }
   }
}
