package moonward.free.hud;

import moonward.free.modules.settings.api.SettingVisibility;

public enum HudAnchor implements SettingVisibility {
   VALUE_1("Moonward"),
   VALUE_2("Kirka");

   public final String text;

   public HudAnchor(String name) {
      this.text = name;
   }

   public String getName() {
      return this.text;
   }
}
