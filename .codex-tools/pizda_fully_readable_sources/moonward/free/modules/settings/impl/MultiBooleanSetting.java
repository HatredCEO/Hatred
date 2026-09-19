package moonward.free.modules.settings.impl;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import moonward.free.modules.settings.Setting;

public class MultiBooleanSetting extends Setting<List<BooleanSetting>> {
   public MultiBooleanSetting(String name, BooleanSetting... values) {
      super(name, Arrays.asList(values));
   }

   public MultiBooleanSetting(String name, Supplier<Boolean> visible, BooleanSetting... values) {
      super(name, Arrays.asList(values), visible);
   }

   public BooleanSetting createBooleanSetting01(String name) {
      return (BooleanSetting)((List)this.getObject()).stream().filter((setting) -> setting.getText().equalsIgnoreCase(name)).findFirst().orElse((Object)null);
   }

   public List<BooleanSetting> createList01() {
      return ((List)this.getObject()).stream().filter(Setting::getObject).toList();
   }
}
