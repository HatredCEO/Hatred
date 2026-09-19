package org.figuramc.figura.gui.widgets.permissions;

import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import org.figuramc.figura.gui.widgets.lists.PlayerList;
import org.figuramc.figura.permissions.PermissionPack;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.ui.UIHelper;

public class CategoryPermPackElement extends AbstractPermPackElement {
   private static final class_2960 BACKGROUND = new FiguraIdentifier("textures/gui/group_permissions.png");
   private boolean enabled;

   public CategoryPermPackElement(int width, PermissionPack pack, PlayerList parent) {
      super(width, 20, pack, parent);
      this.enabled = pack.isVisible();
   }

   @Override
   public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
      class_4587 pose = gui.method_51448();
      int width = this.method_25368();
      int height = this.method_25364();
      pose.method_22903();
      pose.method_46416(this.method_46426() + width / 2.0F, this.method_46427() + height / 2.0F, 100.0F);
      pose.method_22905(this.scale, this.scale, 1.0F);
      this.animate(delta, this.method_25405(mouseX, mouseY) || this.method_25370());
      int x = -width / 2;
      int y = -height / 2;
      if (this.parent.selectedEntry == this) {
         UIHelper.fillRounded(gui, x - 1, y - 1, width + 2, height + 2, -1);
      }

      UIHelper.renderHalfTexture(gui, x, y, width, height, 0.0F, this.enabled ? 20.0F : 0.0F, 174, 20, 174, 40, BACKGROUND);
      class_2561 text = this.pack.getCategoryName().method_27693(this.pack.hasChanges() ? "*" : "");
      class_327 font = class_310.method_1551().field_1772;
      UIHelper.renderOutlineText(gui, font, text, x + width / 2 - font.method_27525(text) / 2, y + height / 2 - 9 / 2, 16777215, 0);
      pose.method_22909();
   }

   @Override
   public boolean method_25402(double mouseX, double mouseY, int button) {
      return this.method_25405(mouseX, mouseY) && super.method_25402(mouseX, mouseY, button);
   }

   @Override
   public void method_25306() {
      if (this.parent.selectedEntry == this) {
         this.enabled = !this.enabled;
         this.pack.setVisible(this.enabled);
         this.parent.updateScroll();
      }

      super.method_25306();
   }

   @Override
   public boolean isVisible() {
      return true;
   }
}
