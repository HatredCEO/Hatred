package org.figuramc.figura.mixin;

import java.util.UUID;
import net.minecraft.class_5520;
import net.minecraft.class_640;
import org.figuramc.figura.avatar.AvatarManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_5520.class})
public class PlayerSocialManagerMixin {
   @Inject(
      method = {"addPlayer"},
      at = {@At("HEAD")}
   )
   private void onPlayerJoin(class_640 player, CallbackInfo ci) {
      UUID id = player.method_2966().getId();
      AvatarManager.clearAvatars(id);
   }
}
