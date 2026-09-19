package moonward.free.modules.impl.movement;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.utils.movement.MovementUtil02;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class NoWeb extends Module {
   public NoWeb() {
      super("NoWeb", ModuleCategory.MOVEMENT);
   }

   @EventHandler
   public void onEvent01(PlayerMotionEvent event) {
      if (!isInputBlocked()) {
         if (this.checkCondition01()) {
            Vec3d var2 = client.player.getVelocity();
            float var3 = client.player.getYaw();
            double var4 = 0.0;
            double var6 = 0.0;
            if (client.player.input.movementForward > 0.0F) {
               ++var4;
            }

            if (client.player.input.movementForward < 0.0F) {
               --var4;
            }

            if (client.player.input.movementSideways > 0.0F) {
               ++var6;
            }

            if (client.player.input.movementSideways < 0.0F) {
               --var6;
            }

            if (var4 != 0.0 || var6 != 0.0) {
               if (var4 != 0.0) {
                  if (var6 > 0.0) {
                     var3 += (float)(var4 > 0.0 ? -45 : 45);
                  } else if (var6 < 0.0) {
                     var3 += (float)(var4 > 0.0 ? 45 : -45);
                  }

                  var6 = 0.0;
                  if (var4 > 0.0) {
                     var4 = 1.0;
                  } else {
                     var4 = -1.0;
                  }
               }

               double var8 = Math.toDegrees(Math.atan2(var6, var4)) + (double)var3;
               var3 = (float)((var8 % 360.0 + 360.0) % 360.0);
            }

            float var10 = 0.21F;
            if ((!(var3 >= 313.0F) || !(var3 <= 317.0F)) && (!(var3 >= 223.0F) || !(var3 <= 227.0F)) && (!(var3 >= 133.0F) || !(var3 <= 137.0F)) && (!(var3 >= 43.0F) || !(var3 <= 47.0F))) {
               if ((!(var3 >= 311.0F) || !(var3 <= 319.0F)) && (!(var3 >= 221.0F) || !(var3 <= 229.0F)) && (!(var3 >= 131.0F) || !(var3 <= 139.0F)) && (!(var3 >= 41.0F) || !(var3 <= 49.0F))) {
                  if ((!(var3 >= 310.8F) || !(var3 <= 320.8F)) && (!(var3 >= 220.8F) || !(var3 <= 230.8F)) && (!(var3 >= 130.8F) || !(var3 <= 140.8F)) && (!(var3 >= 40.8F) || !(var3 <= 50.8F))) {
                     if ((!(var3 >= 308.7F) || !(var3 <= 322.7F)) && (!(var3 >= 218.7F) || !(var3 <= 232.7F)) && (!(var3 >= 128.7F) || !(var3 <= 142.7F)) && (!(var3 >= 38.7F) || !(var3 <= 52.7F))) {
                        if ((!(var3 >= 306.5F) || !(var3 <= 324.5F)) && (!(var3 >= 216.5F) || !(var3 <= 234.5F)) && (!(var3 >= 126.5F) || !(var3 <= 144.5F)) && (!(var3 >= 36.5F) || !(var3 <= 54.5F))) {
                           if (var3 >= 304.0F && var3 <= 327.0F || var3 >= 214.0F && var3 <= 237.0F || var3 >= 124.0F && var3 <= 147.0F || var3 >= 34.0F && var3 <= 57.0F) {
                              var10 = 0.268F;
                           }
                        } else {
                           var10 = 0.281F;
                        }
                     } else {
                        var10 = 0.289F;
                     }
                  } else {
                     var10 = 0.298F;
                  }
               } else {
                  var10 = 0.307F;
               }
            } else {
               var10 = 0.31F;
            }

            if (client.options.jumpKey.isPressed()) {
               client.player.setVelocity(var2.x, 1.218999981880188, var2.z);
            } else if (client.options.sneakKey.isPressed()) {
               client.player.setVelocity(var2.x, client.player.isGliding() ? -1.5 : -3.5, var2.z);
            } else {
               client.player.setVelocity(var2.x, 0.0, var2.z);
            }

            MovementUtil02.perform02((double)var10);
         }
      }
   }

   public boolean checkCondition01() {
      Box var1 = client.player.getBoundingBox();

      for(BlockPos var3 : BlockPos.iterate(MathHelper.floor(var1.minX), MathHelper.floor(var1.minY), MathHelper.floor(var1.minZ), MathHelper.floor(var1.maxX), MathHelper.floor(var1.maxY), MathHelper.floor(var1.maxZ))) {
         if (client.world.getBlockState(var3).isOf(Blocks.COBWEB)) {
            return true;
         }
      }

      return false;
   }
}
