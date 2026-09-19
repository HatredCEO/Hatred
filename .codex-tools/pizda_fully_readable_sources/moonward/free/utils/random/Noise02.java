package moonward.free.utils.random;

import java.util.Random;

public class Noise02 {
   public final int[] values = new int[512];

   public Noise02(long seed) {
      int[] var3 = new int[256];

      for(int var4 = 0; var4 < 256; var3[var4] = var4++) {
      }

      Random var8 = new Random(seed);

      for(int var5 = 255; var5 > 0; --var5) {
         int var6 = var8.nextInt(var5 + 1);
         int var7 = var3[var5];
         var3[var5] = var3[var6];
         var3[var6] = var7;
      }

      for(int var9 = 0; var9 < 512; ++var9) {
         this.values[var9] = var3[var9 & 255];
      }

   }

   public static double calculateValue01(double t) {
      return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
   }

   public static double calculateValue02(double a, double b, double t) {
      return a + t * (b - a);
   }

   public static double calculateValue03(int hash, double x, double y) {
      int var5 = hash & 7;
      switch (var5) {
         case 0 -> {
            return x + y;
         }
         case 1 -> {
            return -x + y;
         }
         case 2 -> {
            return x - y;
         }
         case 3 -> {
            return -x - y;
         }
         case 4 -> {
            return x;
         }
         case 5 -> {
            return -x;
         }
         case 6 -> {
            return y;
         }
         default -> {
            return -y;
         }
      }
   }

   public double getValues(double x, double y) {
      int var5 = (int)Math.floor(x) & 255;
      int var6 = (int)Math.floor(y) & 255;
      double var7 = x - Math.floor(x);
      double var9 = y - Math.floor(y);
      double var11 = calculateValue01(var7);
      double var13 = calculateValue01(var9);
      int var15 = this.values[this.values[var5] + var6];
      int var16 = this.values[this.values[var5] + var6 + 1];
      int var17 = this.values[this.values[var5 + 1] + var6];
      int var18 = this.values[this.values[var5 + 1] + var6 + 1];
      double var19 = calculateValue02(calculateValue03(var15, var7, var9), calculateValue03(var17, var7 - 1.0, var9), var11);
      double var21 = calculateValue02(calculateValue03(var16, var7, var9 - 1.0), calculateValue03(var18, var7 - 1.0, var9 - 1.0), var11);
      double var23 = calculateValue02(var19, var21, var13);
      return var23;
   }
}
