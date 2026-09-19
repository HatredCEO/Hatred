package moonward.free.modules.impl.misc;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.api.mixins.accessors.IMinecraftClient;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.consume.UseAction;

public class FastUse extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Только пузырек опыта", true);

   public FastUse() {
      super("FastUse", ModuleCategory.MISC);
   }

   @EventHandler
   public void getBooleanSetting(PlayerMotionEvent e) {
      if (!isInputBlocked()) {
         if (!(Boolean)this.booleanSetting.getObject() || client.player.getMainHandStack().getItem() instanceof ExperienceBottleItem || client.player.getOffHandStack().getItem() instanceof ExperienceBottleItem && client.player.getMainHandStack().getUseAction() == UseAction.NONE) {
            ((IMinecraftClient)client).setItemUseCooldown(0);
         }
      }
   }
}
