package moonward.free.utils.random;

import java.util.Random;

public class Noise04 {
   public final int[] values;
   public final Random random;

   public Noise04(long seed) {
      this.random = new Random(seed);
      this.values = new int[512];
      int[] var3 = new int[256];

      for(int var4 = 0; var4 < 256; var3[var4] = var4++) {
      }

      for(int var7 = 255; var7 >= 0; --var7) {
         int var5 = this.random.nextInt(var7 + 1);
         int var6 = var3[var7];
         var3[var7] = var3[var5];
         var3[var5] = var6;
      }

      for(int var8 = 0; var8 < 512; ++var8) {
         this.values[var8] = var3[var8 & 255];
      }

   }

   public static double calculateValue01(double t) {
      return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
   }

   public static double calculateValue02(double a, double b, double t) {
      return a + t * (b - a);
   }

   public double getValues(int ix, int iy) {
      int var3 = this.values[this.values[ix & 255] + iy & 255];
      return (double)var3 / 255.0 * 2.0 - 1.0;
   }

   public double calculateValue03(double x, double y) {
      int var5 = (int)Math.floor(x);
      int var6 = (int)Math.floor(y);
      double var7 = x - (double)var5;
      double var9 = y - (double)var6;
      double var11 = this.getValues(var5, var6);
      double var13 = this.getValues(var5 + 1, var6);
      double var15 = this.getValues(var5, var6 + 1);
      double var17 = this.getValues(var5 + 1, var6 + 1);
      double var19 = calculateValue01(var7);
      double var21 = calculateValue01(var9);
      double var23 = calculateValue02(var11, var13, var19);
      double var25 = calculateValue02(var15, var17, var19);
      double var27 = calculateValue02(var23, var25, var21);
      return var27;
   }
}
