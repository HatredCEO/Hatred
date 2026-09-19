package org.figuramc.figura.gui.widgets;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_362;
import net.minecraft.class_364;
import net.minecraft.class_4068;
import net.minecraft.class_6379;
import net.minecraft.class_6382;
import net.minecraft.class_6379.class_6380;
import org.figuramc.figura.utils.ui.UIHelper;

public abstract class AbstractContainerElement extends class_362 implements FiguraTickable, FiguraWidget, class_6379 {
   public static final class_2561 HOVERED_ARROW = class_2561.method_43470("•");
   protected final List<class_364> children = new ArrayList<>();
   private int x;
   private int y;
   private int width;
   private int height;
   private boolean hovered = false;
   private boolean visible = true;

   public AbstractContainerElement(int x, int y, int width, int height) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
   }

   @Override
   public void tick() {
      for (class_364 listener : this.children) {
         if (listener instanceof FiguraTickable tickable) {
            tickable.tick();
         }
      }
   }

   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      for (class_364 listener : this.children) {
         if (listener instanceof class_4068 widget) {
            widget.method_25394(gui, mouseX, mouseY, delta);
         }
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      class_364 widget = null;

      for (class_364 children : List.copyOf(this.method_25396())) {
         boolean clicked = children.method_25402(mouseX, mouseY, button);
         children.method_25365(clicked);
         if (clicked) {
            widget = children;
         }
      }

      if (this.method_25399() != widget) {
         this.method_25395(widget);
      }

      if (widget != null) {
         if (button == 0) {
            this.method_25398(true);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean method_25405(double mouseX, double mouseY) {
      return UIHelper.isMouseOver(this.method_46426(), this.method_46427(), this.method_25368(), this.method_25364(), mouseX, mouseY);
   }

   public boolean method_25403(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      return this.method_25399() != null && this.method_25399().method_25403(mouseX, mouseY, button, deltaX, deltaY);
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      boolean bool = this.method_25399() != null && this.method_25399().method_25406(mouseX, mouseY, button);
      if (bool) {
         this.method_25395(null);
      }

      this.method_25398(false);
      return bool;
   }

   public boolean method_25401(double mouseX, double mouseY, double amount, double d) {
      boolean ret = false;

      for (class_364 child : this.method_25396()) {
         if (child.method_25405(mouseX, mouseY)) {
            ret = ret || child.method_25401(mouseX, mouseY, amount, d);
         }
      }

      return ret;
   }

   public void setHovered(boolean hovered) {
      this.hovered = hovered;
   }

   public boolean isHovered() {
      return this.hovered;
   }

   @Override
   public void setVisible(boolean visible) {
      this.visible = visible;

      for (class_364 listener : this.children) {
         if (listener instanceof FiguraWidget drawable) {
            drawable.setVisible(visible);
         } else if (listener instanceof class_339 widget) {
            widget.field_22764 = visible;
         }
      }
   }

   @Override
   public boolean isVisible() {
      return this.visible;
   }

   @Override
   public void method_46421(int x) {
      this.x = x;
   }

   @Override
   public int method_46426() {
      return this.x;
   }

   @Override
   public void method_46419(int y) {
      this.y = y;
   }

   @Override
   public int method_46427() {
      return this.y;
   }

   @Override
   public void method_53533(int height) {
      this.height = height;
   }

   @Override
   public int method_25364() {
      return this.height;
   }

   @Override
   public void method_25358(int width) {
      this.width = width;
   }

   @Override
   public int method_25368() {
      return this.width;
   }

   public List<? extends class_364> method_25396() {
      return this.children;
   }

   public void method_25365(boolean focused) {
      if (!focused) {
         this.method_25395(null);
      }

      super.method_25365(focused);
   }

   public void method_37020(class_6382 output) {
   }

   public class_6380 method_37018() {
      return class_6380.field_33784;
   }
}
