package org.figuramc.figura.utils;

import java.io.InputStream;
import java.util.Optional;
import net.minecraft.class_2960;
import net.minecraft.class_3298;
import net.minecraft.class_3300;
import org.figuramc.figura.FiguraMod;

public class ResourceUtils {
   public static byte[] getResource(class_3300 manager, class_2960 path) {
      Optional<class_3298> optional = manager.method_14486(path);
      if (optional.isPresent()) {
         try {
            byte[] var4;
            try (InputStream is = optional.get().method_14482()) {
               var4 = is.readAllBytes();
            }

            return var4;
         } catch (Exception var8) {
            FiguraMod.LOGGER.error("", var8);
         }
      }

      return null;
   }
}
