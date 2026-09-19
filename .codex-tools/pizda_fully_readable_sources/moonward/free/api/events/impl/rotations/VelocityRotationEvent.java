package moonward.free.api.events.impl.rotations;

import lombok.Generated;
import moonward.free.api.events.Event;

public class VelocityRotationEvent extends Event {
   public float floatValue;
   public float floatValue2;

   @Generated
   public VelocityRotationEvent(float yaw, float pitch) {
      this.floatValue = yaw;
      this.floatValue2 = pitch;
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
   public void setFloatValue(float yaw) {
      this.floatValue = yaw;
   }

   @Generated
   public void setFloatValue2(float pitch) {
      this.floatValue2 = pitch;
   }
}
