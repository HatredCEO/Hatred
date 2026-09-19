package org.figuramc.figura.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.class_2561;
import net.minecraft.class_437;
import net.minecraft.class_5244;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.Label;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.TextUtils;

public class FiguraConfirmScreen extends AbstractPanelScreen {
   private final BooleanConsumer callback;
   private final class_2561 message;

   public FiguraConfirmScreen(BooleanConsumer callback, Object title, Object message, class_437 parentScreen) {
      super(parentScreen, (class_2561)(title instanceof class_2561 c ? c : class_2561.method_43470(title.toString())));
      this.callback = callback;
      this.message = (class_2561)(message instanceof class_2561 cx ? cx : class_2561.method_43470(message.toString()).method_27696(FiguraMod.getAccentColor()));
   }

   @Override
   protected void method_25426() {
      super.method_25426();
      this.method_37066(this.panels);
      int center = this.field_22789 / 2;
      Label title = new Label(this.method_25440(), center, 0, this.field_22789 - 8, true, TextUtils.Alignment.CENTER);
      Label message = new Label(this.message, center, 0, this.field_22789 - 8, true, TextUtils.Alignment.CENTER);
      int titleY = (this.field_22790 - message.method_25364()) / 2;
      titleY = Math.min(Math.max(titleY - 29, 4), 80);
      int messageY = titleY + 20;
      title.method_46419(titleY);
      message.method_46419(messageY);
      this.method_37063(title);
      this.method_37063(message);
      this.addButtons(center, Math.min(Math.max(messageY + message.method_25364() + 20, this.field_22790 / 6 + 96), this.field_22790 - 24));
   }

   protected void addButtons(int x, int y) {
      this.method_37063(new Button(x - 130, y, 128, 20, class_5244.field_24336, null, button -> this.run(true)));
      this.method_37063(new Button(x + 2, y, 128, 20, class_5244.field_24337, null, button -> this.run(false)));
   }

   public boolean method_25422() {
      return false;
   }

   @Override
   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         this.run(false);
         return true;
      } else {
         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   protected void run(boolean bool) {
      this.callback.accept(bool);
      this.method_25419();
   }

   public class_2561 method_25435() {
      return class_5244.method_37111(new class_2561[]{super.method_25435(), this.message});
   }

   public static class FiguraConfirmLinkScreen extends FiguraConfirmScreen {
      private final String url;

      public FiguraConfirmLinkScreen(BooleanConsumer callback, String link, class_437 parentScreen) {
         super(callback, class_2561.method_43471("chat.link.confirmTrusted"), link, parentScreen);
         this.url = link;
      }

      @Override
      protected void addButtons(int x, int y) {
         this.method_37063(new Button(x - 148, y, 96, 20, class_2561.method_43471("chat.link.open"), null, button -> this.run(true)));
         this.method_37063(new Button(x - 48, y, 96, 20, class_2561.method_43471("chat.copy"), null, button -> {
            this.field_22787.field_1774.method_1455(this.url);
            FiguraToast.sendToast(FiguraText.of("toast.clipboard"));
            this.run(false);
         }));
         this.method_37063(new Button(x + 52, y, 96, 20, class_5244.field_24335, null, button -> this.run(false)));
      }
   }
}
