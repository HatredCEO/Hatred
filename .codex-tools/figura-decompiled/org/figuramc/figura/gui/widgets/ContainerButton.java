package org.figuramc.figura.gui.widgets;

import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4185.class_4241;
import org.figuramc.figura.gui.widgets.lists.AbstractList;
import org.figuramc.figura.utils.TextUtils;
import org.figuramc.figura.utils.ui.UIHelper;

public class ContainerButton extends SwitchButton {
   private final AbstractList parent;

   public ContainerButton(AbstractList parent, int x, int y, int width, int height, class_2561 text, class_2561 tooltip, class_4241 pressAction) {
      super(x, y, width, height, text, tooltip, pressAction);
      this.parent = parent;
   }

   @Override
   protected void renderText(class_332 gui, float delta) {
      class_327 font = class_310.method_1551().field_1772;
      int color = this.getTextColor();
      class_2561 arrow = this.toggled ? UIHelper.DOWN_ARROW : UIHelper.UP_ARROW;
      int arrowWidth = font.method_27525(arrow);
      class_2561 message = TextUtils.trimToWidthEllipsis(
         font, this.method_25369(), this.method_25368() - arrowWidth - 6, TextUtils.ELLIPSIS.method_27661().method_27696(this.method_25369().method_10866())
      );
      gui.method_27535(font, message, this.method_46426() + arrowWidth + 6, (int)(this.method_46427() + this.method_25364() / 2.0F - 9.0F / 2.0F), color);
      gui.method_27535(font, arrow, this.method_46426() + 3, (int)(this.method_46427() + this.method_25364() / 2.0F - 9.0F / 2.0F), color);
      if (message != this.method_25369()) {
         this.setTooltip(this.method_25369());
      }
   }

   @Override
   public boolean method_25405(double mouseX, double mouseY) {
      return this.parent.isInsideScissors(mouseX, mouseY) && super.method_25405(mouseX, mouseY);
   }

   @Override
   protected int getTextColor() {
      return !this.isToggled() ? class_124.field_1063.method_532() : super.getTextColor();
   }
}
