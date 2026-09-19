package org.figuramc.figura.mixin;

import net.minecraft.class_1937;
import net.minecraft.class_2663;
import net.minecraft.class_634;
import net.minecraft.class_638;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {class_634.class},
   priority = 999
)
public abstract class ClientPacketListenerMixin {
   @Shadow
   public abstract class_638 method_2890();

   @Inject(
      at = {@At("HEAD")},
      method = {"sendUnsignedCommand"},
      cancellable = true
   )
   private void sendUnsignedCommand(String command, CallbackInfoReturnable<Boolean> cir) {
      if (command.startsWith("figura")) {
         cir.setReturnValue(false);
      }
   }

   @Inject(
      method = {"handleEntityEvent"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/core/particles/ParticleTypes;TOTEM_OF_UNDYING:Lnet/minecraft/core/particles/SimpleParticleType;"
      )},
      cancellable = true
   )
   private void handleTotem(class_2663 packet, CallbackInfo ci) {
      class_1937 level = this.method_2890();
      Avatar avatar = AvatarManager.getAvatar(packet.method_11469(level));
      if (avatar != null && avatar.totemEvent()) {
         ci.cancel();
      }
   }
}
