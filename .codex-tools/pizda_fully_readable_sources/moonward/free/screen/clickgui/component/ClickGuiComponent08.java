package moonward.free.screen.clickgui.component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class ClickGuiComponent08 extends ClickGuiComponent04 {
   public final SliderSetting sliderSetting;
   public final InfinityAnimation infinityAnimation;
   public final InfinityAnimation infinityAnimation2;
   public boolean flag;

   public ClickGuiComponent08(SliderSetting setting) {
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_25, 220L);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_16, 280L);
      this.sliderSetting = setting;
   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      int var5 = Math.max(0, (new BigDecimal(String.valueOf(this.sliderSetting.getFloatValue3()))).scale());
      BigDecimal var6 = (new BigDecimal(Float.toString((Float)this.sliderSetting.getObject()))).setScale(var5, RoundingMode.HALF_UP).stripTrailingZeros();
      float var7 = Font01.fontRenderer2.getWidth(this.sliderSetting.getText(), 7.0F);
      float var8 = this.getFloatValue3() - 12.0F;
      if (var7 > var8 * 0.6F) {
         RenderUtil02.render42(Font01.fontRenderer2.getFont(7.0F), this.sliderSetting.getText(), this.getFloatValue() + 6.0F, this.getFloatValue2() + 1.0F, RenderUtil01.calculateValue08(-1, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)), 0.6F, 1.0F, var8);
      } else {
         RenderUtil02.render34(Font01.fontRenderer2.getFont(7.0F), this.sliderSetting.getText(), this.getFloatValue() + 6.0F, this.getFloatValue2() + 1.0F, RenderUtil01.calculateValue08(-1, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
      }

      RenderUtil02.render34(Font01.fontRenderer2.getFont(7.0F), var6.toPlainString(), this.getFloatValue() + this.getFloatValue3() - 6.0F - Font01.fontRenderer2.getWidth(var6.toPlainString(), 7.0F), this.getFloatValue2() + 1.0F, RenderUtil01.calculateValue08(-1, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
      this.infinityAnimation.setTimestamp2(this.flag ? 1.0 : 0.0);
      this.infinityAnimation2.setTimestamp2(this.flag ? 1.0 : 0.0);
      float var9 = this.infinityAnimation.getDoubleValue3();
      float var10 = this.infinityAnimation2.getDoubleValue3();
      float var11 = this.getFloatValue() + 6.0F;
      float var12 = this.getFloatValue3() - 12.0F;
      float var13 = 4.0F + var9 * 1.35F;
      float var14 = this.getFloatValue2() + 10.0F - var9 * 0.65F;
      float var15 = (var12 - 2.0F) * ((Float)this.sliderSetting.getObject() - this.sliderSetting.getFloatValue()) / (this.sliderSetting.getFloatValue2() - this.sliderSetting.getFloatValue());
      int var16 = (int)(this.infinityAnimation.getDoubleValue3() * 255.0F);
      float var17 = (float)((Math.sin((double)((float)System.currentTimeMillis() + partialTicks * 40.0F) / 95.0) * 0.5 + 0.5) * (double)var10);
      int var18 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue06(38, 38, 48, 255.0), var16);
      int var19 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue29(RenderUtil01.calculateValue15(), -1, 0.18F * var17 + 0.1F * var9), var16);
      RenderUtil02.render10(var11, var14, var12, var13, 2.0F + var9, 1.25F, var18);
      RenderUtil02.render10(var11, var14, Math.max(0.5F, var15), var13, 1.0F + var9, 1.25F, var19);
      float var20 = 6.0F + var9 * 1.6F + var17 * 0.8F;
      float var21 = var11 + MathHelper.clamp(var15 - var20 / 2.0F, 0.0F, var12 - var20);
      float var22 = var14 + (var13 - var20) / 2.0F;
      int var23 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue29(-1, RenderUtil01.calculateValue15(), 0.25F * var9), var16);
      RenderUtil02.render10(var21, var22 + 0.5F, var20, var20 - 1.0F, var20 / 8.0F, 1.25F, var23);
      if (this.flag) {
         BigDecimal var24 = BigDecimal.valueOf((double)(((float)mouseX - var11) / (var12 - 2.0F) * (this.sliderSetting.getFloatValue2() - this.sliderSetting.getFloatValue()) + this.sliderSetting.getFloatValue()));
         BigDecimal var25 = BigDecimal.valueOf((double)this.sliderSetting.getFloatValue3());
         BigDecimal var26 = var24.divide(var25, 0, RoundingMode.HALF_UP);
         this.sliderSetting.setObject((float)MathHelper.clamp(var26.multiply(var25).doubleValue(), (double)this.sliderSetting.getFloatValue(), (double)this.sliderSetting.getFloatValue2()));
      }

      this.setFloatValue4(15.0F);
   }

   public void perform02(double mouseX, double mouseY, int button) {
      float var6 = this.infinityAnimation.getDoubleValue3();
      float var7 = this.getFloatValue2() + 10.0F - var6 * 0.65F;
      float var8 = 6.0F + var6 * 1.35F;
      if (MathUtil02.checkCondition01(this.getFloatValue() + 6.0F, var7, this.getFloatValue3() - 12.0F, var8, (float)mouseX, (float)mouseY)) {
         this.flag = true;
      }

   }

   public void perform03(double mouseX, double mouseY, int button) {
      this.flag = false;
   }

   public void perform05(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         this.flag = false;
      }

   }

   public boolean checkCondition01() {
      return (Boolean)this.sliderSetting.getSupplier().get();
   }
}
