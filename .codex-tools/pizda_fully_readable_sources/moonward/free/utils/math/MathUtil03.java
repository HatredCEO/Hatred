package moonward.free.utils.math;

import lombok.Generated;

public class MathUtil03 {
   public long timestamp = System.currentTimeMillis();

   public void setTimestamp() {
      this.timestamp = System.currentTimeMillis();
   }

   public boolean isTimestamp(long time) {
      return System.currentTimeMillis() - this.timestamp > time;
   }

   public long getTimestamp() {
      return System.currentTimeMillis() - this.timestamp;
   }

   public boolean isTimestamp() {
      return this.timestamp < System.currentTimeMillis();
   }

   @Generated
   public void setTimestamp(long startTime) {
      this.timestamp = startTime;
   }
}
