package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_10442;
import net.minecraft.class_10444;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_811;
import org.figuramc.figura.ducks.FiguraItemStackRenderStateExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_10442.class})
public class ItemModelResolverMixin {
   @Inject(
      method = {"updateForTopItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/item/ItemModelResolver;appendItemLayers(Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V"
      )}
   )
   private void injectItemStack(
      class_10444 itemStackRenderState, class_1799 stack, class_811 itemDisplayContext, boolean bl, class_1937 world, class_1309 entity, int i, CallbackInfo ci
   ) {
      ((FiguraItemStackRenderStateExtension)itemStackRenderState).figura$setItemStack(stack);
   }
}
