package org.figuramc.figura.gui.screens;

import net.minecraft.class_437;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.lists.AvatarWizardList;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.wizards.AvatarWizard;

public class AvatarWizardScreen extends AbstractPanelScreen {
   private final class_437 sourcePanel;
   private final AvatarWizard wizard = new AvatarWizard();
   private Button build;

   public AvatarWizardScreen(AbstractPanelScreen parentScreen) {
      super(parentScreen.parentScreen, FiguraText.of("gui.panels.title.avatar_wizard"));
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
         new Button(this.field_22789 / 2 - 122, this.field_22790 - 24, 120, 20, FiguraText.of("gui.cancel"), null, button -> this.method_25419())
      );
      this.method_37063(this.build = new Button(this.field_22789 / 2 + 4, this.field_22790 - 24, 120, 20, FiguraText.of("gui.create"), null, button -> {
         try {
            this.wizard.build();
            FiguraToast.sendToast(FiguraText.of("toast.avatar_wizard.success"));
         } catch (Exception var3) {
            FiguraToast.sendToast(FiguraText.of("toast.avatar_wizard.error"), FiguraToast.ToastType.ERROR);
            FiguraMod.LOGGER.error("", var3);
         }

         this.method_25419();
      }));
      int width = Math.min(this.field_22789 - 8, 420) / 2;
      this.method_37063(new AvatarWizardList((this.field_22789 - width) / 2, 28, width, this.field_22790 - 56, this.wizard));
   }

   @Override
   public void method_25419() {
      this.field_22787.method_1507(this.sourcePanel);
   }

   @Override
   public void method_25393() {
      super.method_25393();
      this.build.setActive(this.wizard.canBuild());
   }
}
