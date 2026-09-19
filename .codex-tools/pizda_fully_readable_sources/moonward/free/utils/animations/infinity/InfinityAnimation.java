package moonward.free.utils.animations.infinity;

import lombok.Generated;
import moonward.free.utils.animations.Easing;

public class InfinityAnimation {
   public Easing easing;
   public long timestamp;
   public long timestamp2;
   public long timestamp3;
   public double doubleValue;
   public double doubleValue2;
   public double doubleValue3;
   public boolean flag;

   public InfinityAnimation(Easing easing, long duration) {
      this.easing = easing;
      this.timestamp3 = System.currentTimeMillis();
      this.timestamp = duration;
   }

   public InfinityAnimation(Easing easing) {
      this.easing = easing;
      this.timestamp3 = System.currentTimeMillis();
   }

   public void setTimestamp2(double destinationValue) {
      this.timestamp2 = System.currentTimeMillis();
      if (this.doubleValue2 != destinationValue) {
         this.doubleValue2 = destinationValue;
         this.setTimestamp3();
      } else {
         this.flag = this.timestamp2 - this.timestamp > this.timestamp3;
         if (this.flag) {
            this.doubleValue3 = destinationValue;
            return;
         }
      }

      double var3 = (Double)this.easing.function.apply(this.getTimestamp3());
      if (this.doubleValue3 > destinationValue) {
         this.doubleValue3 = this.doubleValue - (this.doubleValue - destinationValue) * var3;
      } else {
         this.doubleValue3 = this.doubleValue + (destinationValue - this.doubleValue) * var3;
      }

   }

   public float setTimestamp(double destinationValue, long duration) {
      this.timestamp = duration;
      this.timestamp2 = System.currentTimeMillis();
      if (this.doubleValue2 != destinationValue) {
         this.doubleValue2 = destinationValue;
         this.setTimestamp3();
      } else {
         this.flag = this.timestamp2 - this.timestamp > this.timestamp3;
         if (this.flag) {
            this.doubleValue3 = destinationValue;
            return (float)this.doubleValue3;
         }
      }

      double var5 = (Double)this.easing.function.apply(this.getTimestamp3());
      if (this.doubleValue3 > destinationValue) {
         this.doubleValue3 = this.doubleValue - (this.doubleValue - destinationValue) * var5;
      } else {
         this.doubleValue3 = this.doubleValue + (destinationValue - this.doubleValue) * var5;
      }

      return (float)this.doubleValue3;
   }

   public void perform01(boolean value) {
      this.setTimestamp2(value ? 1.0 : 0.0);
   }

   public double getTimestamp3() {
      return (double)(System.currentTimeMillis() - this.timestamp3) / (double)this.timestamp;
   }

   public void setTimestamp3() {
      this.timestamp3 = System.currentTimeMillis();
      this.doubleValue = this.doubleValue3;
      this.flag = false;
   }

   public float getDoubleValue3() {
      return (float)this.doubleValue3;
   }

   public boolean isFlag() {
      return this.flag;
   }

   @Generated
   public Easing getEasing() {
      return this.easing;
   }

   @Generated
   public long getTimestamp() {
      return this.timestamp;
   }

   @Generated
   public long getTimestamp2() {
      return this.timestamp2;
   }

   @Generated
   public long getTimestamp3() {
      return this.timestamp3;
   }

   @Generated
   public double getDoubleValue() {
      return this.doubleValue;
   }

   @Generated
   public double getDoubleValue2() {
      return this.doubleValue2;
   }

   @Generated
   public boolean isFlag2() {
      return this.flag;
   }

   @Generated
   public void setEasing(Easing easing) {
      this.easing = easing;
   }

   @Generated
   public void setTimestamp(long duration) {
      this.timestamp = duration;
   }

   @Generated
   public void setTimestamp2(long millis) {
      this.timestamp2 = millis;
   }

   @Generated
   public void setTimestamp3(long startTime) {
      this.timestamp3 = startTime;
   }

   @Generated
   public void setDoubleValue(double startValue) {
      this.doubleValue = startValue;
   }

   @Generated
   public void setDoubleValue2(double destinationValue) {
      this.doubleValue2 = destinationValue;
   }

   @Generated
   public void setDoubleValue3(double value) {
      this.doubleValue3 = value;
   }

   @Generated
   public void setFlag(boolean finished) {
      this.flag = finished;
   }

   @Generated
   public boolean checkCondition01(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof InfinityAnimation)) {
         return false;
      } else {
         InfinityAnimation var2 = (InfinityAnimation)o;
         if (!var2.checkCondition02(this)) {
            return false;
         } else if (this.getTimestamp() != var2.getTimestamp()) {
            return false;
         } else if (this.getTimestamp2() != var2.getTimestamp2()) {
            return false;
         } else if (this.getTimestamp3() != var2.getTimestamp3()) {
            return false;
         } else if (Double.compare(this.getDoubleValue(), var2.getDoubleValue()) != 0) {
            return false;
         } else if (Double.compare(this.getDoubleValue2(), var2.getDoubleValue2()) != 0) {
            return false;
         } else if (Float.compare(this.getDoubleValue3(), var2.getDoubleValue3()) != 0) {
            return false;
         } else if (this.isFlag2() != var2.isFlag2()) {
            return false;
         } else {
            Easing var3 = this.getEasing();
            Easing var4 = var2.getEasing();
            if (var3 == null) {
               if (var4 != null) {
                  return false;
               }
            } else if (!var3.equals(var4)) {
               return false;
            }

            return true;
         }
      }
   }

   @Generated
   public boolean checkCondition02(Object other) {
      return other instanceof InfinityAnimation;
   }

   @Generated
   public int calculateValue01() {
      boolean var1 = true;
      int var2 = 1;
      long var3 = this.getTimestamp();
      var2 = var2 * 59 + (int)(var3 >>> 32 ^ var3);
      long var5 = this.getTimestamp2();
      var2 = var2 * 59 + (int)(var5 >>> 32 ^ var5);
      long var7 = this.getTimestamp3();
      var2 = var2 * 59 + (int)(var7 >>> 32 ^ var7);
      long var9 = Double.doubleToLongBits(this.getDoubleValue());
      var2 = var2 * 59 + (int)(var9 >>> 32 ^ var9);
      long var11 = Double.doubleToLongBits(this.getDoubleValue2());
      var2 = var2 * 59 + (int)(var11 >>> 32 ^ var11);
      var2 = var2 * 59 + Float.floatToIntBits(this.getDoubleValue3());
      var2 = var2 * 59 + (this.isFlag2() ? 79 : 97);
      Easing var13 = this.getEasing();
      var2 = var2 * 59 + (var13 == null ? 43 : var13.hashCode());
      return var2;
   }

   @Generated
   public String createString01() {
      String var10000 = String.valueOf(this.getEasing());
      return "InfinityAnimation(easing=" + var10000 + ", duration=" + this.getTimestamp() + ", millis=" + this.getTimestamp2() + ", startTime=" + this.getTimestamp3() + ", startValue=" + this.getDoubleValue() + ", destinationValue=" + this.getDoubleValue2() + ", value=" + this.getDoubleValue3() + ", finished=" + this.isFlag2() + ")";
   }
}
