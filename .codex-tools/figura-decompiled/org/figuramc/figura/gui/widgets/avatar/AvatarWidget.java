package org.figuramc.figura.gui.widgets.avatar;

import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.local.LocalAvatarFetcher;
import org.figuramc.figura.font.Emojis;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.lists.AvatarList;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FileTexture;
import org.figuramc.figura.utils.TextUtils;
import org.figuramc.figura.utils.ui.UIHelper;

public class AvatarWidget extends AbstractAvatarWidget {
   public static final class_2960 MISSING_ICON = new FiguraIdentifier("textures/gui/unknown_icon.png");

   public AvatarWidget(int depth, int width, LocalAvatarFetcher.AvatarPath avatar, AvatarList parent) {
      super(depth, width, 24, avatar, parent);
      final AvatarWidget instance = this;
      final class_2561 description = Emojis.applyEmojis(class_2561.method_43470(avatar.getDescription()));
      this.button = new Button(this.method_46426(), this.method_46427(), width, 24, this.getName(), null, button -> {
         AvatarManager.loadLocalAvatar(avatar.getPath());
         AvatarList.selectedEntry = avatar.getTheActualPathForThis();
      }) {
         @Override
         public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
            super.method_48579(gui, mouseX, mouseY, delta);
            if (instance.isOf(AvatarList.selectedEntry)) {
               UIHelper.fillOutline(gui, this.method_46426(), this.method_46427(), this.method_25368(), this.method_25364(), -1);
            }
         }

         @Override
         protected void renderText(class_332 gui, float delta) {
            class_327 font = class_310.method_1551().field_1772;
            int space = 6 * depth;
            int widthx = this.method_25368() - 26 - space;
            int x = this.method_46426() + 2 + space;
            int y = this.method_46427() + 2;
            FileTexture texture = avatar.getIcon();
            class_2960 icon = texture == null ? AvatarWidget.MISSING_ICON : texture.getLocation();
            UIHelper.blit(gui, x, y, 20, 20, icon);
            class_2561 parsedName = TextUtils.trimToWidthEllipsis(
               font, this.method_25369(), widthx, TextUtils.ELLIPSIS.method_27661().method_27696(this.method_25369().method_10866())
            );
            gui.method_27535(font, parsedName, x + 22, y, -1);
            class_2561 parsedDescription = TextUtils.trimToWidthEllipsis(
               font, description, widthx, TextUtils.ELLIPSIS.method_27661().method_27696(description.method_10866())
            );
            gui.method_27535(font, parsedDescription, x + 22, y + 9 + 1, class_124.field_1080.method_532());
            if (parsedName != this.method_25369() || parsedDescription != description) {
               class_2561 tooltip = instance.getName();
               if (!description.getString().isBlank()) {
                  tooltip = tooltip.method_27661().method_27693("\n\n").method_10852(description);
               }

               this.setTooltip(tooltip);
            }
         }

         @Override
         public boolean method_25405(double mouseX, double mouseY) {
            return parent.isInsideScissors(mouseX, mouseY) && super.method_25405(mouseX, mouseY);
         }

         @Override
         public void setHovered(boolean hovered) {
            if (!hovered && UIHelper.getContext() == AvatarWidget.this.context && AvatarWidget.this.context.isVisible()) {
               hovered = true;
            }

            super.setHovered(hovered);
         }
      };
      this.button.shouldHaveBackground(false);
      this.children.add(this.button);
   }
}
