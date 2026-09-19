package org.figuramc.figura.mixin;

import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1937;
import net.minecraft.class_5321;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.lua.api.entity.EntityAPI;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_1309.class})
public abstract class LivingEntityMixin extends class_1297 {
   public LivingEntityMixin(class_1299<?> type, class_1937 world) {
      super(type, world);
   }

   @Inject(
      at = {@At("TAIL")},
      method = {"handleDamageEvent"}
   )
   private void handleDamageEvent(class_1282 source, CallbackInfo ci) {
      Avatar avatar = AvatarManager.getAvatar(this);
      if (avatar != null) {
         avatar.damageEvent(
            ((class_5321)source.method_48793().method_40230().get()).method_29177().toString(),
            EntityAPI.wrap(source.method_5529()),
            EntityAPI.wrap(source.method_5526()),
            source.method_5510() != null ? FiguraVec3.fromVec3(source.method_5510()) : null
         );
      }
   }
}
