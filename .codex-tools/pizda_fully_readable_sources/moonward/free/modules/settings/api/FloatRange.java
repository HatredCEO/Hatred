package moonward.free.modules.settings.api;

import lombok.Generated;

public class FloatRange {
   public float floatValue;
   public float floatValue2;

   @Generated
   public FloatRange(float x, float y) {
      this.floatValue = x;
      this.floatValue2 = y;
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
   public void setFloatValue(float x) {
      this.floatValue = x;
   }

   @Generated
   public void setFloatValue2(float y) {
      this.floatValue2 = y;
   }
}
