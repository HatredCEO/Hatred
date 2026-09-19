package moonward.free.modules.impl.render;

import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;

public class NoRender extends Module {
   public BooleanSetting booleanSetting = new BooleanSetting("Тряска камеры", true);
   public BooleanSetting booleanSetting2 = new BooleanSetting("Огонь", true);
   public BooleanSetting booleanSetting3 = new BooleanSetting("Тотем", true);
   public BooleanSetting booleanSetting4 = new BooleanSetting("Зелья", true);
   public BooleanSetting booleanSetting5 = new BooleanSetting("Скорборд", false);
   public BooleanSetting booleanSetting6 = new BooleanSetting("Боссбар", false);
   public BooleanSetting booleanSetting7 = new BooleanSetting("Партиклы", true);
   public BooleanSetting booleanSetting8 = new BooleanSetting("Армор", false);
   public BooleanSetting booleanSetting9 = new BooleanSetting("Лимбс", false);
   public BooleanSetting booleanSetting10 = new BooleanSetting("Клип", true);
   public BooleanSetting booleanSetting11 = new BooleanSetting("Плохая погода", true);
   public BooleanSetting booleanSetting12 = new BooleanSetting("Плохие эффекты", true);

   public NoRender() {
      super("NoRender", ModuleCategory.RENDER);
   }
}
