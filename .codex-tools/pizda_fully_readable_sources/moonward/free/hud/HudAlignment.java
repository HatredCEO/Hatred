package moonward.free.hud;

import moonward.free.modules.settings.api.SettingVisibility;

public enum HudAlignment implements SettingVisibility {
   VALUE_1("Moonward"),
   VALUE_2("Wave");

   public final String text;

   public HudAlignment(String name) {
      this.text = name;
   }

   public String getName() {
      return this.text;
   }
}
