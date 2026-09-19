package moonward.free.api.events.impl.rotations;

import lombok.Generated;
import moonward.free.api.events.Event;

public class MoveVectorEvent extends Event {
   public double doubleValue;
   public double doubleValue2;

   @Generated
   public double getDoubleValue() {
      return this.doubleValue;
   }

   @Generated
   public double getDoubleValue2() {
      return this.doubleValue2;
   }

   @Generated
   public void setDoubleValue(double yaw) {
      this.doubleValue = yaw;
   }

   @Generated
   public void setDoubleValue2(double pitch) {
      this.doubleValue2 = pitch;
   }

   @Generated
   public MoveVectorEvent(double yaw, double pitch) {
      this.doubleValue = yaw;
      this.doubleValue2 = pitch;
   }
}
