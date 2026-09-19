package org.figuramc.figura.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Predicate;
import net.minecraft.class_639;
import org.figuramc.figura.gui.widgets.TextField;
import org.figuramc.figura.utils.ColorUtils;

public enum InputType {
   ANY(s -> true),
   INT(s -> {
      try {
         Integer.parseInt(s);
         return true;
      } catch (Exception var2) {
         return false;
      }
   }),
   POSITIVE_INT(s -> {
      try {
         Integer i = Integer.parseInt(s);
         return i >= 0;
      } catch (Exception var2) {
         return false;
      }
   }),
   FLOAT(s -> {
      try {
         Float f = Float.parseFloat(s);
         return !f.isInfinite() && !f.isNaN();
      } catch (Exception var2) {
         return false;
      }
   }),
   POSITIVE_FLOAT(s -> {
      try {
         Float f = Float.parseFloat(s);
         return !f.isInfinite() && !f.isNaN() && f >= 0.0F;
      } catch (Exception var2) {
         return false;
      }
   }),
   HEX_COLOR(s -> ColorUtils.userInputHex(s, null) != null),
   FOLDER_PATH(s -> {
      try {
         return s.isBlank() || Files.isDirectory(Path.of(s.trim()));
      } catch (Exception var2) {
         return false;
      }
   }),
   IP(class_639::method_36224);

   public final Predicate<String> validator;
   public final TextField.HintType hint;

   private InputType(Predicate<String> predicate) {
      this.validator = predicate;
      this.hint = TextField.HintType.valueOf(this.name());
   }
}
