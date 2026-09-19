package org.figuramc.figura.gui.screens;

import net.minecraft.class_437;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.PianoWidget;
import org.figuramc.figura.gui.widgets.lists.SoundsList;
import org.figuramc.figura.utils.FiguraText;

public class SoundScreen extends AbstractPanelScreen {
   private final class_437 sourcePanel;
   private PianoWidget piano;

   public SoundScreen(AbstractPanelScreen parentScreen) {
      super(parentScreen.parentScreen, FiguraText.of("gui.panels.title.sound"));
      this.sourcePanel = parentScreen;
   }

   @Override
   public Class<? extends class_437> getSelectedPanel() {
      return (Class<? extends class_437>)this.sourcePanel.getClass();
   }

   @Override
   protected void method_25426() {
      super.method_25426();
      Avatar owner = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
      int listWidth = Math.min(this.field_22789 - 8, 420);
      int listX = (this.field_22789 - listWidth) / 2;
      SoundsList list;
      this.method_37063(list = new SoundsList(listX, 28, listWidth, this.field_22790 - 120, owner));
      this.method_37063(this.piano = new PianoWidget(listX, this.field_22790 - 88, listWidth, 60, list::getSound));
      this.method_37063(new Button(this.field_22789 / 2 - 60, this.field_22790 - 24, 120, 20, FiguraText.of("gui.done"), null, bx -> this.method_25419()));
   }

   @Override
   public void method_25419() {
      this.field_22787.method_1507(this.sourcePanel);
   }

   @Override
   public boolean method_25402(double mouseX, double mouseY, int button) {
      this.piano.pressed = button == 0;
      return super.method_25402(mouseX, mouseY, button);
   }

   @Override
   public boolean method_25406(double mouseX, double mouseY, int button) {
      this.piano.pressed = false;
      return super.method_25406(mouseX, mouseY, button);
   }
}
