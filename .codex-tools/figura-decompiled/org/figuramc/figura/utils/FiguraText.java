package org.figuramc.figura.utils;

import net.minecraft.class_2588;
import net.minecraft.class_5250;

public class FiguraText extends class_2588 {
   public FiguraText() {
      super("figura", "Figura", field_24367);
   }

   public FiguraText(String string) {
      super("figura." + string, null, field_24367);
   }

   public FiguraText(String string, Object... args) {
      super("figura." + string, null, args);
   }

   public static class_5250 of() {
      return class_5250.method_43477(new FiguraText());
   }

   public static class_5250 of(String string) {
      return class_5250.method_43477(new FiguraText(string));
   }

   public static class_5250 of(String string, Object... args) {
      return class_5250.method_43477(new FiguraText(string, args));
   }
}
