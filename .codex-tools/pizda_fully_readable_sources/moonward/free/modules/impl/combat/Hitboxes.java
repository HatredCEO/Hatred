package moonward.free.modules.impl.combat;

import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.SliderSetting;

public class Hitboxes extends Module {
   public SliderSetting sliderSetting = new SliderSetting("Size", 0.2F, 0.05F, 1.0F, 0.01F);

   public Hitboxes() {
      super("Hitboxes", ModuleCategory.COMBAT);
   }
}
