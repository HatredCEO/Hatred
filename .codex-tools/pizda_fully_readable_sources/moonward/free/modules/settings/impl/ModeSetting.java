package moonward.free.modules.settings.impl;

import java.util.function.Supplier;
import moonward.free.managers.theme.Theme;
import moonward.free.modules.settings.Setting;

public class ModeSetting extends Setting<Theme> {
   public Theme[] values;
   public Theme theme = null;

   public Theme getTheme() {
      return this.theme;
   }

   public ModeSetting(String name, Theme defaultValue, Supplier<Boolean> visible, Theme... themes) {
      super(name, defaultValue, visible);
      this.getTheme(defaultValue);
      this.values = themes;
   }

   public ModeSetting(String name, Theme defaultValue, Theme... themes) {
      super(name, defaultValue);
      this.getTheme(defaultValue);
      this.values = themes;
   }

   public void getTheme(Theme theme) {
      if (this.theme == null) {
         this.theme = theme;
      }

      if (this.theme != theme) {
         theme.setIndex3(this.theme.index, this.theme.index2);
         this.theme = theme;
      }

   }
}
