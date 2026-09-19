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

public class LonyGriefRotation extends AbstractAuraRotation {
   public void updateRotation(LivingEntity target, AuraSettings config) {
      Vec3d var3 = this.getAimPoint(target, config);
      Vec2f var4 = RotationUtil.createVec2f02(var3);
      float var5 = var4.x;
      float var6 = var4.y;
      if (!this.rotating) {
         this.rotationNoise += Math.abs(MathHelper.wrapDegrees(var5 - this.currentYaw)) > 40.0F ? 0.005F : 0.004F;
         boolean var7 = this.isCrosshairInsideTarget(target, config, -0.1, -0.5, -0.1);
         float var8 = 0.16F;
         if (this.rotationNoise >= var8 || var7) {
            this.rotating = true;
         }
      } else {
         if (this.rotationNoise >= -0.01F) {
            this.rotationNoise -= Math.abs(MathHelper.wrapDegrees(var5 - this.currentYaw)) > 60.0F ? 0.06F : 0.01F;
         }

         if (this.rotationNoise <= -0.01F) {
            this.rotating = false;
         }
      }

      float var13 = MathHelper.wrapDegrees(var5 - this.currentYaw);
      float var14 = var6 - this.currentPitch;
      float var9 = Math.max(this.rotationNoise, 0.0F);
      float var10 = this.currentYaw + var13 * Math.min(Math.max(var9, 0.0F), 1.0F);
      float var11 = this.currentPitch + var14 * Math.min(Math.max(var9 / 2.0F, 0.0F), 1.0F);
      float var12 = RotationGcd.calculateValue02();
      var10 -= (var10 - this.currentYaw) % var12;
      var11 -= (var11 - this.currentPitch) % var12;
      this.applyRotation(var10, var11, config, target);
   }

   public Vec3d getAimPoint(LivingEntity target, AuraSettings config) {
      return (Boolean)config.elytraRotation.getObject() && client.player.isGliding() && target.isGliding() ? this.getAimPoint(target, config) : WorldUtil01.createVec3d01(target);
   }
}
