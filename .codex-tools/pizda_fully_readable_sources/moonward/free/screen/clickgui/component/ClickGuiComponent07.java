package moonward.free.screen.clickgui.component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.util.math.MatrixStack;

public class ClickGuiComponent07 extends ClickGuiComponent04 {
   public final MultiBooleanSetting multiBooleanSetting;
   public Map<BooleanSetting, InfinityAnimation> map = new LinkedHashMap();

   public ClickGuiComponent07(MultiBooleanSetting setting) {
      this.multiBooleanSetting = setting;

      for(BooleanSetting var3 : (List)setting.getObject()) {
         this.map.put(var3, new InfinityAnimation(Easing.VALUE_16));
      }

   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      RenderUtil02.render33(Font01.fontRenderer2.getFont(7.0F), this.multiBooleanSetting.getText(), this.floatValue + 6.0F, this.floatValue2 - 0.0F, RenderUtil01.calculateValue08(-1, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
      float var5 = this.getFloatValue() + 6.0F;
      float var6 = this.getFloatValue2() + 9.5F;
      float var7 = 0.0F;

      for(Map.Entry var9 : this.map.entrySet()) {
         if ((Boolean)this.multiBooleanSetting.createBooleanSetting01(((BooleanSetting)var9.getKey()).getText()).getObject()) {
            ((InfinityAnimation)var9.getValue()).setTimestamp(1.0, 250L);
         } else {
            ((InfinityAnimation)var9.getValue()).setTimestamp(0.0, 250L);
         }

         float var10 = Font01.fontRenderer2.getWidth(((BooleanSetting)var9.getKey()).getText(), 6.6F);
         if (var5 + var10 + 2.0F > this.getFloatValue() + this.floatValue3 - 8.0F) {
            var5 = this.getFloatValue() + 6.0F;
            var6 += 12.0F;
            var7 += 12.0F;
         }

         RenderUtil02.render10(var5 - 1.0F, var6 - 1.0F, var10 + 3.0F, 11.0F, 3.0F, 1.5F, RenderUtil01.calculateValue08(RenderUtil01.calculateValue06(36, 36, 44, 255.0), (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
         RenderUtil02.render10(var5 - 1.0F, var6 - 1.0F, var10 + 3.0F, 11.0F, 3.0F, 1.5F, RenderUtil01.calculateValue08(RenderUtil01.calculateValue15(), (int)(this.infinityAnimation.getDoubleValue3() * 255.0F * ((InfinityAnimation)var9.getValue()).getDoubleValue3())));
         RenderUtil02.render34(Font01.fontRenderer2.getFont(6.5F), ((BooleanSetting)var9.getKey()).getText(), var5 + 0.25F, var6 + 1.0F, RenderUtil01.calculateValue08(-1, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
         var5 += var10 + 5.0F;
      }

      this.setFloatValue4(20.0F + var7);
   }

   public void perform02(double mouseX, double mouseY, int button) {
      float var6 = this.getFloatValue() + 6.0F;
      float var7 = this.getFloatValue2() + 9.5F;

      for(Map.Entry var9 : this.map.entrySet()) {
         float var10 = Font01.fontRenderer2.getWidth(((BooleanSetting)var9.getKey()).getText(), 6.6F);
         if (var6 + var10 + 2.0F > this.getFloatValue() + this.floatValue3 - 8.0F) {
            var6 = this.getFloatValue() + 6.0F;
            var7 += 12.0F;
         }

         if (MathUtil02.checkCondition01(var6 - 1.0F, var7 - 1.0F, var10 + 3.0F, 11.0F, (float)mouseX, (float)mouseY)) {
            ((BooleanSetting)var9.getKey()).setObject(!(Boolean)((BooleanSetting)var9.getKey()).getObject());
         }

         var6 += var10 + 5.0F;
      }

   }

   public boolean checkCondition01() {
      return (Boolean)this.multiBooleanSetting.getSupplier().get();
   }
}
