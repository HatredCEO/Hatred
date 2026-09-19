package moonward.free.utils.world;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class WorldUtil01 implements MinecraftAccess {
   public static Vec3d createVec3d01(Entity target) {
      Box var1;
      double var2;
      double var4;
      double var6;
      double var8;
      boolean var10000;
      label22: {
         var1 = target.getBoundingBox();
         var2 = var1.maxX - var1.minX;
         var4 = var1.maxY - var1.minY;
         var6 = var1.maxZ - var1.minZ;
         var8 = var1.minX + var2 / 2.0;
         if (target instanceof LivingEntity var11) {
            if (var11.isGliding()) {
               var10000 = true;
               break label22;
            }
         }

         var10000 = false;
      }

      boolean var10 = var10000;
      double var24 = var1.minY + var4 * (var10 ? 0.85 : 0.725);
      double var13 = var1.minZ + var6 / 2.0;
      double var15 = (double)System.currentTimeMillis() / 86.0;
      int var17 = target.getId();
      double var18 = Math.sin(var15 + (double)var17) * var2 * 0.45;
      double var20 = Math.cos(var15 * 0.8 + (double)var17) * var4 * (double)(var10 ? 0.1F : 0.2F);
      double var22 = Math.cos(var15 * 1.2 + (double)var17) * var6 * 0.45;
      return new Vec3d(var8 + var18, var24 + var20, var13 + var22);
   }

   @Generated
   public WorldUtil01() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
