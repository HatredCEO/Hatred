package org.figuramc.figura.mixin.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_1792;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_7833;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.ducks.GeckolibGeoArmorAccessor;
import org.figuramc.figura.lua.api.vanilla_model.VanillaPart;
import org.figuramc.figura.model.ParentType;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.RenderUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

@Pseudo
@Mixin(
   value = {GeoRenderer.class},
   remap = false
)
public interface GeckolibGeoRendererMixin<T extends GeoAnimatable> {
   @Shadow
   void renderRecursively(
      class_4587 var1,
      GeoAnimatable var2,
      GeoBone var3,
      class_1921 var4,
      class_4597 var5,
      class_4588 var6,
      boolean var7,
      float var8,
      int var9,
      int var10,
      int var11
   );

   @Shadow
   class_2960 getTextureLocation(T var1);

   @Overwrite
   default void actuallyRender(
      class_4587 poseStack,
      T animatable,
      BakedGeoModel model,
      class_1921 renderType,
      class_4597 bufferSource,
      class_4588 buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int color
   ) {
      if (buffer == null) {
         if (renderType == null) {
            return;
         }

         buffer = bufferSource.getBuffer(renderType);
      }

      RenderSystem.setShaderTexture(0, this.getTextureLocation(animatable));
      CallbackInfo callbackInfo = new CallbackInfo("figura$renderPivots", true);
      this.figura$renderPivots(
         poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, color, callbackInfo
      );
      if (!callbackInfo.isCancelled()) {
         for (GeoBone group : model.topLevelBones()) {
            this.renderRecursively(poseStack, animatable, group, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, color);
         }
      }
   }

   @Unique
   default void figura$renderPivots(
      class_4587 poseStack,
      GeoAnimatable geoAnimatable,
      BakedGeoModel bakedGeoModel,
      class_1921 renderType,
      class_4597 multiBufferSource,
      class_4588 vertexConsumer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int color,
      CallbackInfo ci
   ) {
      boolean allFailed = true;
      if (this instanceof GeoArmorRenderer && ((GeckolibGeoArmorAccessor)this).figura$getAvatar() != null) {
         GeoArmorRenderer armorRenderer = (GeoArmorRenderer)this;
         if (armorRenderer.getCurrentSlot() == null) {
            return;
         }

         Avatar avatar = ((GeckolibGeoArmorAccessor)armorRenderer).figura$getAvatar();
         if (avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) < 1) {
            return;
         }

         GeoModel<?> model = armorRenderer.getGeoModel();
         switch (armorRenderer.getCurrentSlot()) {
            case field_6169:
               allFailed = this.figura$renderPivot(
                  armorRenderer,
                  avatar,
                  ParentType.HelmetPivot,
                  geoAnimatable,
                  armorRenderer.getHeadBone(model),
                  renderType,
                  multiBufferSource,
                  vertexConsumer,
                  isReRender,
                  partialTick,
                  packedLight,
                  packedOverlay,
                  color
               );
               if (allFailed) {
                  this.renderRecursively(
                     poseStack,
                     geoAnimatable,
                     armorRenderer.getHeadBone(model),
                     renderType,
                     multiBufferSource,
                     vertexConsumer,
                     isReRender,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     color
                  );
               }
               break;
            case field_6174:
               allFailed = this.figura$renderPivot(
                  armorRenderer,
                  avatar,
                  ParentType.ChestplatePivot,
                  geoAnimatable,
                  armorRenderer.getBodyBone(model),
                  renderType,
                  multiBufferSource,
                  vertexConsumer,
                  isReRender,
                  partialTick,
                  packedLight,
                  packedOverlay,
                  color
               );
               if (allFailed) {
                  this.renderRecursively(
                     poseStack,
                     geoAnimatable,
                     armorRenderer.getBodyBone(model),
                     renderType,
                     multiBufferSource,
                     vertexConsumer,
                     isReRender,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     color
                  );
               }

               allFailed = this.figura$renderPivot(
                  armorRenderer,
                  avatar,
                  ParentType.LeftShoulderPivot,
                  geoAnimatable,
                  armorRenderer.getLeftArmBone(model),
                  renderType,
                  multiBufferSource,
                  vertexConsumer,
                  isReRender,
                  partialTick,
                  packedLight,
                  packedOverlay,
                  color
               );
               if (allFailed) {
                  this.renderRecursively(
                     poseStack,
                     geoAnimatable,
                     armorRenderer.getLeftArmBone(model),
                     renderType,
                     multiBufferSource,
                     vertexConsumer,
                     isReRender,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     color
                  );
               }

               allFailed = this.figura$renderPivot(
                  armorRenderer,
                  avatar,
                  ParentType.RightShoulderPivot,
                  geoAnimatable,
                  armorRenderer.getRightArmBone(model),
                  renderType,
                  multiBufferSource,
                  vertexConsumer,
                  isReRender,
                  partialTick,
                  packedLight,
                  packedOverlay,
                  color
               );
               if (allFailed) {
                  this.renderRecursively(
                     poseStack,
                     geoAnimatable,
                     armorRenderer.getRightArmBone(model),
                     renderType,
                     multiBufferSource,
                     vertexConsumer,
                     isReRender,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     color
                  );
               }
               break;
            case field_6172:
               allFailed = this.figura$renderPivot(
                  armorRenderer,
                  avatar,
                  ParentType.LeftLeggingPivot,
                  geoAnimatable,
                  armorRenderer.getLeftLegBone(model),
                  renderType,
                  multiBufferSource,
                  vertexConsumer,
                  isReRender,
                  partialTick,
                  packedLight,
                  packedOverlay,
                  color
               );
               if (allFailed) {
                  this.renderRecursively(
                     poseStack,
                     geoAnimatable,
                     armorRenderer.getLeftLegBone(model),
                     renderType,
                     multiBufferSource,
                     vertexConsumer,
                     isReRender,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     color
                  );
               }

               this.figura$renderPivot(
                  armorRenderer,
                  avatar,
                  ParentType.RightLeggingPivot,
                  geoAnimatable,
                  armorRenderer.getRightLegBone(model),
                  renderType,
                  multiBufferSource,
                  vertexConsumer,
                  isReRender,
                  partialTick,
                  packedLight,
                  packedOverlay,
                  color
               );
               if (allFailed) {
                  this.renderRecursively(
                     poseStack,
                     geoAnimatable,
                     armorRenderer.getRightLegBone(model),
                     renderType,
                     multiBufferSource,
                     vertexConsumer,
                     isReRender,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     color
                  );
               }
               break;
            case field_6166:
               allFailed = this.figura$renderPivot(
                  armorRenderer,
                  avatar,
                  ParentType.LeftBootPivot,
                  geoAnimatable,
                  armorRenderer.getLeftBootBone(model),
                  renderType,
                  multiBufferSource,
                  vertexConsumer,
                  isReRender,
                  partialTick,
                  packedLight,
                  packedOverlay,
                  color
               );
               if (allFailed) {
                  this.renderRecursively(
                     poseStack,
                     geoAnimatable,
                     armorRenderer.getLeftBootBone(model),
                     renderType,
                     multiBufferSource,
                     vertexConsumer,
                     isReRender,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     color
                  );
               }

               allFailed = this.figura$renderPivot(
                  armorRenderer,
                  avatar,
                  ParentType.RightBootPivot,
                  geoAnimatable,
                  armorRenderer.getRightBootBone(model),
                  renderType,
                  multiBufferSource,
                  vertexConsumer,
                  isReRender,
                  partialTick,
                  packedLight,
                  packedOverlay,
                  color
               );
               if (allFailed) {
                  this.renderRecursively(
                     poseStack,
                     geoAnimatable,
                     armorRenderer.getRightBootBone(model),
                     renderType,
                     multiBufferSource,
                     vertexConsumer,
                     isReRender,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     color
                  );
               }
         }

         ci.cancel();
      }
   }

   @Unique
   default boolean figura$renderPivot(
      GeoArmorRenderer armorRenderer,
      Avatar avatar,
      ParentType parentType,
      GeoAnimatable geoAnimatable,
      GeoBone geoBone,
      class_1921 renderType,
      class_4597 multiBufferSource,
      class_4588 vertexConsumer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      int color
   ) {
      if (geoBone == null) {
         return true;
      } else {
         int armorEditPermission = avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT);
         VanillaPart part = RenderUtils.pivotToPart(avatar, parentType);
         if (armorEditPermission == 1 && part != null && !part.checkVisible()) {
            return false;
         } else {
            return armorEditPermission != 1
               ? true
               : !avatar.pivotPartRender(
                  parentType,
                  stack -> {
                     geoBone.setRotX(0.0F);
                     geoBone.setRotY(0.0F);
                     geoBone.setRotZ(0.0F);
                     stack.method_22903();
                     this.figura$prepareArmorRender(stack);
                     this.figura$transformBasedOnType(geoBone, stack, parentType);
                     ((GeckolibGeoArmorAccessor)armorRenderer).figura$setEntityRenderTranslations(stack.method_23760().method_23761());
                     stack.method_22903();
                     BakedGeoModel model = armorRenderer.getGeoModel()
                        .getBakedModel(armorRenderer.getGeoModel().getModelResource(geoAnimatable, armorRenderer));
                     armorRenderer.scaleModelForBaby(stack, (class_1792)geoAnimatable, partialTick, isReRender);
                     armorRenderer.scaleModelForRender(
                        ((GeckolibGeoArmorAccessor)armorRenderer).figura$getScaleWidth(),
                        ((GeckolibGeoArmorAccessor)armorRenderer).figura$getScaleHeight(),
                        stack,
                        geoAnimatable,
                        model,
                        isReRender,
                        partialTick,
                        packedLight,
                        packedOverlay
                     );
                     stack.method_46416(0.0F, 1.5F, 0.0F);
                     stack.method_22905(-1.0F, -1.0F, 1.0F);
                     ((GeckolibGeoArmorAccessor)armorRenderer).figura$setModelRenderTranslations(stack.method_23760().method_23761());
                     this.renderRecursively(
                        stack,
                        geoAnimatable,
                        geoBone,
                        renderType,
                        multiBufferSource,
                        vertexConsumer,
                        isReRender,
                        partialTick,
                        packedLight,
                        packedOverlay,
                        color
                     );
                     stack.method_22909();
                     stack.method_22909();
                  }
               );
         }
      }
   }

   @Unique
   default void figura$transformBasedOnType(GeoBone bone, class_4587 poseStack, ParentType parentType) {
      if (parentType == ParentType.LeftShoulderPivot) {
         bone.setPosY(0.0F);
         bone.setPosZ(0.0F);
         bone.setPosX(0.0F);
         poseStack.method_46416(-0.375F, 0.0F, 0.0F);
      } else if (parentType == ParentType.RightShoulderPivot) {
         bone.setPosY(0.0F);
         bone.setPosZ(0.0F);
         bone.setPosX(0.0F);
         poseStack.method_46416(0.375F, 0.0F, 0.0F);
      } else if (parentType == ParentType.LeggingsPivot) {
         poseStack.method_46416(0.0F, -0.75F, 0.0F);
      } else if (parentType == ParentType.LeftLeggingPivot) {
         poseStack.method_46416(-0.125F, -0.75F, 0.0F);
      } else if (parentType == ParentType.RightLeggingPivot) {
         poseStack.method_46416(0.125F, -0.75F, 0.0F);
      } else if (parentType == ParentType.LeftBootPivot) {
         poseStack.method_46416(-0.125F, -1.5F, 0.0F);
      } else if (parentType == ParentType.RightBootPivot) {
         poseStack.method_46416(0.125F, -1.5F, 0.0F);
      }
   }

   @Unique
   default void figura$prepareArmorRender(class_4587 stack) {
      stack.method_22905(16.0F, 16.0F, 16.0F);
      stack.method_22907(class_7833.field_40714.rotationDegrees(180.0F));
      stack.method_22907(class_7833.field_40716.rotationDegrees(180.0F));
   }
}
