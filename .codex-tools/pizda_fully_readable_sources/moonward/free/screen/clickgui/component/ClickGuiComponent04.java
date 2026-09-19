package moonward.free.screen.clickgui.component;

import java.util.function.Supplier;
import lombok.Generated;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;

public abstract class ClickGuiComponent04 implements ClickGuiComponent05 {
   public float floatValue;
   public float floatValue2;
   public float floatValue3;
   public float floatValue4;
   public Supplier<Float> supplier = () -> 0.0F;
   public Supplier<Boolean> supplier2 = () -> true;
   public final InfinityAnimation infinityAnimation;
   public final InfinityAnimation infinityAnimation2;

   public ClickGuiComponent04() {
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_7);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_7);
   }

   public boolean checkCondition01() {
      return true;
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
