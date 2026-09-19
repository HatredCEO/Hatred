package moonward.free.api.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import moonward.free.Moonward;
import moonward.free.api.events.impl.EntityPushEvent;
import moonward.free.api.events.impl.rotations.LookEvent;
import moonward.free.api.events.impl.rotations.VelocityRotationEvent;
import moonward.free.modules.impl.combat.Hitboxes;
import moonward.free.modules.impl.misc.FreeCamera;
import moonward.free.modules.impl.misc.NoPush;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public abstract class EntityMixin {
   @ModifyReturnValue(
      method = {"getBoundingBox"},
      at = {@At("RETURN")}
   )
   private Box getBoundingBox(Box original) {
      Entity var2 = (Entity)this;
      if (var2 instanceof PlayerEntity && var2 != MinecraftClient.getInstance().player) {
         Hitboxes var3 = (Hitboxes)Moonward.instance.moduleManager.getList(Hitboxes.class);
         return var3 != null && var3.isEnabled() ? original.expand((double)(Float)var3.sliderSetting.getObject()) : original;
      } else {
         return original;
      }
   }

   @Inject(
      method = {"pushAwayFrom"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void pushAwayFrom(CallbackInfo ci) {
      if (this == MinecraftClient.getInstance().player && ((NoPush)Moonward.instance.moduleManager.getList(NoPush.class)).isEnabled() && (Boolean)((NoPush)Moonward.instance.moduleManager.getList(NoPush.class)).booleanSetting.getObject()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"isPushedByFluids"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void isPushedByFluids(CallbackInfoReturnable<Boolean> cir) {
      if (this == MinecraftClient.getInstance().player && ((NoPush)Moonward.instance.moduleManager.getList(NoPush.class)).isEnabled() && (Boolean)((NoPush)Moonward.instance.moduleManager.getList(NoPush.class)).booleanSetting3.getObject()) {
         cir.setReturnValue(false);
      }

   }

   @Inject(
      method = {"move"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void move(MovementType type, Vec3d movement, CallbackInfo ci) {
      Entity var4 = (Entity)this;
      if (var4 == MinecraftClient.getInstance().player && ((FreeCamera)Moonward.instance.moduleManager.getList(FreeCamera.class)).isEnabled()) {
         var4.setPosition(var4.getX() + movement.x, var4.getY() + movement.y, var4.getZ() + movement.z);
         var4.horizontalCollision = false;
         var4.verticalCollision = false;
         var4.groundCollision = false;
         var4.setOnGround(false);
         ci.cancel();
      } else {
         EntityPushEvent var5 = new EntityPushEvent();
         Moonward.instance.eventHandler.post(var5);
         if (var5.isCancelled()) {
            double var6 = var4.getX() + movement.x;
            double var8 = var4.getZ() + movement.z;
            Vec3d var10 = new Vec3d(0.0, movement.y - 0.1, 0.0);
            Box var11 = var4.getBoundingBox();
            List var12 = var4.getWorld().getEntityCollisions(var4, var11.stretch(var10));
            Vec3d var13 = Entity.adjustMovementForCollisions(var4, var10, var11, var4.getWorld(), var12);
            double var14 = var4.getY() + var13.y;
            var4.setPosition(var6, var14, var8);
            var4.horizontalCollision = false;
            var4.verticalCollision = false;
            var4.groundCollision = true;
            var4.setOnGround(true);
            ci.cancel();
         }

      }
   }

   @Redirect(
      method = {"raycast"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/entity/Entity;getRotationVec(F)Lnet/minecraft/util/math/Vec3d;"
)
   )
   public Vec3d raycast(Entity instance, float tickDelta) {
      if (instance == MinecraftClient.getInstance().player) {
         LookEvent var3 = new LookEvent(instance.getYaw(), instance.getPitch());
         Moonward.instance.eventHandler.post(var3);
         if (var3.isCancelled()) {
            return instance.getRotationVector(instance.getPitch(), instance.getYaw());
         }
      }

      return instance.getRotationVec(tickDelta);
   }

   @Redirect(
      method = {"updateVelocity"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/entity/Entity;getYaw()F"
)
   )
   public float updateVelocity(Entity instance) {
      if (instance == MinecraftClient.getInstance().player) {
         VelocityRotationEvent var2 = new VelocityRotationEvent(instance.getYaw(), instance.getPitch());
         Moonward.instance.eventHandler.post(var2);
         return var2.getFloatValue();
      } else {
         return instance.getYaw();
      }
   }

   @ModifyExpressionValue(
      method = {"move"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/entity/Entity;isControlledByPlayer()Z"
)}
   )
   private boolean fixFallDistanceCalculation(boolean original) {
      return this == MinecraftClient.getInstance().player ? false : original;
   }
}
