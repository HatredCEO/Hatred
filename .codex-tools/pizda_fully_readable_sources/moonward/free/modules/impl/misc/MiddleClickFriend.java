package moonward.free.modules.impl.misc;

import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.managers.FriendManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.utils.network.ChatUtil;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public class MiddleClickFriend extends Module {
   public MiddleClickFriend() {
      super("MiddleClickFriend", ModuleCategory.MISC);
   }

   @EventHandler
   public void onEvent01(MouseButtonEvent e) {
      if (!isInputBlocked() && client.currentScreen == null) {
         if (e.getIndex2() == 1 && e.getIndex() == 2) {
            Entity var3 = client.targetedEntity;
            if (var3 instanceof PlayerEntity) {
               PlayerEntity var2 = (PlayerEntity)var3;
               String var4 = var2.getGameProfile().getName();
               FriendManager var10000 = Moonward.instance.friendManager;
               if (FriendManager.isList(var4)) {
                  Moonward.instance.friendManager.getList2(var4);
                  ChatUtil.sendClientMessage(I18n.translate("commands.friend.removed", new Object[]{var4}));
               } else {
                  Moonward.instance.friendManager.getList(var4);
                  ChatUtil.sendClientMessage(I18n.translate("commands.friend.added", new Object[]{var4}));
               }
            }
         }

      }
   }
}
