package moonward.free.modules.impl.combat;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.KeyboardEvent;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.api.events.impl.PlayerJumpEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.impl.BindSetting;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.item.Items;

public class ClickPearl extends Module {
   public final BindSetting bindSetting = new BindSetting("Клавиша броска", new Bind(-1, false));
   public boolean flag;

   public ClickPearl() {
      super("ClickPearl", ModuleCategory.COMBAT);
   }

   @EventHandler
   public void getBindSetting(MouseButtonEvent e) {
      if (e.getIndex2() != 0 && e.getIndex2() != 2) {
         if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex() && ((Bind)this.bindSetting.getObject()).isFlag() && client.currentScreen == null) {
            this.flag = true;
         }

      }
   }

   @EventHandler
   public void getBindSetting(KeyboardEvent e) {
      if (e.getIndex2() != 0 && e.getIndex2() != 2) {
         if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex() && !((Bind)this.bindSetting.getObject()).isFlag() && client.currentScreen == null) {
            this.flag = true;
         }

      }
   }

   @EventHandler
   public void getFlag(PlayerJumpEvent e) {
      if (!isInputBlocked()) {
         if (this.flag) {
            WorldUtil02.perform08(Items.ENDER_PEARL);
            this.flag = false;
         }

      }
   }
}
