package org.figuramc.figura.gui.widgets.lists;

import java.util.Collections;
import java.util.List;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_4068;
import org.figuramc.figura.gui.widgets.AbstractContainerElement;
import org.figuramc.figura.gui.widgets.ScrollBarWidget;
import org.figuramc.figura.utils.ui.UIHelper;

public abstract class AbstractList extends AbstractContainerElement {
   protected final ScrollBarWidget scrollBar;
   public int scissorsX;
   public int scissorsY;
   public int scissorsWidth;
   public int scissorsHeight;

   public AbstractList(int x, int y, int width, int height) {
      super(x, y, width, height);
      this.updateScissors(1, 1, -2, -2);
      this.children.add(this.scrollBar = new ScrollBarWidget(x + width - 14, y + 4, 10, height - 8, 0.0));
      this.scrollBar.setVisible(false);
   }

   public void updateScissors(int xOffset, int yOffset, int endXOffset, int endYOffset) {
      this.scissorsX = xOffset;
      this.scissorsY = yOffset;
      this.scissorsWidth = endXOffset;
      this.scissorsHeight = endYOffset;
   }

   public boolean isInsideScissors(double mouseX, double mouseY) {
      return UIHelper.isMouseOver(
         this.method_46426() + this.scissorsX,
         this.method_46427() + this.scissorsY,
         this.method_25368() + this.scissorsWidth,
         this.method_25364() + this.scissorsHeight,
         mouseX,
         mouseY
      );
   }

   public void enableScissors(class_332 gui) {
      int x = this.method_46426() + this.scissorsX;
      int y = this.method_46427() + this.scissorsY;
      gui.method_44379(x, y, x + this.method_25368() + this.scissorsWidth, y + this.method_25364() + this.scissorsHeight);
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      for (class_364 child : this.children) {
         if (child instanceof class_4068 widget && !this.contents().contains(child)) {
            widget.method_25394(gui, mouseX, mouseY, delta);
         }
      }
   }

   @Override
   public boolean method_25401(double mouseX, double mouseY, double amount, double d) {
      return this.scrollBar.method_25401(mouseX, mouseY, amount, d) || super.method_25401(mouseX, mouseY, amount, d);
   }

   public List<? extends class_364> contents() {
      return Collections.emptyList();
   }
}
