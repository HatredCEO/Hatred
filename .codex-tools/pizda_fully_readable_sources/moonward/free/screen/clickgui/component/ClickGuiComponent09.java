package moonward.free.screen.clickgui.component;

import moonward.free.managers.theme.Theme;
import moonward.free.modules.settings.impl.ModeSetting;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.render.fonts.FontLoader;
import net.minecraft.client.util.math.MatrixStack;

public class ClickGuiComponent09 extends ClickGuiComponent04 {
   public ModeSetting modeSetting;

   public ClickGuiComponent09(ModeSetting option) {
      this.modeSetting = option;
   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      RenderUtil02.render33(Font01.fontRenderer2.getFont(8.0F), "Темы", this.floatValue + 6.0F, this.floatValue2 + 3.0F, RenderUtil01.calculateValue08(RenderUtil01.calculateValue15(), (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
      RenderUtil02.render01(this.floatValue + 6.0F, this.floatValue2, this.floatValue3 - 12.0F, 1.5F, 0.5F, RenderUtil01.calculateValue08(RenderUtil01.calculateValue15(), (int)(this.infinityAnimation.getDoubleValue3() * 180.0F)));
      float var5 = 0.0F;
      float var6 = this.getFloatValue() + 8.0F;
      float var7 = this.getFloatValue2() + 8.0F;
      float var8 = this.floatValue3 - 16.0F;
      float var9 = 18.0F;
      float var10 = -4.0F;
      int var11 = 0;

      for(Theme var15 : this.modeSetting.values) {
         float var16 = var7 + (float)var11 * (var9 + var10);
         var15.floatValue = var6;
         var15.floatValue2 = var16;
         float var17 = var16 + (var9 - 7.0F) / 2.0F;
         float var18 = var6 - 1.0F;
         FontLoader var19 = Font01.fontRenderer2.getFont(6.5F);
         FontLoader var20 = Font01.fontRenderer7.getFont(12.5F);
         RenderUtil02.render33(var19, var15.text, var18, var17, RenderUtil01.calculateValue08(16777215, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
         float var21 = var19.getWidth(var15.text);
         boolean var22 = this.modeSetting.getTheme() == var15;
         var15.infinityAnimation2.setTimestamp(var22 ? 1.0 : 0.0, 350L);
         float var23 = var15.infinityAnimation2.getDoubleValue3();
         if (var23 > 0.001F) {
            float var24 = var18 + var21 + 2.0F;
            int var25 = (int)(this.infinityAnimation.getDoubleValue3() * 255.0F * var23);
            float var26 = var17 - 2.0F + (1.0F - var23) * 3.0F;
            RenderUtil02.render33(var20, "D", var24, var26, RenderUtil01.calculateValue08(16777215, var25));
         }

         float var30 = 22.0F;
         float var31 = 10.0F;
         float var32 = var6 + var8 - var30 - 2.0F;
         float var27 = var16 + (var9 - var31) / 1.8F;
         int var28 = RenderUtil01.calculateValue08(var15.index, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F));
         int var29 = RenderUtil01.calculateValue08(var15.index2, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F));
         RenderUtil02.render16(var32, var27, var30, var31, 4.0F, var28, var29, var28, var29);
         var5 += var9 + var10;
         ++var11;
      }

      this.setFloatValue4(var5 + 8.0F);
   }

   public void perform02(double mouseX, double mouseY, int button) {
      float var6 = this.getFloatValue() + 8.0F;
      float var7 = this.getFloatValue2() + 8.0F;
      float var8 = this.floatValue3 - 16.0F;
      float var9 = 18.0F;
      float var10 = -4.0F;
      int var11 = 0;

      for(Theme var15 : this.modeSetting.values) {
         float var16 = var7 + (float)var11 * (var9 + var10);
         if (MathUtil02.checkCondition01(var6, var16, var8, var9, (float)mouseX, (float)mouseY) && this.modeSetting.getTheme() != var15) {
            var15.infinityAnimation.setDoubleValue3(0.0);
            this.modeSetting.getTheme(var15);
         }

         ++var11;
      }

   }

   public void perform03(double mouseX, double mouseY, int button) {
   }

   public void perform04(double mouseX, double mouseY, double delta) {
   }

   public void perform05(int keyCode, int scanCode, int modifiers) {
   }

   public boolean checkCondition01() {
      return (Boolean)this.modeSetting.getSupplier().get();
   }
}
