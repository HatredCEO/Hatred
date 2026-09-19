package moonward.free.modules.settings.impl;

import java.util.function.Supplier;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.Bind;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;

public class BooleanSetting extends Setting<Boolean> {
   public Bind bind = new Bind(-1, false);
   public InfinityAnimation infinityAnimation;

   public BooleanSetting(String name, Boolean defaultValue, Supplier<Boolean> visible) {
      super(name, defaultValue, visible);
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_7);
   }

   public BooleanSetting(String name, Boolean defaultValue) {
      super(name, defaultValue);
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_7);
   }
}
