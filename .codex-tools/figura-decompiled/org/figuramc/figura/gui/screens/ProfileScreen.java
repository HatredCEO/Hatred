package org.figuramc.figura.gui.screens;

import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.TextUtils;

public class ProfileScreen extends AbstractPanelScreen {
   public ProfileScreen(class_437 parentScreen) {
      super(parentScreen, FiguraText.of("gui.panels.title.profile"));
   }

   @Override
   public void method_25426() {
      super.method_25426();
      this.method_37063(
         new Button(
            this.field_22789 / 2 - 30,
            this.field_22790 / 2 - 30,
            60,
            20,
            class_2561.method_43470("meow"),
            class_2561.method_43470("test")
               .method_27693("\n")
               .method_27693("one line")
               .method_27693("\n\n")
               .method_27693("two lines")
               .method_27693("\n")
               .method_27693("\n")
               .method_27693("two lines")
               .method_27693("\n\n\n")
               .method_27693("three lines")
               .method_27693("\n")
               .method_27693("\n")
               .method_27693("\n")
               .method_27693("three lines")
               .method_27693("\n"),
            button -> FiguraToast.sendToast(
               class_2561.method_43470("Backend restarting").method_10862(class_2583.field_24360.method_36139(10075118)),
               "in 10 minutes!",
               FiguraToast.ToastType.DEFAULT
            )
         )
      );
      this.method_37063(
         new Button(
            this.field_22789 / 2 - 30,
            this.field_22790 / 2 + 10,
            60,
            20,
            class_2561.method_43470("meow"),
            TextUtils.tryParseJson("{\"text\": \"△❗\n❌\ud83e\uddc0\n\n☄❤\n\n\n☆★\",\"font\": \"figura:badges\"}"),
            button -> FiguraToast.sendToast(
               class_2561.method_43470("Backend restarting").method_10862(class_2583.field_24360.method_36139(10075118)),
               "in 10 minutes!",
               FiguraToast.ToastType.DEFAULT
            )
         )
      );
   }

   @Override
   public void renderOverlays(class_332 gui, int mouseX, int mouseY, float delta) {
      super.renderOverlays(gui, mouseX, mouseY, delta);
   }
}
