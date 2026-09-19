package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;

public class MouseButtonEvent extends Event {
   public int index;
   public int index2;

   @Generated
   public MouseButtonEvent(int button, int action) {
      this.index = button;
      this.index2 = action;
   }

   @Generated
   public int getIndex() {
      return this.index;
   }

   @Generated
   public int getIndex2() {
      return this.index2;
   }
}
