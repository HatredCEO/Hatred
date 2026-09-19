package org.figuramc.figura.mixin.render.renderers;

import java.util.List;
import net.minecraft.class_10042;
import net.minecraft.class_10055;
import net.minecraft.class_10442;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_583;
import net.minecraft.class_811;
import net.minecraft.class_897;
import net.minecraft.class_922;
import net.minecraft.class_5617.class_5618;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.ducks.FiguraEntityRenderStateExtension;
import org.figuramc.figura.ducks.LivingEntityRendererAccessor;
import org.figuramc.figura.gui.PopupMenu;
import org.figuramc.figura.lua.api.vanilla_model.VanillaPart;
import org.figuramc.figura.math.matrix.FiguraMat4;
import org.figuramc.figura.model.rendering.PartFilterScheme;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.RenderUtils;
import org.figuramc.figura.utils.ui.UIHelper;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_922.class})
public abstract class LivingEntityRendererMixin<T extends class_1309, S extends class_10042, M extends class_583<S>>
   extends class_897<T, S>
   implements class_3883<S, M> {
   @Shadow
   @Final
   protected List<class_3887<S, M>> field_4738;
   @Shadow
   @Final
   protected class_10442 field_55298;
   @Unique
   private Avatar currentAvatar;
   @Unique
   private Matrix4f lastPose;

   protected LivingEntityRendererMixin(class_5618 context) {
      super(context);
   }

   @Shadow
   public static int method_23622(class_10042 arg, float whiteOverlayProgress) {
      return 0;
   }

   @Shadow
   protected abstract float method_23185(S var1);

   @Shadow
   protected abstract boolean method_4056(S var1);

   @Inject(
      at = {@At("HEAD")},
      method = {"render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"}
   )
   private void onRender(S livingEntityRenderState, class_4587 poseStack, class_4597 vertexConsumers, int i, CallbackInfo ci) {
      this.currentAvatar = AvatarManager.getAvatar(livingEntityRenderState);
      if (this.currentAvatar != null) {
         this.lastPose = poseStack.method_23760().method_23761();
      }
   }

   @ModifyArg(
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"
      ),
      method = {"render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      index = 3
   )
   private int customOverlay(int thing) {
      return LivingEntityRendererAccessor.overrideOverlay.orElse(thing);
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)V",
         shift = Shift.AFTER
      )},
      method = {"render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      cancellable = true
   )
   private void preRender(S livingEntityRenderState, class_4587 poseStack, class_4597 bufferSource, int light, CallbackInfo ci) {
      if (this.currentAvatar != null) {
         if (Avatar.firstPerson) {
            this.currentAvatar.updateMatrices((class_922<?, ?, ?>)this, poseStack);
            this.currentAvatar = null;
            this.lastPose = null;
            poseStack.method_22909();
            ci.cancel();
         } else {
            if (this.currentAvatar.luaRuntime != null) {
               VanillaPart part = this.currentAvatar.luaRuntime.vanilla_model.PLAYER;
               class_583<?> model = this.method_4038();
               part.save(model);
               if (this.currentAvatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) == 1) {
                  part.preTransform(model);
               }
            }

            boolean showBody = this.method_4056(livingEntityRenderState);
            boolean translucent = !showBody && !livingEntityRenderState.field_53461;
            boolean glowing = !showBody && livingEntityRenderState.field_53462;
            boolean invisible = !translucent && !showBody && !glowing;
            Integer id = livingEntityRenderState instanceof class_10055 playerRenderState
               ? playerRenderState.field_53528
               : ((FiguraEntityRenderStateExtension)livingEntityRenderState).figura$getEntityId();
            if (id != null) {
               class_1297 entity = class_310.method_1551().field_1687.method_8469(id);
               float tickDelta = ((FiguraEntityRenderStateExtension)livingEntityRenderState).figura$getTickDelta();
               PartFilterScheme filter = invisible ? PartFilterScheme.PIVOTS : PartFilterScheme.MODEL;
               int overlay = method_23622(livingEntityRenderState, this.method_23185(livingEntityRenderState));
               FiguraMod.pushProfiler("figura");
               FiguraMod.pushProfiler(this.currentAvatar);
               FiguraMod.pushProfiler("calculateMatrix");
               Matrix4f diff = new Matrix4f(this.lastPose).invert().mul(poseStack.method_23760().method_23761());
               FiguraMat4 poseMatrix = new FiguraMat4().set(diff);
               FiguraMod.popPushProfiler("renderEvent");
               this.currentAvatar.renderEvent(tickDelta, poseMatrix);
               FiguraMod.popPushProfiler("render");
               this.currentAvatar
                  .render(
                     entity,
                     livingEntityRenderState.field_53447,
                     tickDelta,
                     translucent ? 0.15F : 1.0F,
                     poseStack,
                     bufferSource,
                     light,
                     overlay,
                     (class_922<?, ?, ?>)this,
                     filter,
                     translucent,
                     glowing
                  );
               FiguraMod.popPushProfiler("postRenderEvent");
               this.currentAvatar.postRenderEvent(tickDelta, poseMatrix);
               FiguraMod.popProfiler(3);
               if (this.currentAvatar.luaRuntime != null && this.currentAvatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) == 1) {
                  this.currentAvatar.luaRuntime.vanilla_model.PLAYER.posTransform(this.method_4038());
               }
            }
         }
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"
      )},
      method = {"render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"}
   )
   private void endRender(S livingEntityRenderState, class_4587 matrices, class_4597 vertexConsumers, int i, CallbackInfo ci) {
      if (this.currentAvatar != null) {
         if (this.currentAvatar.luaRuntime != null) {
            this.currentAvatar.luaRuntime.vanilla_model.PLAYER.restore(this.method_4038());
         }

         this.currentAvatar = null;
         this.lastPose = null;
      }
   }

   @Inject(
      method = {"shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void shouldShowName(T livingEntity, double d, CallbackInfoReturnable<Boolean> cir) {
      if (UIHelper.paperdoll) {
         cir.setReturnValue(Configs.PREVIEW_NAMEPLATE.value);
      } else if (!class_310.method_1498() || livingEntity.method_5667().equals(PopupMenu.getEntityId())) {
         cir.setReturnValue(false);
      } else if (!AvatarManager.panic) {
         if (Configs.SELF_NAMEPLATE.value && livingEntity == class_310.method_1551().field_1724) {
            cir.setReturnValue(true);
         } else if (Configs.NAMEPLATE_RENDER.value == 2 || Configs.NAMEPLATE_RENDER.value == 1 && livingEntity != FiguraMod.extendedPickEntity) {
            cir.setReturnValue(false);
         }
      }
   }

   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;clear()V",
         ordinal = 0,
         shift = Shift.AFTER
      )}
   )
   private void shouldShowName(T entity, S livingEntityRenderState, float f, CallbackInfo ci) {
      this.field_55298.method_65597(livingEntityRenderState.field_53467, entity.method_6118(class_1304.field_6169), class_811.field_4316, false, entity);
   }

   @Inject(
      method = {"isEntityUpsideDown"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void isEntityUpsideDown(class_1309 entity, CallbackInfoReturnable<Boolean> cir) {
      Avatar avatar = AvatarManager.getAvatar(entity);
      if (RenderUtils.vanillaModelAndScript(avatar)) {
         Boolean upsideDown = avatar.luaRuntime.renderer.upsideDown;
         if (upsideDown != null) {
            cir.setReturnValue(upsideDown);
         }
      }
   }
}
