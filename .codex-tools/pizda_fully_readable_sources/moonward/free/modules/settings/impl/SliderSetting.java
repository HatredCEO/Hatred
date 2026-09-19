package moonward.free.modules.settings.impl;

import java.util.function.Supplier;
import lombok.Generated;
import moonward.free.modules.settings.Setting;

public class SliderSetting extends Setting<Float> {
   public final float floatValue;
   public final float floatValue2;
   public final float floatValue3;
   public boolean flag;

   public SliderSetting(String name, float defaultValue, float min, float max, float increment) {
      super(name, defaultValue);
      this.floatValue = min;
      this.floatValue2 = max;
      this.floatValue3 = increment;
   }

   public SliderSetting(String name, float defaultValue, float min, float max, float increment, Supplier<Boolean> visible) {
      super(name, defaultValue, visible);
      this.floatValue = min;
      this.floatValue2 = max;
      this.floatValue3 = increment;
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
   public boolean isFlag() {
      return this.flag;
   }

   @Generated
   public void setFlag(boolean active) {
      this.flag = active;
   }
}
