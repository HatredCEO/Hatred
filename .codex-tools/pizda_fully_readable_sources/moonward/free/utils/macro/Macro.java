package moonward.free.utils.macro;

import lombok.Generated;
import moonward.free.modules.settings.api.Bind;

public class Macro {
   public String text;
   public String text2;
   public Bind bind;

   @Generated
   public Macro(String name, String command, Bind bind) {
      this.text = name;
      this.text2 = command;
      this.bind = bind;
   }

   @Generated
   public String getText() {
      return this.text;
   }

   @Generated
   public String getText2() {
      return this.text2;
   }

   @Generated
   public Bind getBind() {
      return this.bind;
   }
}
