package moonward.free.modules.impl.client;

import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;

public class ClientSounds extends Module {
   public SettingGroup<Inner01> settingGroup;
   public SliderSetting sliderSetting;

   public ClientSounds() {
      super("ClientSounds", ModuleCategory.CLIENT);
      this.settingGroup = new SettingGroup<Inner01>("Sound Mode", ClientSounds.Inner01.VALUE_1);
      this.sliderSetting = new SliderSetting("Volume", 50.0F, 0.0F, 100.0F, 1.0F);
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Celestial", "celon.wav", "celoff.wav"),
      VALUE_2("Default", "enableold.wav", "disableold.wav"),
      VALUE_3("Nurik", "nuron.wav", "nuroff.wav"),
      VALUE_4("Akroff", "akron.wav", "akroff.wav");

      public final String text;
      public final String text2;
      public final String text3;

      public Inner01(String name, String enableSound, String disableSound) {
         this.text = name;
         this.text2 = enableSound;
         this.text3 = disableSound;
      }

      public String getName() {
         return this.text;
      }

      public String getEnableSound() {
         return this.text2;
      }

      public String getDisableSound() {
         return this.text3;
      }
   }
}
