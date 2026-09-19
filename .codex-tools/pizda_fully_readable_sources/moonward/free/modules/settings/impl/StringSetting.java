package moonward.free.modules.settings.impl;

import java.util.function.Supplier;
import lombok.Generated;
import moonward.free.modules.settings.Setting;

public class StringSetting extends Setting<String> {
   public final boolean flag;

   public StringSetting(String name, String defaultValue, boolean onlyDigit) {
      super(name, defaultValue);
      this.flag = onlyDigit;
   }

   public StringSetting(String name, String defaultValue, Supplier<Boolean> visible, boolean onlyDigit) {
      super(name, defaultValue, visible);
      this.flag = onlyDigit;
   }

   @Generated
   public boolean isFlag() {
      return this.flag;
   }
}
