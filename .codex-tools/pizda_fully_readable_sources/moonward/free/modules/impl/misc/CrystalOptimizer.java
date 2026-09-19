package moonward.free.modules.impl.misc;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.AttackEntityEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.decoration.EndCrystalEntity;

public class CrystalOptimizer extends Module {
   public CrystalOptimizer() {
      super("CrystalOptimizer", ModuleCategory.MISC);
   }

   @EventHandler
   public void onEvent01(AttackEntityEvent e) {
      Entity var3 = e.getEntity();
      if (var3 instanceof EndCrystalEntity var2) {
         var2.remove(RemovalReason.DISCARDED);
      }

   }
}
