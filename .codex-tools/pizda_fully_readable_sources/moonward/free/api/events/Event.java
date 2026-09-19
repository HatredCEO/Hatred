package moonward.free.api.events;

import lombok.Generated;

public class Event {
   public boolean cancelled;

   public void cancel() {
      this.cancelled = true;
   }

   public void reset() {
      this.cancelled = false;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }
}
