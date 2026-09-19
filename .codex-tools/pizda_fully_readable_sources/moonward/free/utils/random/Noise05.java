package moonward.free.utils.random;

import java.util.Random;

public class Noise05 {
   public final int index;
   public final Random random;

   public Noise05(long seed) {
      this.index = (int)seed;
      this.random = new Random(seed);
   }

   public double calculateValue01(double x, double y) {
      int var5 = (int)Math.floor(x);
      int var6 = (int)Math.floor(y);
      double var7 = 1.7976931348623157E308;

      for(int var9 = -1; var9 <= 1; ++var9) {
         for(int var10 = -1; var10 <= 1; ++var10) {
            int var11 = var5 + var10;
            int var12 = var6 + var9;
            long var13 = this.getIndex(var11, var12);
            double var15 = this.calculateValue02((double)var13 * 0.6180339887498948);
            double var17 = this.calculateValue02((double)(var13 >> 16) * 0.6180339887498948);
            double var19 = (double)var11 + var15;
            double var21 = (double)var12 + var17;
            double var23 = var19 - x;
            double var25 = var21 - y;
            double var27 = Math.sqrt(var23 * var23 + var25 * var25);
            if (var27 < var7) {
               var7 = var27;
            }
         }
      }

      return var7;
   }

   public long getIndex(int x, int y) {
      long var3 = (long)x * 2376512323L + (long)y * 3625334849L + (long)this.index * 3407524639L;
      var3 = (var3 ^ var3 >> 16) * 73244475L;
      return var3 & 4294967295L;
   }

   public double calculateValue02(double v) {
      return v - Math.floor(v);
   }
}
