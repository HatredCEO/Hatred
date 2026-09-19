package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;

public class SprintEvent extends Event {
   public boolean flag;

   @Generated
   public void setFlag(boolean sprinting) {
      this.flag = sprinting;
   }

   @Generated
   public boolean isFlag() {
      return this.flag;
   }

   @Generated
   public SprintEvent(boolean sprinting) {
      this.flag = sprinting;
   }
}
