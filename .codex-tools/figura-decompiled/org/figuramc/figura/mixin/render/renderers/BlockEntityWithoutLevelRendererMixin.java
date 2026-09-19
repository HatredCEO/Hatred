package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_10513;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_811;
import net.minecraft.class_9296;
import org.figuramc.figura.ducks.SkullBlockRendererAccessor;
import org.figuramc.figura.ducks.SkullSpecialRendererExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_10513.class})
public class BlockEntityWithoutLevelRendererMixin implements SkullSpecialRendererExtension {
   @Unique
   class_1799 figura$stack;

   @Inject(
      method = {"extractArgument(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/component/ResolvableProfile;"},
      at = {@At("HEAD")},
      require = 0
   )
   void saveTargetItem(class_1799 stack, CallbackInfoReturnable<class_9296> cir) {
      SkullBlockRendererAccessor.setItem(stack);
      this.figura$stack = stack;
   }

   @Inject(
      method = {"render(Lnet/minecraft/world/item/component/ResolvableProfile;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/blockentity/SkullBlockRenderer;renderSkull(Lnet/minecraft/core/Direction;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/SkullModelBase;Lnet/minecraft/client/renderer/RenderType;)V"
      )},
      require = 0
   )
   void setTargetItem(
      class_9296 resolvableProfile, class_811 itemDisplayContext, class_4587 matrices, class_4597 vertexConsumers, int i, int j, boolean bl, CallbackInfo ci
   ) {
      SkullBlockRendererAccessor.setItem(this.figura$stack);
   }

   @Override
   public class_1799 figura$getItemStack() {
      return this.figura$stack;
   }
}
