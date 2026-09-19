package moonward.free.modules.impl.combat.aura.modes;

import moonward.free.modules.impl.combat.aura.AbstractAuraRotation;
import moonward.free.modules.impl.combat.aura.AuraSettings;
import moonward.free.modules.impl.combat.kilka.gcd.RotationGcd;
import moonward.free.utils.rotations.RotationUtil;
import moonward.free.utils.world.WorldUtil01;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class BuilderRotation extends AbstractAuraRotation {
   public void updateRotation(LivingEntity target, AuraSettings config) {
      Vec3d var3 = this.getAimPoint(target, config);
      Vec2f var4 = RotationUtil.createVec2f02(var3);
      float var5 = var4.x;
      float var6 = var4.y;
      float var7 = (Boolean)config.elytraRotation.getObject() && client.player.isGliding() && target != null && target.isGliding() ? (Float)config.builderElytraBoost.getObject() : 1.0F;
      if (!this.rotating) {
         this.rotationNoise += accelerationStep((Float)config.builderAcceleration.getObject()) * var7;
         boolean var8 = this.isCrosshairInsideTarget(target, config, -0.2, -0.3, -0.2);
         float var9 = accelerationLimit((Float)config.builderAccelerationDuration.getObject());
         if (this.rotationNoise >= var9 || var8) {
            this.rotating = true;
         }
      } else {
         if (this.rotationNoise >= -0.01F) {
            this.rotationNoise -= rollbackStep((Float)config.builderRollbackSpeed.getObject()) * var7;
         }

         if (this.rotationNoise <= -0.01F) {
            this.rotating = false;
         }
      }

      float var14 = MathHelper.wrapDegrees(var5 - this.currentYaw);
      float var15 = var6 - this.currentPitch;
      float var10 = Math.max(this.rotationNoise, 0.0F);
      float var11 = this.currentYaw + var14 * Math.min(Math.max(var10, 0.0F), 1.0F);
      float var12 = this.currentPitch + var15 * Math.min(Math.max(var10 / 2.0F, 0.0F), 1.0F);
      float var13 = RotationGcd.calculateValue02();
      var11 -= (var11 - this.currentYaw) % var13;
      var12 -= (var12 - this.currentPitch) % var13;
      this.applyRotation(var11, var12, config, target);
   }

   public Vec3d getAimPoint(LivingEntity target, AuraSettings config) {
      return (Boolean)config.elytraRotation.getObject() && client.player.isGliding() && target.isGliding() ? this.getAimPoint(target, config) : WorldUtil01.createVec3d01(target);
   }

   public static float accelerationStep(float value) {
      return (value + 1.0F) * 6.0E-4F;
   }

   public static float accelerationLimit(float value) {
      return 0.08F + value * 0.008F;
   }

   public static float rollbackStep(float value) {
      return (value + 1.0F) * 0.0015F;
   }
}
