package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.api.events.impl.rotations.RotationStepEvent;
import moonward.free.api.events.impl.rotations.VelocityRotationEvent;
import moonward.free.modules.impl.render.SwingAnimations;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntity.class})
public abstract class LivingEntityMixin extends Entity {
   public LivingEntityMixin(EntityType<?> type, World world) {
      super(type, world);
   }

   @Redirect(
      method = {"jump"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"
)
   )
   public float jump(LivingEntity instance) {
      if (instance == MinecraftClient.getInstance().player) {
         RotationStepEvent var2 = new RotationStepEvent(instance.getYaw());
         Moonward.instance.eventHandler.post(var2);
         return var2.getFloatValue();
      } else {
         return instance.getYaw();
      }
   }

   @Redirect(
      method = {"calcGlidingVelocity"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"
)
   )
   public Vec3d calcGlidingVelocity(LivingEntity instance) {
      if (instance == MinecraftClient.getInstance().player) {
         VelocityRotationEvent var2 = new VelocityRotationEvent(instance.getYaw(), instance.getPitch());
         Moonward.instance.eventHandler.post(var2);
         return this.getRotationVector(var2.getFloatValue2(), var2.getFloatValue());
      } else {
         return this.getRotationVector(instance.getPitch(), instance.getYaw());
      }
   }

   @Inject(
      method = {"getHandSwingDuration"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetHandSwingDuration(CallbackInfoReturnable<Integer> cir) {
      if (((SwingAnimations)Moonward.instance.moduleManager.getList(SwingAnimations.class)).isEnabled()) {
         int var2 = ((Float)((SwingAnimations)Moonward.instance.moduleManager.getList(SwingAnimations.class)).sliderSetting2.getObject()).intValue();
         cir.setReturnValue(25 - var2 * 2);
      }

   }
}
