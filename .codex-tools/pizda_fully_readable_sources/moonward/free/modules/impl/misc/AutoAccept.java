package moonward.free.modules.impl.misc;

import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.managers.FriendManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;

public class AutoAccept extends Module {
   public AutoAccept() {
      super("AutoAccept", ModuleCategory.MISC);
   }

   @EventHandler
   public void onEvent01(PacketSendEvent e) {
      if (!isInputBlocked()) {
         Packet var3 = e.getPacket();
         if (var3 instanceof GameMessageS2CPacket) {
            GameMessageS2CPacket var2 = (GameMessageS2CPacket)var3;
            if (var2.content().getString().toLowerCase().contains("хочет") || var2.content().getString().toLowerCase().contains("телепортироваться") || var2.content().getString().toLowerCase().contains("к вам") || var2.content().getString().toLowerCase().contains("wants") || var2.content().getString().toLowerCase().contains("teleport") || var2.content().getString().toLowerCase().contains("to you")) {
               FriendManager var10000 = Moonward.instance.friendManager;

               for(String var4 : FriendManager.getList()) {
                  if (var2.content().getString().contains(var4)) {
                     client.getNetworkHandler().sendChatCommand("tpaccept");
                     break;
                  }
               }
            }
         }

      }
   }
}
