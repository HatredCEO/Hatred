package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import moonward.free.modules.settings.Setting;

public class SettingUpdateEvent extends Event {
   public final Setting<?> setting;

   @Generated
   public SettingUpdateEvent(Setting<?> setting) {
      this.setting = setting;
   }

   @Generated
   public Setting<?> getSetting() {
      return this.setting;
   }
}
