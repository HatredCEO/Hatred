package moonward.free.api.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import moonward.free.Moonward;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.api.events.impl.SprintEvent;
import moonward.free.modules.impl.misc.NoPush;
import moonward.free.modules.impl.movement.NoSlow;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerEntity.class})
public abstract class ClientPlayerEntityMixin extends AbstractClientPlayerEntity {
   @Final
   @Shadow
   protected MinecraftClient client;

   public ClientPlayerEntityMixin(ClientWorld world, GameProfile profile) {
      super(world, profile);
   }

   @Shadow
   protected abstract boolean canStartSprinting();

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   public void tick(CallbackInfo ci) {
      PlayerMotionEvent var2 = new PlayerMotionEvent();
      Moonward.instance.eventHandler.post(var2);
   }

   @Inject(
      method = {"pushOutOfBlocks"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void pushOutOfBlocks(double x, double z, CallbackInfo ci) {
      if (((NoPush)Moonward.instance.moduleManager.getList(NoPush.class)).isEnabled() && (Boolean)((NoPush)Moonward.instance.moduleManager.getList(NoPush.class)).booleanSetting2.getObject()) {
         ci.cancel();
      }

   }

   @ModifyExpressionValue(
      method = {"shouldStopSprinting"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"
)}
   )
   public boolean shouldStopSprinting(boolean original) {
      return ((NoSlow)Moonward.instance.moduleManager.getList(NoSlow.class)).isEnabled() ? false : original;
   }

   @Inject(
      method = {"tickMovement"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/network/ClientPlayerEntity;setSprinting(Z)V",
   ordinal = 1
)},
      cancellable = true
   )
   public void changeSprint(CallbackInfo ci) {
      boolean var2 = this.canStartSprinting();
      if ((!this.isTouchingWater() || this.isSubmergedInWater()) && var2) {
         SprintEvent var3 = new SprintEvent(this.client.options.sprintKey.isPressed());
         Moonward.instance.eventHandler.post(var3);
         this.setSprinting(var3.isFlag());
         ci.cancel();
      }

   }
}
