package moonward.free.modules.impl.movement;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.mixins.accessors.IClientPlayerEntity;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;

public class Sprint extends Module {
   public Sprint() {
      super("Sprint", ModuleCategory.MOVEMENT);
   }

   @EventHandler
   public void onEvent01(ClientStopEvent e) {
      if (!isInputBlocked()) {
         if (((IClientPlayerEntity)client.player).canStartSprint()) {
            client.player.setSprinting(true);
         }

      }
   }
}
