package moonward.free.hud.windows.components.impl;

import java.util.Objects;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.animations.Animation;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.util.math.MatrixStack;

public class WindowComponent01 extends moonward.free.hud.windows.components.WindowComponent01 {
   public final BooleanSetting booleanSetting;
   public final Animation animation;
   public final String text;

   public WindowComponent01(String name, BooleanSetting setting) {
      this.animation = new Animation(300L, 1.0, false, Easing.VALUE_34);
      this.booleanSetting = setting;
      this.text = name;
      Objects.requireNonNull(setting);
      this.supplier2 = setting::isSupplier;
   }

   public void perform01(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
      this.animation.getFlag((Boolean)this.booleanSetting.getObject());
      RenderUtil02.render33(Font01.fontRenderer.getFont(8.0F), this.text, this.floatValue + 5.0F, this.floatValue2 + 4.0F, RenderUtil01.calculateValue06(255, 255, 255, (double)((int)(255.0F * this.animation.getTimestamp()))));
      RenderUtil02.render01(this.floatValue + this.floatValue3 - 20.0F, this.floatValue2 + 4.5F, 16.0F * this.animation.getTimestamp(), 8.0F, 2.5F, RenderUtil01.calculateValue13((int)((float)((int)(255.0F * this.animation.getTimestamp2())) * this.animation.getTimestamp())));
      RenderUtil02.render01(this.floatValue + this.floatValue3 - 4.0F - 16.0F * this.animation.calculateValue01(), this.floatValue2 + 4.5F, 16.0F * this.animation.calculateValue01(), 8.0F, 2.5F, RenderUtil01.calculateValue06(23, 23, 23, (double)((int)(100.0F * this.animation.getTimestamp()))));
      RenderUtil02.render01(this.floatValue + this.floatValue3 - 19.5F + 8.0F * this.animation.getTimestamp(), this.floatValue2 + 5.0F, 7.0F, 7.0F, 2.5F, RenderUtil01.calculateValue08(-1, (int)(this.animation.getTimestamp() * 255.0F)));
   }

   public void perform02(double mouseX, double mouseY, int button) {
      if (MathUtil02.checkCondition01(this.floatValue + this.floatValue3 - 20.0F, this.floatValue2 + 3.5F, 16.0F, 8.0F, (float)mouseX, (float)mouseY) && button == 0) {
         this.booleanSetting.setObject(!(Boolean)this.booleanSetting.getObject());
      }

   }
}
