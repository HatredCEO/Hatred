package moonward.free.screen.clickgui.component;

import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.util.math.MatrixStack;

public class ClickGuiComponent02 extends ClickGuiComponent04 {
   public BooleanSetting booleanSetting;
   public boolean flag;

   public ClickGuiComponent02(BooleanSetting setting) {
      this.booleanSetting = setting;
   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      int var5 = (int)(this.infinityAnimation.getDoubleValue3() * 255.0F);
      float var6 = this.getFloatValue3() - 12.0F;
      RenderUtil02.render42(Font01.fontRenderer2.getFont(7.0F), this.flag ? "Binding..." : this.booleanSetting.getText(), this.floatValue + 6.0F, this.floatValue2 + 3.0F, RenderUtil01.calculateValue08(-1, var5), 0.6F, 1.0F, var6);
      float var7 = 9.0F;
      float var8 = this.floatValue + this.floatValue3 - var7 - 3.0F;
      float var9 = this.floatValue2 + 2.5F;
      int var10 = RenderUtil01.calculateValue06(30, 30, 38, (double)var5);
      RenderUtil02.render10(var8, var9, var7, var7, 2.0F, 1.25F, var10);
      float var11 = this.booleanSetting.infinityAnimation.getDoubleValue3();
      if (var11 > 0.01F) {
         int var12 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue15(), (int)((float)var5 * var11));
         float var13 = 1.5F;
         RenderUtil02.render10(var8 + var13, var9 + var13, var7 - var13 * 2.0F, var7 - var13 * 2.0F, 1.5F, 1.25F, var12);
      }

      this.setFloatValue4(14.0F);
   }

   public void perform02(double mouseX, double mouseY, int button) {
      if (MathUtil02.checkCondition01(this.floatValue + this.floatValue3 - 12.0F, this.floatValue2 + 2.5F, 9.0F, 9.0F, (float)mouseX, (float)mouseY)) {
         if (button == 0) {
            this.booleanSetting.setObject(!(Boolean)this.booleanSetting.getObject());
         }

         if (button == 2) {
            this.flag = !this.flag;
         }
      } else if (this.flag && button == 2) {
         this.flag = false;
      }

   }

   public void perform05(int keyCode, int scanCode, int modifiers) {
      if (this.flag) {
         if (keyCode == 256) {
            this.flag = false;
            return;
         }

         if (keyCode == 261) {
            this.booleanSetting.bind = new Bind(-1, false);
            this.flag = false;
            return;
         }

         this.booleanSetting.bind = new Bind(keyCode, false);
         this.flag = false;
      }

   }

   public boolean checkCondition01() {
      return (Boolean)this.booleanSetting.getSupplier().get();
   }
}
