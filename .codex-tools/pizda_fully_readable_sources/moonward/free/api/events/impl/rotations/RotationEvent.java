package moonward.free.api.events.impl.rotations;

import lombok.Generated;
import moonward.free.api.events.Event;

public class RotationEvent extends Event {
   public float floatValue;
   public float floatValue2;
   public float floatValue3;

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
   public void setFloatValue(float yaw) {
      this.floatValue = yaw;
   }

   @Generated
   public void setFloatValue2(float pitch) {
      this.floatValue2 = pitch;
   }

   @Generated
   public void setFloatValue3(float partialTicks) {
      this.floatValue3 = partialTicks;
   }

   @Generated
   public RotationEvent(float yaw, float pitch, float partialTicks) {
      this.floatValue = yaw;
      this.floatValue2 = pitch;
      this.floatValue3 = partialTicks;
   }
}
