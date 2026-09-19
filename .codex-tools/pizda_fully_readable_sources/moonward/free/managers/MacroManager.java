package moonward.free.managers;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.KeyboardEvent;
import moonward.free.modules.api.Module;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.macro.Macro;

public class MacroManager implements MinecraftAccess {
   public final List<Macro> list = new ArrayList();
   public final List<String> list2 = new ArrayList();

   public MacroManager() {
      Moonward.instance.eventHandler.subscribe(this);
   }

   public void getList(Macro macro) {
      this.list.add(macro);
      this.list2.add(macro.getText());
   }

   public void getList2(Macro macro) {
      this.list.remove(macro);
      this.list2.remove(macro.getText());
   }

   public void getList() {
      if (!this.list.isEmpty()) {
         this.list.clear();
      }

      if (!this.list2.isEmpty()) {
         this.list2.clear();
      }

   }

   public boolean isList() {
      return this.list.isEmpty() || this.list2.isEmpty();
   }

   public Macro getList(String name) {
      for(Macro var3 : this.list) {
         if (var3.getText().equalsIgnoreCase(name)) {
            return var3;
         }
      }

      return null;
   }

   @EventHandler
   public void getList(KeyboardEvent e) {
      if (!Module.isInputBlocked() && client.currentScreen == null && !Moonward.instance.panic && !this.list.isEmpty()) {
         if (e.getIndex2() == 1) {
            for(Macro var3 : this.list) {
               if (var3.getBind().getIndex() == e.getIndex()) {
                  if (var3.getText2().startsWith("/")) {
                     client.player.networkHandler.sendChatCommand(var3.getText2().replace("/", ""));
                  } else {
                     client.player.networkHandler.sendChatMessage(var3.getText2());
                  }
               }
            }
         }

      }
   }

   @Generated
   public List<Macro> getList() {
      return this.list;
   }

   @Generated
   public List<String> getList2() {
      return this.list2;
   }
}
