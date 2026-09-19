package moonward.free.api.render.providers;

import java.awt.Color;

public final class RenderProvider01 {
   public static float[] getValues01(int color) {
      return new float[]{(float)(color >> 16 & 255) / 255.0F, (float)(color >> 8 & 255) / 255.0F, (float)(color & 255) / 255.0F, (float)(color >> 24 & 255) / 255.0F};
   }

   public static int[] getValues02(int color) {
      return new int[]{color >> 16 & 255, color >> 8 & 255, color & 255, color >> 24 & 255};
   }

   public static float[] getValues03(Color color) {
      return new float[]{(float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F};
   }

   public static float[] getValues04(int color) {
      int[] var1 = getValues02(color);
      return new float[]{(float)var1[0] / 255.0F, (float)var1[1] / 255.0F, (float)var1[2] / 255.0F, (float)var1[3] / 255.0F};
   }
}
