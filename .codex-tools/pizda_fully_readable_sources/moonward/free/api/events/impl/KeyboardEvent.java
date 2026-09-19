package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;

public class KeyboardEvent extends Event {
   public int index;
   public int index2;
   public int index3;

   @Generated
   public KeyboardEvent(int key, int action, int modifiers) {
      this.index = key;
      this.index2 = action;
      this.index3 = modifiers;
   }

   @Generated
   public int getIndex() {
      return this.index;
   }

   @Generated
   public int getIndex2() {
      return this.index2;
   }

   @Generated
   public int getIndex3() {
      return this.index3;
   }
}
