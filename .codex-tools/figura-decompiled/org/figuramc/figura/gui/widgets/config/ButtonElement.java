package org.figuramc.figura.gui.widgets.config;

import org.figuramc.figura.config.ConfigType;
import org.figuramc.figura.gui.widgets.ParentedButton;
import org.figuramc.figura.gui.widgets.lists.ConfigList;

public class ButtonElement extends AbstractConfigElement {
   private final ParentedButton button;

   public ButtonElement(int width, ConfigType.ButtonConfig config, ConfigList parentList, CategoryWidget parentCategory) {
      super(width, config, parentList, parentCategory);
      this.resetButton.setActive(false);
      this.children.add(0, this.button = new ParentedButton(0, 0, 90, 20, config.name, this, button -> config.toRun.run()));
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
