package moonward.free.hud.windows.components.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.utils.animations.Animation;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.util.math.MatrixStack;

public class WindowComponent02 extends moonward.free.hud.windows.components.WindowComponent01 {
   public final MultiBooleanSetting multiBooleanSetting;
   public final Map<BooleanSetting, Animation> map = new HashMap();
   public final String text;

   public WindowComponent02(String name, MultiBooleanSetting setting) {
      this.text = name;
      this.multiBooleanSetting = setting;

      for(BooleanSetting var4 : (List)setting.getObject()) {
         this.map.put(var4, new Animation(300L, 1.0, false, Easing.VALUE_30));
      }

      this.supplier = () -> (float)((List)setting.getObject()).size() * 14.0F;
      Objects.requireNonNull(setting);
      this.supplier2 = setting::isSupplier;
   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      RenderUtil02.render33(Font01.fontRenderer3.getFont(7.5F), this.multiBooleanSetting.getText(), this.floatValue + 5.0F, this.floatValue2 + 3.5F, -1);
      RenderUtil02.render33(Font01.fontRenderer3.getFont(7.5F), "(" + this.multiBooleanSetting.createList01().size() + "/" + ((List)this.multiBooleanSetting.getObject()).size() + ")", this.floatValue + this.floatValue3 - Font01.fontRenderer3.getWidth("(" + this.multiBooleanSetting.createList01().size() + "/" + ((List)this.multiBooleanSetting.getObject()).size() + ")", 7.5F) - 5.0F, this.floatValue2 + 3.5F, -1);
      float var5 = this.floatValue4;

      for(BooleanSetting var7 : (List)this.multiBooleanSetting.getObject()) {
         Animation var8 = (Animation)this.map.get(var7);
         var8.getFlag((Boolean)var7.getObject());
         RenderUtil02.render33(Font01.fontRenderer7.getFont(10.0F), "D", this.floatValue + this.floatValue3 - 14.0F, this.floatValue2 + var5 + 3.5F, RenderUtil01.calculateValue06(255, 255, 255, (double)((int)(255.0F * var8.getTimestamp()))));
         RenderUtil02.render33(Font01.fontRenderer3.getFont(7.5F), var7.getText(), this.floatValue + 6.0F, this.floatValue2 + var5 + 3.5F, -1);
         var5 += 14.0F;
      }

   }

   public void perform02(double mouseX, double mouseY, int button) {
      if (button == 0) {
         float var6 = this.floatValue4;

         for(BooleanSetting var8 : (List)this.multiBooleanSetting.getObject()) {
            if (MathUtil02.checkCondition01(this.floatValue, this.floatValue2 + var6, this.floatValue3, 14.0F, (float)mouseX, (float)mouseY)) {
               var8.setObject(!(Boolean)var8.getObject());
               break;
            }

            var6 += 14.0F;
         }
      }

   }
}
