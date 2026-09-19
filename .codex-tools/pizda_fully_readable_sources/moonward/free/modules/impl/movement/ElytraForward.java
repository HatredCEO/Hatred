package moonward.free.modules.impl.movement;

import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.SliderSetting;

public class ElytraForward extends Module {
   public final SliderSetting sliderSetting = new SliderSetting("Перелет", 3.0F, 1.0F, 6.0F, 0.1F);

   public ElytraForward() {
      super("ElytraForward", ModuleCategory.MOVEMENT);
   }
}
