package moonward.free.modules.settings.impl;

import java.util.function.Supplier;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.Bind;

public class BindSetting extends Setting<Bind> {
   public BindSetting(String name, Bind defaultValue) {
      super(name, defaultValue);
   }

   public BindSetting(String name, Bind defaultValue, Supplier<Boolean> visible) {
      super(name, defaultValue, visible);
   }
}
