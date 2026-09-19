package org.figuramc.figura.mixin.render.layers;

import net.minecraft.class_10055;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_742;
import net.minecraft.class_972;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.FiguraEntityRenderStateExtension;
import org.figuramc.figura.ducks.PlayerModelCapeAccessor;
import org.figuramc.figura.lua.api.vanilla_model.VanillaPart;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.RenderUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_972.class})
public abstract class CapeLayerMixin extends class_3887<class_10055, class_591> {
   @Shadow
   @Final
   private class_572<class_10055> field_53206;
   @Unique
   private Avatar avatar;

   public CapeLayerMixin(class_3883<class_10055, class_591> renderLayerParent) {
      super(renderLayerParent);
   }

   @Inject(
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/PlayerRenderState;FF)V"},
      at = {@At("HEAD")}
   )
   private void preRender(
      class_4587 poseStack, class_4597 multiBufferSource, int light, class_10055 playerRenderState, float headYaw, float headPitch, CallbackInfo ci
   ) {
      class_1799 itemStack = playerRenderState.field_53418;
      if (!playerRenderState.field_53333 && !itemStack.method_31574(class_1802.field_8833)) {
         this.avatar = AvatarManager.getAvatar(playerRenderState);
         if (this.avatar != null) {
            class_630 fakeCloak = ((PlayerModelCapeAccessor)this.field_53206).figura$getFakeCloak();
            class_630 realCloak = ((PlayerModelCapeAccessor)this.field_53206).figura$getCloak();
            fakeCloak.method_17138(realCloak);
            class_742 entity = (class_742)class_310.method_1551().field_1687.method_8469(playerRenderState.field_53528);
            float tickDelta = ((FiguraEntityRenderStateExtension)playerRenderState).figura$getTickDelta();
            double d = class_3532.method_16436(tickDelta, entity.field_7524, entity.field_7500)
               - class_3532.method_16436(tickDelta, entity.field_6014, entity.method_23317());
            double e = class_3532.method_16436(tickDelta, entity.field_7502, entity.field_7521)
               - class_3532.method_16436(tickDelta, entity.field_6036, entity.method_23318());
            double m = class_3532.method_16436(tickDelta, entity.field_7522, entity.field_7499)
               - class_3532.method_16436(tickDelta, entity.field_5969, entity.method_23321());
            float n = class_3532.method_17821(tickDelta, entity.field_6220, entity.field_6283);
            n = (float)Math.toRadians(n);
            double o = class_3532.method_15374(n);
            double p = -class_3532.method_15362(n);
            float q = (float)e * 10.0F;
            q = class_3532.method_15363(q, -6.0F, 32.0F);
            float r = (float)(d * o + m * p) * 100.0F;
            r = class_3532.method_15363(r, 0.0F, 150.0F);
            float s = (float)(d * p - m * o) * 100.0F;
            s = class_3532.method_15363(s, -20.0F, 20.0F);
            r = Math.max(r, 0.0F);
            float t = class_3532.method_16439(tickDelta, entity.field_7505, entity.field_7483);
            q += class_3532.method_15374(class_3532.method_16439(tickDelta, entity.field_53038, entity.field_53039) * 6.0F) * 32.0F * t;
            if (itemStack.method_7960() || this.avatar.luaRuntime != null && !this.avatar.luaRuntime.vanilla_model.CHESTPLATE_BODY.checkVisible()) {
               if (entity.method_18276()) {
                  q += 25.0F;
                  fakeCloak.field_3656 = 2.25F;
                  fakeCloak.field_3655 = -0.25F;
               } else {
                  fakeCloak.field_3656 = 0.0F;
                  fakeCloak.field_3655 = 0.0F;
               }
            } else if (entity.method_18276()) {
               q += 25.0F;
               fakeCloak.field_3656 = 0.85F;
               fakeCloak.field_3655 = 0.15F;
            } else {
               fakeCloak.field_3656 = -1.0F;
               fakeCloak.field_3655 = 1.0F;
            }

            fakeCloak.method_33425((float)Math.toRadians(6.0F + r / 2.0F + q), (float)(-Math.toRadians(s / 2.0F)), (float)Math.toRadians(s / 2.0F));
            if (this.avatar.luaRuntime != null) {
               VanillaPart part = this.avatar.luaRuntime.vanilla_model.CAPE;
               part.save(this.field_53206);
               if (this.avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) == 1) {
                  part.preTransform(this.field_53206);
               }
            }

            this.avatar.capeRender(entity, multiBufferSource, poseStack, light, tickDelta, fakeCloak);
            if (RenderUtils.vanillaModelAndScript(this.avatar)) {
               this.avatar.luaRuntime.vanilla_model.CAPE.posTransform(this.field_53206);
            }
         }
      }
   }

   @Inject(
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/PlayerRenderState;FF)V"},
      at = {@At("RETURN")}
   )
   private void postRender(class_4587 matrices, class_4597 vertexConsumers, int i, class_10055 playerRenderState, float f, float g, CallbackInfo ci) {
      if (this.avatar != null) {
         if (this.avatar.luaRuntime != null) {
            this.avatar.luaRuntime.vanilla_model.CAPE.restore(this.field_53206);
         }

         this.avatar = null;
      }
   }
}
