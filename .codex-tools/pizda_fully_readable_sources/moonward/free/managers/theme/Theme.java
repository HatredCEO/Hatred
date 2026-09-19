package moonward.free.managers.theme;

import java.awt.Color;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;

public class Theme {
   public InfinityAnimation infinityAnimation;
   public InfinityAnimation infinityAnimation2;
   public float floatValue;
   public float floatValue2;
   public String text;
   public int index;
   public int index2;
   public int index3;
   public int index4;

   public Theme(String name, int color1, int color2) {
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_22);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_22);
      this.text = name;
      this.index = RenderUtil01.calculateValue36(this.calculateValue03(color1), 255);
      this.index2 = RenderUtil01.calculateValue36(this.calculateValue03(color2), 255);
      this.index3 = this.index;
      this.index4 = this.index2;
   }

   public Theme(String name, int color1) {
      this(name, color1, color1);
   }

   public void setIndex3(int oldColor1, int oldColor2) {
      this.index3 = RenderUtil01.calculateValue36(oldColor1, 255);
      this.index4 = RenderUtil01.calculateValue36(oldColor2, 255);
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_22);
   }

   public int getInfinityAnimation() {
      float var1 = this.infinityAnimation.getDoubleValue3();
      int var2 = RenderUtil01.calculateValue10(this.index3, this.index, var1);
      return RenderUtil01.calculateValue36(var2, 255);
   }

   public int getInfinityAnimation2() {
      float var1 = this.infinityAnimation.getDoubleValue3();
      int var2 = RenderUtil01.calculateValue10(this.index4, this.index2, var1);
      return RenderUtil01.calculateValue36(var2, 255);
   }

   public int calculateValue01() {
      return this.getInfinityAnimation();
   }

   public int calculateValue02() {
      return this.getInfinityAnimation2();
   }

   public void getInfinityAnimation2(double alpha) {
      float var3 = 0.4F + this.infinityAnimation2.getDoubleValue3() * 0.7F;
      int var4 = RenderUtil01.calculateValue09(RenderUtil01.calculateValue08(this.index, (int)alpha), var3);
      int var5 = RenderUtil01.calculateValue09(RenderUtil01.calculateValue08(this.index2, (int)alpha), var3);
      RenderUtil02.render16(this.floatValue, this.floatValue2, 16.0F, 15.0F, 1.0F, var4, var5, var4, var5);
   }

   public int calculateValue03(int color) {
      float[] var2 = Color.RGBtoHSB(color >> 16 & 255, color >> 8 & 255, color & 255, (float[])null);
      var2[1] = Math.min(1.0F, var2[1] * 1.5F);
      return Color.HSBtoRGB(var2[0], var2[1], var2[2]);
   }
}
