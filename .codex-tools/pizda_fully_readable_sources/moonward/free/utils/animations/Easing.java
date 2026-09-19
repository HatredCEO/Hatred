package moonward.free.utils.animations;

import java.util.function.Function;
import lombok.Generated;

public enum Easing {
   VALUE_1((x) -> x),
   VALUE_2((x) -> 1.0 / (1.0 + Math.exp(-x))),
   VALUE_3((x) -> x * x),
   VALUE_4((x) -> x * (2.0 - x)),
   VALUE_5((x) -> x < 0.5 ? 2.0 * x * x : -1.0 + (4.0 - 2.0 * x) * x),
   VALUE_6((x) -> x * x * x),
   VALUE_7((x) -> {
      Double var1;
      return var1 = x - 1.0 * var1 * var1 + 1.0;
   }),
   VALUE_8((x) -> x < 0.5 ? 4.0 * x * x * x : (x - 1.0) * (2.0 * x - 2.0) * (2.0 * x - 2.0) + 1.0),
   VALUE_9((x) -> x * x * x * x),
   VALUE_10((x) -> {
      Double var1;
      return 1.0 - var1 = x - 1.0 * var1 * var1 * var1;
   }),
   VALUE_11((x) -> {
      Double var1;
      return x < 0.5 ? 8.0 * x * x * x * x : 1.0 - 8.0 * var1 = x - 1.0 * var1 * var1 * var1;
   }),
   VALUE_12((x) -> x * x * x * x * x),
   VALUE_13((x) -> {
      Double var1;
      return 1.0 + var1 = x - 1.0 * var1 * var1 * var1 * var1;
   }),
   VALUE_14((x) -> {
      Double var1;
      return x < 0.5 ? 16.0 * x * x * x * x * x : 1.0 + 16.0 * var1 = x - 1.0 * var1 * var1 * var1 * var1;
   }),
   VALUE_15((x) -> 1.0 - Math.cos(x * 3.141592653589793 / 2.0)),
   VALUE_16((x) -> Math.sin(x * 3.141592653589793 / 2.0)),
   VALUE_17((x) -> 1.0 - Math.cos(3.141592653589793 * x / 2.0)),
   VALUE_18((x) -> x == 0.0 ? 0.0 : Math.pow(2.0, 10.0 * x - 10.0)),
   VALUE_19((x) -> x == 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * x)),
   VALUE_20((x) -> x == 0.0 ? 0.0 : (x == 1.0 ? 1.0 : (x < 0.5 ? Math.pow(2.0, 20.0 * x - 10.0) / 2.0 : (2.0 - Math.pow(2.0, -20.0 * x + 10.0)) / 2.0))),
   VALUE_21((x) -> 1.0 - Math.sqrt(1.0 - x * x)),
   VALUE_22((x) -> {
      Double var1;
      return Math.sqrt(1.0 - var1 = x - 1.0 * var1);
   }),
   VALUE_23((x) -> x < 0.5 ? (1.0 - Math.sqrt(1.0 - 4.0 * x * x)) / 2.0 : (Math.sqrt(1.0 - 4.0 * (x - 1.0) * x) + 1.0) / 2.0),
   VALUE_24((x) -> 2.70158 * x * x * x - 1.70158 * x * x),
   VALUE_25((x) -> 1.0 + 2.70158 * Math.pow(x - 1.0, 3.0) + 1.70158 * Math.pow(x - 1.0, 2.0)),
   VALUE_26((x) -> x < 0.5 ? Math.pow(2.0 * x, 2.0) * (7.189819 * x - 2.5949095) / 2.0 : (Math.pow(2.0 * x - 2.0, 2.0) * (3.5949095 * (x * 2.0 - 2.0) + 2.5949095) + 2.0) / 2.0),
   VALUE_27((x) -> x == 0.0 ? 0.0 : (x == 1.0 ? 1.0 : -Math.pow(2.0, 10.0 * x - 10.0) * Math.sin((x * 10.0 - 10.75) * 2.0943951023931953))),
   VALUE_28((x) -> x == 0.0 ? 0.0 : (x == 1.0 ? 1.0 : Math.pow(2.0, -10.0 * x) * Math.sin((x * 10.0 - 0.75) * 2.0943951023931953) * 0.5 + 1.0)),
   VALUE_29((x) -> x == 0.0 ? 0.0 : (x == 1.0 ? 1.0 : (x < 0.5 ? -(Math.pow(2.0, 20.0 * x - 10.0) * Math.sin((20.0 * x - 11.125) * 1.3962634015954636)) / 2.0 : Math.pow(2.0, -20.0 * x + 10.0) * Math.sin((20.0 * x - 11.125) * 1.3962634015954636) / 2.0 + 1.0))),
   VALUE_30((x) -> -(Math.cos(3.141592653589793 * x) - 1.0) / 2.0),
   VALUE_31((x) -> x < 0.5 ? (1.0 - Math.sqrt(1.0 - Math.pow(2.0 * x, 2.0))) / 2.0 : (Math.sqrt(1.0 - Math.pow(-2.0 * x + 2.0, 2.0)) + 1.0) / 2.0),
   VALUE_32((x) -> x < 0.5 ? 4.0 * x * x * x : 1.0 - Math.pow(-2.0 * x + 2.0, 3.0) / 2.0),
   VALUE_33((x) -> -2.0 * Math.pow(x, 3.0) + 3.0 * Math.pow(x, 2.0)),
   VALUE_34((x) -> 3.0 * Math.pow(1.0 - x, 2.0) * x * -0.2 + 3.0 * (1.0 - x) * Math.pow(x, 2.0) * 1.5 + Math.pow(x, 3.0));

   public final Function<Double, Double> function;

   public double apply(double arg) {
      return (Double)this.function.apply(arg);
   }

   @Generated
   public Easing(final Function<Double, Double> function) {
      this.function = function;
   }
}
