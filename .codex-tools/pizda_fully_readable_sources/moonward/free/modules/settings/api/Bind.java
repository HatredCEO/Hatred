package moonward.free.modules.settings.api;

import lombok.Generated;
import moonward.free.utils.other.ClientUtil02;

public class Bind {
   public int index;
   public boolean flag;

   public String getIndex() {
      if (this.index == -1) {
         return "None";
      } else if (this.flag) {
         return "M" + (this.index + 1);
      } else {
         String var1 = (String)ClientUtil02.map2.getOrDefault(this.index, "");
         return var1.toUpperCase();
      }
   }

   public boolean isIndex() {
      return this.index < 0;
   }

   @Generated
   public Bind(int key, boolean mouse) {
      this.index = key;
      this.flag = mouse;
   }

   @Generated
   public int getIndex() {
      return this.index;
   }

   @Generated
   public boolean isFlag() {
      return this.flag;
   }

   @Generated
   public void setIndex(int key) {
      this.index = key;
   }

   @Generated
   public void setFlag(boolean mouse) {
      this.flag = mouse;
   }
}
