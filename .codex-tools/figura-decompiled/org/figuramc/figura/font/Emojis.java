package org.figuramc.figura.font;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_3298;
import net.minecraft.class_5250;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.utils.FiguraResourceListener;
import org.figuramc.figura.utils.TextUtils;

public class Emojis {
   private static final Map<String, EmojiContainer> EMOJIS = new HashMap<>();
   private static final Map<String, EmojiContainer> SHORTCUT_LOOKUP = new HashMap<>();
   public static final char DELIMITER = ':';
   public static final char ESCAPE = '\\';
   public static final FiguraResourceListener RESOURCE_LISTENER = FiguraResourceListener.createResourceListener(
      "emojis",
      manager -> {
         EMOJIS.clear();

         for (Entry<class_2960, class_3298> emojis : manager.method_14488(
               "emojis", locationx -> locationx.method_12836().equals("figura") && locationx.method_12832().endsWith(".json")
            )
            .entrySet()) {
            class_2960 location = emojis.getKey();
            String[] split = location.method_12832().split("/", 2);
            if (split.length > 1) {
               String name = split[1].substring(0, split[1].length() - 5);

               try (InputStream stream = emojis.getValue().method_14482()) {
                  JsonObject json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                  EmojiContainer container = new EmojiContainer(name, json);
                  EMOJIS.put(name, container);
                  container.getLookup().getShortcuts().forEach(shortcut -> SHORTCUT_LOOKUP.put(shortcut, container));
               } catch (Exception var11) {
                  FiguraMod.LOGGER.error("Failed to load {} emojis", name, var11);
               }
            }
         }

         HashMap<String, List<String>> duplicates = new HashMap<>();
         HashMap<String, String> map = new HashMap<>();

         for (EmojiContainer curContainer : EMOJIS.values()) {
            for (String curName : curContainer.getLookup().getNames()) {
               String prevValue = map.put(curName, curContainer.name);
               if (prevValue != null) {
                  List<String> list;
                  if (!duplicates.containsKey(curName)) {
                     list = new ArrayList<>();
                     list.add(curContainer.name);
                     duplicates.put(curName, list);
                  } else {
                     list = duplicates.get(curName);
                  }

                  list.add(prevValue);
               }
            }
         }

         for (String curNamex : duplicates.keySet()) {
            FiguraMod.LOGGER.warn("Duplicate emoji \"{}\" found in containers: {}", curNamex, String.join(", ", duplicates.get(curNamex)));
         }
      }
   );

   public static Collection<String> getCategoryNames() {
      return EMOJIS.keySet();
   }

   public static EmojiContainer getCategory(String key) {
      return EMOJIS.get(key);
   }

   public static boolean hasCategory(String key) {
      return EMOJIS.containsKey(key);
   }

   public static class_5250 applyEmojis(class_2561 text) {
      class_2561 newText = TextUtils.parseLegacyFormatting(text);
      class_5250 ret = class_2561.method_43473();
      newText.method_27658((style, string) -> {
         ret.method_10852(convertEmoji(string, style));
         return Optional.empty();
      }, class_2583.field_24360);
      return ret;
   }

   private static class_5250 convertEmoji(String string, class_2583 style) {
      List<String> strings = new ArrayList<>();
      StringBuilder current = new StringBuilder();
      boolean escaped = false;
      boolean inside = false;

      for (int i = 0; i < string.length(); i++) {
         char c = string.charAt(i);
         if (c == '\\') {
            escaped = !escaped;
            if (i + 1 == string.length() || string.charAt(i + 1) != ':') {
               current.append(c);
            }
         } else if (c == ':' && !escaped) {
            inside = !inside;
            strings.add(current.toString());
            current = new StringBuilder();
         } else {
            escaped = false;
            current.append(c);
            if (c == ' ' && inside) {
               inside = false;
               String removed = strings.remove(strings.size() - 1);
               current = new StringBuilder(removed).append(':').append((CharSequence)current);
            }
         }
      }

      if (current.length() > 0 || inside) {
         String toAdd = current.toString();
         if (inside) {
            int index = strings.size() - 1;
            String s = strings.get(index) + ":" + toAdd;
            strings.set(index, s);
         } else {
            strings.add(toAdd);
         }
      }

      class_5250 result = class_2561.method_43473().method_27696(style);

      for (int ix = 0; ix < strings.size(); ix++) {
         String s = strings.get(ix);
         if (ix % 2 != 0) {
            appendEmoji(result, s, Emojis::getEmoji);
         } else {
            List<String> shortcuts = SHORTCUT_LOOKUP.keySet().stream().filter(s::contains).toList();
            if (shortcuts.size() <= 0) {
               result.method_27693(s);
            } else {
               while (s.length() > 0) {
                  boolean anyFound = false;

                  for (String shortcut : shortcuts) {
                     if (s.startsWith(shortcut)) {
                        s = s.substring(shortcut.length());
                        result.method_10852(SHORTCUT_LOOKUP.get(shortcut).getShortcutComponent(shortcut));
                        anyFound = true;
                        break;
                     }
                  }

                  if (!anyFound) {
                     result.method_27693(String.valueOf(s.charAt(0)));
                     s = s.substring(1);
                  }
               }
            }
         }
      }

      return result;
   }

   private static void appendEmoji(class_5250 result, String s, Function<String, class_2561> converter) {
      class_2561 emoji = converter.apply(s);
      if (emoji != null) {
         result.method_10852(emoji);
      } else {
         result.method_27693(":" + s + ":");
      }
   }

   public static class_2561 getEmoji(String emojiAlias) {
      for (EmojiContainer container : EMOJIS.values()) {
         class_2561 emoji = container.getEmojiComponent(emojiAlias);
         if (emoji != null) {
            return emoji;
         }
      }

      return null;
   }

   public static class_2561 getEmoji(String emojiAlias, class_5250 hover) {
      for (EmojiContainer container : EMOJIS.values()) {
         class_2561 emoji = container.getEmojiComponent(emojiAlias, hover);
         if (emoji != null) {
            return emoji;
         }
      }

      return null;
   }

   public static EmojiContainer getCategoryByFont(class_2960 location) {
      for (EmojiContainer container : EMOJIS.values()) {
         if (location.equals(container.getFont())) {
            return container;
         }
      }

      return null;
   }

   public static class_2561 removeBlacklistedEmojis(class_2561 text) {
      for (EmojiContainer container : EMOJIS.values()) {
         text = container.blacklist(text);
      }

      return text;
   }

   public static List<String> getMatchingEmojis(String query) {
      if (query.length() != 0 && query.charAt(0) == ':') {
         String name = query.substring(1);
         List<String> emojis = new ArrayList<>();

         for (EmojiContainer container : EMOJIS.values()) {
            for (String s : container.getLookup().getNames()) {
               if (s.startsWith(name)) {
                  emojis.add(":" + s + ":");
               }
            }
         }

         return emojis;
      } else {
         return List.of();
      }
   }

   public static void tickAnimations() {
      for (EmojiContainer container : EMOJIS.values()) {
         container.tickAnimations();
      }
   }
}
