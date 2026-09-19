package org.figuramc.figura.gui.widgets.lists;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_304;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_364;
import net.minecraft.class_3675.class_306;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.config.ConfigKeyBind;
import org.figuramc.figura.config.ConfigManager;
import org.figuramc.figura.config.ConfigType;
import org.figuramc.figura.gui.screens.ConfigScreen;
import org.figuramc.figura.gui.widgets.TextField;
import org.figuramc.figura.gui.widgets.config.CategoryWidget;
import org.figuramc.figura.gui.widgets.config.InputElement;
import org.figuramc.figura.utils.ui.UIHelper;

public class ConfigList extends AbstractList {
   private final List<CategoryWidget> configs = new ArrayList<>();
   public final ConfigScreen parentScreen;
   public class_304 focusedBinding;
   private int totalHeight = 0;

   public ConfigList(int x, int y, int width, int height, ConfigScreen parentScreen) {
      super(x, y, width, height);
      this.parentScreen = parentScreen;
      this.updateList();
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      int x = this.method_46426();
      int y = this.method_46427();
      int width = this.method_25368();
      int height = this.method_25364();
      UIHelper.blitSliced(gui, x, y, width, height, UIHelper.OUTLINE_FILL);
      this.enableScissors(gui);
      this.totalHeight = -4;
      int visibleConfig = 0;

      for (CategoryWidget config : this.configs) {
         if (config.isVisible()) {
            this.totalHeight = this.totalHeight + config.method_25364() + 8;
            visibleConfig++;
         }
      }

      int entryHeight = visibleConfig == 0 ? 0 : this.totalHeight / visibleConfig;
      this.scrollBar.setVisible(this.totalHeight > height);
      this.scrollBar.setScrollRatio(entryHeight, this.totalHeight - height);
      int xOffset = this.scrollBar.isVisible() ? 4 : 11;
      int yOffset = this.scrollBar.isVisible() ? (int)(-class_3532.method_16436(this.scrollBar.getScrollProgress(), -4.0, this.totalHeight - height)) : 4;

      for (CategoryWidget configx : this.configs) {
         if (configx.isVisible()) {
            configx.method_46421(x + xOffset);
            configx.method_46419(y + yOffset);
            yOffset += configx.method_25364() + 8;
         }
      }

      super.method_25394(gui, mouseX, mouseY, delta);
      gui.method_44380();
   }

   @Override
   public boolean method_25402(double mouseX, double mouseY, int button) {
      for (CategoryWidget categoryWidget : this.configs) {
         for (class_364 children : categoryWidget.method_25396()) {
            if (children instanceof InputElement inputElement) {
               TextField field = inputElement.getTextField();
               field.getField().method_25365(field.isEnabled() && field.method_25405(mouseX, mouseY));
            }
         }
      }

      return super.method_25402(mouseX, mouseY, button);
   }

   public void updateList() {
      for (CategoryWidget config : this.configs) {
         this.children.remove(config);
      }

      this.configs.clear();

      for (ConfigType.Category category : ConfigManager.CATEGORIES_REGISTRY.values()) {
         CategoryWidget widget = new CategoryWidget(this.method_25368() - 22, category, this);

         for (ConfigType<?> config : category.children) {
            widget.addConfig(config);
         }

         this.configs.add(widget);
         this.children.add(widget);
      }

      for (CategoryWidget config : this.configs) {
         config.setShowChildren(config.isShowingChildren());
      }
   }

   public void updateScroll() {
      double pastScroll = (this.totalHeight - this.method_25364()) * this.scrollBar.getScrollProgress();
      this.totalHeight = -4;

      for (CategoryWidget config : this.configs) {
         if (config.isVisible()) {
            this.totalHeight = this.totalHeight + config.method_25364() + 8;
         }
      }

      this.scrollBar.setScrollProgress(pastScroll / (this.totalHeight - this.method_25364()));
   }

   public boolean hasChanges() {
      for (CategoryWidget config : this.configs) {
         if (config.isChanged()) {
            return true;
         }
      }

      return false;
   }

   public boolean updateKey(class_306 key) {
      if (this.focusedBinding == null) {
         return false;
      } else {
         this.focusedBinding.method_1422(key);
         if (this.focusedBinding instanceof ConfigKeyBind) {
            ((ConfigKeyBind)this.focusedBinding).saveConfigChanges();
         }

         this.focusedBinding = null;
         FiguraMod.processingKeybind = false;
         this.updateKeybinds();
         return true;
      }
   }

   public void updateKeybinds() {
      for (CategoryWidget widget : this.configs) {
         widget.updateKeybinds();
      }
   }

   public void updateSearch(String query) {
      for (CategoryWidget widget : this.configs) {
         widget.updateFilter(query);
      }
   }
}
