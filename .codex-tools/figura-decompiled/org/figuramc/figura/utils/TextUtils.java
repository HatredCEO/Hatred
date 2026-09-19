package org.figuramc.figura.utils;

import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.class_124;
import net.minecraft.class_2477;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_327;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_5455;
import net.minecraft.class_5481;
import net.minecraft.class_2558.class_2559;
import net.minecraft.class_2561.class_2562;

public class TextUtils {
   public static final class_2561 TAB = FiguraText.of("tab");
   public static final class_2561 ELLIPSIS = FiguraText.of("ellipsis");
   public static final class_2561 UNKNOWN = class_2561.method_43470("�").method_27696(class_2583.field_24360.method_27704(class_2583.field_24359));
   public static boolean allowScriptEvents;

   public static List<class_2561> splitText(class_5348 text, String regex) {
      ArrayList<class_2561> textList = new ArrayList<>();
      class_5250[] currentText = new class_5250[]{class_2561.method_43473()};
      text.method_27658((style, string) -> {
         String[] lines = string.split(regex, -1);

         for (int i = 0; i < lines.length; i++) {
            if (i != 0) {
               textList.add(currentText[0].method_27661());
               currentText[0] = class_2561.method_43473();
            }

            currentText[0].method_10852(class_2561.method_43470(lines[i]).method_27696(style));
         }

         return Optional.empty();
      }, class_2583.field_24360);
      textList.add(currentText[0]);
      return textList;
   }

   public static class_2561 removeClickableObjects(class_5348 text) {
      return removeClickableObjects(text, p -> true);
   }

   public static class_2561 removeClickableObjects(class_5348 text, Predicate<class_2558> pred) {
      class_5250 ret = class_2561.method_43473();
      text.method_27658(
         (style, string) -> {
            ret.method_10852(
               class_2561.method_43470(string).method_27696(style.method_10970() != null && pred.test(style.method_10970()) ? style.method_10958(null) : style)
            );
            return Optional.empty();
         },
         class_2583.field_24360
      );
      return ret;
   }

   public static class_2561 tryParseJson(String text) {
      if (text == null) {
         return class_2561.method_43473();
      } else {
         class_2561 finalText;
         try {
            JsonParser.parseString(text);
            finalText = class_2562.method_10873(text, class_5455.field_40585);
            if (finalText == null) {
               throw new Exception("Error parsing JSON string");
            }
         } catch (Exception var3) {
            finalText = class_2561.method_43470(text);
         }

         return finalText;
      }
   }

   public static class_2561 replaceInText(class_5348 text, String regex, Object replacement) {
      return replaceInText(text, regex, replacement, (s, style) -> true, Integer.MAX_VALUE);
   }

   public static class_2561 replaceInText(class_5348 text, String regex, Object replacement, BiPredicate<String, class_2583> predicate, int times) {
      return replaceInText(text, regex, replacement, predicate, 0, times);
   }

   public static class_2561 replaceInText(
      class_5348 text, String regex, Object replacement, BiPredicate<String, class_2583> predicate, int beginIndex, int times
   ) {
      class_2561 replace = (class_2561)(replacement instanceof class_2561 c ? c : class_2561.method_43470(replacement.toString()));
      class_5250 ret = class_2561.method_43473();
      int[] ints = new int[]{beginIndex, times};
      text.method_27658((style, string) -> {
         if (!predicate.test(string, style)) {
            ret.method_10852(class_2561.method_43470(string).method_27696(style));
            return Optional.empty();
         } else {
            String[] split = string.split("((?<=" + regex + ")|(?=" + regex + "))");

            for (String s : split) {
               if (!s.matches(regex)) {
                  ret.method_10852(class_2561.method_43470(s).method_27696(style));
               } else {
                  if (ints[0] <= 0 && ints[1] > 0) {
                     ret.method_10852(class_2561.method_43473().method_27696(style).method_10852(replace));
                  } else {
                     ret.method_10852(class_2561.method_43470(s).method_27696(style));
                  }

                  ints[0]--;
                  ints[1]--;
               }
            }

            return Optional.empty();
         }
      }, class_2583.field_24360);
      return ret;
   }

   public static class_2561 trimToWidthEllipsis(class_327 font, class_2561 text, int width, class_2561 ellipsis) {
      return font.method_30880(text.method_30937()) <= width ? text : addEllipsis(font, text, width, ellipsis);
   }

   public static class_2561 addEllipsis(class_327 font, class_5348 text, int width, class_2561 ellipsis) {
      class_5348 trimmed = font.method_1714(text, width - font.method_27525(ellipsis));
      return formattedTextToText(trimmed).method_27661().method_10852(ellipsis);
   }

   public static class_2561 replaceTabs(class_5348 text) {
      return replaceInText(text, "\\t", TAB);
   }

   public static List<class_5481> wrapTooltip(class_5348 text, class_327 font, int mousePos, int screenWidth, int offset) {
      List<class_2561> splitText = splitText(text, "\n");
      int left = mousePos - offset;
      int right = screenWidth - mousePos - offset;
      int largest = getWidth(splitText, font);
      int side = largest <= right ? right : (largest <= left ? left : Math.max(left, right));
      return wrapText(text, side, font);
   }

   public static int getWidth(List<?> text, class_327 font) {
      int width = 0;

      for (Object object : text) {
         int w;
         if (object instanceof class_2561 component) {
            w = font.method_27525(component);
         } else if (object instanceof class_5481 charSequence) {
            w = font.method_30880(charSequence);
         } else if (object instanceof String s) {
            w = font.method_1727(s);
         } else {
            w = 0;
         }

         width = Math.max(width, w);
      }

      return width;
   }

   public static int getHeight(List<?> text, class_327 font, int lineSpaceing) {
      int lines = text.size();
      return lines * 9 + Math.max((lines - 1) * lineSpaceing, 0);
   }

   public static int getHeight(List<?> text, class_327 font) {
      return getHeight(text, font, 1);
   }

   public static class_2561 replaceStyle(class_5348 text, class_2583 newStyle, Predicate<class_2583> predicate) {
      class_5250 ret = class_2561.method_43473();
      text.method_27658((style, string) -> {
         ret.method_10852(class_2561.method_43470(string).method_27696(predicate.test(style) ? newStyle.method_27702(style) : style));
         return Optional.empty();
      }, class_2583.field_24360);
      return ret;
   }

   public static class_2561 setStyleAtWidth(class_5348 text, int width, class_327 font, class_2583 newStyle) {
      class_5250 ret = class_2561.method_43473();
      text.method_27658((style, string) -> {
         class_5250 current = class_2561.method_43470(string).method_27696(style);
         int prevWidth = font.method_27525(ret);
         int currentWidth = font.method_27525(current);
         if (prevWidth <= width && prevWidth + currentWidth > width) {
            current.method_27696(newStyle);
         }

         ret.method_10852(current);
         return Optional.empty();
      }, class_2583.field_24360);
      return ret;
   }

   public static List<class_5481> wrapText(class_5348 text, int width, class_327 font) {
      List<class_5481> warp = new ArrayList<>();
      font.method_27527()
         .method_29971(text, width, class_2583.field_24360, (formattedText, aBoolean) -> warp.add(class_2477.method_10517().method_30934(formattedText)));
      return warp;
   }

   public static class_2561 charSequenceToText(class_5481 charSequence) {
      class_5250 builder = class_2561.method_43473();
      StringBuilder buffer = new StringBuilder();
      class_2583[] lastStyle = new class_2583[1];
      charSequence.accept((index, style, codePoint) -> {
         if (!style.equals(lastStyle[0])) {
            if (buffer.length() > 0) {
               builder.method_10852(class_2561.method_43470(buffer.toString()).method_27696(lastStyle[0]));
               buffer.setLength(0);
            }

            lastStyle[0] = style;
         }

         buffer.append(Character.toChars(codePoint));
         return true;
      });
      if (buffer.length() > 0) {
         builder.method_10852(class_2561.method_43470(buffer.toString()).method_27696(lastStyle[0]));
      }

      return builder;
   }

   public static class_2561 formattedTextToText(class_5348 formattedText) {
      if (formattedText instanceof class_2561 c) {
         return c;
      } else {
         class_5250 builder = class_2561.method_43473();
         formattedText.method_27658((style, string) -> {
            builder.method_10852(class_2561.method_43470(string).method_27696(style));
            return Optional.empty();
         }, class_2583.field_24360);
         return builder;
      }
   }

   public static class_2561 substring(class_5348 text, int beginIndex, int endIndex) {
      StringBuilder counter = new StringBuilder();
      class_5250 builder = class_2561.method_43473();
      text.method_27658((style, string) -> {
         int index = counter.length();
         int len = string.length();
         if (index <= endIndex && index + len >= beginIndex) {
            int sub = Math.max(beginIndex - index, 0);
            int top = Math.min(endIndex - index, len);
            builder.method_10852(class_2561.method_43470(string.substring(sub, top)).method_27696(style));
         }

         counter.append(string);
         return counter.length() > endIndex ? class_5348.field_25309 : Optional.empty();
      }, class_2583.field_24360);
      return builder;
   }

   public static class_2561 parseLegacyFormatting(class_5348 text) {
      class_5250 builder = class_2561.method_43473();
      text.method_27658((style, string) -> {
         if (string.contains("§")) {
            String[] split = string.split("§");
            if (split.length >= 2) {
               class_5250 newText = class_2561.method_43470(split[0]).method_27696(style);

               for (int i = 1; i < split.length; i++) {
                  String s = split[i];
                  if (s.length() != 0) {
                     class_124 formatting = class_124.method_544(s.charAt(0));
                     if (formatting != null) {
                        style = style.method_27707(formatting);
                     }

                     newText.method_10852(class_2561.method_43470(s.substring(1)).method_27696(style));
                  }
               }

               builder.method_10852(newText);
               return Optional.empty();
            }
         }

         builder.method_10852(class_2561.method_43470(string).method_27696(style));
         return Optional.empty();
      }, class_2583.field_24360);
      return builder;
   }

   public static class_2561 reverse(class_5348 text) {
      class_5250[] builder = new class_5250[]{class_2561.method_43473()};
      text.method_27658((style, string) -> {
         StringBuilder str = new StringBuilder(string).reverse();
         builder[0] = class_2561.method_43470(str.toString()).method_27696(style).method_10852(builder[0]);
         return Optional.empty();
      }, class_2583.field_24360);
      return builder[0];
   }

   public static class_2561 trim(class_5348 text) {
      String string = text.getString();
      int start = 0;
      int end = string.length();

      while (start < end && string.charAt(start) <= ' ') {
         start++;
      }

      while (start < end && string.charAt(end - 1) <= ' ') {
         end--;
      }

      return substring(text, start, end);
   }

   public static List<class_2561> formatInBounds(class_5348 text, class_327 font, int maxWidth, boolean wrap) {
      if (maxWidth <= 0) {
         return splitText(text, "\n");
      } else if (wrap) {
         List<class_5481> warped = wrapText(text, maxWidth, font);
         List<class_2561> newList = new ArrayList<>();

         for (class_5481 charSequence : warped) {
            newList.add(charSequenceToText(charSequence));
         }

         return newList;
      } else {
         List<class_2561> list = splitText(text, "\n");
         List<class_2561> newList = new ArrayList<>();

         for (class_2561 component : list) {
            newList.add(formattedTextToText(font.method_1714(component, maxWidth)));
         }

         return newList;
      }
   }

   public static enum Alignment {
      LEFT((font, component) -> 0, i -> 0),
      RIGHT((font, component) -> font.method_27525(component), i -> i),
      CENTER((font, component) -> font.method_27525(component) / 2, i -> i / 2);

      private final BiFunction<class_327, class_5348, Integer> textFunction;
      private final Function<Integer, Integer> integerFunction;

      private Alignment(BiFunction<class_327, class_5348, Integer> textFunction, Function<Integer, Integer> integerFunction) {
         this.textFunction = textFunction;
         this.integerFunction = integerFunction;
      }

      public int apply(class_327 font, class_5348 component) {
         return this.textFunction.apply(font, component);
      }

      public int apply(int width) {
         return this.integerFunction.apply(width);
      }
   }

   public static class FiguraClickEvent extends class_2558 {
      public final Runnable onClick;

      public FiguraClickEvent(Runnable onClick) {
         super(class_2559.field_11745, "");
         this.onClick = onClick;
      }
   }
}
