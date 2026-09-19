package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_10442;
import net.minecraft.class_10444;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5819;
import net.minecraft.class_804;
import net.minecraft.class_811;
import net.minecraft.class_918;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.FiguraItemRendererExtension;
import org.figuramc.figura.ducks.FiguraItemStackRenderStateExtension;
import org.figuramc.figura.lua.api.world.ItemStackAPI;
import org.figuramc.figura.lua.api.world.WorldAPI;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_918.class})
public abstract class ItemRendererMixin implements FiguraItemRendererExtension {
   @Shadow
   @Final
   private class_10442 field_55296;
   @Shadow
   @Final
   private class_10444 field_55297;

   @Inject(
      at = {@At("HEAD")},
      method = {"renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V"},
      cancellable = true
   )
   private void renderStatic(
      class_1309 livingEntity,
      class_1799 itemStack,
      class_811 itemDisplayContext,
      boolean leftHanded,
      class_4587 stack,
      class_4597 buffer,
      class_1937 world,
      int light,
      int overlay,
      int seed,
      CallbackInfo ci
   ) {
      if (livingEntity != null && !itemStack.method_7960()) {
         Avatar avatar = AvatarManager.getAvatar(livingEntity);
         if (avatar != null) {
            this.field_55296.method_65598(this.field_55297, itemStack, itemDisplayContext, leftHanded, world, livingEntity, seed);
            class_804 transform = this.field_55297.method_65609();
            if (avatar.itemRenderEvent(
               ItemStackAPI.verify(itemStack),
               itemDisplayContext.name(),
               FiguraVec3.fromVec3f(transform.field_4286),
               FiguraVec3.of(transform.field_4287.z, transform.field_4287.y, transform.field_4287.x),
               FiguraVec3.fromVec3f(transform.field_4285),
               leftHanded,
               stack,
               buffer,
               light,
               overlay
            )) {
               ci.cancel();
            }
         }
      }
   }

   @Unique
   @Override
   public int figura$getModelComplexity(class_1799 stack, class_5819 randomSource) {
      this.field_55296.method_65598(this.field_55297, stack, class_811.field_4315, false, WorldAPI.getCurrentWorld(), null, 1);
      return ((FiguraItemStackRenderStateExtension)this.field_55297).figura$getModel() != null
         ? ((FiguraItemStackRenderStateExtension)this.field_55297).figura$getModel().method_4707(null, null, randomSource).size()
         : 20;
   }
}
