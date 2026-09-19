package moonward.free.utils.animations;

import lombok.Generated;
import moonward.free.utils.math.MathUtil03;

public class Animation {
   public final MathUtil03 mathUtil03 = new MathUtil03();
   public long timestamp;
   public final Easing easing;
   public boolean flag;
   public double doubleValue;

   public Animation(long duration, double value, boolean forward, Easing easing) {
      this.timestamp = duration;
      this.doubleValue = value;
      this.flag = forward;
      this.easing = easing;
   }

   public void getFlag(boolean forward) {
      if (this.flag != forward) {
         long var2 = this.getMathUtil03();
         this.flag = forward;
         if (forward) {
            this.mathUtil03.setTimestamp(System.currentTimeMillis() - var2);
         } else {
            this.mathUtil03.setTimestamp(System.currentTimeMillis() - (this.timestamp - var2));
         }
      }

   }

   public long getMathUtil03() {
      long var1 = Math.max(0L, this.mathUtil03.getTimestamp());
      return this.flag ? Math.min(this.timestamp, var1) : Math.max(0L, this.timestamp - var1);
   }

   public boolean isMathUtil03(boolean forward) {
      return this.mathUtil03.isTimestamp(this.timestamp) && forward == this.flag;
   }

   public boolean isMathUtil03() {
      return this.mathUtil03.isTimestamp(this.timestamp) && this.flag;
   }

   public float getTimestamp() {
      if (this.timestamp == 0L) {
         return this.flag ? (float)this.doubleValue : 0.0F;
      } else {
         double var1 = (double)this.getMathUtil03() / (double)this.timestamp;
         return (float)(this.easing.apply(var1) * this.doubleValue);
      }
   }

   public float getTimestamp2() {
      if (this.timestamp == 0L) {
         return this.flag ? (float)this.doubleValue : 0.0F;
      } else {
         double var1 = (double)this.getMathUtil03() / (double)this.timestamp;
         return (float)(var1 * this.doubleValue);
      }
   }

   public float calculateValue01() {
      return 1.0F - this.getTimestamp();
   }

   public void getMathUtil03() {
      this.mathUtil03.setTimestamp();
   }

   public void perform01() {
      if (this.isMathUtil03()) {
         this.getFlag(false);
      } else if (this.isMathUtil03(false)) {
         this.getFlag(true);
      }

   }

   @Generated
   public void setTimestamp(long duration) {
      this.timestamp = duration;
   }

   @Generated
   public void setDoubleValue(double value) {
      this.doubleValue = value;
   }
}
