package org.figuramc.figura.gui.widgets.config;

import java.util.List;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.config.ConfigType;
import org.figuramc.figura.gui.widgets.ContextMenu;
import org.figuramc.figura.gui.widgets.ParentedButton;
import org.figuramc.figura.gui.widgets.lists.ConfigList;
import org.figuramc.figura.utils.ui.UIHelper;

public class EnumElement extends AbstractConfigElement {
   private final List<class_2561> names;
   private final ParentedButton button;
   private ContextMenu context;

   public EnumElement(int width, ConfigType.EnumConfig config, ConfigList parentList, CategoryWidget parentCategory) {
      super(width, config, parentList, parentCategory);
      this.names = config.enumList;
      int selectedIndex = (Integer)this.config.tempValue % this.names.size();
      this.children
         .add(
            0,
            this.button = new ParentedButton(0, 0, 90, 20, this.names.get(selectedIndex), this, button -> {
               this.context.setVisible(!this.context.isVisible());
               if (this.context.isVisible()) {
                  this.updateContextText();
                  UIHelper.setContext(this.context);
               }
            }) {
               @Override
               protected void renderText(class_332 gui, float delta) {
                  class_327 font = class_310.method_1551().field_1772;
                  class_2561 arrow = EnumElement.this.context.isVisible() ? UIHelper.DOWN_ARROW : UIHelper.UP_ARROW;
                  int arrowWidth = font.method_27525(arrow);
                  class_2561 message = this.method_25369();
                  int textWidth = font.method_27525(message);
                  int color = this.getTextColor();
                  UIHelper.renderCenteredScrollingText(
                     gui,
                     message,
                     this.method_46426() + 1,
                     this.method_46427(),
                     this.method_25368() - (textWidth <= this.method_25368() - arrowWidth - 9 ? 0 : arrowWidth + 1) - 2,
                     this.method_25364(),
                     color
                  );
                  gui.method_27535(
                     font,
                     arrow,
                     this.method_46426() + this.method_25368() - arrowWidth - 3,
                     (int)(this.method_46427() + this.method_25364() / 2.0F - 9.0F / 2.0F),
                     color
                  );
               }

               @Override
               public void setHovered(boolean hovered) {
                  if (!hovered && UIHelper.getContext() == EnumElement.this.context && EnumElement.this.context.isVisible()) {
                     hovered = true;
                  }

                  super.setHovered(hovered);
               }
            }
         );
      this.button.setActive(FiguraMod.debugModeEnabled() || !config.disabled);
      if (config.enumTooltip != null) {
         this.button.setTooltip(config.enumTooltip.get(selectedIndex));
      }

      this.context = new ContextMenu(this.button, this.button.method_25368());

      for (int i = 0; i < this.names.size(); i++) {
         int finalI = i;
         class_2561 tooltip = config.enumTooltip != null ? config.enumTooltip.get(i) : null;
         this.context.addAction(this.names.get(i), tooltip, button1 -> config.tempValue = finalI);
      }
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      if (this.isVisible()) {
         this.resetButton.setActive(!this.isDefault());
         int selectedIndex = (Integer)this.config.tempValue % this.names.size();
         class_2561 text = this.names.get(selectedIndex);
         if (this.isChanged()) {
            text = text.method_27661().method_10862(FiguraMod.getAccentColor());
         }

         this.button.method_25355(text);
         List<class_2561> tooltip = ((ConfigType.EnumConfig)this.config).enumTooltip;
         if (tooltip != null) {
            this.button.setTooltip(tooltip.get(selectedIndex));
         }

         super.method_25394(gui, mouseX, mouseY, delta);
      }
   }

   @Override
   public void method_46421(int x) {
      super.method_46421(x);
      this.button.method_46421(x + this.method_25368() - 154);
      this.context.method_46421(this.button.method_46426() + this.button.method_25368() / 2 - this.context.method_25368() / 2);
   }

   @Override
   public void method_46419(int y) {
      super.method_46419(y);
      this.button.method_46419(y);
      this.context.method_46419(this.button.method_46427() + 20);
   }

   private void updateContextText() {
      List<? extends class_339> entries = this.context.getEntries();

      for (int i = 0; i < this.names.size(); i++) {
         class_2561 text = this.names.get(i);
         if (i == (Integer)this.config.tempValue % this.names.size()) {
            text = class_2561.method_43473().method_10862(FiguraMod.getAccentColor()).method_27692(class_124.field_1073).method_10852(text);
         }

         entries.get(i).method_25355(text);
      }
   }
}
