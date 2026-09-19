package moonward.free.modules.impl.misc;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.mixins.accessors.ILivingEntity;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;

public class NoJumpDelay extends Module {
   public NoJumpDelay() {
      super("NoJumpDelay", ModuleCategory.MISC);
   }

   @EventHandler
   public void onEvent01(ClientStopEvent e) {
      if (!isInputBlocked()) {
         ((ILivingEntity)client.player).setJumpingCooldown(0);
      }
   }
}
