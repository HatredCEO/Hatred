package org.figuramc.figura.mixin.render.layers.elytra;

import java.util.List;
import java.util.Optional;
import net.minecraft.class_10034;
import net.minecraft.class_10055;
import net.minecraft.class_10192;
import net.minecraft.class_10197;
import net.minecraft.class_10394;
import net.minecraft.class_1058;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3489;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_4722;
import net.minecraft.class_5321;
import net.minecraft.class_563;
import net.minecraft.class_583;
import net.minecraft.class_630;
import net.minecraft.class_7833;
import net.minecraft.class_8053;
import net.minecraft.class_918;
import net.minecraft.class_9282;
import net.minecraft.class_9334;
import net.minecraft.class_979;
import net.minecraft.class_10186.class_10189;
import net.minecraft.class_10186.class_10190;
import net.minecraft.class_10197.class_10198;
import net.minecraft.class_10197.class_10199;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.FiguraEntityRenderStateExtension;
import org.figuramc.figura.lua.api.vanilla_model.VanillaPart;
import org.figuramc.figura.mixin.render.layers.EquipmentLayerRendererAccessor;
import org.figuramc.figura.model.ParentType;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.PlatformUtils;
import org.figuramc.figura.utils.RenderUtils;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_979.class})
public abstract class ElytraLayerMixin<T extends class_1309, S extends class_10034, M extends class_583<S>> extends class_3887<S, M> {
   @Shadow
   @Final
   private class_563 field_4852;
   @Shadow
   @Final
   private class_10197 field_54185;
   @Unique
   private VanillaPart vanillaPart;
   @Unique
   private Avatar figura$avatar;
   @Unique
   private boolean renderedPivot;

   public ElytraLayerMixin(class_3883<S, M> context) {
      super(context);
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V"}
   )
   public void setAvatar(class_4587 matrices, class_4597 vertexConsumers, int i, S humanoidRenderState, float f, float g, CallbackInfo ci) {
      this.figura$avatar = AvatarManager.getAvatar(humanoidRenderState);
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ElytraModel;setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
         shift = Shift.AFTER
      )},
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V"}
   )
   public void onRender(class_4587 poseStack, class_4597 multiBufferSource, int light, S humanoidRenderState, float f, float g, CallbackInfo ci) {
      this.vanillaPart = null;
      if (this.figura$avatar != null) {
         if (this.figura$avatar.luaRuntime != null) {
            VanillaPart part = this.figura$avatar.luaRuntime.vanilla_model.ELYTRA;
            part.save(this.field_4852);
            if (this.figura$avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) == 1) {
               this.vanillaPart = part;
               this.vanillaPart.preTransform(this.field_4852);
            }
         }

         Integer id = humanoidRenderState instanceof class_10055 playerRenderState
            ? playerRenderState.field_53528
            : ((FiguraEntityRenderStateExtension)humanoidRenderState).figura$getEntityId();
         if (id != null) {
            this.figura$avatar
               .elytraRender(
                  class_310.method_1551().field_1687.method_8469(id),
                  multiBufferSource,
                  poseStack,
                  light,
                  ((FiguraEntityRenderStateExtension)humanoidRenderState).figura$getTickDelta(),
                  this.field_4852
               );
         }

         if (this.vanillaPart != null) {
            this.vanillaPart.posTransform(this.field_4852);
         }
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/resources/ResourceLocation;)V"
      )},
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V"},
      cancellable = true
   )
   public void cancelVanillaPart(class_4587 poseStack, class_4597 multiBufferSource, int light, S humanoidRenderState, float f, float g, CallbackInfo ci) {
      if (this.vanillaPart != null) {
         this.vanillaPart.restore(this.field_4852);
      }

      this.renderedPivot = true;
      this.renderElytraPivot(humanoidRenderState, poseStack, multiBufferSource, light);
      if (this.renderedPivot) {
         poseStack.method_22909();
         ci.cancel();
      }
   }

   public void renderElytraPivot(S state, class_4587 poseStack, class_4597 multiBufferSource, int light) {
      class_1799 itemStack = state.field_53418;
      if (itemStack.method_31574(class_1802.field_8833) || PlatformUtils.isModLoaded("origins")) {
         if (this.figura$avatar != null
            && this.figura$avatar.luaRuntime != null
            && this.figura$avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) == 1
            && this.figura$avatar.luaRuntime.vanilla_model.ELYTRA.checkVisible()) {
            this.field_4852.method_17079(state);
            class_2960 playerTexture = RenderUtils.getPlayerSkinTexture((class_979<?, ?>)this, state);
            VanillaPart part = RenderUtils.pivotToPart(this.figura$avatar, ParentType.LeftElytraPivot);
            if (part != null && part.checkVisible()) {
               boolean leftWing = this.figura$avatar.pivotPartRender(ParentType.LeftElytraPivot, stack -> {
                  stack.method_22903();
                  stack.method_22905(16.0F, 16.0F, 16.0F);
                  stack.method_22907(class_7833.field_40714.rotationDegrees(180.0F));
                  stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
                  stack.method_46416(0.0F, 0.0F, 0.125F);
                  this.figura$renderElytraPart(((ElytraModelAccessor)this.field_4852).getLeftWing(), stack, multiBufferSource, light, itemStack, playerTexture);
                  stack.method_22909();
               });
               if (!leftWing) {
                  this.figura$renderElytraPart(
                     ((ElytraModelAccessor)this.field_4852).getLeftWing(), poseStack, multiBufferSource, light, itemStack, playerTexture
                  );
               }
            }

            part = RenderUtils.pivotToPart(this.figura$avatar, ParentType.RightElytraPivot);
            if (part != null && part.checkVisible()) {
               boolean rightWing = this.figura$avatar
                  .pivotPartRender(
                     ParentType.RightElytraPivot,
                     stack -> {
                        stack.method_22903();
                        stack.method_22905(16.0F, 16.0F, 16.0F);
                        stack.method_22907(class_7833.field_40714.rotationDegrees(180.0F));
                        stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
                        stack.method_46416(0.0F, 0.0F, 0.125F);
                        this.figura$renderElytraPart(
                           ((ElytraModelAccessor)this.field_4852).getRightWing(), stack, multiBufferSource, light, itemStack, playerTexture
                        );
                        stack.method_22909();
                     }
                  );
               if (!rightWing) {
                  this.figura$renderElytraPart(
                     ((ElytraModelAccessor)this.field_4852).getRightWing(), poseStack, multiBufferSource, light, itemStack, playerTexture
                  );
               }
            }
         } else {
            this.renderedPivot = this.figura$avatar != null
               && this.figura$avatar.luaRuntime != null
               && this.figura$avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) == 1
               && !this.figura$avatar.luaRuntime.vanilla_model.ELYTRA.checkVisible();
         }
      }
   }

   @Unique
   private void figura$renderElytraPart(
      class_630 modelPart, class_4587 poseStack, class_4597 vertexConsumers, int light, class_1799 itemStack, @Nullable class_2960 playerLocation
   ) {
      boolean hasGlint = itemStack.method_7958();
      class_10190 layerType = class_10190.field_54127;
      class_10192 equippable = (class_10192)itemStack.method_57824(class_9334.field_54196);
      if (equippable != null) {
         Optional<class_5321<class_10394>> location = equippable.comp_3176();
         if (!location.isEmpty()) {
            List<class_10189> list = ((EquipmentLayerRendererAccessor)this.field_54185)
               .figura$getAssetsManager()
               .method_64087(location.get())
               .method_63996(layerType);
            int i = itemStack.method_31573(class_3489.field_48803) ? class_9282.method_57470(itemStack, -6265536) : -1;

            for (class_10189 layer : list) {
               int k = EquipmentLayerRendererAccessor.getColorForLayer(layer, i);
               if (k != 0) {
                  class_2960 normalArmorResource = layer.comp_3173() && playerLocation != null
                     ? playerLocation
                     : ((EquipmentLayerRendererAccessor)this.field_54185).layerTextureLookup().apply(new class_10198(layerType, layer));
                  class_4588 vertexConsumer = class_918.method_27952(vertexConsumers, class_1921.method_25448(normalArmorResource), hasGlint);
                  modelPart.method_22699(poseStack, vertexConsumer, light, class_4608.field_21444, k);
                  hasGlint = false;
               }
            }

            class_8053 trim = (class_8053)itemStack.method_57824(class_9334.field_49607);
            if (trim != null) {
               class_1058 textureAtlasSprite = ((EquipmentLayerRendererAccessor)this.field_54185)
                  .trimSpriteLookup()
                  .apply(new class_10199(trim, layerType, location.get()));
               class_4588 trimConsumer = textureAtlasSprite.method_24108(vertexConsumers.getBuffer(class_4722.method_48480(false)));
               modelPart.method_22699(poseStack, trimConsumer, light, class_4608.field_21444, -1);
            }

            if (hasGlint) {
               modelPart.method_22699(poseStack, vertexConsumers.getBuffer(class_1921.method_27949()), light, class_4608.field_21444, -1);
            }
         }
      }
   }
}
