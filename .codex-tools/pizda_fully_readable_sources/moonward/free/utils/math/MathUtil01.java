package moonward.free.utils.math;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.util.math.MathHelper;

public final class MathUtil01 implements MinecraftAccess {
   public static int index;

   public static void getIndex() {
      int var0 = client.getCurrentFps();
      index = MathHelper.lerp(0.5F, var0, index);
   }

   @Generated
   public MathUtil01() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   @Generated
   public static int getIndex() {
      return index;
   }
}
