package org.figuramc.figura.gui.screens;

import net.minecraft.class_3675;
import net.minecraft.class_437;
import net.minecraft.class_3675.class_307;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.lists.KeybindList;
import org.figuramc.figura.lua.api.keybind.FiguraKeybind;
import org.figuramc.figura.utils.FiguraText;

public class KeybindScreen extends AbstractPanelScreen {
   private final class_437 sourcePanel;
   private KeybindList list;

   public KeybindScreen(AbstractPanelScreen parentScreen) {
      super(parentScreen.parentScreen, FiguraText.of("gui.panels.title.keybind"));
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
      Button reset;
      this.method_37063(reset = new Button(this.field_22789 / 2 - 122, this.field_22790 - 24, 120, 20, FiguraText.of("gui.reset_all"), null, button -> {
         if (owner != null && owner.luaRuntime != null) {
            for (FiguraKeybind keybind : owner.luaRuntime.keybinds.keyBindings) {
               keybind.resetDefaultKey();
            }

            this.list.updateBindings();
         }
      }));
      reset.setActive(false);
      this.method_37063(new Button(this.field_22789 / 2 + 4, this.field_22790 - 24, 120, 20, FiguraText.of("gui.done"), null, bx -> this.method_25419()));
      int listWidth = Math.min(this.field_22789 - 8, 420);
      this.method_37063(this.list = new KeybindList((this.field_22789 - listWidth) / 2, 28, listWidth, this.field_22790 - 56, owner, reset));
   }

   @Override
   public void method_25419() {
      this.field_22787.method_1507(this.sourcePanel);
   }

   @Override
   public boolean method_25402(double mouseX, double mouseY, int button) {
      return this.list.updateKey(class_307.field_1672.method_1447(button)) || super.method_25402(mouseX, mouseY, button);
   }

   @Override
   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      return this.list.updateKey(keyCode == 256 ? class_3675.field_16237 : class_3675.method_15985(keyCode, scanCode))
         || super.method_25404(keyCode, scanCode, modifiers);
   }
}
