package moonward.free.utils.other;

import java.util.regex.Pattern;
import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;
import net.minecraft.util.Formatting;

public class ClientUtil04 {
   public static Text createText01(Text input, String target, String replacement) {
      if (input != null && target != null && replacement != null) {
         MutableText var3 = Text.empty().setStyle(input.getStyle());
         perform01(var3, input, target, replacement);
         return var3;
      } else {
         return input;
      }
   }

   public static Text createText02(Text input, String target, String replacement) {
      return createText01(input, target, replacement);
   }

   public static void perform01(MutableText result, Text current, String target, String replacement) {
      TextContent var4 = current.getContent();
      Style var5 = current.getStyle();
      if (var4 instanceof PlainTextContent.Literal var6) {
         Pattern var7 = Pattern.compile(Pattern.quote(target), 2);
         String var8 = var7.matcher(var6.string()).replaceAll(replacement);
         result.append(Text.literal(var8).setStyle(var5));
      }

      for(Text var10 : current.getSiblings()) {
         perform01(result, var10, target, replacement);
      }

   }

   public static String createString01(String string) {
      String var10000 = string.replaceAll("ꔗ", String.valueOf(Formatting.BLUE) + "MODER").replaceAll("ꔥ", String.valueOf(Formatting.BLUE) + "ST.MODER").replaceAll("ꔡ", String.valueOf(Formatting.LIGHT_PURPLE) + "MODER+").replaceAll("ꔀ", String.valueOf(Formatting.GRAY) + "PLAYER").replaceAll("ꔉ", String.valueOf(Formatting.YELLOW) + "HELPER").replaceAll("◆", "@").replaceAll("┃", "|").replaceAll("ꔳ", String.valueOf(Formatting.AQUA) + "ML.ADMIN");
      String var10002 = String.valueOf(Formatting.RED);
      return var10000.replaceAll("ꔅ", var10002 + "Y" + String.valueOf(Formatting.WHITE) + "T").replaceAll("ꔂ", String.valueOf(Formatting.BLUE) + "D.MODER").replaceAll("ꕠ", String.valueOf(Formatting.YELLOW) + "D.HELPER").replaceAll("ꕄ", String.valueOf(Formatting.RED) + "DRACULA").replaceAll("ꔖ", String.valueOf(Formatting.AQUA) + "OVERLORD").replaceAll("ꕈ", String.valueOf(Formatting.GREEN) + "COBRA").replaceAll("ꔨ", String.valueOf(Formatting.LIGHT_PURPLE) + "DRAGON").replaceAll("ꔤ", String.valueOf(Formatting.RED) + "IMPERATOR").replaceAll("ꔠ", String.valueOf(Formatting.GOLD) + "MAGISTER").replaceAll("ꔄ", String.valueOf(Formatting.BLUE) + "HERO").replaceAll("ꔒ", String.valueOf(Formatting.GREEN) + "AVENGER").replaceAll("ꕒ", String.valueOf(Formatting.WHITE) + "RABBIT").replaceAll("ꔈ", String.valueOf(Formatting.YELLOW) + "TITAN").replaceAll("ꕀ", String.valueOf(Formatting.DARK_GREEN) + "HYDRA").replaceAll("ꔶ", String.valueOf(Formatting.GOLD) + "TIGER").replaceAll("ꔲ", String.valueOf(Formatting.DARK_PURPLE) + "BULL").replaceAll("ꕖ", String.valueOf(Formatting.BLACK) + "BUNNY").replaceAll("ꕗꕘ", String.valueOf(Formatting.YELLOW) + "SPONSOR").replaceAll("\ud83d\udd25", "@").replaceAll("ᴀ", "A").replaceAll("ʙ", "B").replaceAll("ᴄ", "C").replaceAll("ᴅ", "D").replaceAll("ᴇ", "E").replaceAll("ғ", "F").replaceAll("ɢ", "G").replaceAll("ʜ", "H").replaceAll("ɪ", "I").replaceAll("ᴊ", "J").replaceAll("ᴋ", "K").replaceAll("ʟ", "L").replaceAll("ᴍ", "M").replaceAll("ɴ", "N").replaceAll("ꜱ", "S").replaceAll("ᴏ", "O").replaceAll("ᴘ", "P").replaceAll("ǫ", "Q").replaceAll("ʀ", "R").replaceAll("ᴛ", "T").replaceAll("ᴜ", "U").replaceAll("ᴠ", "V").replaceAll("ᴡ", "W").replaceAll("ꜰ", "F").replaceAll("ʏ", "Y").replaceAll("ᴢ", "Z");
   }

   public static Text createText03(Text text) {
      if (text.getString().contains("ꔗ")) {
         text = createText01(text, "ꔗ", String.valueOf(Formatting.BLUE) + "MODER");
      }

      if (text.getString().contains("ꔥ")) {
         text = createText01(text, "ꔥ", String.valueOf(Formatting.BLUE) + "ST.MODER");
      }

      if (text.getString().contains("ꔡ")) {
         text = createText01(text, "ꔡ", String.valueOf(Formatting.LIGHT_PURPLE) + "MODER+");
      }

      if (text.getString().contains("ꔀ")) {
         text = createText01(text, "ꔀ", String.valueOf(Formatting.GRAY) + "PLAYER");
      }

      if (text.getString().contains("ꔉ")) {
         text = createText01(text, "ꔉ", String.valueOf(Formatting.YELLOW) + "HELPER");
      }

      if (text.getString().contains("◆")) {
         text = createText01(text, "◆", "@");
      }

      if (text.getString().contains("┃")) {
         text = createText01(text, "┃", "|");
      }

      if (text.getString().contains("ꔳ")) {
         text = createText01(text, "ꔳ", String.valueOf(Formatting.AQUA) + "ML.ADMIN");
      }

      if (text.getString().contains("ꔅ")) {
         String var10002 = String.valueOf(Formatting.RED);
         text = createText01(text, "ꔅ", var10002 + "Y" + String.valueOf(Formatting.WHITE) + "T");
      }

      if (text.getString().contains("ꔂ")) {
         text = createText01(text, "ꔂ", String.valueOf(Formatting.BLUE) + "D.MODER");
      }

      if (text.getString().contains("ꕠ")) {
         text = createText01(text, "ꕠ", String.valueOf(Formatting.YELLOW) + "D.HELPER");
      }

      if (text.getString().contains("ꕄ")) {
         text = createText01(text, "ꕄ", String.valueOf(Formatting.RED) + "DRACULA");
      }

      if (text.getString().contains("ꔖ")) {
         text = createText01(text, "ꔖ", String.valueOf(Formatting.AQUA) + "OVERLORD");
      }

      if (text.getString().contains("ꕈ")) {
         text = createText01(text, "ꕈ", String.valueOf(Formatting.GREEN) + "COBRA");
      }

      if (text.getString().contains("ꔨ")) {
         text = createText01(text, "ꔨ", String.valueOf(Formatting.LIGHT_PURPLE) + "DRAGON");
      }

      if (text.getString().contains("ꔤ")) {
         text = createText01(text, "ꔤ", String.valueOf(Formatting.RED) + "IMPERATOR");
      }

      if (text.getString().contains("ꔠ")) {
         text = createText01(text, "ꔠ", String.valueOf(Formatting.GOLD) + "MAGISTER");
      }

      if (text.getString().contains("ꔄ")) {
         text = createText01(text, "ꔄ", String.valueOf(Formatting.BLUE) + "HERO");
      }

      if (text.getString().contains("ꔒ")) {
         text = createText01(text, "ꔒ", String.valueOf(Formatting.GREEN) + "AVENGER");
      }

      if (text.getString().contains("ꕒ")) {
         text = createText01(text, "ꕒ", String.valueOf(Formatting.WHITE) + "RABBIT");
      }

      if (text.getString().contains("ꔈ")) {
         text = createText01(text, "ꔈ", String.valueOf(Formatting.YELLOW) + "TITAN");
      }

      if (text.getString().contains("ꕀ")) {
         text = createText01(text, "ꕀ", String.valueOf(Formatting.DARK_GREEN) + "HYDRA");
      }

      if (text.getString().contains("ꔶ")) {
         text = createText01(text, "ꔶ", String.valueOf(Formatting.GOLD) + "TIGER");
      }

      if (text.getString().contains("ꔲ")) {
         text = createText01(text, "ꔲ", String.valueOf(Formatting.DARK_PURPLE) + "BULL");
      }

      if (text.getString().contains("ꕖ")) {
         text = createText01(text, "ꕖ", String.valueOf(Formatting.BLACK) + "BUNNY");
      }

      if (text.getString().contains("ꕗꕘ")) {
         text = createText01(text, "ꕗꕘ", String.valueOf(Formatting.YELLOW) + "SPONSOR");
      }

      if (text.getString().contains("\ud83d\udd25")) {
         text = createText01(text, "\ud83d\udd25", "@");
      }

      if (text.getString().contains("ᴀ")) {
         text = createText01(text, "ᴀ", "A");
      }

      if (text.getString().contains("ʙ")) {
         text = createText01(text, "ʙ", "B");
      }

      if (text.getString().contains("ᴄ")) {
         text = createText01(text, "ᴄ", "C");
      }

      if (text.getString().contains("ᴅ")) {
         text = createText01(text, "ᴅ", "D");
      }

      if (text.getString().contains("ᴇ")) {
         text = createText01(text, "ᴇ", "E");
      }

      if (text.getString().contains("ғ")) {
         text = createText01(text, "ғ", "F");
      }

      if (text.getString().contains("ɢ")) {
         text = createText01(text, "ɢ", "G");
      }

      if (text.getString().contains("ʜ")) {
         text = createText01(text, "ʜ", "H");
      }

      if (text.getString().contains("ɪ")) {
         text = createText01(text, "ɪ", "I");
      }

      if (text.getString().contains("ᴊ")) {
         text = createText01(text, "ᴊ", "J");
      }

      if (text.getString().contains("ᴋ")) {
         text = createText01(text, "ᴋ", "K");
      }

      if (text.getString().contains("ʟ")) {
         text = createText01(text, "ʟ", "L");
      }

      if (text.getString().contains("ᴍ")) {
         text = createText01(text, "ᴍ", "M");
      }

      if (text.getString().contains("ɴ")) {
         text = createText01(text, "ɴ", "N");
      }

      if (text.getString().contains("ꜱ")) {
         text = createText01(text, "ꜱ", "S");
      }

      if (text.getString().contains("ᴏ")) {
         text = createText01(text, "ᴏ", "O");
      }

      if (text.getString().contains("ᴘ")) {
         text = createText01(text, "ᴘ", "P");
      }

      if (text.getString().contains("ǫ")) {
         text = createText01(text, "ǫ", "Q");
      }

      if (text.getString().contains("ʀ")) {
         text = createText01(text, "ʀ", "R");
      }

      if (text.getString().contains("ᴛ")) {
         text = createText01(text, "ᴛ", "T");
      }

      if (text.getString().contains("ᴜ")) {
         text = createText01(text, "ᴜ", "U");
      }

      if (text.getString().contains("ᴠ")) {
         text = createText01(text, "ᴠ", "V");
      }

      if (text.getString().contains("ᴡ")) {
         text = createText01(text, "ᴡ", "W");
      }

      if (text.getString().contains("ꜰ")) {
         text = createText01(text, "ꜰ", "F");
      }

      if (text.getString().contains("ʏ")) {
         text = createText01(text, "ʏ", "Y");
      }

      if (text.getString().contains("ᴢ")) {
         text = createText01(text, "ᴢ", "Z");
      }

      return text;
   }
}
