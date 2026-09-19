package org.figuramc.figura.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {class_1297.class},
   priority = 999
)
public class EntityMixin {
   @ModifyReturnValue(
      method = {"getEyePosition(F)Lnet/minecraft/world/phys/Vec3;"},
      at = {@At("RETURN")}
   )
   private class_243 getEyePosition(class_243 original) {
      return this.figura$offsetEyePos(original);
   }

   @Intrinsic
   private class_243 figura$offsetEyePos(class_243 original) {
      Avatar avatar = AvatarManager.getAvatar((class_1297)this);
      if (avatar != null && avatar.luaRuntime != null) {
         FiguraVec3 vec = avatar.luaRuntime.renderer.eyeOffset;
         return vec != null ? original.method_1019(vec.asVec3()) : original;
      } else {
         return original;
      }
   }
}
