package moonward.free.modules.settings.impl;

import java.util.function.Supplier;
import lombok.Generated;
import moonward.free.modules.settings.Setting;

public class ColorSetting extends Setting<Integer> {
   public boolean flag;

   public ColorSetting(String name, int defaultValue) {
      this(name, defaultValue, true);
   }

   public ColorSetting(String name, int defaultValue, boolean alphaEnabled) {
      super(name, defaultValue);
      this.flag = alphaEnabled;
   }

   public ColorSetting(String name, int defaultValue, boolean alphaEnabled, Supplier<Boolean> visible) {
      super(name, defaultValue, visible);
      this.flag = alphaEnabled;
   }

   @Generated
   public boolean isFlag() {
      return this.flag;
   }

   @Generated
   public void setFlag(boolean alphaEnabled) {
      this.flag = alphaEnabled;
   }
}
