package org.figuramc.figura.gui.widgets.config;

import net.minecraft.class_2561;
import net.minecraft.class_332;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.config.ConfigType;
import org.figuramc.figura.gui.widgets.ParentedButton;
import org.figuramc.figura.gui.widgets.SwitchButton;
import org.figuramc.figura.gui.widgets.lists.ConfigList;

public class BooleanElement extends AbstractConfigElement {
   private final ParentedButton button;

   public BooleanElement(int width, ConfigType.BoolConfig config, ConfigList parentList, CategoryWidget parentCategory) {
      super(width, config, parentList, parentCategory);
      this.children
         .add(
            0,
            this.button = new ParentedButton(
               0, 0, 90, 20, config.tempValue ? SwitchButton.ON : SwitchButton.OFF, this, button -> config.tempValue = !config.tempValue
            )
         );
      this.button.setActive(FiguraMod.debugModeEnabled() || !config.disabled);
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      if (this.isVisible()) {
         this.resetButton.setActive(!this.isDefault());
         class_2561 text = (Boolean)this.config.tempValue ? SwitchButton.ON : SwitchButton.OFF;
         if (this.isChanged()) {
            text = text.method_27661().method_10862(FiguraMod.getAccentColor());
         }

         this.button.method_25355(text);
         super.method_25394(gui, mouseX, mouseY, delta);
      }
   }

   @Override
   public void method_46421(int x) {
      super.method_46421(x);
      this.button.method_46421(x + this.method_25368() - 154);
   }

   @Override
   public void method_46419(int y) {
      super.method_46419(y);
      this.button.method_46419(y);
   }
}
