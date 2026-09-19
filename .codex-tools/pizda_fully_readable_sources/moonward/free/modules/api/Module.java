package moonward.free.modules.api;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.Bind;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.animations.Animation;
import moonward.free.utils.animations.Easing;
import native0.Loader;
import native0.hidden.Hidden0;

public abstract class Module implements MinecraftAccess {
   public final String name;
   public final String description;
   public final ModuleCategory category;
   public boolean enabled;
   public Bind bind = new Bind(-1, false);
   public final List<Setting<?>> settings = new ArrayList();
   public final Animation toggleAnimation;

   public Module(String name, ModuleCategory category) {
      this.toggleAnimation = new Animation(149L ^ 111L, 1.0, false, Easing.VALUE_7);
      this.name = name;
      this.category = category;
      String var10001 = category.name().toLowerCase();
      String var3 = name.toLowerCase();
      String var4 = var10001;
      this.description = decryptString("Z2dyY3VvdXBiZWd7IQ==", '钪' + 345) + var4 + decryptString("LQ==", '鎋' + 632) + var3;
   }

   public native void onEnable();

   public native void onDisable();

   public native void setEnabled(boolean toggled);

   public native void toggle();

   public static native boolean isInputBlocked();

   @Generated
   public native String getName();

   @Generated
   public native String getDescription();

   @Generated
   public native ModuleCategory getCategory();

   @Generated
   public native boolean isEnabled();

   @Generated
   public native Bind getBind();

   @Generated
   public native List<Setting<?>> getSettings();

   @Generated
   public native Animation getToggleAnimation();

   @Generated
   public native void setBind(Bind bind);

   static {
      Loader.registerNativesForClass(0, Module.class);
      Hidden0.special_clinit_0_150(Module.class);
   }
}
