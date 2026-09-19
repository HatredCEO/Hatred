package moonward.free.utils.render;

import java.awt.Color;
import java.nio.ByteBuffer;
import lombok.Generated;
import moonward.free.Moonward;
import moonward.free.managers.theme.ThemeManager;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.math.MathUtil02;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public final class RenderUtil01 implements MinecraftAccess {
   public static int calculateValue01(String hexColor) {
      if (hexColor != null && hexColor.length() == 7 && hexColor.startsWith("#")) {
         try {
            int var1 = Integer.parseInt(hexColor.substring(1), 16);
            return -16777216 | var1;
         } catch (NumberFormatException var2) {
            return -16777216;
         }
      } else {
         return -16777216;
      }
   }

   public static Text createText01(String message, int first, int end) {
      MutableText var3 = Text.literal("");

      for(int var4 = 0; var4 < message.length(); ++var4) {
         var3.getSiblings().add(Text.literal(String.valueOf(message.charAt(var4))).setStyle(Style.EMPTY.withColor(calculateValue21(first, end, (float)var4 / (float)message.length()))));
      }

      return var3;
   }

   public static int calculateValue02(int c) {
      return c >> 16 & 255;
   }

   public static int calculateValue03(int c) {
      return c >> 8 & 255;
   }

   public static int calculateValue04(int c) {
      return c & 255;
   }

   public static int calculateValue05(int c) {
      return c >> 24 & 255;
   }

   public static float[] getValues01(int color) {
      return new float[]{(float)(color >> 16 & 255) / 255.0F, (float)(color >> 8 & 255) / 255.0F, (float)(color & 255) / 255.0F, (float)(color >> 24 & 255) / 255.0F};
   }

   public static int calculateValue06(int r, int g, int b, double a) {
      return (int)a << 24 | r << 16 | g << 8 | b;
   }

   public static int calculateValue07(float x, float y) {
      if (client != null && client.getWindow() != null) {
         ByteBuffer var2 = ByteBuffer.allocateDirect(4);
         GL11.glReadPixels((int)((double)x * client.getWindow().getScaleFactor()), (int)((double)((float)client.getWindow().getScaledHeight() - y) * client.getWindow().getScaleFactor()), 1, 1, 6408, 5121, var2);
         return calculateValue06(var2.get() & 255, var2.get() & 255, var2.get() & 255, 255.0);
      } else {
         return 0;
      }
   }

   public static int calculateValue08(int color, int alpha) {
      return calculateValue06(calculateValue02(color), calculateValue03(color), calculateValue04(color), (double)alpha);
   }

   public static int calculateValue09(int color, float factor) {
      int var2 = Math.min(255, (int)((float)calculateValue02(color) * factor));
      int var3 = Math.min(255, (int)((float)calculateValue03(color) * factor));
      int var4 = Math.min(255, (int)((float)calculateValue04(color) * factor));
      int var5 = calculateValue05(color);
      return calculateValue06(var2, var3, var4, (double)var5);
   }

   public static int calculateValue10(int color1, int color2, float alpha) {
      int var3 = (int)((float)calculateValue02(color1) * (1.0F - alpha) + (float)calculateValue02(color2) * alpha);
      int var4 = (int)((float)calculateValue03(color1) * (1.0F - alpha) + (float)calculateValue03(color2) * alpha);
      int var5 = (int)((float)calculateValue04(color1) * (1.0F - alpha) + (float)calculateValue04(color2) * alpha);
      int var6 = (int)((float)calculateValue05(color1) * (1.0F - alpha) + (float)calculateValue05(color2) * alpha);
      return calculateValue06(var3, var4, var5, (double)var6);
   }

   public static int calculateValue11(int color, long speed) {
      speed = MathHelper.clamp(speed, 0L, 30L);
      double var3 = Math.sin(6.283185307179586 * (double)((float)speed / 30.0F) * (double)((float)(System.currentTimeMillis() - Moonward.instance.initTime) / 1000.0F));
      double var5 = (var3 + 1.0) / 2.0;
      return calculateValue06(calculateValue02(color), calculateValue03(color), calculateValue04(color), (double)((int)((double)calculateValue05(color) * var5)));
   }

   public static int calculateValue12(int color, float alpha) {
      alpha = MathHelper.clamp(alpha, 0.0F, 1.0F);
      return calculateValue06(calculateValue02(color), calculateValue03(color), calculateValue04(color), (double)((int)((float)calculateValue05(color) * alpha)));
   }

   public static int calculateValue13(int alpha) {
      ThemeManager var1 = new ThemeManager();
      return calculateValue08(var1.createTheme01().getInfinityAnimation(), alpha);
   }

   public static int calculateValue14(int alpha) {
      ThemeManager var1 = new ThemeManager();
      return calculateValue08(var1.createTheme01().getInfinityAnimation2(), alpha);
   }

   public static int calculateValue15() {
      ThemeManager var0 = new ThemeManager();
      return var0.createTheme01().getInfinityAnimation();
   }

   public static int calculateValue16() {
      ThemeManager var0 = new ThemeManager();
      return var0.createTheme01().getInfinityAnimation2();
   }

   public static int calculateValue17(int alpha) {
      ThemeManager var1 = new ThemeManager();
      return calculateValue08(var1.createTheme01().calculateValue01(), alpha);
   }

   public static int calculateValue18() {
      ThemeManager var0 = new ThemeManager();
      return var0.createTheme01().calculateValue01();
   }

   public static int calculateValue19(int alpha) {
      ThemeManager var1 = new ThemeManager();
      return calculateValue08(var1.createTheme01().calculateValue02(), alpha);
   }

   public static int calculateValue20() {
      ThemeManager var0 = new ThemeManager();
      return var0.createTheme01().calculateValue02();
   }

   public static int calculateValue21(int color1, int color2, float amount) {
      amount = MathHelper.clamp(amount, 0.0F, 1.0F);
      int var3 = MathHelper.lerp(amount, calculateValue02(color1), calculateValue02(color2));
      int var4 = MathHelper.lerp(amount, calculateValue03(color1), calculateValue03(color2));
      int var5 = MathHelper.lerp(amount, calculateValue04(color1), calculateValue04(color2));
      int var6 = MathHelper.lerp(amount, calculateValue05(color1), calculateValue05(color2));
      return calculateValue06(var3, var4, var5, (double)var6);
   }

   public static int calculateValue22(int speed, int index, int... colors) {
      int var3 = (int)((System.currentTimeMillis() / (long)speed + (long)index) % 360L);
      var3 = (var3 > 180 ? 360 - var3 : var3) + 180;
      int var4 = (int)((float)var3 / 360.0F * (float)colors.length);
      if (var4 == colors.length) {
         --var4;
      }

      int var5 = colors[var4];
      int var6 = colors[var4 == colors.length - 1 ? 0 : var4 + 1];
      return calculateValue29(var5, var6, (float)var3 / 360.0F * (float)colors.length - (float)var4);
   }

   public static int calculateValue23(int hex) {
      return hex >> 16 & 255;
   }

   public static int calculateValue24(int hex) {
      return hex & 255;
   }

   public static int calculateValue25(int hex) {
      return hex >> 24 & 255;
   }

   public static int calculateValue26(int hex) {
      return hex >> 8 & 255;
   }

   public static int calculateValue27(int start, int end, float value) {
      float[] var3 = getValues01(start);
      float[] var4 = getValues01(end);
      return calculateValue06((int)MathUtil02.calculateValue05(var3[0] * 255.0F, var4[0] * 255.0F, value), (int)MathUtil02.calculateValue05(var3[1] * 255.0F, var4[1] * 255.0F, value), (int)MathUtil02.calculateValue05(var3[2] * 255.0F, var4[2] * 255.0F, value), (double)((int)MathUtil02.calculateValue05(var3[3] * 255.0F, var4[3] * 255.0F, value)));
   }

   public static int calculateValue28(int oldValue, int newValue, double interpolationValue) {
      return calculateValue27(oldValue, newValue, (float)interpolationValue);
   }

   public static int calculateValue29(int color1, int color2, float amount) {
      amount = Math.min(1.0F, Math.max(0.0F, amount));
      int var3 = calculateValue23(color1);
      int var4 = calculateValue26(color1);
      int var5 = calculateValue24(color1);
      int var6 = calculateValue25(color1);
      int var7 = calculateValue23(color2);
      int var8 = calculateValue26(color2);
      int var9 = calculateValue24(color2);
      int var10 = calculateValue25(color2);
      int var11 = calculateValue28(var3, var7, (double)amount);
      int var12 = calculateValue28(var4, var8, (double)amount);
      int var13 = calculateValue28(var5, var9, (double)amount);
      int var14 = calculateValue28(var6, var10, (double)amount);
      return var14 << 24 | var11 << 16 | var12 << 8 | var13;
   }

   public static int calculateValue30(int color1, int color2, int index, double speed) {
      double var5 = (double)System.currentTimeMillis() / speed + (double)index;
      float var7 = (float)(Math.sin(Math.toRadians(var5)) * 0.5 + 0.5);
      return calculateValue29(color1, color2, var7);
   }

   public static int calculateValue31() {
      return calculateValue15();
   }

   public static int calculateValue32(int alpha) {
      return calculateValue13(alpha);
   }

   public static int calculateValue33() {
      return calculateValue16();
   }

   public static int calculateValue34(int alpha) {
      return calculateValue14(alpha);
   }

   public static int calculateValue35(int alpha) {
      return calculateValue13(alpha);
   }

   public static int calculateValue36(int color, int alpha) {
      return calculateValue06(calculateValue02(color), calculateValue03(color), calculateValue04(color), (double)alpha);
   }

   public static int calculateValue37(int offset, float saturation, float brightness) {
      float var3 = (float)((System.currentTimeMillis() + (long)offset) % 3600L) / 3600.0F;
      return Color.HSBtoRGB(var3, saturation, brightness);
   }

   public static int calculateValue38(int offset, float saturation, float brightness, int alpha) {
      int var4 = calculateValue37(offset, saturation, brightness);
      return calculateValue36(var4, alpha);
   }

   @Generated
   public RenderUtil01() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
