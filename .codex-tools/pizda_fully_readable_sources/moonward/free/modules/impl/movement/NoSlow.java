package moonward.free.modules.impl.movement;

import moonward.free.api.events.impl.MovementInputEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;

public class NoSlow extends Module {
   public NoSlow() {
      super("NoSlow", ModuleCategory.MOVEMENT);
   }

   public static void perform01(MovementInputEvent e) {
      if (!isInputBlocked() && client.player.isUsingItem()) {
         if (client.player.getItemUseTime() % 2 == 0) {
            e.setFloatValue(e.getFloatValue() * 5.0F);
            e.setFloatValue2(e.getFloatValue2() * 5.0F);
         }
      }
   }
}
