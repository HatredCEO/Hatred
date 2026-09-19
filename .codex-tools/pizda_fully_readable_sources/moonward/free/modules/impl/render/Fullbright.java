package moonward.free.modules.impl.render;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Fullbright extends Module {
   public Fullbright() {
      super("Fullbright", ModuleCategory.RENDER);
   }

   @EventHandler
   public void onEvent01(PlayerMotionEvent e) {
      if (client.player != null && client.world != null) {
         if (!client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 3));
         }

      }
   }

   public void onDisable() {
      if (client.player != null) {
         client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
         super.onDisable();
      }
   }
}
