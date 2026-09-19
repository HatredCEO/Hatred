package moonward.free.managers;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

public class ServerListManager {
   public final List<String> list = new ArrayList();

   public void getList(String name) {
      if (name != null && !name.isBlank()) {
         if (!this.isList(name)) {
            this.list.add(name);
         }
      }
   }

   public void getList2(String name) {
      this.list.removeIf((entry) -> entry.equalsIgnoreCase(name));
   }

   public void getList() {
      this.list.clear();
   }

   public boolean isList(String name) {
      return this.list.stream().anyMatch((entry) -> entry.equalsIgnoreCase(name));
   }

   public boolean isList() {
      return this.list.isEmpty();
   }

   @Generated
   public List<String> getList() {
      return this.list;
   }
}
