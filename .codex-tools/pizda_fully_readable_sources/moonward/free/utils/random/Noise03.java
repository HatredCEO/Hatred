package moonward.free.utils.random;

import java.util.Random;

public class Noise03 {
   public static final int[] values = new int[]{1, 1, -1, 1, 1, -1, -1, -1, 1, 0, -1, 0, 1, 0, -1, 0, 0, 1, 0, -1, 0, 1, 0, -1};
   public final short[] values2 = new short[512];

   public Noise03(long seed) {
      short[] var3 = new short[256];

      for(short var4 = 0; var4 < 256; var3[var4] = var4++) {
      }

      Random var8 = new Random(seed);

      for(int var5 = 255; var5 >= 0; --var5) {
         int var6 = var8.nextInt(var5 + 1);
         short var7 = var3[var5];
         var3[var5] = var3[var6];
         var3[var6] = var7;
      }

      for(int var9 = 0; var9 < 512; ++var9) {
         this.values2[var9] = var3[var9 & 255];
      }

   }

   public double getValues2(double xin, double yin) {
      double var5 = 0.5 * (Math.sqrt(3.0) - 1.0);
      double var7 = (3.0 - Math.sqrt(3.0)) / 6.0;
      double var9 = (xin + yin) * var5;
      int var11 = calculateValue01(xin + var9);
      int var12 = calculateValue01(yin + var9);
      double var13 = (double)(var11 + var12) * var7;
      double var15 = (double)var11 - var13;
      double var17 = (double)var12 - var13;
      double var19 = xin - var15;
      double var21 = yin - var17;
      byte var23;
      byte var24;
      if (var19 > var21) {
         var23 = 1;
         var24 = 0;
      } else {
         var23 = 0;
         var24 = 1;
      }

      double var25 = var19 - (double)var23 + var7;
      double var27 = var21 - (double)var24 + var7;
      double var29 = var19 - 1.0 + 2.0 * var7;
      double var31 = var21 - 1.0 + 2.0 * var7;
      int var33 = var11 & 255;
      int var34 = var12 & 255;
      double var41 = 0.5 - var19 * var19 - var21 * var21;
      double var35;
      if (var41 < 0.0) {
         var35 = 0.0;
      } else {
         var41 *= var41;
         var35 = var41 * var41 * this.getValues(var33 + this.values2[var34], var19, var21);
      }

      double var43 = 0.5 - var25 * var25 - var27 * var27;
      double var37;
      if (var43 < 0.0) {
         var37 = 0.0;
      } else {
         var43 *= var43;
         var37 = var43 * var43 * this.getValues(var33 + var23 + this.values2[var34 + var24], var25, var27);
      }

      double var45 = 0.5 - var29 * var29 - var31 * var31;
      double var39;
      if (var45 < 0.0) {
         var39 = 0.0;
      } else {
         var45 *= var45;
         var39 = var45 * var45 * this.getValues(var33 + 1 + this.values2[var34 + 1], var29, var31);
      }

      return 70.0 * (var35 + var37 + var39);
   }

   public static int calculateValue01(double x) {
      int var2 = (int)x;
      return x < (double)var2 ? var2 - 1 : var2;
   }

   public double getValues(int hash, double x, double y) {
      int var6 = hash & 15;
      int var7 = values[var6 % 12 * 2];
      int var8 = values[var6 % 12 * 2 + 1];
      return (double)var7 * x + (double)var8 * y;
   }
}
