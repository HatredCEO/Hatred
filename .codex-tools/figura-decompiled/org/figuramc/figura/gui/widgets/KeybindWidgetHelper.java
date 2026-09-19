package org.figuramc.figura.gui.widgets;

import java.util.List;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_5250;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.lua.api.keybind.FiguraKeybind;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.ui.UIHelper;

public class KeybindWidgetHelper {
   private class_2561 tooltip;
   private boolean vanillaConflict;
   private boolean avatarConflict;

   public void renderConflictBars(class_332 gui, int x, int y, int width, int height) {
      if (this.vanillaConflict || this.avatarConflict) {
         if (this.avatarConflict) {
            gui.method_25294(x, y, x + width, y + height, class_124.field_1054.method_532() | 0xFF000000);
            x -= width + 4;
         }

         if (this.vanillaConflict) {
            gui.method_25294(x, y, x + width, y + height, class_124.field_1061.method_532() | 0xFF000000);
         }
      }
   }

   public void renderTooltip() {
      if (this.tooltip != null) {
         UIHelper.setTooltip(this.tooltip);
      }
   }

   public void setTooltip(FiguraKeybind keybind, List<FiguraKeybind> keyBindings) {
      class_5250 text = class_2561.method_43473();
      class_2561 avatar = this.checkForAvatarConflicts(keybind, keyBindings);
      boolean hasAvatarConflict = avatar != null && !avatar.getString().isBlank();
      if (hasAvatarConflict) {
         text.method_10852(avatar);
      }

      class_2561 vanilla = this.checkForVanillaConflicts(keybind);
      if (vanilla != null && !vanilla.getString().isBlank()) {
         if (hasAvatarConflict) {
            text.method_27693("\n");
         }

         text.method_10852(vanilla);
      }

      this.setTooltipTail(text);
   }

   public void setTooltip(class_304 keybind) {
      class_5250 text = class_2561.method_43473();
      class_2561 vanilla = this.checkForVanillaConflicts(keybind);
      if (vanilla != null && !vanilla.getString().isBlank()) {
         text.method_10852(vanilla);
      }

      this.setTooltipTail(text);
   }

   private void setTooltipTail(class_2561 text) {
      if (!this.vanillaConflict && !this.avatarConflict) {
         this.tooltip = null;
      } else {
         this.tooltip = FiguraText.of("gui.duplicate_keybind", text);
      }
   }

   public class_2561 getText(boolean isDefault, boolean isSelected, class_2561 initialMessage) {
      class_5250 message = initialMessage.method_27661();
      if (!isDefault && !isSelected) {
         message.method_27696(FiguraMod.getAccentColor());
      } else {
         message.method_27692(class_124.field_1068);
      }

      if (isSelected) {
         message.method_27692(class_124.field_1073);
      }

      if (this.avatarConflict || this.vanillaConflict) {
         class_5250 left = class_2561.method_43470("[ ").method_27692(this.vanillaConflict ? class_124.field_1061 : class_124.field_1054);
         class_5250 right = class_2561.method_43470(" ]").method_27692(this.avatarConflict ? class_124.field_1054 : class_124.field_1061);
         message = left.method_10852(message).method_10852(right);
      }

      if (isSelected) {
         message = class_2561.method_43470("> ").method_10852(message).method_27693(" <").method_27696(FiguraMod.getAccentColor());
      }

      return message;
   }

   public class_2561 checkForAvatarConflicts(FiguraKeybind keybind, List<FiguraKeybind> keyBindings) {
      this.avatarConflict = false;
      int id = keybind.getID();
      if (id == -1) {
         return null;
      } else {
         class_5250 message = class_2561.method_43473();

         for (FiguraKeybind keyBinding : keyBindings) {
            if (keyBinding != keybind && keyBinding.getID() == id) {
               this.avatarConflict = true;
               message.method_10852(class_2561.method_43470("\n• ").method_27692(class_124.field_1054).method_27693(keyBinding.getName()));
            }
         }

         return message;
      }
   }

   public class_2561 checkForVanillaConflicts(FiguraKeybind keybind) {
      this.vanillaConflict = false;
      if (keybind.getID() == -1) {
         return null;
      } else {
         String keyName = keybind.getKey();
         class_5250 message = class_2561.method_43473();

         for (class_304 key : class_310.method_1551().field_1690.field_1839) {
            if (key.method_1428().equals(keyName)) {
               this.vanillaConflict = true;
               message.method_10852(
                  class_2561.method_43470("\n• ")
                     .method_27692(class_124.field_1061)
                     .method_10852(class_2561.method_43471(key.method_1423()))
                     .method_27693(": ")
                     .method_10852(class_2561.method_43471(key.method_1431()))
               );
            }
         }

         return message;
      }
   }

   public class_2561 checkForVanillaConflicts(class_304 keybind) {
      this.vanillaConflict = false;
      if (keybind.method_1415()) {
         return null;
      } else {
         String keyName = keybind.method_1428();
         class_5250 message = class_2561.method_43473();

         for (class_304 key : class_310.method_1551().field_1690.field_1839) {
            if (key != keybind && key.method_1428().equals(keyName)) {
               this.vanillaConflict = true;
               message.method_10852(
                  class_2561.method_43470("\n• ")
                     .method_27692(class_124.field_1061)
                     .method_10852(class_2561.method_43471(key.method_1423()))
                     .method_27693(": ")
                     .method_10852(class_2561.method_43471(key.method_1431()))
               );
            }
         }

         return message;
      }
   }
}
