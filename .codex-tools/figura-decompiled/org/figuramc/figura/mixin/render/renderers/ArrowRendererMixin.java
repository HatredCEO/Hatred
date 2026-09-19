package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_1297;
import net.minecraft.class_1665;
import net.minecraft.class_1676;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_876;
import net.minecraft.class_897;
import net.minecraft.class_9999;
import net.minecraft.class_5617.class_5618;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.FiguraEntityRenderStateExtension;
import org.figuramc.figura.ducks.FiguraProjectileRenderStateExtension;
import org.figuramc.figura.lua.api.entity.EntityAPI;
import org.figuramc.figura.permissions.Permissions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_876.class})
public abstract class ArrowRendererMixin<T extends class_1665, S extends class_9999> extends class_897<T, S> {
   protected ArrowRendererMixin(class_5618 ctx) {
      super(ctx);
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ArrowModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"
      )},
      method = {"render(Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      cancellable = true
   )
   private void render(S arrowRenderState, class_4587 poseStack, class_4597 multiBufferSource, int light, CallbackInfo ci) {
      Integer id = ((FiguraEntityRenderStateExtension)arrowRenderState).figura$getEntityId();
      if (id != null) {
         class_1676 arrow = (class_1676)AvatarManager.ENTITY_CACHE.computeIfAbsent(id, id2 -> class_310.method_1551().field_1687.method_8469(id2));
         if (arrow != null) {
            float tickDelta = ((FiguraProjectileRenderStateExtension)arrowRenderState).figura$getTickDelta();
            class_1297 owner = arrow.method_24921();
            Avatar avatar = AvatarManager.getAvatar(owner);
            if (avatar != null && avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) != 0) {
               FiguraMod.pushProfiler("figura");
               FiguraMod.pushProfiler(avatar);
               FiguraMod.pushProfiler("arrowRender");
               FiguraMod.pushProfiler("event");
               boolean bool = avatar.arrowRenderEvent(tickDelta, EntityAPI.wrap(arrow));
               FiguraMod.popPushProfiler("render");
               if (bool || avatar.renderArrow(poseStack, multiBufferSource, tickDelta, light)) {
                  poseStack.method_22909();
                  ci.cancel();
               }

               FiguraMod.popProfiler(4);
            }
         }
      }
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"extractRenderState(Lnet/minecraft/world/entity/projectile/AbstractArrow;Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;F)V"}
   )
   void appendFiguraProperties(T abstractArrow, S arrowRenderState, float f, CallbackInfo ci) {
      ((FiguraProjectileRenderStateExtension)arrowRenderState).figura$setTickDelta(f);
   }
}
