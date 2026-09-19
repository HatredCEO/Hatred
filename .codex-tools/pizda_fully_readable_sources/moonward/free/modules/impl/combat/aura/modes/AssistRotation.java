package moonward.free.modules.impl.combat.aura.modes;

import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.impl.combat.aura.AbstractAuraRotation;
import moonward.free.modules.impl.combat.aura.AuraSettings;
import moonward.free.modules.impl.combat.kilka.gcd.RotationGcd;
import moonward.free.utils.math.MathUtil03;
import moonward.free.utils.rotations.Rotation;
import moonward.free.utils.rotations.RotationController;
import moonward.free.utils.world.WorldUtil01;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AssistRotation extends AbstractAuraRotation {
   public static final long timestamp = 80L;
   public static final long timestamp2 = 220L;
   public static long timestamp3 = 0L;
   public static float floatValue = 0.0F;
   public static float floatValue2 = 0.0F;
   public final MathUtil03 mathUtil03 = new MathUtil03();
   public boolean flag = false;

   public void updateRotation(LivingEntity target, AuraSettings config) {
      boolean var3 = (Boolean)config.elytraRotation.getObject() && client.player.isGliding() && target.isGliding();
      long var4 = System.currentTimeMillis() - timestamp3;
      float var6 = var3 ? 1.0F : this.calculateFade(var4);
      if (!var3 && var6 <= 0.0F) {
         this.rotationNoise = MathHelper.clamp(this.rotationNoise - 0.0015F, 0.0F, 0.45F);
      } else {
         if (!var3 && var4 < 80L) {
            this.currentYaw = client.player.getYaw();
            this.currentPitch = client.player.getPitch();
         }

         Vec3d var8 = this.getAimPoint(target, config);
         Vec3d var7;
         if (var3) {
            if ((Boolean)config.elytraTurnaround.getObject()) {
               if (client.player.getEyePos().distanceTo(var8) <= 2.7) {
                  this.mathUtil03.setTimestamp();
               }

               if (!this.mathUtil03.isTimestamp(200L)) {
                  var7 = WorldUtil01.createVec3d01(target);
                  this.flag = true;
               } else {
                  var7 = var8;
                  this.flag = false;
               }
            } else {
               var7 = var8;
               this.flag = false;
            }
         } else {
            var7 = WorldUtil01.createVec3d01(target);
            this.flag = false;
         }

         Vec3d var9 = client.player.getEyePos();
         Vec3d var10 = var7.subtract(var9);
         float var11 = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(var10.z, var10.x)) - 90.0);
         float var12 = (float)MathHelper.wrapDegrees(Math.toDegrees(-Math.atan2(var10.y, Math.hypot(var10.x, var10.z))));
         float var13 = MathHelper.wrapDegrees(var11 - this.currentYaw);
         float var14 = var12 - this.currentPitch;
         if (!var3 && !this.flag) {
            var6 *= this.calculateAssistStrength(var13, var14);
         }

         if (config.assistMode.getObject() == Aura.AssistMode.EXPERIMENTAL) {
            this.applyAssistRotation(target, config, var13, var14, this.flag, var6);
         } else {
            float var17 = (Float)config.aimRadius.getObject();
            boolean var18 = this.isCrosshairInsideTarget(target, config, (double)var17, (double)var17, (double)var17);
            float var15;
            float var16;
            if (this.flag) {
               var15 = 180.0F;
               var16 = 180.0F;
               this.rotationNoise = 0.0F;
            } else {
               if (var18) {
                  var15 = (Float)config.lockedRotationSpeed.getObject();
                  var16 = (Float)config.lockedRotationSpeed.getObject();
               } else {
                  var15 = client.player.isGliding() ? (Float)config.elytraRotationSpeed.getObject() : (client.player.isOnGround() ? (Float)config.groundRotationSpeed.getObject() : (Float)config.airRotationSpeed.getObject());
                  var16 = var15;
               }

               float var19 = client.player.getAttackCooldownProgress(0.5F) > 0.85F ? 1.2F : 0.4F;
               var15 *= var19 * var6;
               var16 *= var19 * var6;
               if (var18) {
                  this.rotationNoise = MathHelper.clamp(this.rotationNoise - 0.001F, 0.0F, 0.35F);
               } else if (!this.isCrosshairInsideTarget(target, config, (double)(var17 + 0.1F), (double)(var17 + 0.1F), (double)(var17 + 0.1F))) {
                  this.rotationNoise = MathHelper.clamp(this.rotationNoise + 5.0E-4F * var19 * var6, 0.0F, 0.35F);
               } else if (this.rotationNoise >= -0.01F) {
                  this.rotationNoise -= 4.0E-4F;
               }

               float var20 = var18 ? 0.0F : Math.max(this.rotationNoise, 0.0F) * var6;
               var15 += var20 + (float)((Math.random() - 0.5) * 0.02 * (double)var6);
               var16 += var20 + (float)((Math.random() - 0.5) * 0.02 * (double)var6);
            }

            float var28 = MathHelper.clamp(var13, -var15, var15);
            float var29 = MathHelper.clamp(var14, -var16, var16);
            float var21 = this.currentYaw + var28;
            float var22 = MathHelper.clamp(this.currentPitch + var29, -89.9F, 89.9F);
            float var23 = RotationGcd.calculateValue02();
            if (var23 > 0.0F) {
               var21 = this.currentYaw + (float)Math.round((var21 - this.currentYaw) / var23) * var23;
               var22 = this.currentPitch + (float)Math.round((var22 - this.currentPitch) / var23) * var23;
            }

            RotationController.getRotationController(new Rotation(var21, var22), var15, var16, 1.0F, 1.0F, 0, 1, true);
            this.currentYaw = var21;
            this.currentPitch = var22;
         }
      }
   }

   public void applyAssistRotation(LivingEntity target, AuraSettings config, float yawDelta, float pitchDelta, boolean isTurningAround, float assistStrength) {
      float var9 = (Float)config.aimRadius.getObject();
      boolean var10 = this.isCrosshairInsideTarget(target, config, (double)var9, (double)var9, (double)var9);
      float var7;
      float var8;
      if (isTurningAround) {
         var7 = 180.0F;
         var8 = 180.0F;
         this.rotationNoise = 0.0F;
      } else {
         if (var10) {
            var7 = (Float)config.lockedRotationSpeed.getObject();
            var8 = (Float)config.lockedRotationSpeed.getObject();
         } else {
            var7 = client.player.isGliding() ? (Float)config.elytraRotationSpeed.getObject() : (client.player.isOnGround() ? (Float)config.groundRotationSpeed.getObject() : (Float)config.airRotationSpeed.getObject());
            var8 = var7 * 0.72F;
         }

         float var11 = client.player.getAttackCooldownProgress(0.5F) > 0.85F ? 1.05F : 0.55F;
         var7 *= var11 * assistStrength;
         var8 *= var11 * assistStrength;
         if (var10) {
            this.rotationNoise = MathHelper.clamp(this.rotationNoise - 0.0012F, 0.0F, 0.45F);
         } else {
            this.rotationNoise = MathHelper.clamp(this.rotationNoise + 8.0E-4F * var11 * assistStrength, 0.0F, 0.45F);
         }
      }

      float var20 = MathHelper.clamp(0.22F + Math.abs(yawDelta) / 120.0F + this.rotationNoise, 0.18F, 0.86F);
      float var12 = MathHelper.clamp(0.18F + Math.abs(pitchDelta) / 100.0F + this.rotationNoise * 0.65F, 0.14F, 0.64F);
      float var13 = MathHelper.clamp(yawDelta * var20, -var7, var7);
      float var14 = MathHelper.clamp(pitchDelta * var12, -var8, var8);
      if (!var10 && !isTurningAround) {
         var13 += (float)((Math.random() - 0.5) * 0.035 * (double)assistStrength);
         var14 += (float)((Math.random() - 0.5) * 0.02 * (double)assistStrength);
      }

      float var15 = this.currentYaw + var13;
      float var16 = MathHelper.clamp(this.currentPitch + var14, -89.9F, 89.9F);
      float var17 = RotationGcd.calculateValue02();
      if (var17 > 0.0F) {
         var15 = this.currentYaw + (float)Math.round((var15 - this.currentYaw) / var17) * var17;
         var16 = this.currentPitch + (float)Math.round((var16 - this.currentPitch) / var17) * var17;
      }

      RotationController.getRotationController(new Rotation(var15, var16), var7, var8, 1.0F, 1.0F, 0, 1, true);
      this.currentYaw = var15;
      this.currentPitch = var16;
   }

   public float calculateFade(long lastMoveDelay) {
      if (lastMoveDelay <= 80L) {
         return 1.0F;
      } else if (lastMoveDelay >= 220L) {
         return 0.0F;
      } else {
         float var3 = (float)(lastMoveDelay - 80L) / 140.0F;
         return 1.0F - MathHelper.clamp(var3, 0.0F, 1.0F);
      }
   }

   public float calculateAssistStrength(float yawDelta, float pitchDelta) {
      float var3 = this.calculateDirectionalStrength(yawDelta, floatValue, 0.04F);
      float var4 = this.calculateDirectionalStrength(pitchDelta, floatValue2, 0.025F);
      float var5 = MathHelper.clamp((Math.abs(floatValue) + Math.abs(floatValue2) * 0.45F) / 0.9F, 0.75F, 1.18F);
      float var6 = Math.abs(yawDelta) + Math.abs(pitchDelta) * 0.45F;
      float var7 = 1.0F - MathHelper.clamp((var6 - 18.0F) / 70.0F, 0.0F, 0.25F);
      float var8 = var3 * 0.85F + var4 * 0.15F;
      return MathHelper.clamp(var8 * var5 * var7, 0.32F, 1.0F);
   }

   public float calculateDirectionalStrength(float targetDelta, float inputDelta, float deadzone) {
      if (Math.abs(targetDelta) < deadzone) {
         return 0.9F;
      } else if (Math.abs(inputDelta) < deadzone) {
         return 0.65F;
      } else {
         return Math.signum(targetDelta) == Math.signum(inputDelta) ? 1.0F : 0.38F;
      }
   }
}
