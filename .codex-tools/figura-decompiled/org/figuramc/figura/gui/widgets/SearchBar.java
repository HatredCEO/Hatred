package org.figuramc.figura.gui.widgets;

import java.util.function.Consumer;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.ui.UIHelper;

public class SearchBar extends TextField {
   public static final class_2960 CLEAR_TEXTURE = new FiguraIdentifier("textures/gui/search_clear.png");
   public static final class_2561 SEARCH_ICON = class_2561.method_43470("\ud83d\udd0e")
      .method_27696(class_2583.field_24360.method_27704(UIHelper.UI_FONT).method_27705(new class_124[]{class_124.field_1063}));
   private final Button clearButton = new Button(
      this.method_46426() + this.method_25368() - 18,
      this.method_46427() + (this.method_25364() - 16) / 2,
      16,
      16,
      0,
      0,
      16,
      CLEAR_TEXTURE,
      48,
      16,
      FiguraText.of("gui.clear"),
      button -> {
         this.getField().method_1852("");
         this.method_25365(false);
      }
   );

   public SearchBar(int x, int y, int width, int height, Consumer<String> changedListener) {
      super(x, y, width, height, TextField.HintType.SEARCH, changedListener);
      this.children.add(this.clearButton);
      this.getField().method_25358(this.getField().method_25368() - 16);
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      this.clearButton.setVisible(!this.getField().method_1882().isEmpty());
      super.method_25394(gui, mouseX, mouseY, delta);
   }

   @Override
   protected void renderHint(class_332 gui) {
      super.renderHint(gui);
      class_327 font = class_310.method_1551().field_1772;
      gui.method_27535(
         font,
         SEARCH_ICON,
         this.method_46426() + this.method_25368() - font.method_27525(SEARCH_ICON) - 4,
         this.method_46427() + (int)((this.method_25364() - 9 + 1) / 2.0F),
         16777215
      );
   }

   @Override
   public boolean method_25402(double mouseX, double mouseY, int button) {
      return (!this.clearButton.isVisible() || !this.clearButton.method_25402(mouseX, mouseY, button)) && super.method_25402(mouseX, mouseY, button);
   }

   @Override
   public boolean method_25405(double mouseX, double mouseY) {
      return (!this.clearButton.isVisible() || !this.clearButton.method_25405(mouseX, mouseY)) && super.method_25405(mouseX, mouseY);
   }
}
