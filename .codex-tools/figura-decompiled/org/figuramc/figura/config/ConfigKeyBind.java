package org.figuramc.figura.config;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_3675.class_306;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.config.fabric.ConfigKeyBindImpl;

public class ConfigKeyBind extends class_304 {
   private final ConfigType.KeybindConfig config;

   public ConfigKeyBind(String translationKey, class_306 key, ConfigType.KeybindConfig config) {
      super(translationKey, key.method_1442(), key.method_1444(), "figura");
      this.config = config;
      if (FiguraMod.debugModeEnabled() || !config.disabled) {
         addKeyBind(this);
      }
   }

   public void method_1422(class_306 boundKey) {
      super.method_1422(boundKey);
      this.config.value = this.config.tempValue = this.method_1428();
      ConfigManager.saveConfig();
   }

   public void saveConfigChanges() {
      class_315 options = class_310.method_1551().field_1690;
      if (options != null) {
         options.method_1640();
      }

      class_304.method_1426();
   }

   @ExpectPlatform
   @Transformed
   public static void addKeyBind(ConfigKeyBind keyBind) {
      ConfigKeyBindImpl.addKeyBind(keyBind);
   }
}
