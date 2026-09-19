package moonward.free.hud.windows;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import moonward.free.hud.windows.components.WindowComponent01;
import moonward.free.hud.windows.components.impl.WindowComponent02;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.utils.animations.Animation;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import net.minecraft.client.gui.DrawContext;

public class HudWindow01 {
   public float floatValue;
   public float floatValue2;
   public float floatValue3;
   public float floatValue4;
   public final List<Setting<?>> list;
   public final List<WindowComponent01> list2 = new ArrayList();
   public final Animation animation;

   public HudWindow01(float x, float y, float width, float height, List<Setting<?>> settings) {
      this.animation = new Animation(300L, 1.0, true, Easing.VALUE_30);
      this.floatValue = x;
      this.floatValue2 = y;
      this.floatValue3 = width;
      this.floatValue4 = height;
      this.list = settings;

      for(Setting var7 : settings) {
         if (var7 instanceof BooleanSetting) {
            this.list2.add(new moonward.free.hud.windows.components.impl.WindowComponent01(var7.getText(), (BooleanSetting)var7));
         } else if (var7 instanceof MultiBooleanSetting) {
            this.list2.add(new WindowComponent02(var7.getText(), (MultiBooleanSetting)var7));
         }
      }

   }

   public void getAnimation(DrawContext context, int mouseX, int mouseY) {
      RenderUtil02.render09(this.getFloatValue() + (this.getFloatValue3() - this.getFloatValue3()), this.getFloatValue2() + (this.getList2() - this.getList2()), this.getFloatValue3(), this.getList2(), 3.5F, RenderUtil01.calculateValue06(0, 0, 0, (double)((int)(200.0F * this.animation.getTimestamp()))), (int)(255.0F * this.animation.getTimestamp()));
      float var4 = this.floatValue2;

      for(WindowComponent01 var6 : this.list2) {
         if ((Boolean)var6.supplier2.get()) {
            var6.setFloatValue(this.floatValue);
            var6.setFloatValue2(var4);
            var6.setFloatValue3(this.floatValue3);
            var6.setFloatValue4(this.floatValue4);
            var6.setAnimation(this.animation);
            var6.perform01(context.getMatrices(), mouseX, mouseY, 0.0F);
            var4 += var6.getFloatValue4() + 4.5F;
         }
      }

   }

   public void getAnimation() {
      this.animation.getFlag(false);
   }

   public boolean isAnimation() {
      return this.animation.isMathUtil03(false) && this.animation.getTimestamp() <= 0.01F;
   }

   public void getList2(double mouseX, double mouseY, int button) {
      for(WindowComponent01 var7 : this.list2) {
         var7.perform02(mouseX, mouseY, button);
      }

   }

   public float getList2() {
      float var1 = 0.0F;

      for(WindowComponent01 var3 : this.list2) {
         if ((Boolean)var3.supplier2.get()) {
            var1 += var3.getFloatValue4() + (Float)var3.supplier.get() + 4.5F;
         }
      }

      return var1;
   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }

   @Generated
   public float getFloatValue2() {
      return this.floatValue2;
   }

   @Generated
   public float getFloatValue3() {
      return this.floatValue3;
   }

   @Generated
   public float getFloatValue4() {
      return this.floatValue4;
   }

   @Generated
   public List<Setting<?>> getList() {
      return this.list;
   }

   @Generated
   public List<WindowComponent01> getList2() {
      return this.list2;
   }

   @Generated
   public Animation getAnimation() {
      return this.animation;
   }

   @Generated
   public void setFloatValue(float x) {
      this.floatValue = x;
   }

   @Generated
   public void setFloatValue2(float y) {
      this.floatValue2 = y;
   }

   @Generated
   public void setFloatValue3(float width) {
      this.floatValue3 = width;
   }

   @Generated
   public void setFloatValue4(float height) {
      this.floatValue4 = height;
   }
}
