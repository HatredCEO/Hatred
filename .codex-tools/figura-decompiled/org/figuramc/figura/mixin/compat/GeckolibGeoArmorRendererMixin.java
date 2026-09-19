package org.figuramc.figura.mixin.compat;

import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_4597;
import net.minecraft.class_572;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.GeckolibGeoArmorAccessor;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

@Pseudo
@Mixin(
   value = {GeoArmorRenderer.class},
   remap = false
)
public abstract class GeckolibGeoArmorRendererMixin implements GeckolibGeoArmorAccessor {
   @Unique
   private Avatar figura$avatar;

   @Inject(
      method = {"prepForRender"},
      at = {@At("HEAD")}
   )
   private void figura$prepAvatar(
      class_1297 entity,
      class_1799 stack,
      class_1304 slot,
      class_572<?> baseModel,
      class_4597 bufferSource,
      float partialTick,
      float netHeadYaw,
      float headPitch,
      CallbackInfo ci
   ) {
      if (entity != null) {
         this.figura$avatar = AvatarManager.getAvatar(entity);
      } else {
         this.figura$avatar = null;
      }
   }

   @Unique
   @Override
   public Avatar figura$getAvatar() {
      return this.figura$avatar;
   }

   @Accessor("entityRenderTranslations")
   @Override
   public abstract void figura$setEntityRenderTranslations(Matrix4f var1);

   @Accessor("modelRenderTranslations")
   @Override
   public abstract void figura$setModelRenderTranslations(Matrix4f var1);

   @Accessor("scaleWidth")
   @Override
   public abstract float figura$getScaleWidth();

   @Accessor("scaleHeight")
   @Override
   public abstract float figura$getScaleHeight();
}
