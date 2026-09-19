package moonward.free.utils.other;

import java.util.ArrayList;
import java.util.List;
import moonward.free.api.render.msdf.Msdf02;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.text.KeybindTextContent;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;
import net.minecraft.text.TranslatableTextContent;

public class ClientUtil03 implements MinecraftAccess {
   public static List<Msdf02.Inner02> createList01(Text text) {
      ArrayList var1 = new ArrayList();
      perform01(text, -1, var1);
      return var1;
   }

   public static void perform01(Text text, int currentColor, List<Msdf02.Inner02> result) {
      Style var3 = text.getStyle();
      int var4 = var3.getColor() != null ? var3.getColor().getRgb() | -16777216 : currentColor;
      TextContent var5 = text.getContent();
      String var6 = "";
      if (var5 instanceof PlainTextContent.Literal var7) {
         var6 = var7.string();
      } else if (var5 instanceof TranslatableTextContent var8) {
         var6 = var8.getKey();
      } else if (var5 instanceof KeybindTextContent var9) {
         var6 = var9.getKey();
      }

      for(int var10 = 0; var10 < var6.length(); ++var10) {
         char var12 = var6.charAt(var10);
         if (var12 == 167 && var10 + 1 < var6.length()) {
            ++var10;
         } else {
            result.add(new Msdf02.Inner02(var12, var4));
         }
      }

      for(Text var13 : text.getSiblings()) {
         perform01(var13, var4, result);
      }

   }
}
