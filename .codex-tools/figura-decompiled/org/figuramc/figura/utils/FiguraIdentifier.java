package org.figuramc.figura.utils;

import net.minecraft.class_156;
import net.minecraft.class_2960;

public class FiguraIdentifier extends class_2960 {
   public FiguraIdentifier(String string) {
      super("figura", string);
   }

   public static String formatPath(String path) {
      return class_156.method_30309(path, class_2960::method_29184);
   }
}
