package moonward.free.utils.render;

import moonward.free.Moonward;
import moonward.free.modules.impl.render.HUD;

public class RenderUtil07 {
   public static int[] getValues01() {
      try {
         HUD var0 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         int var4 = var0.modeSetting.getTheme().getInfinityAnimation();
         int var5 = var0.modeSetting.getTheme().getInfinityAnimation2();
         return new int[]{var4, var5};
      } catch (Throwable var3) {
         int var1 = RenderUtil01.calculateValue31();
         int var2 = RenderUtil01.calculateValue36(var1, 180);
         return new int[]{var1, var2};
      }
   }

   public static int calculateValue01(int c1, int c2, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      int var3 = c1 >>> 24 & 255;
      int var4 = c1 >>> 16 & 255;
      int var5 = c1 >>> 8 & 255;
      int var6 = c1 & 255;
      int var7 = c2 >>> 24 & 255;
      int var8 = c2 >>> 16 & 255;
      int var9 = c2 >>> 8 & 255;
      int var10 = c2 & 255;
      int var11 = (int)((float)var3 + (float)(var7 - var3) * t);
      int var12 = (int)((float)var4 + (float)(var8 - var4) * t);
      int var13 = (int)((float)var5 + (float)(var9 - var5) * t);
      int var14 = (int)((float)var6 + (float)(var10 - var6) * t);
      return var11 << 24 | var12 << 16 | var13 << 8 | var14;
   }

   public static int calculateValue02(int[] colors, float t) {
      int var2 = colors.length;
      float var3 = t * (float)var2;
      int var4 = (int)var3 % var2;
      int var5 = (var4 + 1) % var2;
      float var6 = var3 - (float)((int)var3);
      return calculateValue01(colors[var4], colors[var5], var6);
   }

   public static int[] getValues02(float animAlpha) {
      int[] var1 = getValues01();
      int var2 = (int)(255.0F * animAlpha);
      int var3 = RenderUtil01.calculateValue08(var1[0], var2);
      int var4 = RenderUtil01.calculateValue08(var1[1], var2);
      return new int[]{var3, var4, var3, var4};
   }

   public static int calculateValue03(float animAlpha) {
      int[] var1 = getValues01();
      int var2 = (int)(255.0F * animAlpha);
      int var3 = RenderUtil01.calculateValue08(var1[0], var2);
      int var4 = RenderUtil01.calculateValue08(var1[1], var2);
      boolean var5 = var3 != var4;
      float var6 = (float)(System.currentTimeMillis() % 2500L) / 2500.0F;
      float var7 = (float)Math.pow(Math.sin((double)var6 * 3.141592653589793 * 2.0) * 0.5 + 0.5, 0.699999988079071);
      return var5 ? calculateValue01(var3, var4, var7) : var3;
   }
}
