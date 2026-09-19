package moonward.free.utils.combat;

import lombok.Generated;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class PredictionUtil {
   public static native Vec3d predictPosition(LivingEntity entity, double ticksAhead);

   public static native Vec3d getVelocity(LivingEntity entity);

   public static native Vec3d extrapolatePosition(LivingEntity entity, Vec3d pos, float ticks);

   public static native Vec3d relativeOffset(Vec3d followerPos, Vec3d predictedPos);

   public static native Vec3d clampedRelativeOffset(Vec3d followerPos, Vec3d predictedPos, double minOffset, double maxOffset);

   @Generated
   public PredictionUtil() {
      throw new UnsupportedOperationException(decryptString("KhcVDloSC1kXVwEBGx8ZBRdPDwELGBtJBwkARQECDg8xK3w/P3sxNyUjNTsmOjElKys=", 25079 + 647));
   }

   static {
      Loader.registerNativesForClass(3, PredictionUtil.class);
      Hidden0.special_clinit_3_70(PredictionUtil.class);
   }
}
