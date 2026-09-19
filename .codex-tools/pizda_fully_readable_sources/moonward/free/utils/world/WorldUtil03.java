package moonward.free.utils.world;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class WorldUtil03 implements MinecraftAccess {
   public static Vec3d createVec3d01(Entity entity) {
      Vec3d var1 = client.player.getEyePos();
      Vec3d var2 = client.player.getRotationVec(1.0F).normalize();
      Box var3 = entity.getBoundingBox();
      Vec3d var4 = var3.getCenter();
      double var5 = 0.4;
      double var7 = var3.getLengthX() * var5 / 2.0;
      double var9 = var3.getLengthY() * var5 / 2.0;
      double var11 = var3.getLengthZ() * var5 / 2.0;
      Box var13 = new Box(var4.x - var7, var4.y - var9, var4.z - var11, var4.x + var7, var4.y + var9, var4.z + var11);
      double var14 = 0.1;
      Vec3d var16 = null;
      double var17 = 1.7976931348623157E308;

      for(double var19 = var13.minX; var19 <= var13.maxX; var19 += var14) {
         for(double var21 = var13.minY; var21 <= var13.maxY; var21 += var14) {
            for(double var23 = var13.minZ; var23 <= var13.maxZ; var23 += var14) {
               Vec3d var25 = new Vec3d(var19, var21, var23);
               Vec3d var26 = var25.subtract(var1);
               double var27 = var26.dotProduct(var2);
               Vec3d var29 = var1.add(var2.multiply(var27));
               double var30 = var25.squaredDistanceTo(var29);
               if (var30 < var17) {
                  var17 = var30;
                  var16 = var25;
               }
            }
         }
      }

      return var16;
   }

   @Generated
   public WorldUtil03() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
