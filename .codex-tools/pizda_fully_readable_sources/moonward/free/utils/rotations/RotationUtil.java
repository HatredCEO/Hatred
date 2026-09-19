package moonward.free.utils.rotations;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.jetbrains.annotations.NotNull;

public final class RotationUtil implements MinecraftAccess {
   public static HitResult createHitResult01(double dst, float yaw, float pitch) {
      Vec3d var4 = client.player.getCameraPosVec(1.0F);
      Vec3d var5 = createVec3d02(pitch, yaw);
      Vec3d var6 = var4.add(var5.x * dst, var5.y * dst, var5.z * dst);
      return client.world.raycast(new RaycastContext(var4, var6, ShapeType.OUTLINE, FluidHandling.NONE, client.player));
   }

   public static Vec3d createVec3d01(Entity entity) {
      Vec3d var1 = client.player.getEyePos();
      Box var2 = entity.getBoundingBox();
      double var3 = 0.1;
      Vec3d var5 = null;
      double var6 = 1.7976931348623157E308;

      for(double var8 = var2.minX; var8 <= var2.maxX; var8 += var3) {
         for(double var10 = var2.minY; var10 <= var2.maxY; var10 += var3) {
            for(double var12 = var2.minZ; var12 <= var2.maxZ; var12 += var3) {
               Vec3d var14 = new Vec3d(var8, var10, var12);
               double var15 = var1.distanceTo(var14);
               if (var15 < var6) {
                  var6 = var15;
                  var5 = var14;
               }
            }
         }
      }

      return var5;
   }

   public static @NotNull Vec3d createVec3d02(float yaw, float pitch) {
      return new Vec3d((double)(MathHelper.sin(-pitch * 0.017453292F) * MathHelper.cos(yaw * 0.017453292F)), (double)(-MathHelper.sin(yaw * 0.017453292F)), (double)(MathHelper.cos(-pitch * 0.017453292F) * MathHelper.cos(yaw * 0.017453292F)));
   }

   public static Vec2f createVec2f01(Entity entity) {
      return createVec2f03(entity.getX(), entity.getY(), entity.getZ());
   }

   public static Vec2f createVec2f02(Vec3d vec3d) {
      return createVec2f03(vec3d.x, vec3d.y, vec3d.z);
   }

   public static Vec2f createVec2f03(double x, double y, double z) {
      double var6 = x - client.player.getX();
      double var8 = y - client.player.getEyeY();
      double var10 = z - client.player.getZ();
      double var12 = (double)MathHelper.sqrt((float)(var6 * var6 + var10 * var10));
      float var14 = (float)(MathHelper.atan2(var10, var6) * 57.29577951308232 - 90.0);
      float var15 = (float)(-MathHelper.atan2(var8, var12) * 57.29577951308232);
      return new Vec2f(var14, var15);
   }

   public static float[] getValues01(Direction direction) {
      float[] var10000;
      switch (direction) {
         case DOWN -> var10000 = new float[]{client.player.getYaw(), 90.0F};
         case UP -> var10000 = new float[]{client.player.getYaw(), -90.0F};
         case NORTH -> var10000 = new float[]{180.0F, client.player.getPitch()};
         case SOUTH -> var10000 = new float[]{0.0F, client.player.getPitch()};
         case WEST -> var10000 = new float[]{90.0F, client.player.getPitch()};
         case EAST -> var10000 = new float[]{-90.0F, client.player.getPitch()};
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public static float[] getValues02(float[] rotations) {
      rotations[0] -= rotations[0] % calculateValue01();
      rotations[1] -= rotations[1] % calculateValue01();
      return new float[]{rotations[0], rotations[1]};
   }

   public static float calculateValue01() {
      double var0 = (Double)client.options.getMouseSensitivity().getValue() * 0.8;
      return (float)(var0 * var0 * var0 * 8.0 * 0.15);
   }

   public static float calculateValue02(float rot) {
      return calculateValue03(rot) * calculateValue01();
   }

   public static float calculateValue03(float delta) {
      return (float)Math.round(delta / calculateValue01());
   }

   @Generated
   public RotationUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
