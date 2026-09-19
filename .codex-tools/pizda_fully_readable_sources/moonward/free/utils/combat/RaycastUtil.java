package moonward.free.utils.combat;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public final class RaycastUtil implements MinecraftAccess {
   public static native HitResult raycast(double rayTraceDistance, float yaw, float pitch, Entity entity);

   public static native boolean rayIntersectsBox(Vec3d direction, double distance, Box box);

   public static native boolean canHitTarget(LivingEntity target, float yaw, float pitch, float distance, boolean ignoreWalls);

   public static native Vector3f rotationVector3f(float yaw, float pitch);

   public static native Vec3d rotationVector(float pitch, float yaw);

   public static native boolean isLookingAtEntity(float yaw, float pitch, double distance, Entity entity);

   @Generated
   public RaycastUtil() {
      throw new UnsupportedOperationException(decryptString("t4qIk8ePlsSKypychoKEmIrSkpyWhYbUmpSd2Jyfk5KstuGiouasqri+qKa7p6y4trY=", 24132 + 671));
   }

   static {
      Loader.registerNativesForClass(2, RaycastUtil.class);
      Hidden0.special_clinit_2_90(RaycastUtil.class);
   }
}
