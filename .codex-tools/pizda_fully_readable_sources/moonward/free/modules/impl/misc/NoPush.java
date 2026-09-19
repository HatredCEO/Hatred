package moonward.free.modules.impl.misc;

import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;

public class NoPush extends Module {
   public BooleanSetting booleanSetting = new BooleanSetting("Игроки", true);
   public BooleanSetting booleanSetting2 = new BooleanSetting("Блоки", true);
   public BooleanSetting booleanSetting3 = new BooleanSetting("Вода", true);

   public NoPush() {
      super("NoPush", ModuleCategory.MISC);
   }
}
