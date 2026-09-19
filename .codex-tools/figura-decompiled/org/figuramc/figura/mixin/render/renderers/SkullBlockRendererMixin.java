package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_1297;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_2350;
import net.minecraft.class_2631;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5598;
import net.minecraft.class_827;
import net.minecraft.class_836;
import net.minecraft.class_9296;
import net.minecraft.class_2484.class_2485;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.SkullBlockRendererAccessor;
import org.figuramc.figura.lua.api.entity.EntityAPI;
import org.figuramc.figura.lua.api.world.BlockStateAPI;
import org.figuramc.figura.lua.api.world.ItemStackAPI;
import org.figuramc.figura.permissions.Permissions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_836.class})
public abstract class SkullBlockRendererMixin implements class_827<class_2631> {
   @Unique
   private static Avatar avatar;
   @Unique
   private static class_2631 block;

   @Inject(
      at = {@At("HEAD")},
      method = {"renderSkull"},
      cancellable = true
   )
   private static void renderSkull(
      class_2350 direction,
      float yaw,
      float animationProgress,
      class_4587 stack,
      class_4597 bufferSource,
      int light,
      class_5598 model,
      class_1921 renderLayer,
      CallbackInfo ci
   ) {
      class_2631 localBlock = block;
      block = null;
      class_1799 localItem = SkullBlockRendererAccessor.getItem();
      SkullBlockRendererAccessor.setItem(null);
      class_1297 localEntity = SkullBlockRendererAccessor.getEntity();
      SkullBlockRendererAccessor.setEntity(null);
      SkullBlockRendererAccessor.SkullRenderMode localMode = SkullBlockRendererAccessor.getRenderMode();
      SkullBlockRendererAccessor.setRenderMode(SkullBlockRendererAccessor.SkullRenderMode.OTHER);
      Avatar localAvatar = avatar;
      avatar = null;
      if (localAvatar != null && localAvatar.permissions.get(Permissions.CUSTOM_SKULL) != 0) {
         FiguraMod.pushProfiler("figura");
         FiguraMod.pushProfiler(localAvatar);
         FiguraMod.pushProfiler("skullRender");
         BlockStateAPI b = localBlock == null ? null : new BlockStateAPI(localBlock.method_11010(), localBlock.method_11016());
         ItemStackAPI i = localItem != null ? ItemStackAPI.verify(localItem) : null;
         EntityAPI<?> e = localEntity != null ? EntityAPI.wrap(localEntity) : null;
         String m = localMode.name();
         FiguraMod.pushProfiler(localBlock != null ? localBlock.method_11016().toString() : String.valueOf(i));
         FiguraMod.pushProfiler("event");
         boolean bool = localAvatar.skullRenderEvent(class_310.method_1551().method_61966().method_60637(true), b, i, e, m);
         FiguraMod.popPushProfiler("render");
         if (bool || localAvatar.skullRender(stack, bufferSource, light, direction, yaw)) {
            ci.cancel();
         }

         FiguraMod.popProfiler(5);
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/blockentity/SkullBlockRenderer;renderSkull(Lnet/minecraft/core/Direction;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/SkullModelBase;Lnet/minecraft/client/renderer/RenderType;)V"
      )},
      method = {"render(Lnet/minecraft/world/level/block/entity/SkullBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V"}
   )
   public void render(class_2631 skullBlockEntity, float f, class_4587 poseStack, class_4597 multiBufferSource, int i, int j, CallbackInfo ci) {
      block = skullBlockEntity;
      SkullBlockRendererAccessor.setRenderMode(SkullBlockRendererAccessor.SkullRenderMode.BLOCK);
   }

   public boolean shouldRenderOffScreen(class_2631 blockEntity) {
      Avatar localAvatar = avatar;
      return localAvatar != null && localAvatar.permissions != null
         ? localAvatar.permissions.get(Permissions.OFFSCREEN_RENDERING) == 1
         : super.method_3563(blockEntity);
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"getRenderType(Lnet/minecraft/world/level/block/SkullBlock$Type;Lnet/minecraft/world/item/component/ResolvableProfile;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"}
   )
   private static void getRenderType(class_2485 type, class_9296 profile, class_2960 id, CallbackInfoReturnable<class_1921> cir) {
      avatar = profile != null && profile != null && profile.comp_2413() != null ? AvatarManager.getAvatarForPlayer(profile.comp_2413().getId()) : null;
   }
}
