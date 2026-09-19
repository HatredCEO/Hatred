package org.figuramc.figura.gui.screens;

import net.minecraft.class_2561;
import net.minecraft.class_437;
import org.figuramc.figura.gui.widgets.Label;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.TextUtils;

public class DocsScreen extends AbstractPanelScreen {
   private final class_437 sourcePanel;

   public DocsScreen(AbstractPanelScreen parentScreen) {
      super(parentScreen.parentScreen, FiguraText.of("gui.panels.title.docs"));
      this.sourcePanel = parentScreen;
   }

   @Override
   public Class<? extends class_437> getSelectedPanel() {
      return (Class<? extends class_437>)this.sourcePanel.getClass();
   }

   @Override
   protected void method_25426() {
      super.method_25426();
      this.method_37063(
         new Label(
            class_2561.method_43473().method_27693("Still not finished :s"),
            this.field_22789 / 2,
            this.field_22790 / 2,
            3.0F,
            200,
            true,
            TextUtils.Alignment.CENTER,
            ColorUtils.Colors.AWESOME_BLUE.hex
         )
      );
   }
}
