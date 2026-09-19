package org.figuramc.figura.gui.widgets;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_339;
import net.minecraft.class_4185;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.ui.UIHelper;

public class EnumButton extends AbstractContainerElement {
   private final Button button;
   private int value;
   private final ContextMenu contextMenu;
   private final Consumer<Integer> onSelect;
   private final ArrayList<class_2561> names = new ArrayList<>();

   public EnumButton(int x, int y, int width, int height, String translationString, int defaultValue, int length, Consumer<Integer> onSelect) {
      super(x, y, width, height);
      this.value = defaultValue;
      ArrayList<class_2561> tooltips = new ArrayList<>();

      for (int i = 0; i < length; i++) {
         this.names.add(FiguraText.of("%s.%s".formatted(translationString, i)));
         tooltips.add(FiguraText.of("%s.%s.tooltip".formatted(translationString, i)));
      }

      this.children.add(this.button = new Button(x, y, width, height, this.names.get(this.value % length), tooltips.get(this.value % length), this::onClick));
      this.contextMenu = new ContextMenu();
      this.contextMenu.method_46421(this.button.method_46426());
      this.contextMenu.method_46419(this.button.method_46427() + this.button.method_25364());
      this.onSelect = onSelect;

      for (int i = 0; i < length; i++) {
         class_2561 c = this.names.get(i);
         class_2561 t = tooltips.get(i);
         int finalI = i;
         this.contextMenu.addAction(c, t, b -> {
            this.button.method_25355(c);
            this.button.setTooltip(t);
            onSelect.accept(finalI);
            this.updateContextText();
            this.value = finalI;
         });
      }
   }

   @Override
   public void method_46421(int x) {
      super.method_46421(x);
      this.button.method_46421(x);
      this.contextMenu.method_46421(this.button.method_46426());
   }

   @Override
   public void method_46419(int y) {
      super.method_46419(y);
      this.button.method_46419(y);
      this.contextMenu.method_46419(this.button.method_46427() + this.button.method_25364());
   }

   @Override
   public void method_25358(int width) {
      super.method_25358(width);
      this.button.method_25358(width);
   }

   @Override
   public void method_53533(int height) {
      super.method_53533(height);
      this.button.method_53533(height);
      this.contextMenu.method_46419(this.button.method_46427() + this.button.method_25364());
   }

   private void updateContextText() {
      List<? extends class_339> entries = this.contextMenu.getEntries();

      for (int i = 0; i < this.names.size(); i++) {
         class_2561 text = this.names.get(i);
         if (i == this.value % this.names.size()) {
            text = class_2561.method_43473().method_10862(FiguraMod.getAccentColor()).method_27692(class_124.field_1073).method_10852(text);
         }

         entries.get(i).method_25355(text);
      }
   }

   private void onClick(class_4185 button) {
      this.contextMenu.setVisible(!this.contextMenu.isVisible());
      if (this.contextMenu.isVisible()) {
         UIHelper.setContext(this.contextMenu);
      }
   }
}
