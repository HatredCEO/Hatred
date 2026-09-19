package org.figuramc.figura.gui.widgets;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_4185.class_4241;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.ui.UIHelper;

public class ContextMenu extends AbstractContainerElement {
   public static final class_2960 BACKGROUND = new FiguraIdentifier("textures/gui/context.png");
   private final int minWidth;
   private final List<ContextMenu.ContextButton> entries = new ArrayList<>();
   public class_364 parent;
   private ContextMenu nestedContext;

   public ContextMenu(class_364 parent, int minWidth) {
      super(0, 0, minWidth, 2);
      this.minWidth = minWidth;
      this.parent = parent;
      this.setVisible(false);
   }

   public ContextMenu(class_364 parent) {
      this(parent, 0);
   }

   public ContextMenu() {
      this(null);
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      if (this.isVisible()) {
         UIHelper.blitSliced(gui, this.method_46426(), this.method_46427(), this.method_25368(), this.method_25364(), 0.0F, 0.0F, 16, 16, 48, 16, BACKGROUND);
         int i = 0;

         for (int y = this.method_46427() + 1; i < this.entries.size(); i++) {
            int height = this.entries.get(i).method_25364();
            UIHelper.blitSliced(gui, this.method_46426() + 1, y, this.method_25368() - 2, height, i % 2 == 1 ? 32.0F : 16.0F, 0.0F, 16, 16, 48, 16, BACKGROUND);
            this.entries.get(i).method_25394(gui, mouseX, mouseY, delta);
            y += height;
         }

         if (this.nestedContext != null) {
            this.nestedContext.method_25394(gui, mouseX, mouseY, delta);
            if (this.nestedContext.parent instanceof Button button) {
               button.setHovered(true);
            }
         }
      }
   }

   public void addAction(class_2561 name, class_2561 tooltip, class_4241 action) {
      this.addElement(new ContextMenu.ContextButton(this.method_46426(), this.method_46427() + this.method_25364(), name, tooltip, this, action));
   }

   public void addDivisor() {
      this.addElement(new ContextMenu.ContextDivisor(this.method_46426(), this.method_46427() + this.method_25364()));
   }

   public void addTab(class_2561 name, class_2561 tooltip, ContextMenu context) {
      ContextMenu.ContextButton button = new ContextMenu.TabButton(this.method_46426(), this.method_46427() + this.method_25364(), name, tooltip, this, context);
      this.addElement(button);
      context.parent = button;
      this.children.add(context);
   }

   private void addElement(ContextMenu.ContextButton element) {
      this.children.add(element);
      this.entries.add(element);
      this.updateDimensions();
   }

   private void clearNest() {
      if (this.nestedContext != null) {
         this.nestedContext.clearNest();
         this.nestedContext = null;
      }
   }

   public void updateDimensions() {
      this.method_25358(this.minWidth);
      this.method_53533(2);

      for (ContextMenu.ContextButton entry : this.entries) {
         this.method_25358(Math.max(entry.getTrueWidth() + 8, this.method_25368()));
         this.method_53533(this.method_25364() + entry.method_25364());
      }

      for (ContextMenu.ContextButton entry : this.entries) {
         entry.method_25358(this.method_25368() - 2);
      }
   }

   @Override
   public void setVisible(boolean visible) {
      super.setVisible(visible);
      this.clearNest();
   }

   @Override
   public void method_46421(int x) {
      int realWidth = x + this.method_25368();
      int clientWidth = class_310.method_1551().method_22683().method_4486();
      if (realWidth > clientWidth) {
         x -= realWidth - clientWidth;
      }

      super.method_46421(x);

      for (ContextMenu.ContextButton button : this.entries) {
         button.method_46421(x + 1);
         if (button instanceof ContextMenu.TabButton tab) {
            tab.context.method_46421(tab.method_46426() + tab.method_25368());
         }
      }
   }

   @Override
   public void method_46419(int y) {
      int realHeight = y + this.method_25364();
      int clientHeight = class_310.method_1551().method_22683().method_4502();
      if (realHeight > clientHeight) {
         y -= realHeight - clientHeight;
      }

      super.method_46419(y);
      int heigth = y + 1;

      for (ContextMenu.ContextButton button : this.entries) {
         button.method_46419(heigth);
         heigth += button.method_25364();
         if (button instanceof ContextMenu.TabButton tab) {
            tab.context.method_46419(tab.method_46427() - 1);
         }
      }
   }

   public List<? extends class_339> getEntries() {
      return this.entries;
   }

   @Override
   public boolean method_25402(double mouseX, double mouseY, int button) {
      boolean result = super.method_25402(mouseX, mouseY, button);
      this.method_25395(null);
      return result;
   }

   private static class ContextButton extends Button {
      protected final ContextMenu parent;

      public ContextButton(int x, int y, class_2561 text, class_2561 tooltip, ContextMenu parent, class_4241 pressAction) {
         super(x, y, 0, 16, text, tooltip, pressAction);
         this.shouldHaveBackground(false);
         this.parent = parent;
      }

      protected ContextButton(int x, int y, int height) {
         super(x, y, 0, height, class_2561.method_43473(), null, button -> {});
         this.shouldHaveBackground(false);
         this.parent = null;
      }

      @Override
      protected void renderText(class_332 gui, float delta) {
         class_327 font = class_310.method_1551().field_1772;
         gui.method_27535(
            font, this.method_25369(), this.method_46426() + 3, (int)(this.method_46427() + this.method_25364() / 2.0F - 9.0F / 2.0F), this.getTextColor()
         );
      }

      @Override
      public boolean method_25405(double mouseX, double mouseY) {
         if (UIHelper.isMouseOver(this.method_46426(), this.method_46427(), this.method_25368(), this.method_25364(), mouseX, mouseY, true)) {
            UIHelper.setTooltip(this.tooltip);
            this.parent.clearNest();
            return true;
         } else {
            return false;
         }
      }

      public int getTrueWidth() {
         return class_310.method_1551().field_1772.method_27525(this.method_25369());
      }
   }

   private static class ContextDivisor extends ContextMenu.ContextButton {
      public ContextDivisor(int x, int y) {
         super(x, y, 9);
      }

      @Override
      public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
         gui.method_25294(
            this.method_46426() + 4,
            this.method_46427() + 4,
            this.method_46426() + this.method_25368() - 4,
            this.method_46427() + 5,
            -16777216 + class_124.field_1063.method_532()
         );
      }

      @Override
      public boolean method_25402(double mouseX, double mouseY, int button) {
         return false;
      }
   }

   private static class TabButton extends ContextMenu.ContextButton {
      private static final class_2561 ARROW = class_2561.method_43470(">").method_10862(class_2583.field_24360.method_27704(UIHelper.UI_FONT));
      private final ContextMenu context;

      public TabButton(int x, int y, class_2561 text, class_2561 tooltip, ContextMenu parent, ContextMenu context) {
         super(x, y, text, tooltip, parent, button -> {});
         this.context = context;
         this.context.setVisible(true);
      }

      @Override
      public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
         super.method_48579(gui, mouseX, mouseY, delta);
         class_327 font = class_310.method_1551().field_1772;
         gui.method_27535(
            font,
            ARROW,
            this.method_46426() + this.method_25368() - font.method_27525(ARROW) - 3,
            (int)(this.method_46427() + this.method_25364() / 2.0F - 9.0F / 2.0F),
            this.getTextColor()
         );
      }

      @Override
      public boolean method_25405(double mouseX, double mouseY) {
         boolean mouseOver = UIHelper.isMouseOver(this.method_46426(), this.method_46427(), this.method_25368(), this.method_25364(), mouseX, mouseY, true);
         if (!mouseOver && this.parent.nestedContext != this.context) {
            return false;
         } else {
            UIHelper.setTooltip(this.tooltip);
            this.parent.nestedContext = this.context;
            if (mouseOver) {
               this.context.nestedContext = null;
            }

            return true;
         }
      }

      @Override
      public int getTrueWidth() {
         return super.getTrueWidth() + class_310.method_1551().field_1772.method_27525(class_2561.method_43470(" ").method_10852(ARROW));
      }
   }
}
