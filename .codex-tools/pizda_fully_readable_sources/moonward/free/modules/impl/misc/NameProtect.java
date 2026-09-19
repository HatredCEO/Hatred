package moonward.free.modules.impl.misc;

import moonward.free.Moonward;
import moonward.free.managers.FriendManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;

public class NameProtect extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Скрыть друзей", false);

   public NameProtect() {
      super("NameProtect", ModuleCategory.MISC);
   }

   public String createString01() {
      return this.isEnabled() ? "Protected" : client.player.getName().getString();
   }

   public String getBooleanSetting(String originalName) {
      if (this.isEnabled() && client.player != null) {
         String var2 = client.player.getName().getString();
         if (originalName.contains(var2)) {
            return originalName.replace(var2, "Protected");
         } else {
            if ((Boolean)this.booleanSetting.getObject()) {
               FriendManager var10000 = Moonward.instance.friendManager;

               for(String var5 : FriendManager.getList()) {
                  if (originalName.contains(var5)) {
                     return originalName.replace(var5, "Protected");
                  }
               }
            }

            return originalName;
         }
      } else {
         return originalName;
      }
   }
}
