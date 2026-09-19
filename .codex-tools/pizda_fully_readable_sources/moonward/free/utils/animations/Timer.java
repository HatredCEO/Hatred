package moonward.free.utils.animations;

import moonward.free.utils.MinecraftAccess;
import net.minecraft.util.math.MathHelper;

public class Timer implements MinecraftAccess {
   public static final long timestamp = (long)Float.floatToRawIntBits(-0.0F);

   public static double calculateValue01() {
      return client.getCurrentFps() > 0 ? 1.0 / (double)client.getCurrentFps() : 1.0;
   }

   public static double calculateValue02(double t, double b, double c, double d) {
      t /= d;
      return c * t * t + b;
   }

   public static double calculateValue03(double t, double b, double c, double d) {
      t /= d;
      return -c * t * (t - 2.0) + b;
   }

   public static double calculateValue04(double t, double b, double c, double d) {
      t /= d / 2.0;
      if (t < 1.0) {
         return c / 2.0 * t * t + b;
      } else {
         --t;
         return -c / 2.0 * (t * (t - 2.0) - 1.0) + b;
      }
   }

   public static double calculateValue05(double t, double b, double c, double d) {
      t /= d;
      return c * t * t * t + b;
   }

   public static double calculateValue06(double t, double b, double c, double d) {
      t /= d;
      --t;
      return c * (t * t * t + 1.0) + b;
   }

   public static double calculateValue07(double t, double b, double c, double d) {
      t /= d / 2.0;
      if (t < 1.0) {
         return c / 2.0 * t * t * t + b;
      } else {
         t -= 2.0;
         return c / 2.0 * (t * t * t + 2.0) + b;
      }
   }

   public static double calculateValue08(double t, double b, double c, double d) {
      t /= d;
      return c * t * t * t * t + b;
   }

   public static double calculateValue09(double t, double b, double c, double d) {
      t /= d;
      --t;
      return -c * (t * t * t * t - 1.0) + b;
   }

   public static double calculateValue10(double t, double b, double c, double d) {
      t /= d / 2.0;
      if (t < 1.0) {
         return c / 2.0 * t * t * t * t + b;
      } else {
         t -= 2.0;
         return -c / 2.0 * (t * t * t * t - 2.0) + b;
      }
   }

   public static double calculateValue11(double t, double b, double c, double d) {
      t /= d;
      return c * t * t * t * t * t + b;
   }

   public static double calculateValue12(double t, double b, double c, double d) {
      t /= d;
      --t;
      return c * (t * t * t * t * t + 1.0) + b;
   }

   public static double calculateValue13(double t, double b, double c, double d) {
      t /= d / 2.0;
      if (t < 1.0) {
         return c / 2.0 * t * t * t * t * t + b;
      } else {
         t -= 2.0;
         return c / 2.0 * (t * t * t * t * t + 2.0) + b;
      }
   }

   public static double calculateValue14(double t, double b, double c, double d) {
      return -c * Math.cos(t / d * 1.5707963267948966) + c + b;
   }

   public static double calculateValue15(double t, double b, double c, double d) {
      return c * Math.sin(t / d * 1.5707963267948966) + b;
   }

   public static double calculateValue16(double t, double b, double c, double d) {
      return -c / 2.0 * (Math.cos(3.141592653589793 * t / d) - 1.0) + b;
   }

   public static double calculateValue17(double t, double b, double c, double d) {
      return c * Math.pow(2.0, 10.0 * (t / d - 1.0)) + b;
   }

   public static double calculateValue18(double t, double b, double c, double d) {
      return c * (-Math.pow(2.0, -10.0 * t / d) + 1.0) + b;
   }

   public static double calculateValue19(double t, double b, double c, double d) {
      t /= d / 2.0;
      if (t < 1.0) {
         return c / 2.0 * Math.pow(2.0, 10.0 * (t - 1.0)) + b;
      } else {
         --t;
         return c / 2.0 * (-Math.pow(2.0, -10.0 * t) + 2.0) + b;
      }
   }

   public static double calculateValue20(double t, double b, double c, double d) {
      if ((t = t / d) < 0.36363636363636365) {
         return c * 7.5625 * t * t + b;
      } else if (t < 0.7272727272727273) {
         double var11;
         return c * (7.5625 * (var11 = t - 0.5454545454545454) * var11 + 0.75) + b;
      } else {
         double var9;
         double var10;
         return t < 0.9090909090909091 ? c * (7.5625 * (var9 = t - 0.8181818181818182) * var9 + 0.9375) + b : c * (7.5625 * (var10 = t - 0.9545454545454546) * var10 + 0.984375) + b;
      }
   }

   public static double calculateValue21(double t, double b, double c, double d) {
      return c - calculateValue20(d - t, 0.0, c, d) + b;
   }

   public static double calculateValue22(double t, double b, double c, double d) {
      return t < d / 2.0 ? calculateValue21(t * 2.0, 0.0, c, d) * 0.5 + b : calculateValue20(t * 2.0 - d, 0.0, c, d) * 0.5 + c * 0.5 + b;
   }

   public static double calculateValue23(double t, double b, double c, double d) {
      double var8 = 1.70158;
      double var10;
      return c * (var10 = t / d) * var10 * ((var8 + 1.0) * var10 - var8) + b;
   }

   public static double calculateValue24(double t, double b, double c, double d) {
      double var8 = 1.70158;
      double var10;
      return c * ((var10 = t / d - 1.0) * var10 * ((var8 + 1.0) * var10 + var8) + 1.0) + b;
   }

   public static double calculateValue25(double t, double b, double c, double d) {
      double var8 = 1.70158;
      double var10;
      double var11;
      double var12;
      double var13;
      return (var10 = t / (d / 2.0)) < 1.0 ? c / 2.0 * var10 * var10 * (((var12 = var8 * 1.525) + 1.0) * var10 - var12) + b : c / 2.0 * ((var11 = var10 - 2.0) * var11 * (((var13 = var8 * 1.525) + 1.0) * var11 + var13) + 2.0) + b;
   }

   public static double calculateValue26(double t, double b, double c, double d) {
      double var8 = 1.70158;
      double var10 = 0.0;
      double var12 = c;
      if (t == 0.0) {
         return b;
      } else if ((t = t / d) == 1.0) {
         return b + c;
      } else {
         if (var10 == 0.0) {
            var10 = d * 0.3;
         }

         if (c < Math.abs(c)) {
            var12 = c;
            var8 = var10 / 4.0;
         } else {
            var8 = var10 / 6.283185307179586 * Math.asin(c / c);
         }

         return -(var12 * Math.pow(2.0, 10.0 * --t) * Math.sin((t * d - var8) * 6.283185307179586 / var10)) + b;
      }
   }

   public static double calculateValue27(double t, double b, double c, double d) {
      double var8 = 1.70158;
      double var10 = 0.0;
      double var12 = c;
      if (t == 0.0) {
         return b;
      } else if ((t = t / d) == 1.0) {
         return b + c;
      } else {
         if (var10 == 0.0) {
            var10 = d * 0.3;
         }

         if (c < Math.abs(c)) {
            var12 = c;
            var8 = var10 / 4.0;
         } else {
            var8 = var10 / 6.283185307179586 * Math.asin(c / c);
         }

         return var12 * Math.pow(2.0, -10.0 * t) * Math.sin((t * d - var8) * 6.283185307179586 / var10) + c + b;
      }
   }

   public static float calculateValue28(float end, float start, float multiple) {
      return (1.0F - MathHelper.clamp((float)(calculateValue01() * (double)multiple), 0.0F, 1.0F)) * end + MathHelper.clamp((float)(calculateValue01() * (double)multiple), 0.0F, 1.0F) * start;
   }

   public static float calculateValue29(float end, float start, float multiple) {
      return (float)((double)end + (double)(start - end) * MathHelper.clamp(calculateValue01() * (double)multiple, 0.0, 1.0));
   }

   public static double calculateValue30(double end, double start, double multiple) {
      return end + (start - end) * MathHelper.clamp(calculateValue01() * multiple, 0.0, 1.0);
   }

   public static float calculateValue31(float a, double multiple) {
      return (float)((double)(a <= 0.0F ? 0.0F - a : a) * MathHelper.clamp(calculateValue01() * multiple, 0.0, 1.0));
   }

   public static float getTimestamp(float a, float b, double multiple) {
      if (a != a) {
         return (float)((double)a * MathHelper.clamp(calculateValue01() * multiple, 0.0, 1.0));
      } else if (a == 0.0F && b == 0.0F && (long)Float.floatToRawIntBits(a) == timestamp) {
         return (float)((double)b * MathHelper.clamp(calculateValue01() * multiple, 0.0, 1.0));
      } else {
         return a >= b ? a : (float)((double)b * MathHelper.clamp(calculateValue01() * multiple, 0.0, 1.0));
      }
   }

   public static float calculateValue32(float animation, float target, float speedTarget) {
      float var3 = (target - animation) / Math.max((float)client.getCurrentFps(), 5.0F) * 15.0F;
      if (var3 > 0.0F) {
         var3 = Math.max(speedTarget, var3);
         var3 = Math.min(target - animation, var3);
      } else if (var3 < 0.0F) {
         var3 = Math.min(-speedTarget, var3);
         var3 = Math.max(target - animation, var3);
      }

      return animation + var3;
   }

   public static double calculateValue33(double current, double old, double scale) {
      return old + (current - old) * scale;
   }

   public static float calculateValue34(float target, float current, float delta, double speed) {
      float var5 = current - target;
      if (delta < 1.0F) {
         delta = 1.0F;
      }

      if (delta > 1000.0F) {
         delta = 16.0F;
      }

      double var6 = Math.max(speed * (double)delta / 16.66666603088379, 0.5);
      if ((double)var5 > speed) {
         if ((current = (float)((double)current - var6)) < target) {
            current = target;
         }
      } else if ((double)var5 < -speed) {
         if ((current = (float)((double)current + var6)) > target) {
            current = target;
         }
      } else {
         current = target;
      }

      return current;
   }

   public static float calculateValue35(float from, float to, float minstep, float maxstep, float factor) {
      float var5 = (to - from) * MathHelper.clamp(factor, 0.0F, 1.0F);
      if (var5 < 0.0F) {
         var5 = MathHelper.clamp(var5, -maxstep, -minstep);
      } else {
         var5 = MathHelper.clamp(var5, minstep, maxstep);
      }

      return Math.abs(var5) > Math.abs(to - from) ? to : from + var5;
   }

   public static double calculateValue36(double target, double current, double speed) {
      boolean var6 = target > current;
      if (speed < 0.0) {
         speed = 0.0;
      } else if (speed > 1.0) {
         speed = 1.0;
      }

      double var7 = Math.max(target, current) - Math.min(target, current);
      double var9 = var7 * speed;
      if (var9 < 0.1) {
         var9 = 0.1;
      }

      if (var6) {
         current += var9;
      } else {
         current -= var9;
      }

      return current;
   }
}
