package moonward.free.api.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import moonward.free.Moonward;
import moonward.free.api.events.impl.FireworkVelocityEvent;
import moonward.free.api.events.impl.rotations.VelocityRotationEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({FireworkRocketEntity.class})
public abstract class FireworkRocketEntityMixin {
   @Unique
   private Vec3d rotation;
   @Shadow
   private LivingEntity shooter;

   @ModifyExpressionValue(
      method = {"tick"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"
)}
   )
   public Vec3d tick(Vec3d original) {
      if (this.shooter == MinecraftClient.getInstance().player) {
         VelocityRotationEvent var2 = new VelocityRotationEvent(this.shooter.getYaw(), this.shooter.getPitch());
         Moonward.instance.eventHandler.post(var2);
         this.rotation = MinecraftClient.getInstance().player.getRotationVector(var2.getFloatValue2(), var2.getFloatValue());
      } else {
         this.rotation = original;
      }

      return this.rotation;
   }

   @Redirect(
      method = {"tick"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/util/math/Vec3d;add(DDD)Lnet/minecraft/util/math/Vec3d;",
   ordinal = 0
)
   )
   public Vec3d tick(Vec3d instance, double x, double y, double z) {
      FireworkVelocityEvent var8 = new FireworkVelocityEvent(new Vec3d(x, y, z), this.shooter, 1.5F, 1.5F);
      Moonward.instance.eventHandler.post(var8);
      return instance.add(this.rotation.x * 0.1 + (this.rotation.x * (double)var8.getFloatValue() - instance.x) * 0.5, this.rotation.y * 0.1 + (this.rotation.y * (double)var8.getFloatValue2() - instance.y) * 0.5, this.rotation.z * 0.1 + (this.rotation.z * (double)var8.getFloatValue() - instance.z) * 0.5);
   }
}
