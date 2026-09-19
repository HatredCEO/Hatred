package moonward.free.modules.settings.impl;

import java.util.function.Supplier;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.FloatRange;

public class RangeSetting extends Setting<FloatRange> {
   public RangeSetting(String name, FloatRange defaultValue) {
      super(name, defaultValue);
   }

   public RangeSetting(String name, FloatRange defaultValue, Supplier<Boolean> visible) {
      super(name, defaultValue, visible);
   }
}
