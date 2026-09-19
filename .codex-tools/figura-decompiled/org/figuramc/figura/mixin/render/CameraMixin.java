package org.figuramc.figura.mixin.render;

import net.minecraft.class_1297;
import net.minecraft.class_1922;
import net.minecraft.class_4184;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.utils.RenderUtils;
import org.figuramc.figura.utils.ui.UIHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_4184.class})
public abstract class CameraMixin {
   @Shadow
   private float field_18717;
   @Shadow
   private float field_18718;
   @Unique
   private Avatar avatar;

   @Shadow
   protected abstract void method_19325(float var1, float var2);

   @Shadow
   protected abstract void method_19324(float var1, float var2, float var3);

   @Inject(
      method = {"setup"},
      at = {@At("HEAD")}
   )
   private void setupAvatarVar(class_1922 area, class_1297 focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
      this.avatar = AvatarManager.getAvatar(focusedEntity);
   }

   @Inject(
      method = {"setup"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;setRotation(FF)V",
         shift = Shift.AFTER
      ), @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;setRotation(FFF)V",
         shift = Shift.AFTER
      )},
      require = 1
   )
   private void setupRot(class_1922 area, class_1297 focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
      if (!RenderUtils.vanillaModelAndScript(this.avatar)) {
         this.avatar = null;
      } else {
         float x = this.field_18717;
         float y = this.field_18718;
         FiguraVec3 rot = this.avatar.luaRuntime.renderer.cameraRot;
         if (rot != null && rot.notNaN()) {
            x = (float)rot.x;
            y = (float)rot.y;
         }

         FiguraVec3 offset = this.avatar.luaRuntime.renderer.cameraOffsetRot;
         if (offset != null && offset.notNaN()) {
            x += (float)offset.x;
            y += (float)offset.y;
         }

         this.method_19325(y, x);
      }
   }

   @ModifyArg(
      method = {"setup"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"
      ),
      index = 0
   )
   private double setupPivotX(double originalX) {
      if (RenderUtils.vanillaModelAndScript(this.avatar)) {
         double x = originalX;
         FiguraVec3 piv = this.avatar.luaRuntime.renderer.cameraPivot;
         if (piv != null && piv.notNaN()) {
            x = piv.x;
         }

         FiguraVec3 offset = this.avatar.luaRuntime.renderer.cameraOffsetPivot;
         if (offset != null && offset.notNaN()) {
            x += offset.x;
         }

         return x;
      } else {
         return originalX;
      }
   }

   @ModifyArg(
      method = {"setup"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"
      ),
      index = 1
   )
   private double setupPivotY(double originalY) {
      if (RenderUtils.vanillaModelAndScript(this.avatar)) {
         double y = originalY;
         FiguraVec3 piv = this.avatar.luaRuntime.renderer.cameraPivot;
         if (piv != null && piv.notNaN()) {
            y = piv.y;
         }

         FiguraVec3 offset = this.avatar.luaRuntime.renderer.cameraOffsetPivot;
         if (offset != null && offset.notNaN()) {
            y += offset.y;
         }

         return y;
      } else {
         return originalY;
      }
   }

   @ModifyArg(
      method = {"setup"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"
      ),
      index = 2
   )
   private double setupPivotZ(double originalZ) {
      if (RenderUtils.vanillaModelAndScript(this.avatar)) {
         double z = originalZ;
         FiguraVec3 piv = this.avatar.luaRuntime.renderer.cameraPivot;
         if (piv != null && piv.notNaN()) {
            z = piv.z;
         }

         FiguraVec3 offset = this.avatar.luaRuntime.renderer.cameraOffsetPivot;
         if (offset != null && offset.notNaN()) {
            z += offset.z;
         }

         return z;
      } else {
         return originalZ;
      }
   }

   @Inject(
      method = {"setup"},
      at = {@At("RETURN")}
   )
   private void setupPos(class_1922 area, class_1297 focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
      if (RenderUtils.vanillaModelAndScript(this.avatar)) {
         FiguraVec3 pos = this.avatar.luaRuntime.renderer.cameraPos;
         if (pos != null && pos.notNaN()) {
            this.method_19324((float)(-pos.z), (float)pos.y, (float)(-pos.x));
         }

         this.avatar = null;
      }
   }

   @Inject(
      method = {"getXRot"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void getXRot(CallbackInfoReturnable<Float> cir) {
      if (UIHelper.paperdoll) {
         cir.setReturnValue(0.0F);
      }
   }

   @Inject(
      method = {"getYRot"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void getYRot(CallbackInfoReturnable<Float> cir) {
      if (UIHelper.paperdoll) {
         cir.setReturnValue(0.0F);
      }
   }
}
