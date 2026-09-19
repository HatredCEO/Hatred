package moonward.free.utils.movement;

import lombok.Generated;
import moonward.free.Moonward;
import moonward.free.api.events.impl.MovementInputEvent;
import moonward.free.modules.impl.movement.ElytraForward;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.combat.PredictionUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class MovementUtil02 implements MinecraftAccess {
   public static boolean checkCondition01() {
      return client.player.input.movementForward != 0.0F || client.player.input.movementSideways != 0.0F;
   }

   public static void perform01(MovementInputEvent event, float yaw) {
      float var2 = event.getFloatValue();
      float var3 = event.getFloatValue2();
      double var4 = MathHelper.wrapDegrees(Math.toDegrees(calculateValue02(client.player.isGliding() ? yaw : client.player.getYaw(), (double)var2, (double)var3)));
      if (var2 != 0.0F || var3 != 0.0F) {
         float var6 = 0.0F;
         float var7 = 0.0F;
         float var8 = 3.4028235E38F;

         for(float var9 = -1.0F; var9 <= 1.0F; ++var9) {
            for(float var10 = -1.0F; var10 <= 1.0F; ++var10) {
               double var13;
               if ((var10 != 0.0F || var9 != 0.0F) && (var13 = Math.abs(var4 - MathHelper.wrapDegrees(Math.toDegrees(calculateValue02(yaw, (double)var9, (double)var10))))) < (double)var8) {
                  var8 = (float)var13;
                  var6 = var9;
                  var7 = var10;
               }
            }
         }

         event.setFloatValue(var6);
         event.setFloatValue2(var7);
      }
   }

   public static void perform02(double speed) {
      if (checkCondition01()) {
         double var2 = calculateValue01(true);
         client.player.setVelocity(-Math.sin(var2) * speed, client.player.getVelocity().y, Math.cos(var2) * speed);
      }
   }

   public static double calculateValue01(boolean toRadians) {
      float var1 = client.player.getYaw();
      if (client.player.input.movementForward < 0.0F) {
         var1 += 180.0F;
      }

      float var2 = 1.0F;
      if (client.player.input.movementForward < 0.0F) {
         var2 = -0.5F;
      } else if (client.player.input.movementForward > 0.0F) {
         var2 = 0.5F;
      }

      if (client.player.input.movementSideways > 0.0F) {
         var1 -= 90.0F * var2;
      }

      if (client.player.input.movementSideways < 0.0F) {
         var1 += 90.0F * var2;
      }

      return toRadians ? Math.toRadians((double)var1) : (double)var1;
   }

   public static double calculateValue02(float rotationYaw, double moveForward, double moveStrafing) {
      if (moveForward < 0.0) {
         rotationYaw += 180.0F;
      }

      float var5 = 1.0F;
      if (moveForward < 0.0) {
         var5 = -0.5F;
      } else if (moveForward > 0.0) {
         var5 = 0.5F;
      }

      if (moveStrafing > 0.0) {
         rotationYaw -= 90.0F * var5;
      }

      if (moveStrafing < 0.0) {
         rotationYaw += 90.0F * var5;
      }

      return Math.toRadians((double)rotationYaw);
   }

   public static void perform03(MovementInputEvent event, LivingEntity target) {
      if (target != null) {
         Vec3d var2 = target.getPos();
         if (target instanceof PlayerEntity && client.player.isGliding() && target.isGliding()) {
            float var19 = (Float)((ElytraForward)Moonward.instance.moduleManager.getList(ElytraForward.class)).sliderSetting.getObject();
            Vec3d var21 = PredictionUtil.extrapolatePosition(target, var2, var19);
            if (var21 != null) {
               var2 = var21;
            }
         } else if (!target.isGliding() && target.isOnGround()) {
            Vec3d var3 = target.getVelocity();
            double var4 = Math.sqrt(var3.x * var3.x + var3.z * var3.z) * 20.0;
            double var6 = Math.min(var4 * 0.04, 0.5);
            if (var6 > 0.0) {
               Vec3d var8 = new Vec3d(-Math.sin(Math.toRadians((double)target.getYaw())), 0.0, Math.cos(Math.toRadians((double)target.getYaw())));
               var2 = var2.add(var8.multiply(var6));
            }
         }

         double var20 = var2.x - client.player.getX();
         double var5 = var2.z - client.player.getZ();
         double var7 = Math.toDegrees(Math.atan2(var5, var20)) - 90.0;
         var7 = MathHelper.wrapDegrees(var7);
         float var9 = 0.0F;
         float var10 = 0.0F;
         float var11 = 3.4028235E38F;
         float var12 = client.player.getYaw();

         for(float var13 = -1.0F; var13 <= 1.0F; ++var13) {
            for(float var14 = -1.0F; var14 <= 1.0F; ++var14) {
               if (var13 != 0.0F || var14 != 0.0F) {
                  double var15 = Math.toDegrees(calculateValue02(var12, (double)var13, (double)var14));
                  var15 = MathHelper.wrapDegrees(var15);
                  double var17 = Math.abs(MathHelper.wrapDegrees(var7 - var15));
                  var17 = Math.min(var17, 360.0 - var17);
                  if (var17 < (double)var11) {
                     var11 = (float)var17;
                     var9 = var13;
                     var10 = var14;
                  }
               }
            }
         }

         event.setFloatValue(var9);
         event.setFloatValue2(var10);
      }
   }

   @Generated
   public MovementUtil02() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
