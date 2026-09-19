package org.figuramc.figura.mixin.render.layers.items;

import net.minecraft.class_10055;
import net.minecraft.class_10444;
import net.minecraft.class_1306;
import net.minecraft.class_3881;
import net.minecraft.class_3882;
import net.minecraft.class_3883;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_5697;
import net.minecraft.class_583;
import net.minecraft.class_804;
import net.minecraft.class_989;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.FiguraItemStackRenderStateExtension;
import org.figuramc.figura.lua.api.world.ItemStackAPI;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.model.ParentType;
import org.figuramc.figura.utils.RenderUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_5697.class})
public abstract class PlayerItemInHandLayerMixin<S extends class_10055, M extends class_583<S> & class_3881 & class_3882> extends class_989<S, M> {
   @Unique
   S figura$renderState;

   public PlayerItemInHandLayerMixin(class_3883<S, M> renderLayerParent) {
      super(renderLayerParent);
   }

   @Inject(
      method = {"renderArmWithItem(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At("HEAD")}
   )
   void captureState(
      S playerRenderState, class_10444 itemStackRenderState, class_1306 humanoidArm, class_4587 matrices, class_4597 vertexConsumers, int i, CallbackInfo ci
   ) {
      this.figura$renderState = playerRenderState;
   }

   @Inject(
      method = {"renderItemHeldToEye"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void adjustSpyglassVisibility(
      class_10444 itemStackRenderState, class_1306 humanoidArm, class_4587 matrices, class_4597 vertexConsumers, int light, CallbackInfo ci
   ) {
      if (!itemStackRenderState.method_65606()) {
         boolean left = humanoidArm == class_1306.field_6182;
         Avatar avatar = AvatarManager.getAvatar(this.figura$renderState);
         if (RenderUtils.renderArmItem(avatar, left, ci)) {
            if (avatar.pivotPartRender(
               left ? ParentType.LeftSpyglassPivot : ParentType.RightSpyglassPivot,
               stack -> {
                  float s = 10.0F;
                  stack.method_22905(s, s, s);
                  stack.method_46416(0.0F, 0.0F, 0.4375F);
                  class_804 transform = itemStackRenderState.method_65609();
                  if (!avatar.itemRenderEvent(
                     ItemStackAPI.verify(((FiguraItemStackRenderStateExtension)itemStackRenderState).figura$getItemStack()),
                     ((FiguraItemStackRenderStateExtension)itemStackRenderState).figura$getDisplayContext().name(),
                     FiguraVec3.fromVec3f(transform.field_4286),
                     FiguraVec3.of(transform.field_4287.z, transform.field_4287.y, transform.field_4287.x),
                     FiguraVec3.fromVec3f(transform.field_4285),
                     ((FiguraItemStackRenderStateExtension)itemStackRenderState).figura$isLeftHanded(),
                     stack,
                     vertexConsumers,
                     light,
                     class_4608.field_21444
                  )) {
                     itemStackRenderState.method_65604(stack, vertexConsumers, light, class_4608.field_21444);
                  }
               }
            )) {
               ci.cancel();
            }
         }
      }
   }
}
