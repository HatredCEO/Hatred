package moonward.free.screen.clickgui.component;

import java.awt.Color;
import moonward.free.modules.settings.impl.ColorSetting;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class ClickGuiComponent03 extends ClickGuiComponent04 {
   public final ColorSetting colorSetting;
   public boolean flag;
   public boolean flag2;
   public boolean flag3;
   public float floatValue;
   public float floatValue2;
   public float floatValue3;
   public int index;
   public int index2;
   public boolean flag4;

   public ClickGuiComponent03(ColorSetting setting) {
      this.colorSetting = setting;
   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      int var5 = (int)(this.infinityAnimation.getDoubleValue3() * 255.0F);
      int var6 = (Integer)this.colorSetting.getObject();
      if (!this.flag4 || var6 != this.index2 && !this.isFlag()) {
         this.getFlag4(var6);
      }

      float var7 = this.getFloatValue() + 6.0F;
      float var8 = this.getFloatValue2() + 10.0F;
      float var9 = 50.0F;
      float var10 = var7 + var9 + 5.0F;
      float var11 = var8;
      float var12 = 6.0F;
      float var14 = var10 + var12 + 4.0F;
      float var16 = 6.0F;
      if (this.isFlag()) {
         this.getFlag((float)mouseX, (float)mouseY, var7, var8, var9, var8, var9, var8, var9);
         this.getFloatValue();
      }

      RenderUtil02.render34(Font01.fontRenderer2.getFont(7.0F), this.colorSetting.getText(), this.getFloatValue() + 6.0F, this.getFloatValue2() + 2.0F, RenderUtil01.calculateValue08(-1, var5));
      int var18 = Color.HSBtoRGB(this.floatValue, 1.0F, 1.0F);
      int var19 = RenderUtil01.calculateValue06(255, 255, 255, (double)var5);
      int var20 = RenderUtil01.calculateValue06(RenderUtil01.calculateValue02(var18), RenderUtil01.calculateValue03(var18), RenderUtil01.calculateValue04(var18), (double)var5);
      int var21 = RenderUtil01.calculateValue06(0, 0, 0, (double)var5);
      int var22 = RenderUtil01.calculateValue06(0, 0, 0, (double)var5);
      RenderUtil02.render11(var7, var8, var9, var9, 2.0F, 1.25F, var19, var22, var21, var20);
      RenderUtil02.render10(var10 - 0.5F, var8 - 0.5F, var12 + 1.0F, var9 + 1.0F, 1.5F, 1.25F, RenderUtil01.calculateValue06(24, 24, 30, (double)var5));
      byte var23 = 36;
      float var24 = var9 / (float)var23;

      for(int var25 = 0; var25 < var23; ++var25) {
         float var26 = (float)var25 / (float)var23;
         float var27 = ((float)var25 + 1.0F) / (float)var23;
         float var28 = var11 + (float)var25 * var24;
         int var29 = Color.HSBtoRGB(var26, 1.0F, 1.0F);
         int var30 = Color.HSBtoRGB(var27, 1.0F, 1.0F);
         RenderUtil02.render11(var10, var28, var12, var24 + 1.0F, 1.0F, 1.15F, RenderUtil01.calculateValue08(var29, var5), RenderUtil01.calculateValue08(var29, var5), RenderUtil01.calculateValue08(var30, var5), RenderUtil01.calculateValue08(var30, var5));
      }

      if (this.colorSetting.isFlag()) {
         int var31 = Color.HSBtoRGB(this.floatValue, this.floatValue2, this.floatValue3);
         int var33 = RenderUtil01.calculateValue06(RenderUtil01.calculateValue02(var31), RenderUtil01.calculateValue03(var31), RenderUtil01.calculateValue04(var31), (double)var5);
         int var35 = RenderUtil01.calculateValue06(255, 255, 255, 111.0);
         RenderUtil02.render10(var14 - 0.5F, var8 - 0.5F, var16 + 1.0F, var9 + 1.0F, 1.5F, 1.25F, RenderUtil01.calculateValue06(24, 24, 30, (double)var5));
         RenderUtil02.render11(var14, var8, var16, var9, 1.0F, 1.5F, var33, var35, var35, var33);
      }

      float var32 = var7 + this.floatValue2 * var9;
      float var34 = var8 + (1.0F - this.floatValue3) * var9;
      RenderUtil02.render10(var32 - 2.0F, var34 - 2.0F, 4.0F, 4.0F, 1.2F, 1.25F, RenderUtil01.calculateValue08(-1, var5));
      float var36 = var11 + this.floatValue * var9;
      RenderUtil02.render10(var10 - 1.2F, var36 - 1.0F, var12 + 2.4F, 2.0F, 1.0F, 1.2F, RenderUtil01.calculateValue08(-1, var5));
      if (this.colorSetting.isFlag()) {
         float var37 = var8 + (1.0F - (float)this.index / 255.0F) * var9;
         RenderUtil02.render10(var14 - 1.2F, var37 - 1.0F, var16 + 2.4F, 2.0F, 1.0F, 1.2F, RenderUtil01.calculateValue08(-1, var5));
      }

      this.setFloatValue4(62.0F);
   }

   public void getFlag4(int value) {
      int var2 = RenderUtil01.calculateValue02(value);
      int var3 = RenderUtil01.calculateValue03(value);
      int var4 = RenderUtil01.calculateValue04(value);
      float[] var5 = Color.RGBtoHSB(var2, var3, var4, (float[])null);
      if (!this.flag4 || var5[1] > 0.001F) {
         this.floatValue = var5[0];
      }

      this.floatValue2 = var5[1];
      this.floatValue3 = var5[2];
      this.index = RenderUtil01.calculateValue05(value);
      this.index2 = value;
      this.flag4 = true;
   }

   public void getFloatValue() {
      int var1 = Color.HSBtoRGB(this.floatValue, this.floatValue2, this.floatValue3);
      int var2 = RenderUtil01.calculateValue06(RenderUtil01.calculateValue02(var1), RenderUtil01.calculateValue03(var1), RenderUtil01.calculateValue04(var1), (double)this.index);
      this.colorSetting.setObject(var2);
      this.index2 = var2;
   }

   public void getFlag(float mouseX, float mouseY, float boxX, float boxY, float boxSize, float hueY, float hueHeight, float alphaY, float alphaHeight) {
      if (this.flag) {
         this.floatValue2 = MathHelper.clamp((mouseX - boxX) / boxSize, 0.0F, 1.0F);
         this.floatValue3 = MathHelper.clamp(1.0F - (mouseY - boxY) / boxSize, 0.0F, 1.0F);
      }

      if (this.flag2) {
         this.floatValue = MathHelper.clamp((mouseY - hueY) / hueHeight, 0.0F, 1.0F);
      }

      if (this.flag3 && this.colorSetting.isFlag()) {
         this.index = (int)(MathHelper.clamp(1.0F - (mouseY - alphaY) / alphaHeight, 0.0F, 1.0F) * 255.0F);
      }

   }

   public boolean isFlag() {
      return this.flag || this.flag2 || this.flag3;
   }

   public void perform02(double mouseX, double mouseY, int button) {
      if (button == 0) {
         float var6 = this.getFloatValue() + 6.0F;
         float var7 = this.getFloatValue2() + 10.0F;
         float var8 = 50.0F;
         float var9 = var6 + var8 + 5.0F;
         float var11 = 6.0F;
         float var13 = var9 + var11 + 4.0F;
         float var15 = 6.0F;
         this.flag = MathUtil02.checkCondition01(var6, var7, var8, var8, (float)mouseX, (float)mouseY);
         this.flag2 = MathUtil02.checkCondition01(var9, var7, var11, var8, (float)mouseX, (float)mouseY);
         this.flag3 = this.colorSetting.isFlag() && MathUtil02.checkCondition01(var13, var7, var15, var8, (float)mouseX, (float)mouseY);
         if (this.isFlag()) {
            this.getFlag((float)mouseX, (float)mouseY, var6, var7, var8, var7, var8, var7, var8);
            this.getFloatValue();
         }

      }
   }

   public void perform03(double mouseX, double mouseY, int button) {
      this.flag = false;
      this.flag2 = false;
      this.flag3 = false;
   }

   public boolean checkCondition01() {
      return (Boolean)this.colorSetting.getSupplier().get();
   }
}
