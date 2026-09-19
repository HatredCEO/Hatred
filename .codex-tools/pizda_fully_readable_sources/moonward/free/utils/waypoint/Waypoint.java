package moonward.free.utils.waypoint;

import lombok.Generated;

public class Waypoint {
   public String text;
   public final double doubleValue;
   public final double doubleValue2;

   public Waypoint(String name, double x, double z) {
      this.text = name;
      this.doubleValue = x;
      this.doubleValue2 = z;
   }

   public Waypoint(double x, double z) {
      this.doubleValue = x;
      this.doubleValue2 = z;
   }

   @Generated
   public String getText() {
      return this.text;
   }

   @Generated
   public double getDoubleValue() {
      return this.doubleValue;
   }

   @Generated
   public double getDoubleValue2() {
      return this.doubleValue2;
   }
}
