package moonward.free.modules.impl.client;

import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.Bind;
import moonward.free.screen.clickgui.ClickGui01;

public class UI extends Module {
   public UI() {
      super("UI", ModuleCategory.CLIENT);
      this.setBind(new Bind(344, false));
   }

   @EventHandler
   public void onEvent01(ClientStopEvent e) {
      if (!(client.currentScreen instanceof ClickGui01)) {
         this.setEnabled(false);
      }

   }

   public void onEnable() {
      super.onEnable();
      client.setScreen(Moonward.instance.clickGui);
   }
}
