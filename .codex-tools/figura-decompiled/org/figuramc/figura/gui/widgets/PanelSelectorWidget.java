package org.figuramc.figura.gui.widgets;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.class_124;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_4185.class_4241;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.entries.FiguraScreen;
import org.figuramc.figura.gui.screens.BrowserScreen;
import org.figuramc.figura.gui.screens.ConfigScreen;
import org.figuramc.figura.gui.screens.HelpScreen;
import org.figuramc.figura.gui.screens.PermissionsScreen;
import org.figuramc.figura.gui.screens.ProfileScreen;
import org.figuramc.figura.gui.screens.WardrobeScreen;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.ui.UIHelper;

public class PanelSelectorWidget extends AbstractContainerElement {
   public static final class_2960 BACKGROUND = new FiguraIdentifier("textures/gui/panels_background.png");
   private static final List<Function<class_437, Pair<class_437, PanelSelectorWidget.PanelIcon>>> PANELS = new ArrayList<Function<class_437, Pair<class_437, PanelSelectorWidget.PanelIcon>>>() {
      {
         this.add(s -> Pair.of(new ProfileScreen(s), PanelSelectorWidget.PanelIcon.PROFILE));
         this.add(s -> Pair.of(new BrowserScreen(s), PanelSelectorWidget.PanelIcon.BROWSER));
         this.add(s -> Pair.of(new WardrobeScreen(s), PanelSelectorWidget.PanelIcon.WARDROBE));
         this.add(s -> Pair.of(new PermissionsScreen(s), PanelSelectorWidget.PanelIcon.PERMISSIONS));
         this.add(s -> Pair.of(new ConfigScreen(s), PanelSelectorWidget.PanelIcon.SETTINGS));
         this.add(s -> Pair.of(new HelpScreen(s), PanelSelectorWidget.PanelIcon.HELP));
      }
   };
   private static final List<Integer> PANELS_BLACKLIST = List.of(0, 1);
   private final List<PanelSelectorWidget.PanelButton> buttons = new ArrayList<>();
   private PanelSelectorWidget.PanelButton selected;

   public PanelSelectorWidget(class_437 parentScreen, int x, int y, int width, Class<? extends class_437> selected) {
      super(x, y, width, 28);
      int buttonCount = PANELS.size() - (FiguraMod.debugModeEnabled() ? 0 : PANELS_BLACKLIST.size());
      int buttonWidth = Math.min(Math.max((width - 4) / buttonCount - 4, 24), 96) + 4;
      int spacing = (width - (4 + buttonWidth * buttonCount)) / 2;

      for (int i = 0; i < PANELS.size(); i++) {
         if (FiguraMod.debugModeEnabled() || !PANELS_BLACKLIST.contains(i)) {
            Pair<class_437, PanelSelectorWidget.PanelIcon> panel = PANELS.get(i).apply(parentScreen);
            class_437 s = (class_437)panel.getFirst();
            PanelSelectorWidget.PanelIcon icon = (PanelSelectorWidget.PanelIcon)panel.getSecond();
            int buttonX = 4 + buttonWidth * this.buttons.size() + spacing;
            this.createPanelButton(s, icon, s.getClass() == selected, buttonX, buttonWidth - 4);
         }
      }

      if (FiguraMod.debugModeEnabled()) {
         for (int ix : PANELS_BLACKLIST) {
            PanelSelectorWidget.PanelButton button = this.buttons.get(ix);
            button.method_25355(button.method_25369().method_27661().method_27692(class_124.field_1061));
         }
      }
   }

   public static void initEntryPoints(Set<FiguraScreen> set) {
      for (FiguraScreen figuraScreen : set) {
         PanelSelectorWidget.PanelIcon icon = figuraScreen.getPanelIcon();
         PANELS.add(s -> Pair.of(figuraScreen.getScreen(s), icon == null ? PanelSelectorWidget.PanelIcon.OTHER : icon));
      }
   }

   private void createPanelButton(class_437 panel, PanelSelectorWidget.PanelIcon icon, boolean toggled, int x, int width) {
      PanelSelectorWidget.PanelButton button = new PanelSelectorWidget.PanelButton(
         x, this.method_46427(), width, this.method_25364() - 4, panel.method_25440(), icon, this, bx -> class_310.method_1551().method_1507(panel)
      );
      button.shouldHaveBackground(false);
      if (toggled) {
         this.selected = button;
      }

      this.buttons.add(button);
      this.children.add(button);
   }

   @Override
   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      UIHelper.blitSliced(
         gui, this.method_46426(), this.method_46427(), this.selected.method_46426() - this.method_46426(), this.method_25364() - 4, BACKGROUND
      );
      UIHelper.blitSliced(
         gui,
         this.selected.method_46426() + this.selected.method_25368(),
         this.method_46427(),
         this.method_25368() - this.selected.method_46426() - this.selected.method_25368(),
         this.method_25364() - 4,
         BACKGROUND
      );
      super.method_25394(gui, mouseX, mouseY, delta);
   }

   public boolean cycleTab(int keyCode) {
      if (class_437.method_25441()) {
         int i = this.getNextPanel(keyCode);
         if (i >= 0 && i < this.buttons.size()) {
            PanelSelectorWidget.PanelButton button = this.buttons.get(i);
            button.run();
            return true;
         }
      }

      return false;
   }

   private int getNextPanel(int keyCode) {
      if (keyCode >= 49 && keyCode <= 57) {
         return keyCode - 49;
      } else if (keyCode == 258) {
         int index = this.buttons.indexOf(this.selected);
         int i = class_437.method_25442() ? index - 1 : index + 1;
         return Math.floorMod(i, this.buttons.size());
      } else {
         return -1;
      }
   }

   private static class PanelButton extends IconButton {
      public static final class_2960 TEXTURE = new FiguraIdentifier("textures/gui/panels_button.png");
      public static final class_2960 ICONS = new FiguraIdentifier("textures/gui/panels.png");
      private final PanelSelectorWidget parent;

      public PanelButton(
         int x, int y, int width, int height, class_2561 text, PanelSelectorWidget.PanelIcon icon, PanelSelectorWidget parent, class_4241 pressAction
      ) {
         super(x, y, width, height, 20 * icon.uv, 0, 20, ICONS, 140, 20, text, null, pressAction);
         this.parent = parent;
      }

      @Override
      public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
         super.method_48579(gui, mouseX, mouseY, delta);
         boolean iconOnly = this.iconsOnly();
         if (iconOnly && this.method_25405(mouseX, mouseY)) {
            UIHelper.setTooltip(this.method_25369());
         }
      }

      @Override
      protected void renderTexture(class_332 gui, float delta) {
         UIHelper.blitSliced(
            gui,
            this.method_46426(),
            this.method_46427(),
            this.method_25368(),
            this.method_25364(),
            this.isSelected() ? 24.0F : 0.0F,
            this.method_25367() ? 24.0F : 0.0F,
            24,
            24,
            48,
            48,
            TEXTURE
         );
         UIHelper.enableBlend();
         int size = this.getTextureSize();
         gui.method_25302(
            class_1921::method_62277,
            this.texture,
            this.method_46426() + (this.iconsOnly() ? (this.method_25368() - size) / 2 : 2),
            this.method_46427() + (this.method_25364() - size) / 2 + (!this.isSelected() ? 2 : 0),
            this.u.intValue(),
            this.v.intValue(),
            size,
            size,
            this.regionSize,
            this.regionSize,
            this.textureWidth,
            this.textureHeight
         );
      }

      @Override
      protected void renderText(class_332 gui, float delta) {
         if (!this.iconsOnly()) {
            int size = this.getTextureSize();
            int offset = !this.isSelected() ? 3 : 0;
            class_2561 message = (class_2561)(this.isSelected() ? this.method_25369().method_27661().method_27692(class_124.field_1073) : this.method_25369());
            UIHelper.renderCenteredScrollingText(
               gui,
               message,
               this.method_46426() + 4 + size,
               this.method_46427() + offset,
               this.method_25368() - 6 - size,
               this.method_25364(),
               this.getTextColor()
            );
         }
      }

      private boolean iconsOnly() {
         return this.method_25368() < 72;
      }

      private boolean isSelected() {
         return this.parent.selected == this;
      }
   }

   public static enum PanelIcon {
      PROFILE(0),
      BROWSER(1),
      WARDROBE(2),
      PERMISSIONS(3),
      SETTINGS(4),
      HELP(5),
      OTHER(6);

      public final int uv;

      private PanelIcon(int uv) {
         this.uv = uv;
      }
   }
}
