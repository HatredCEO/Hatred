package org.figuramc.figura.mixin;

import net.minecraft.class_10124;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_5819;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.lua.api.world.ItemStackAPI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_10124.class})
public class ConsumableMixin {
   @Inject(
      method = {"emitParticlesAndSounds"},
      at = {@At("HEAD")},
      cancellable = true
   )
   void triggerItemUseEvent(class_5819 random, class_1309 entity, class_1799 stack, int i, CallbackInfo ci) {
      Avatar avatar = AvatarManager.getAvatar(entity);
      if (avatar != null && avatar.useItemEvent(ItemStackAPI.verify(stack), stack.method_7976().name(), i)) {
         ci.cancel();
      }
   }
}
