package moonward.free.utils.random;

public class Noise01 {
   public final Object object;
   public final int index;
   public final double doubleValue;
   public final double doubleValue2;

   public Noise01(Object baseNoise, int octaves, double lacunarity, double gain) {
      this.object = baseNoise;
      this.index = octaves;
      this.doubleValue = lacunarity;
      this.doubleValue2 = gain;
   }

   public double getIndex(double x, double y) {
      double var5 = 0.0;
      double var7 = 1.0;
      double var9 = 1.0;
      double var11 = 0.0;

      for(int var13 = 0; var13 < this.index; ++var13) {
         double var14 = this.getObject(x * var9, y * var9);
         var5 += var14 * var7;
         var11 += var7;
         var7 *= this.doubleValue2;
         var9 *= this.doubleValue;
      }

      return var5 / var11;
   }

   public double getObject(double x, double y) {
      if (this.object instanceof Noise02) {
         return ((Noise02)this.object).getValues(x, y);
      } else if (this.object instanceof Noise03) {
         return ((Noise03)this.object).getValues2(x, y);
      } else if (this.object instanceof Noise04) {
         return ((Noise04)this.object).calculateValue03(x, y);
      } else if (this.object instanceof Noise05) {
         double var5 = ((Noise05)this.object).calculateValue01(x, y);
         double var7 = 1.0 - 2.0 * Math.min(1.0, var5 / 1.41421356);
         return var7;
      } else {
         throw new IllegalArgumentException("Unsupported base noise");
      }
   }
}
