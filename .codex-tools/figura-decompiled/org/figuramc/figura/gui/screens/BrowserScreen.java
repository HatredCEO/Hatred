package org.figuramc.figura.gui.screens;

import net.minecraft.class_2561;
import net.minecraft.class_437;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.utils.FiguraText;

public class BrowserScreen extends AbstractPanelScreen {
   public BrowserScreen(class_437 parentScreen) {
      super(parentScreen, FiguraText.of("gui.panels.title.browser"));
   }

   @Override
   public void method_25426() {
      super.method_25426();
      int y = -84;
      int var10003 = this.field_22789 / 2 - 50;
      int var10004 = this.field_22790 / 2;
      y += 24;
      this.method_37063(
         new Button(
            var10003,
            var10004 + y,
            100,
            20,
            class_2561.method_43470("default toast"),
            FiguraText.of("backend.error"),
            button -> FiguraToast.sendToast("default", "test", FiguraToast.ToastType.DEFAULT)
         )
      );
      var10003 = this.field_22789 / 2 - 50;
      var10004 = this.field_22790 / 2;
      y += 24;
      this.method_37063(
         new Button(
            var10003,
            var10004 + y,
            100,
            20,
            class_2561.method_43470("error toast"),
            class_2561.method_43470("test2"),
            button -> FiguraToast.sendToast("error", "test", FiguraToast.ToastType.ERROR)
         )
      );
      var10003 = this.field_22789 / 2 - 50;
      var10004 = this.field_22790 / 2;
      y += 24;
      this.method_37063(
         new Button(
            var10003,
            var10004 + y,
            100,
            20,
            class_2561.method_43470("warning toast"),
            class_2561.method_43470("test3\novo"),
            button -> FiguraToast.sendToast("warning", "test", FiguraToast.ToastType.WARNING)
         )
      );
      var10003 = this.field_22789 / 2 - 50;
      var10004 = this.field_22790 / 2;
      y += 24;
      this.method_37063(
         new Button(
            var10003,
            var10004 + y,
            100,
            20,
            class_2561.method_43470("cheese toast"),
            class_2561.method_43470("test4\n\nhehe"),
            button -> FiguraToast.sendToast("cheese", "test", FiguraToast.ToastType.CHEESE)
         )
      );
   }
}
