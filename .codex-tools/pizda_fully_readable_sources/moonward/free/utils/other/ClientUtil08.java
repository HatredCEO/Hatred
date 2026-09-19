package moonward.free.utils.other;

import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import net.minecraft.util.math.Vec3d;

public class ClientUtil08 {
   public static float floatValue;
   public static float floatValue2;
   public static float floatValue3;
   public static float floatValue4;
   public static float floatValue5;
   public static boolean flag;
   public static boolean flag2;
   public static boolean flag3;
   public static boolean flag4;
   public static boolean flag5;
   public static Vec3d vec3d;
   public static Vec3d vec3d2;
   public static Vec3d vec3d3;
   public static Vec3d vec3d4;
   public static Vec3d vec3d5;
   public static InfinityAnimation infinityAnimation;
   public static InfinityAnimation infinityAnimation2;
   public static InfinityAnimation infinityAnimation3;
   public static InfinityAnimation infinityAnimation4;
   public static InfinityAnimation infinityAnimation5;

   static {
      infinityAnimation = new InfinityAnimation(Easing.VALUE_24, 200L);
      infinityAnimation2 = new InfinityAnimation(Easing.VALUE_24, 200L);
      infinityAnimation3 = new InfinityAnimation(Easing.VALUE_24, 200L);
      infinityAnimation4 = new InfinityAnimation(Easing.VALUE_24, 200L);
      infinityAnimation5 = new InfinityAnimation(Easing.VALUE_24, 200L);
   }
}
