package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_10073;
import net.minecraft.class_1297;
import net.minecraft.class_1676;
import net.minecraft.class_1685;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_897;
import net.minecraft.class_955;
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
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_955.class})
public abstract class TridentRendererMixin<T extends class_1685, S extends class_10073> extends class_897<T, S> {
   protected TridentRendererMixin(class_5618 ctx) {
      super(ctx);
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         shift = Shift.BEFORE,
         target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getFoilBuffer(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;ZZ)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
      )},
      method = {"render(Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      cancellable = true
   )
   private void render(class_10073 thrownTridentRenderState, class_4587 poseStack, class_4597 multiBufferSource, int light, CallbackInfo ci) {
      Integer id = ((FiguraEntityRenderStateExtension)thrownTridentRenderState).figura$getEntityId();
      if (id != null) {
         class_1676 trident = (class_1676)AvatarManager.ENTITY_CACHE.computeIfAbsent(id, id2 -> class_310.method_1551().field_1687.method_8469(id2));
         if (trident != null) {
            float tickDelta = ((FiguraProjectileRenderStateExtension)thrownTridentRenderState).figura$getTickDelta();
            class_1297 owner = trident.method_24921();
            if (owner != null) {
               Avatar avatar = AvatarManager.getAvatar(owner);
               if (avatar != null && avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) != 0) {
                  FiguraMod.pushProfiler("figura");
                  FiguraMod.pushProfiler(avatar);
                  FiguraMod.pushProfiler("tridentRender");
                  FiguraMod.pushProfiler("event");
                  boolean bool = avatar.tridentRenderEvent(tickDelta, EntityAPI.wrap(trident));
                  FiguraMod.popPushProfiler("render");
                  if (bool || avatar.renderTrident(poseStack, multiBufferSource, tickDelta, light)) {
                     poseStack.method_22909();
                     ci.cancel();
                  }

                  FiguraMod.popProfiler(4);
               }
            }
         }
      }
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"extractRenderState(Lnet/minecraft/world/entity/projectile/ThrownTrident;Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;F)V"}
   )
   void appendFiguraProperties(T trident, S tridentState, float f, CallbackInfo ci) {
      ((FiguraProjectileRenderStateExtension)tridentState).figura$setTickDelta(f);
   }
}
