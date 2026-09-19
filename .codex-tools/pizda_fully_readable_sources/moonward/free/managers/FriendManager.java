package moonward.free.managers;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

public class FriendManager {
   public static final List<String> list = new ArrayList();

   public void getList(String friend) {
      if (!friend.isEmpty()) {
         list.add(friend);
      }

   }

   public void getList2(String friend) {
      list.remove(friend);
   }

   public void getList() {
      list.clear();
   }

   public static boolean isList(String friend) {
      return list.contains(friend);
   }

   public boolean isList() {
      return list.isEmpty();
   }

   @Generated
   public static List<String> getList() {
      return list;
   }
}
