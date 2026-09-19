package org.figuramc.figura.mixin.fabric;

import java.util.List;
import java.util.Optional;
import net.minecraft.class_10034;
import net.minecraft.class_10055;
import net.minecraft.class_10192;
import net.minecraft.class_10197;
import net.minecraft.class_10394;
import net.minecraft.class_1058;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1738;
import net.minecraft.class_1799;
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
import net.minecraft.class_572;
import net.minecraft.class_630;
import net.minecraft.class_7833;
import net.minecraft.class_8053;
import net.minecraft.class_918;
import net.minecraft.class_9282;
import net.minecraft.class_9334;
import net.minecraft.class_970;
import net.minecraft.class_10186.class_10189;
import net.minecraft.class_10186.class_10190;
import net.minecraft.class_10197.class_10198;
import net.minecraft.class_10197.class_10199;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.compat.GeckoLibCompat;
import org.figuramc.figura.ducks.FiguraEntityRenderStateExtension;
import org.figuramc.figura.lua.api.vanilla_model.VanillaPart;
import org.figuramc.figura.mixin.render.layers.EquipmentLayerRendererAccessor;
import org.figuramc.figura.mixin.render.layers.HumanoidArmorLayerAccessor;
import org.figuramc.figura.model.ParentType;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.FiguraArmorPartRenderer;
import org.figuramc.figura.utils.RenderUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {class_970.class},
   priority = 900
)
public abstract class HumanoidArmorLayerMixinFabric<S extends class_10034, M extends class_572<S>, A extends class_572<S>>
   extends class_3887<S, M>
   implements HumanoidArmorLayerAccessor<S, M, A> {
   @Shadow
   @Final
   private A field_4830;
   @Shadow
   @Final
   private A field_4831;
   @Shadow
   @Final
   private class_10197 field_54183;
   @Unique
   private boolean figura$renderingVanillaArmor;
   @Unique
   private Avatar figura$avatar;

   @Shadow
   protected abstract void method_4169(class_4587 var1, class_4597 var2, class_1799 var3, class_1304 var4, int var5, A var6);

   @Shadow
   protected abstract A method_4172(S var1, class_1304 var2);

   public HumanoidArmorLayerMixinFabric(class_3883<S, M> context) {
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
         shift = Shift.AFTER,
         ordinal = 3,
         target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V"
      )},
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V"}
   )
   public void onRenderEnd(class_4587 poseStack, class_4597 multiBufferSource, int i, S humanoidRenderState, float f, float g, CallbackInfo ci) {
      if (this.figura$avatar != null) {
         this.figura$tryRenderArmorPart(
            class_1304.field_6169, this::figura$helmetRenderer, poseStack, humanoidRenderState, multiBufferSource, i, ParentType.HelmetPivot
         );
         this.figura$tryRenderArmorPart(
            class_1304.field_6174,
            this::figura$chestplateRenderer,
            poseStack,
            humanoidRenderState,
            multiBufferSource,
            i,
            ParentType.LeftShoulderPivot,
            ParentType.ChestplatePivot,
            ParentType.RightShoulderPivot
         );
         this.figura$tryRenderArmorPart(
            class_1304.field_6172,
            this::figura$leggingsRenderer,
            poseStack,
            humanoidRenderState,
            multiBufferSource,
            i,
            ParentType.LeftLeggingPivot,
            ParentType.RightLeggingPivot,
            ParentType.LeggingsPivot
         );
         this.figura$tryRenderArmorPart(
            class_1304.field_6166,
            this::figura$bootsRenderer,
            poseStack,
            humanoidRenderState,
            multiBufferSource,
            i,
            ParentType.LeftBootPivot,
            ParentType.RightBootPivot
         );
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;usesInnerModel(Lnet/minecraft/world/entity/EquipmentSlot;)Z"
      )},
      method = {"renderArmorPiece"}
   )
   public void onRenderArmorPiece(
      class_4587 matrices, class_4597 vertexConsumers, class_1799 stack, class_1304 equipmentSlot, int light, A humanoidModel, CallbackInfo ci
   ) {
      if (this.figura$avatar != null) {
         VanillaPart part = RenderUtils.partFromSlot(this.figura$avatar, equipmentSlot);
         if (part != null) {
            part.save(humanoidModel);
            part.preTransform(humanoidModel);
            part.posTransform(humanoidModel);
         }
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V",
         shift = Shift.AFTER
      )},
      method = {"renderArmorPiece"},
      cancellable = true
   )
   public void renderArmorPieceHijack(
      class_4587 matrices, class_4597 vertexConsumers, class_1799 stack, class_1304 armorSlot, int light, A model, CallbackInfo ci
   ) {
      if (this.figura$avatar != null) {
         if (!this.figura$renderingVanillaArmor) {
            ci.cancel();
         }
      }
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"renderArmorPiece"}
   )
   public void postRenderArmorPiece(
      class_4587 matrices, class_4597 vertexConsumers, class_1799 stack, class_1304 equipmentSlot, int light, A humanoidModel, CallbackInfo ci
   ) {
      if (this.figura$avatar != null) {
         VanillaPart part = RenderUtils.partFromSlot(this.figura$avatar, equipmentSlot);
         if (part != null) {
            part.restore(humanoidModel);
         }
      }
   }

   @Unique
   private void figura$tryRenderArmorPart(
      class_1304 slot,
      FiguraArmorPartRenderer<S, A> renderer,
      class_4587 vanillaPoseStack,
      S state,
      class_4597 vertexConsumers,
      int light,
      ParentType... parentTypes
   ) {
      if (slot != null) {
         Integer id = state instanceof class_10055 playerRenderState
            ? playerRenderState.field_53528
            : ((FiguraEntityRenderStateExtension)state).figura$getEntityId();
         if (id != null) {
            class_1799 itemStack = ((class_1309)class_310.method_1551().field_1687.method_8469(id)).method_6118(slot);
            if (itemStack.method_7909() instanceof class_1738 armorItem
               && armorItem.method_57347().method_57832(class_9334.field_54196)
               && ((class_10192)armorItem.method_57347().method_57829(class_9334.field_54196)).comp_3174() == slot) {
               A armorModel = this.method_4172(state, slot);
               armorModel.field_3391.field_3654 = 0.0F;
               armorModel.field_3392.field_3655 = 0.0F;
               armorModel.field_3397.field_3655 = 0.0F;
               armorModel.field_3392.field_3656 = 12.0F;
               armorModel.field_3397.field_3656 = 12.0F;
               armorModel.field_3398.field_3656 = 0.0F;
               armorModel.field_3391.field_3656 = 0.0F;
               armorModel.field_27433.field_3656 = 2.0F;
               armorModel.field_3401.field_3656 = 2.0F;
               armorModel.field_27433.field_3657 = 5.0F;
               armorModel.field_3401.field_3657 = -5.0F;
               armorModel.field_27433.field_3655 = 0.0F;
               armorModel.field_3401.field_3655 = 0.0F;
               boolean allFailed = true;
               VanillaPart mainPart = RenderUtils.partFromSlot(this.figura$avatar, slot);
               int armorEditPermission = this.figura$avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT);
               if (armorEditPermission == 1 && mainPart != null && !mainPart.checkVisible()) {
                  return;
               }

               if (!GeckoLibCompat.armorHasCustomModel(itemStack, slot, slot == class_1304.field_6172 ? class_10190.field_54126 : class_10190.field_54125)) {
                  for (ParentType parentType : parentTypes) {
                     VanillaPart part = RenderUtils.pivotToPart(this.figura$avatar, parentType);
                     if (armorEditPermission != 1 || part == null || part.checkVisible()) {
                        boolean renderedPivot = false;
                        if (armorEditPermission == 1) {
                           renderedPivot = this.figura$avatar.pivotPartRender(parentType, stack -> {
                              stack.method_22903();
                              this.figura$prepareArmorRender(stack);
                              renderer.renderArmorPart(stack, vertexConsumers, light, armorModel, itemStack, slot, parentType);
                              stack.method_22909();
                           });
                        }

                        if (renderedPivot) {
                           allFailed = false;
                        }
                     }
                  }
               }

               if (allFailed) {
                  this.figura$renderingVanillaArmor = true;
                  this.method_4169(vanillaPoseStack, vertexConsumers, itemStack, slot, light, armorModel);
                  this.figura$renderingVanillaArmor = false;
               }
            }
         }
      }
   }

   @Unique
   private void figura$prepareArmorRender(class_4587 stack) {
      stack.method_22905(16.0F, 16.0F, 16.0F);
      stack.method_22907(class_7833.field_40714.rotationDegrees(180.0F));
      stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
   }

   @Unique
   private void figura$helmetRenderer(
      class_4587 poseStack, class_4597 vertexConsumers, int light, A model, class_1799 itemStack, class_1304 armorSlot, ParentType parentType
   ) {
      if (parentType == ParentType.HelmetPivot) {
         this.figura$renderArmorPart(model.field_3398, poseStack, vertexConsumers, light, itemStack, armorSlot);
         this.figura$renderArmorPart(model.field_3394, poseStack, vertexConsumers, light, itemStack, armorSlot);
      }
   }

   @Unique
   private void figura$chestplateRenderer(
      class_4587 poseStack, class_4597 vertexConsumers, int light, A model, class_1799 itemStack, class_1304 armorSlot, ParentType parentType
   ) {
      if (parentType == ParentType.ChestplatePivot) {
         this.figura$renderArmorPart(model.field_3391, poseStack, vertexConsumers, light, itemStack, armorSlot);
      }

      if (parentType == ParentType.LeftShoulderPivot) {
         poseStack.method_22903();
         poseStack.method_46416(-0.375F, 0.0F, 0.0F);
         this.figura$renderArmorPart(model.field_27433, poseStack, vertexConsumers, light, itemStack, armorSlot);
         poseStack.method_22909();
      }

      if (parentType == ParentType.RightShoulderPivot) {
         poseStack.method_22903();
         poseStack.method_46416(0.375F, 0.0F, 0.0F);
         this.figura$renderArmorPart(model.field_3401, poseStack, vertexConsumers, light, itemStack, armorSlot);
         poseStack.method_22909();
      }
   }

   @Unique
   private void figura$leggingsRenderer(
      class_4587 poseStack, class_4597 vertexConsumers, int light, A model, class_1799 itemStack, class_1304 armorSlot, ParentType parentType
   ) {
      if (parentType == ParentType.LeggingsPivot) {
         poseStack.method_22903();
         poseStack.method_46416(0.0F, -0.75F, 0.0F);
         this.figura$renderArmorPart(model.field_3391, poseStack, vertexConsumers, light, itemStack, armorSlot);
         poseStack.method_22909();
      }

      if (parentType == ParentType.LeftLeggingPivot) {
         poseStack.method_22903();
         poseStack.method_46416(-0.125F, -0.75F, 0.0F);
         this.figura$renderArmorPart(model.field_3397, poseStack, vertexConsumers, light, itemStack, armorSlot);
         poseStack.method_22909();
      }

      if (parentType == ParentType.RightLeggingPivot) {
         poseStack.method_22903();
         poseStack.method_46416(0.125F, -0.75F, 0.0F);
         this.figura$renderArmorPart(model.field_3392, poseStack, vertexConsumers, light, itemStack, armorSlot);
         poseStack.method_22909();
      }
   }

   @Unique
   private void figura$bootsRenderer(
      class_4587 poseStack, class_4597 vertexConsumers, int light, A model, class_1799 itemStack, class_1304 armorSlot, ParentType parentType
   ) {
      if (parentType == ParentType.LeftBootPivot) {
         poseStack.method_22903();
         poseStack.method_46416(-0.125F, -1.5F, 0.0F);
         this.figura$renderArmorPart(model.field_3397, poseStack, vertexConsumers, light, itemStack, armorSlot);
         poseStack.method_22909();
      }

      if (parentType == ParentType.RightBootPivot) {
         poseStack.method_22903();
         poseStack.method_46416(0.125F, -1.5F, 0.0F);
         this.figura$renderArmorPart(model.field_3392, poseStack, vertexConsumers, light, itemStack, armorSlot);
         poseStack.method_22909();
      }
   }

   @Unique
   private void figura$renderArmorPart(
      class_630 modelPart, class_4587 poseStack, class_4597 vertexConsumers, int light, class_1799 itemStack, class_1304 armorSlot
   ) {
      boolean hasGlint = itemStack.method_7958();
      modelPart.field_3665 = true;
      modelPart.field_3654 = 0.0F;
      modelPart.field_3675 = 0.0F;
      modelPart.field_3674 = 0.0F;
      class_10190 layerType = this.usesInnerModel(armorSlot) ? class_10190.field_54126 : class_10190.field_54125;
      class_10192 equippable = (class_10192)itemStack.method_57824(class_9334.field_54196);
      if (equippable != null) {
         Optional<class_5321<class_10394>> location = equippable.comp_3176();
         if (!location.isEmpty()) {
            List<class_10189> list = ((EquipmentLayerRendererAccessor)this.field_54183)
               .figura$getAssetsManager()
               .method_64087(location.get())
               .method_63996(layerType);
            int i = itemStack.method_31573(class_3489.field_48803) ? class_9282.method_57470(itemStack, -6265536) : -1;

            for (class_10189 layer : list) {
               int k = EquipmentLayerRendererAccessor.getColorForLayer(layer, i);
               if (k != 0) {
                  class_2960 normalArmorResource = ((EquipmentLayerRendererAccessor)this.field_54183)
                     .layerTextureLookup()
                     .apply(new class_10198(layerType, layer));
                  class_4588 vertexConsumer = class_918.method_27952(vertexConsumers, class_1921.method_25448(normalArmorResource), hasGlint);
                  modelPart.method_22699(poseStack, vertexConsumer, light, class_4608.field_21444, k);
                  hasGlint = false;
               }
            }

            class_8053 trim = (class_8053)itemStack.method_57824(class_9334.field_49607);
            if (trim != null) {
               class_1058 textureAtlasSprite = ((EquipmentLayerRendererAccessor)this.field_54183)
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
