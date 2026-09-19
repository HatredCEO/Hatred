package org.figuramc.figura.gui.widgets.config;

import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_332;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.config.ConfigKeyBind;
import org.figuramc.figura.config.ConfigType;
import org.figuramc.figura.gui.widgets.KeybindWidgetHelper;
import org.figuramc.figura.gui.widgets.ParentedButton;
import org.figuramc.figura.gui.widgets.lists.ConfigList;

public class KeybindElement extends AbstractConfigElement {
   private final KeybindWidgetHelper helper = new KeybindWidgetHelper();
   private final class_304 binding;
   private final ParentedButton button;

   public KeybindElement(int width, ConfigType.KeybindConfig config, ConfigList parentList, CategoryWidget parentCategory) {
      super(width, config, parentList, parentCategory);
      this.binding = config.keyBind;
      this.children.add(0, this.button = new ParentedButton(0, 0, 90, 20, this.binding.method_16007(), this, button -> {
         parentList.focusedBinding = this.binding;
         FiguraMod.processingKeybind = true;
         this.updateText();
      }));
      this.button.setActive(FiguraMod.debugModeEnabled() || !config.disabled);
      this.children.remove(this.resetButton);
      this.children
         .add(
            this.resetButton = new ParentedButton(
               this.method_46426() + width - 60, this.method_46427(), 60, 20, class_2561.method_43471("controls.reset"), this, button -> {
                  this.binding.method_1422(this.binding.method_1429());
                  ((ConfigKeyBind)this.binding).saveConfigChanges();
                  parentList.updateKeybinds();
               }
            )
         );
      this.updateText();
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      if (this.isVisible()) {
         this.helper.renderConflictBars(gui, this.button.method_46426() - 8, this.button.method_46427() + 2, 4, 16);
         super.method_25394(gui, mouseX, mouseY, delta);
      }
   }

   @Override
   public boolean method_25405(double mouseX, double mouseY) {
      boolean bool = super.method_25405(mouseX, mouseY);
      if (bool && this.button.method_25405(mouseX, mouseY)) {
         this.helper.renderTooltip();
      }

      return bool;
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

   @Override
   public boolean isDefault() {
      return this.binding.method_1427();
   }

   @Override
   public boolean isChanged() {
      return false;
   }

   public void updateText() {
      this.helper.setTooltip(this.binding);
      boolean isDefault = this.isDefault();
      this.resetButton.setActive(!isDefault);
      boolean selected = this.parentList.focusedBinding == this.binding;
      class_2561 text = this.helper.getText(isDefault, selected, this.binding.method_16007());
      this.button.method_25355(text);
   }
}
