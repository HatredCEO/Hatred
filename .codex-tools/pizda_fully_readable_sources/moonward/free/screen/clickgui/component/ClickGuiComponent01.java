package moonward.free.screen.clickgui.component;

import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.impl.BindSetting;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.util.math.MatrixStack;

public class ClickGuiComponent01 extends ClickGuiComponent04 {
   public BindSetting bindSetting;
   public boolean flag;

   public ClickGuiComponent01(BindSetting setting) {
      this.bindSetting = setting;
   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      String var5 = "Нету...";
      if (((Bind)this.bindSetting.getObject()).getIndex() != -1) {
         var5 = ((Bind)this.bindSetting.getObject()).getIndex().replace("_", " ");
      }

      if (this.flag) {
         var5 = "...";
      }

      float var6 = this.getFloatValue() + this.floatValue3 - 2.0F - Font01.fontRenderer2.getWidth(var5, 7.0F) - 6.0F;
      float var7 = this.getFloatValue2() + 0.5F;
      if (Font01.fontRenderer2.getWidth(var5, 7.0F) > 24.0F) {
         var6 = this.getFloatValue() + 4.0F;
         var7 = this.getFloatValue2() + 9.0F;
      }

      RenderUtil02.render01(var6, var7 - 0.5F, Font01.fontRenderer2.getWidth(var5, 7.0F) + 6.0F, 11.0F, 3.0F, RenderUtil01.calculateValue08(RenderUtil01.calculateValue06(30, 30, 38, 255.0), (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
      RenderUtil02.render01(var6, var7 - 0.5F, Font01.fontRenderer2.getWidth(var5, 7.0F) + 6.0F, 11.0F, 3.0F, RenderUtil01.calculateValue08(RenderUtil01.calculateValue15(), (int)(this.infinityAnimation.getDoubleValue3() * 150.0F)));
      RenderUtil02.render34(Font01.fontRenderer2.getFont(7.0F), var5, var6 + 3.0F, var7 + 1.5F, RenderUtil01.calculateValue08(-1, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
      RenderUtil02.render34(Font01.fontRenderer2.getFont(7.0F), this.bindSetting.getText(), this.getFloatValue() + 6.0F, Font01.fontRenderer2.getWidth(var5, 7.0F) > 24.0F ? this.getFloatValue2() - 0.5F : this.getFloatValue2() + 2.0F, RenderUtil01.calculateValue08(-1, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
      this.setFloatValue4(Font01.fontRenderer2.getWidth(var5, 7.0F) > 24.0F ? 18.0F : 12.0F);
   }

   public void perform02(double mouseX, double mouseY, int button) {
      String var6 = "Нема";
      if (((Bind)this.bindSetting.getObject()).getIndex() != -1) {
         var6 = ((Bind)this.bindSetting.getObject()).getIndex().replace("_", " ");
      }

      if (this.flag) {
         var6 = "...";
      }

      if (this.flag) {
         if (button != 0) {
            this.bindSetting.setObject(new Bind(button, true));
         }

         this.flag = false;
      }

      float var7 = this.getFloatValue() + this.floatValue3 - 2.0F - Font01.fontRenderer2.getWidth(var6, 7.0F) - 6.0F;
      float var8 = this.getFloatValue2() + 0.5F;
      if (Font01.fontRenderer2.getWidth(var6, 7.0F) > 24.0F) {
         var7 = this.getFloatValue() + 4.0F;
         var8 = this.getFloatValue2() + 9.0F;
      }

      if (MathUtil02.checkCondition01(var7, var8 - 0.5F, Font01.fontRenderer2.getWidth(var6, 7.3F) + 6.0F, 11.0F, (float)mouseX, (float)mouseY) && button == 0) {
         this.flag = !this.flag;
      }

   }

   public void perform05(int keyCode, int scanCode, int modifiers) {
      if (this.flag) {
         if (keyCode != 256 && keyCode != 261) {
            this.bindSetting.setObject(new Bind(keyCode, false));
         }

         if (keyCode == 261) {
            this.bindSetting.setObject(new Bind(-1, false));
         }

         this.flag = false;
      }

   }

   public boolean checkCondition01() {
      return (Boolean)this.bindSetting.getSupplier().get();
   }
}
