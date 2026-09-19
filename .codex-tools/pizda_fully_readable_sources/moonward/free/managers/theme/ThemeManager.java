package moonward.free.managers.theme;

import moonward.free.Moonward;
import moonward.free.modules.impl.render.HUD;

public class ThemeManager {
   public Theme createTheme01() {
      HUD var1 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
      if (var1 != null) {
         return var1.modeSetting.getTheme();
      } else {
         throw new IllegalStateException("Could not find HUD module to get theme!");
      }
   }
}
