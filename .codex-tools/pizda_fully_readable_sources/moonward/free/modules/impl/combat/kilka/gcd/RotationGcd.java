package moonward.free.modules.impl.combat.kilka.gcd;

import moonward.free.utils.MinecraftAccess;

public class RotationGcd implements MinecraftAccess {
   public static float calculateValue01(float rot) {
      return calculateValue04(rot) * calculateValue02();
   }

   public static float calculateValue02() {
      return (float)((double)calculateValue03() * 0.15);
   }

   public static float calculateValue03() {
      float var0;
      return (var0 = (float)((Double)client.options.getMouseSensitivity().getValue() * 0.6 + 0.2)) * var0 * var0 * 8.0F;
   }

   public static float calculateValue04(float delta) {
      return (float)Math.round(delta / calculateValue02());
   }

   public static float calculateValue05(double delta) {
      return (float)Math.round(delta / (double)calculateValue02());
   }
}
