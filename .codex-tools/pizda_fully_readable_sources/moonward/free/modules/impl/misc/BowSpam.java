package moonward.free.modules.impl.misc;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.SliderSetting;
import net.minecraft.item.BowItem;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class BowSpam extends Module {
   public final SliderSetting sliderSetting = new SliderSetting("Задержка", 2.5F, 2.2F, 5.0F, 0.1F);

   public BowSpam() {
      super("BowSpam", ModuleCategory.MISC);
   }

   @EventHandler
   public void onEvent01(ClientStopEvent e) {
      if (!isInputBlocked() && client.getNetworkHandler() != null) {
         if (this.isSliderSetting()) {
            this.perform01();
            client.player.stopUsingItem();
         }
      }
   }

   public boolean isSliderSetting() {
      if (!(client.player.getMainHandStack().getItem() instanceof BowItem)) {
         return false;
      } else if (!client.player.isUsingItem()) {
         return false;
      } else {
         return (float)client.player.getItemUseTime() >= (Float)this.sliderSetting.getObject();
      }
   }

   public void perform01() {
      client.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
      client.getNetworkHandler().sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, client.player.getYaw(), client.player.getPitch()));
   }
}
