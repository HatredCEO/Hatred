package org.figuramc.figura.font;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2568;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_5250;
import net.minecraft.class_2568.class_5247;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.JsonUtils;
import org.figuramc.figura.utils.TextUtils;

public class EmojiContainer {
   public static final String JSON_KEY_FRAMES = "frames";
   public static final String JSON_KEY_FRAME_TIME = "frametime";
   public static final String JSON_KEY_WIDTH = "width";
   public static final String JSON_KEY_NAMES = "names";
   public static final String JSON_KEY_SHORTCUTS = "shortcuts";
   private static final String ERROR_MSG = "Invalid emoji metadata \"{}\" @ \"{}\", Reason: Field '{}' {}";
   private static final class_2583 STYLE = class_2583.field_24360.method_10977(class_124.field_1068);
   public final String name;
   private final class_2960 font;
   private final EmojiUnicodeLookup lookup = new EmojiUnicodeLookup();
   private final String blacklist;

   public EmojiContainer(String containerName, JsonObject data) {
      this.name = containerName;
      this.font = new FiguraIdentifier("emoji_" + containerName);
      this.blacklist = data.get("blacklist").getAsString();

      for (Entry<String, JsonElement> emoji : data.get("emojis").getAsJsonObject().entrySet()) {
         String curUnicode = emoji.getKey();
         JsonElement curValue = emoji.getValue();
         JsonArray namesArray = null;
         JsonArray shortcutsArray = null;
         if (curValue.isJsonArray()) {
            namesArray = curValue.getAsJsonArray();
         } else {
            JsonObject obj = curValue.getAsJsonObject();
            if (JsonUtils.validate(
               obj,
               "names",
               JsonElement::isJsonArray,
               "Invalid emoji metadata \"{}\" @ \"{}\", Reason: Field '{}' {}",
               curUnicode.codePointAt(0),
               containerName,
               "names",
               "must be an array"
            )) {
               namesArray = obj.getAsJsonArray("names");
            }

            if ((obj.has("frametime") || obj.has("frametime"))
               && JsonUtils.validate(
                  obj,
                  "frames",
                  JsonElement::isJsonPrimitive,
                  "Invalid emoji metadata \"{}\" @ \"{}\", Reason: Field '{}' {}",
                  curUnicode.codePointAt(0),
                  containerName,
                  "frames",
                  "field must be an int"
               )
               && JsonUtils.validate(
                  obj,
                  "frametime",
                  JsonElement::isJsonPrimitive,
                  "Invalid emoji metadata \"{}\" @ \"{}\", Reason: Field '{}' {}",
                  curUnicode.codePointAt(0),
                  containerName,
                  "frametime",
                  "field must be an int"
               )) {
               this.lookup.putMetadata(curUnicode.codePointAt(0), new EmojiMetadata(obj));
            }

            if (obj.has("shortcuts")
               && JsonUtils.validate(
                  obj,
                  "shortcuts",
                  JsonElement::isJsonArray,
                  "Invalid emoji metadata \"{}\" @ \"{}\", Reason: Field '{}' {}",
                  curUnicode.codePointAt(0),
                  containerName,
                  "shortcuts",
                  "field must be an array"
               )) {
               shortcutsArray = obj.getAsJsonArray("shortcuts");
            }
         }

         if (namesArray != null) {
            List<String> validAliases = new ArrayList<>();
            if (validateAliases(containerName, namesArray, validAliases::add)) {
               String[] arr = new String[validAliases.size()];
               this.lookup.putAliases(validAliases.toArray(arr), curUnicode);
            }
         }

         if (shortcutsArray != null) {
            List<String> validAliases = new ArrayList<>();
            if (validateAliases(containerName, shortcutsArray, validAliases::add)) {
               String[] arr = new String[validAliases.size()];
               this.lookup.putShortcuts(validAliases.toArray(arr), curUnicode);
            }
         }
      }
   }

   public EmojiUnicodeLookup getLookup() {
      return this.lookup;
   }

   private static boolean validateAliases(String containerName, JsonArray aliasArray, Consumer<String> consumer) {
      boolean atLeastOne = false;

      for (JsonElement element : aliasArray) {
         String alias = element.getAsString();
         if (!alias.isBlank() && alias.indexOf(32) == -1 && alias.indexOf(58) == -1) {
            consumer.accept(alias);
            atLeastOne = true;
         } else {
            FiguraMod.LOGGER.warn("Invalid emoji name \"{}\" in container: {}", alias, containerName);
         }
      }

      return atLeastOne;
   }

   public void tickAnimations() {
      for (EmojiMetadata metadata : this.lookup.metadataValues()) {
         metadata.tickAnimation();
      }
   }

   public class_2561 getEmojiComponent(String key) {
      return this.getEmojiComponent(key, class_2561.method_43470(":" + key + ":"));
   }

   public class_2561 getEmojiComponent(String key, class_5250 hover) {
      String unicode = this.lookup.getUnicode(key);
      return unicode == null ? null : this.makeComponent(unicode, hover);
   }

   public class_2561 getShortcutComponent(String shortcut) {
      String unicode = this.lookup.getUnicodeForShortcut(shortcut);
      return unicode == null ? null : this.makeComponent(unicode, class_2561.method_43470(shortcut));
   }

   private class_2561 makeComponent(String unicode, class_5250 hover) {
      return class_2561.method_43470(unicode)
         .method_27696(
            STYLE.method_27704(this.font)
               .method_10949(
                  new class_2568(
                     class_5247.field_24342, hover.method_27693("\n").method_10852(FiguraText.of("emoji." + this.name).method_27692(class_124.field_1063))
                  )
               )
         );
   }

   public class_2561 blacklist(class_2561 text) {
      return this.blacklist.isBlank()
         ? text
         : TextUtils.replaceInText(text, "[" + this.blacklist + "]", TextUtils.UNKNOWN, (s, style) -> style.method_27708().equals(this.font), Integer.MAX_VALUE);
   }

   public class_2960 getFont() {
      return this.font;
   }
}
