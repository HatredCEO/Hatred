package moonward.free.modules.api;

import lombok.Generated;
import native0.Loader;
import native0.hidden.Hidden0;

public enum ModuleCategory {
   COMBAT,
   MOVEMENT,
   RENDER,
   MISC,
   CLIENT,
   HUD;

   public final String icon;

   @Generated
   public ModuleCategory(final String icon) {
      this.icon = icon;
   }

   @Generated
   public native String getIcon();

   static {
      Loader.registerNativesForClass(16, ModuleCategory.class);
      Hidden0.special_clinit_16_50(ModuleCategory.class);
   }
}
