package moonward.free.modules.impl.combat.aura;

import java.util.concurrent.ThreadLocalRandom;
import moonward.free.Moonward;
import moonward.free.modules.impl.movement.ElytraForward;
import moonward.free.modules.impl.movement.Speed;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.combat.PredictionUtil;
import moonward.free.utils.rotations.Rotation;
import moonward.free.utils.rotations.RotationController;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public abstract class AbstractAuraRotation implements AuraRotationStrategy, MinecraftAccess {
   public float currentYaw;
   public float currentPitch;
   public float rotationNoise;
   public boolean rotating;

   public AbstractAuraRotation() {
      if (client.player != null) {
         this.currentYaw = client.player.getYaw();
         this.currentPitch = client.player.getPitch();
      }

   }

   public void resetRotation() {
      this.rotationNoise = 0.0F;
      this.rotating = false;
      if (client.player != null) {
         if (client.options.getPerspective() == Perspective.THIRD_PERSON_FRONT) {
            this.currentYaw = client.gameRenderer.getCamera().getYaw() - 180.0F;
            this.currentPitch = -client.gameRenderer.getCamera().getPitch();
         } else {
            this.currentYaw = client.gameRenderer.getCamera().getYaw();
            this.currentPitch = client.gameRenderer.getCamera().getPitch();
         }
      }

   }

   public boolean isCrosshairInsideTarget(LivingEntity target, AuraSettings config, double expansionX, double expansionY, double expansionZ) {
      if (client.player != null && target != null && client.world != null && client.interactionManager != null) {
         boolean var9 = (Boolean)config.elytraRotation.getObject() && client.player.isGliding() && target.isGliding();
         double var10 = var9 ? ((Float)config.elytraAimDistance.getObject()).doubleValue() : ((Float)config.attackDistance.getObject()).doubleValue() + ((Float)config.aimDistance.getObject()).doubleValue();
         Vec3d var12 = client.player.getCameraPosVec(1.0F);
         Vec3d var13 = client.player.getRotationVec(1.0F);
         Vec3d var14 = var12.add(var13.multiply(var10));
         Box var15 = target.getBoundingBox().expand(expansionX, expansionY, expansionZ);
         if (var9) {
            ElytraForward var16 = (ElytraForward)Moonward.instance.moduleManager.getList(ElytraForward.class);
            float var17 = 0.0F;
            if (var16 != null && var16.isEnabled()) {
               var17 = (Float)var16.sliderSetting.getObject();
            }

            Vec3d var18 = var15.getCenter();
            Vec3d var19 = PredictionUtil.extrapolatePosition(target, var18, var17);
            var15 = var15.offset(var19.subtract(var18));
         }

         return var15.raycast(var12, var14).isPresent();
      } else {
         return false;
      }
   }

   public Vec2f calculateRotation(Vec3d target, float currentVisualPitch) {
      double var3 = target.x - client.player.getX();
      double var5 = target.y - client.player.getEyeY();
      double var7 = target.z - client.player.getZ();
      double var9 = (double)MathHelper.sqrt((float)(var3 * var3 + var7 * var7));
      float var11 = (float)(MathHelper.atan2(var7, var3) * 57.29577951308232 - 90.0);
      float var12 = (float)(-MathHelper.atan2(var5, var9) * 57.29577951308232);
      return new Vec2f(var11, var12);
   }

   public void applyRotation(float yaw, float pitch, AuraSettings config, LivingEntity target) {
      Speed var5 = (Speed)Moonward.instance.moduleManager.getList(Speed.class);
      if (var5 != null && var5.isEnabled()) {
         float var6 = client.player.distanceTo(target);
         if ((Boolean)var5.booleanSetting5.getObject() && var6 <= 2.5F) {
            yaw = this.currentYaw + MathHelper.wrapDegrees(yaw - this.currentYaw) / 2.0F * var6;
            pitch = this.currentPitch + (pitch - this.currentPitch) / 4.0F * var6;
         }
      }

      float[] var12 = this.addServerNoise(yaw, pitch, target);
      yaw = var12[0];
      pitch = var12[1];
      float var7 = MathHelper.wrapDegrees(client.gameRenderer.getCamera().getYaw() - this.currentYaw);
      float var8 = client.gameRenderer.getCamera().getPitch() - this.currentPitch;
      if (client.options.getPerspective() == Perspective.THIRD_PERSON_FRONT) {
         var7 = MathHelper.wrapDegrees(client.gameRenderer.getCamera().getYaw() - 180.0F - this.currentYaw);
         var8 = -client.gameRenderer.getCamera().getPitch() - this.currentPitch;
      }

      float var9 = !(Math.abs(var7) > 3.0F) && !(Math.abs(var8) > 3.0F) ? 360.0F : 0.0F;
      RotationController.getRotationController(new Rotation(yaw, pitch), 360.0F, 360.0F, var9, var9, 0, 1, (Boolean)config.fromOwnView.getObject());
      this.currentYaw = yaw;
      this.currentPitch = pitch;
   }

   public Vec3d getAimPoint(LivingEntity target, AuraSettings config) {
      Vec3d var3;
      if (target.isGliding()) {
         var3 = new Vec3d((target.getBoundingBox().minX + target.getBoundingBox().maxX) / 2.0, target.getBoundingBox().minY + (target.getBoundingBox().maxY - target.getBoundingBox().minY) * 0.85, (target.getBoundingBox().minZ + target.getBoundingBox().maxZ) / 2.0);
      } else {
         var3 = target.getBoundingBox().getCenter();
      }

      boolean var4 = (Boolean)config.elytraRotation.getObject() && client.player.isGliding() && target.isGliding();
      if (var4) {
         ElytraForward var5 = (ElytraForward)Moonward.instance.moduleManager.getList(ElytraForward.class);
         if (var5 != null && var5.isEnabled()) {
            float var6 = (Float)var5.sliderSetting.getObject();
            var3 = var3.add(target.getVelocity().multiply((double)var6));
         }
      }

      return var3;
   }

   public boolean isNoisyServer() {
      if (client.getCurrentServerEntry() == null) {
         return false;
      } else {
         String var1 = client.getCurrentServerEntry().address;
         return var1 != null && var1.contains("play2go") || var1.contains("shard");
      }
   }

   public float[] addServerNoise(float yaw, float pitch, LivingEntity target) {
      if (!this.isNoisyServer()) {
         return new float[]{yaw, pitch};
      } else {
         ThreadLocalRandom var4 = ThreadLocalRandom.current();
         float var5 = (float)(var4.nextGaussian() * 0.808 + Math.sin((double)System.nanoTime() * 1.0E-9 * 2.3) * 0.4);
         float var6 = (float)(var4.nextGaussian() * 0.206 + Math.cos((double)System.nanoTime() * 1.0E-9 * 1.7) * 0.3);
         double var7 = (double)System.nanoTime() * 1.0E-9;
         var5 += (float)(Math.sin(var7 * 3.2 + (double)target.getId() * 0.7) * 1.5);
         var6 += (float)(Math.cos(var7 * 2.8 + (double)target.getId() * 0.5) * 0.35);
         if (var4.nextFloat() < 0.015F) {
            var5 += var4.nextFloat(-7.2F, 9.2F);
         }

         if (var4.nextFloat() < 0.012F) {
            var6 += var4.nextFloat(-4.8F, 8.8F);
         }

         this.rotationNoise += 0.06F;
         float var9 = yaw + var5;
         float var10 = MathHelper.clamp(pitch + var6, -90.0F, 90.0F);
         return new float[]{var9, var10};
      }
   }
}
