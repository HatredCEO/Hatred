package moonward.free.screen.clickgui.component;

import java.util.LinkedHashMap;
import java.util.Map;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.util.math.MatrixStack;

public class ClickGuiComponent06 extends ClickGuiComponent04 {
   public SettingGroup<?> settingGroup;
   public Map<Enum<?>, InfinityAnimation> map = new LinkedHashMap();

   public ClickGuiComponent06(SettingGroup<?> setting) {
      this.settingGroup = setting;

      for(Enum var5 : setting.getValues01()) {
         this.map.put(var5, new InfinityAnimation(Easing.VALUE_16));
      }

   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      RenderUtil02.render34(Font01.fontRenderer2.getFont(7.0F), this.settingGroup.getText(), this.floatValue + 6.0F, this.floatValue2, RenderUtil01.calculateValue08(-1, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
      float var5 = this.getFloatValue() + 6.0F;
      float var6 = this.getFloatValue2() + 9.5F;
      float var7 = 0.0F;

      for(Map.Entry var9 : this.map.entrySet()) {
         if (((Enum)this.settingGroup.getObject()).equals(var9.getKey())) {
            ((InfinityAnimation)var9.getValue()).setTimestamp(1.0, 250L);
         } else {
            ((InfinityAnimation)var9.getValue()).setTimestamp(0.0, 250L);
         }

         float var10 = Font01.fontRenderer2.getWidth(((SettingVisibility)var9.getKey()).getName(), 6.6F);
         if (var5 + var10 + 2.0F > this.getFloatValue() + this.floatValue3 - 2.0F) {
            var5 = this.getFloatValue() + 6.0F;
            var6 += 12.0F;
            var7 += 12.0F;
         }

         RenderUtil02.render10(var5 - 1.0F, var6 - 1.0F, var10 + 3.5F, 11.0F, 3.0F, 1.5F, RenderUtil01.calculateValue08(RenderUtil01.calculateValue06(36, 36, 44, 255.0), (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
         RenderUtil02.render10(var5 - 1.0F, var6 - 1.0F, var10 + 3.5F, 11.0F, 3.0F, 1.5F, RenderUtil01.calculateValue08(RenderUtil01.calculateValue15(), (int)(this.infinityAnimation.getDoubleValue3() * 255.0F * ((InfinityAnimation)var9.getValue()).getDoubleValue3())));
         RenderUtil02.render34(Font01.fontRenderer2.getFont(6.5F), ((SettingVisibility)var9.getKey()).getName(), var5 + 0.5F, var6 + 1.0F, RenderUtil01.calculateValue08(-1, (int)(this.infinityAnimation.getDoubleValue3() * 255.0F)));
         var5 += var10 + 5.0F;
      }

      this.setFloatValue4(20.0F + var7);
   }

   public void perform02(double mouseX, double mouseY, int button) {
      float var6 = this.getFloatValue() + 6.0F;
      float var7 = this.getFloatValue2() + 9.5F;

      for(Map.Entry var9 : this.map.entrySet()) {
         float var10 = Font01.fontRenderer2.getWidth(((SettingVisibility)var9.getKey()).getName(), 6.6F);
         if (var6 + var10 + 2.0F > this.getFloatValue() + this.floatValue3 - 2.0F) {
            var6 = this.getFloatValue() + 6.0F;
            var7 += 12.0F;
         }

         if (MathUtil02.checkCondition01(var6 - 1.0F, var7 - 1.0F, var10 + 3.5F, 11.0F, (float)mouseX, (float)mouseY)) {
            this.settingGroup.perform02(((SettingVisibility)var9.getKey()).getName());
         }

         var6 += var10 + 5.0F;
      }

   }

   public boolean checkCondition01() {
      return (Boolean)this.settingGroup.getSupplier().get();
   }
}
