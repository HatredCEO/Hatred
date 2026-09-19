package moonward.free.utils.other;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class ClientUtil07 {
   public static Text createText01(Text original, String target, String replacement) {
      String var3 = original.getString();
      if (!var3.contains(target)) {
         return original;
      } else {
         String var4 = var3.replace(target, replacement);
         MutableText var5 = Text.literal(var4);
         var5.setStyle(original.getStyle());
         return var5;
      }
   }

   public static Text createText02(Text original, String target, String replacement) {
      return createText01(original, target, replacement);
   }
}
