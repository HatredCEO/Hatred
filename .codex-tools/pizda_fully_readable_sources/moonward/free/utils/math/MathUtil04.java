package moonward.free.utils.math;

public class MathUtil04 {
   public static final float[] values = new float[65536];

   public static float getValues(float f) {
      return values[(int)(f * 10430.378F) & '\uffff'];
   }

   public static float getValues2(float f) {
      return values[(int)(f * 10430.378F + 16384.0F) & '\uffff'];
   }

   static {
      for(int var0 = 0; var0 < values.length; ++var0) {
         values[var0] = (float)StrictMath.sin((double)var0 * 3.141592653589793 * 2.0 / 65536.0);
      }

   }
}
