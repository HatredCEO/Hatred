package org.figuramc.figura.mixin.render.layers;

import net.minecraft.class_10051;
import net.minecraft.class_10055;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_584;
import net.minecraft.class_591;
import net.minecraft.class_7833;
import net.minecraft.class_930;
import net.minecraft.class_983;
import net.minecraft.class_1453.class_7989;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.model.ParentType;
import org.figuramc.figura.utils.RenderUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_983.class})
public abstract class ParrotOnShoulderLayerMixin<S extends class_10055> extends class_3887<S, class_591> {
   @Shadow
   @Final
   private class_584 field_17154;
   @Shadow
   @Final
   private class_10051 field_54026;

   public ParrotOnShoulderLayerMixin(class_3883<S, class_591> renderLayerParent) {
      super(renderLayerParent);
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"renderOnShoulder"},
      cancellable = true
   )
   private void render(
      class_4587 matrices,
      class_4597 vertexConsumers,
      int light,
      class_10055 playerRenderState,
      class_7989 variant,
      float yRot,
      float xRot,
      boolean leftShoulder,
      CallbackInfo ci
   ) {
      Avatar avatar = AvatarManager.getAvatar(playerRenderState);
      if (RenderUtils.vanillaModel(avatar)) {
         if (avatar.luaRuntime == null
            || (!leftShoulder || avatar.luaRuntime.vanilla_model.LEFT_PARROT.checkVisible())
               && (leftShoulder || avatar.luaRuntime.vanilla_model.RIGHT_PARROT.checkVisible())) {
            class_4588 vertexConsumer = vertexConsumers.getBuffer(this.field_17154.method_23500(class_930.method_47906(variant)));
            if (avatar.pivotPartRender(leftShoulder ? ParentType.LeftParrotPivot : ParentType.RightParrotPivot, stack -> {
               stack.method_22904(0.0, 24.0, 0.0);
               float s = 16.0F;
               stack.method_22905(s, s, s);
               stack.method_22907(class_7833.field_40714.rotationDegrees(180.0F));
               stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
               this.field_54026.field_53328 = playerRenderState.field_53328;
               this.field_54026.field_53450 = playerRenderState.field_53450;
               this.field_54026.field_53451 = playerRenderState.field_53451;
               this.field_54026.field_53447 = yRot;
               this.field_54026.field_53448 = xRot;
               this.field_17154.method_17112(this.field_54026);
               this.field_17154.method_60879(stack, vertexConsumer, light, class_4608.field_21444);
            })) {
               ci.cancel();
            }
         } else {
            ci.cancel();
         }
      }
   }
}
