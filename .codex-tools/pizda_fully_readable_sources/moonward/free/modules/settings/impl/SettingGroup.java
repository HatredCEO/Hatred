package moonward.free.modules.settings.impl;

import java.util.function.Supplier;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.SettingUtil;
import moonward.free.modules.settings.api.SettingVisibility;

public class SettingGroup<Value extends Enum<?>> extends Setting<Value> {
   public SettingGroup(String name, Value defaultValue) {
      super(name, defaultValue);
   }

   public SettingGroup(String name, Value defaultValue, Supplier<Boolean> visible) {
      super(name, defaultValue, visible);
   }

   public void perform01() {
      this.setObject(SettingUtil.createEnum01(this.object));
   }

   public String createString01() {
      return ((SettingVisibility)this.object).getName();
   }

   public Value[] getValues01() {
      return (Value[])(((Enum)this.object).getClass().getEnumConstants());
   }

   public void perform02(String value) {
      for(Enum var5 : this.getValues01()) {
         if (((SettingVisibility)var5).getName().equalsIgnoreCase(value)) {
            this.setObject(var5);
            break;
         }
      }

   }
}
