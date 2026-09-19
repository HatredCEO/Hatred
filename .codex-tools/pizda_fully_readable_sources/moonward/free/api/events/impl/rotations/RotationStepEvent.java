package moonward.free.api.events.impl.rotations;

import lombok.Generated;
import moonward.free.api.events.Event;

public class RotationStepEvent extends Event {
   public float floatValue;

   @Generated
   public RotationStepEvent(float yaw) {
      this.floatValue = yaw;
   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }

   @Generated
   public void setFloatValue(float yaw) {
      this.floatValue = yaw;
   }
}
