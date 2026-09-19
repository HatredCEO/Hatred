package org.figuramc.figura.mixin.render;

import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4599;
import net.minecraft.class_4618;
import net.minecraft.class_757;
import net.minecraft.class_761;
import net.minecraft.class_898;
import net.minecraft.class_9779;
import net.minecraft.class_9848;
import net.minecraft.class_9922;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.math.vector.FiguraVec4;
import org.figuramc.figura.model.rendering.EntityRenderMode;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.RenderUtils;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_761.class})
public abstract class LevelRendererMixin {
   @Shadow
   @Final
   private class_898 field_4109;
   @Shadow
   @Final
   private class_4599 field_20951;
   @Shadow
   @Final
   private class_310 field_4088;

   @ModifyArg(
      method = {"renderEntities"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;renderEntity(Lnet/minecraft/world/entity/Entity;DDDFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"
      )
   )
   private class_1297 renderLevelRenderEntity(class_1297 entity) {
      Avatar avatar = AvatarManager.getAvatar(entity);
      if (avatar != null) {
         avatar.renderMode = EntityRenderMode.RENDER;
      }

      return entity;
   }

   @Inject(
      method = {"renderEntity"},
      at = {@At("HEAD")}
   )
   private void renderEntity(
      class_1297 entity, double cameraX, double cameraY, double cameraZ, float tickDelta, class_4587 matrices, class_4597 bufferSource, CallbackInfo ci
   ) {
      Avatar avatar = AvatarManager.getAvatar(entity);
      if (avatar != null) {
         if (bufferSource instanceof class_4618 outline && RenderUtils.vanillaModelAndScript(avatar) && avatar.luaRuntime.renderer.outlineColor != null) {
            int i = ColorUtils.rgbToInt(avatar.luaRuntime.renderer.outlineColor);
            outline.method_23286(i >> 16 & 0xFF, i >> 8 & 0xFF, i & 0xFF, 255);
         }

         FiguraMod.pushProfiler("figura");
         FiguraMod.pushProfiler(avatar);
         FiguraMod.pushProfiler("worldRender");
         avatar.worldRender(
            entity, cameraX, cameraY, cameraZ, matrices, bufferSource, this.field_4109.method_23839(entity, tickDelta), tickDelta, EntityRenderMode.WORLD
         );
         FiguraMod.popProfiler(3);
      }
   }

   @Inject(
      method = {"renderLevel"},
      at = {@At("HEAD")}
   )
   private void onRenderLevel(
      class_9922 resourceAllocator,
      class_9779 deltaTracker,
      boolean renderBlockOutline,
      class_4184 camera,
      class_757 gameRenderer,
      Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix,
      CallbackInfo ci
   ) {
      AvatarManager.executeAll("worldRender", avatar -> avatar.render(deltaTracker.method_60637(false)));
   }

   @Inject(
      method = {"renderLevel"},
      at = {@At("RETURN")}
   )
   private void afterRenderLevel(
      class_9922 resourceAllocator,
      class_9779 deltaTracker,
      boolean renderBlockOutline,
      class_4184 camera,
      class_757 gameRenderer,
      Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix,
      CallbackInfo ci
   ) {
      AvatarManager.executeAll("postWorldRender", avatar -> avatar.postWorldRenderEvent(deltaTracker.method_60637(false)));
   }

   @ModifyArg(
      method = {"renderHitOutline"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ShapeRenderer;renderShape(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/phys/shapes/VoxelShape;DDDI)V"
      ),
      index = 6
   )
   private int renderHitOutline(int colorInt) {
      Avatar avatar = AvatarManager.getAvatar(this.field_4088.method_1560());
      if (avatar != null && avatar.luaRuntime != null) {
         FiguraVec4 color = avatar.luaRuntime.renderer.blockOutlineColor;
         if (avatar.luaRuntime.renderer.blockOutlineColor != null) {
            return class_9848.method_61318((float)color.x, (float)color.y, (float)color.z, (float)color.w);
         }
      }

      return colorInt;
   }
}
