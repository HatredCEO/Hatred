package moonward.free.utils.render;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Rectangle;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;

public class RenderUtil05 {
   public static Inner01 inner01 = new Inner01();
   public static final List<Inner01> list = Lists.newArrayList();

   public static void getList() {
      list.add(inner01.clone());
   }

   public static void getList2() {
      inner01 = (Inner01)list.remove(list.size() - 1);
   }

   public static void getInner01() {
      RenderSystem.disableScissor();
      inner01.flag = false;
   }

   public static void render01(int x, int y, int width, int height) {
      Window var4 = MinecraftClient.getInstance().getWindow();
      int var5 = (int)var4.getScaleFactor();
      int var6 = x * var5;
      int var7 = y * var5;
      int var8 = width * var5;
      int var9 = height * var5;
      var7 = var4.getHeight() - var7 - var9;
      getInner01(var6, var7, var8, var9);
   }

   public static void render02(double x, double y, double width, double height) {
      Window var8 = MinecraftClient.getInstance().getWindow();
      int var9 = (int)var8.getScaleFactor();
      int var10 = (int)(x * (double)var9);
      int var11 = (int)(y * (double)var9);
      int var12 = (int)(width * (double)var9);
      int var13 = (int)(height * (double)var9);
      var11 = var8.getHeight() - var11 - var13;
      getInner01(var10, var11, var12, var13);
   }

   public static void render03(double x, double y, double width, double height, float scale) {
      Window var9 = MinecraftClient.getInstance().getWindow();
      float var11 = (1.0F - scale) / 2.0F;
      double var12 = x + width * (double)var11;
      double var14 = y + height * (double)var11;
      double var16 = width * (double)scale;
      double var18 = height * (double)scale;
      var12 = var12 * (double)scale + ((double)var9.getScaledWidth() - var16) * (double)var11;
      int var20 = (int)var9.getScaleFactor();
      int var21 = (int)(var12 * (double)var20);
      int var22 = (int)(var14 * (double)var20);
      int var23 = (int)(var16 * (double)var20);
      int var24 = (int)(var18 * (double)var20);
      var22 = var9.getHeight() - var22 - var24;
      getInner01(var21, var22, var23, var24);
   }

   public static void render04(Window window, double x, double y, double width, double height) {
      if (x + width != x && y + height != y && !(x < 0.0) && !(y + height < 0.0)) {
         double var9 = window.getScaleFactor();
         int var11 = (int)Math.round(x * var9);
         int var12 = (int)Math.round(((double)window.getScaledHeight() - (y + height)) * var9);
         int var13 = (int)Math.round(width * var9);
         int var14 = (int)Math.round(height * var9);
         RenderSystem.enableScissor(var11, var12, var13, var14);
      }
   }

   public static void getInner01(int x, int y, int width, int height) {
      Window var4 = MinecraftClient.getInstance().getWindow();
      Rectangle var5 = new Rectangle(0, 0, var4.getWidth(), var4.getHeight());
      Rectangle var6 = inner01.flag ? new Rectangle(inner01.index3, inner01.index4, inner01.index5, inner01.index6) : var5;
      Rectangle var7 = new Rectangle(x + inner01.index, y + inner01.index2, width, height);
      Rectangle var8 = var6.intersection(var7).intersection(var5);
      if (var8.width < 0) {
         var8.width = 0;
      }

      if (var8.height < 0) {
         var8.height = 0;
      }

      inner01.flag = true;
      inner01.index3 = var8.x;
      inner01.index4 = var8.y;
      inner01.index5 = var8.width;
      inner01.index6 = var8.height;
      RenderSystem.enableScissor(var8.x, var8.y, var8.width, var8.height);
   }

   public static void getInner01(int x, int y) {
      inner01.index = x;
      inner01.index2 = y;
   }

   public static void render05(int x, int y) {
      Window var2 = MinecraftClient.getInstance().getWindow();
      int var3 = (int)var2.getScaleFactor();
      int var4 = x * var3;
      int var5 = y * var3;
      var5 = var2.getScaledHeight() * var3 - var5;
      getInner01(var4, var5);
   }

   public static class Inner01 implements Cloneable {
      public boolean flag;
      public int index;
      public int index2;
      public int index3;
      public int index4;
      public int index5;
      public int index6;

      public Inner01 clone() {
         try {
            return (Inner01)super.clone();
         } catch (CloneNotSupportedException var2) {
            throw new AssertionError(var2);
         }
      }
   }
}
