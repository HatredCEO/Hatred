package org.figuramc.figura.gui.screens;

import net.minecraft.class_1109;
import net.minecraft.class_2398;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.gui.widgets.IconButton;
import org.figuramc.figura.gui.widgets.Label;
import org.figuramc.figura.gui.widgets.ParticleWidget;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.figuramc.figura.utils.TextUtils;
import org.figuramc.figura.utils.ui.UIHelper;

public class HelpScreen extends AbstractPanelScreen {
   public static final class_2960 ICONS = new FiguraIdentifier("textures/gui/help_icons.png");
   public static final String LUA_VERSION = "5.2 - Figura";
   private IconButton kofi;

   public HelpScreen(class_437 parentScreen) {
      super(parentScreen, FiguraText.of("gui.panels.title.help"));
   }

   @Override
   protected void method_25426() {
      super.method_25426();
      int lineHeight = 9;
      int middle = this.field_22789 / 2;
      int labelWidth = Math.min(this.field_22789 - 8, 420);
      int y = 28;
      class_2583 color = FiguraMod.getAccentColor();
      this.method_37063(new HelpScreen.Title(FiguraText.of("gui.help.docs").method_27696(color), middle, y, labelWidth));
      IconButton docs;
      int var7;
      this.method_37063(
         docs = new IconButton(
            middle - 60,
            var7 = y + lineHeight + 4,
            120,
            24,
            20,
            0,
            20,
            ICONS,
            60,
            40,
            FiguraText.of("gui.help.ingame_docs"),
            null,
            button -> this.field_22787.method_1507(new DocsScreen(this))
         )
      );
      docs.setActive(false);
      int var10003 = middle - 60;
      y = var7 + 28;
      this.method_37063(
         new IconButton(
            var10003,
            y,
            120,
            24,
            0,
            0,
            20,
            ICONS,
            60,
            40,
            FiguraText.of("gui.help.lua_manual"),
            null,
            bx -> UIHelper.openURL(FiguraMod.Links.LuaManual.url).run()
         )
      );
      var10003 = middle - 60;
      y += 28;
      this.method_37063(
         new IconButton(
            var10003,
            y,
            120,
            24,
            40,
            0,
            20,
            ICONS,
            60,
            40,
            FiguraText.of("gui.help.external_wiki"),
            null,
            bx -> UIHelper.openURL(FiguraMod.Links.Wiki.url).run()
         )
      );
      class_5250 var16 = FiguraText.of("gui.help.links").method_27696(color);
      y += 28;
      this.method_37063(new HelpScreen.Title(var16, middle, y, labelWidth));
      int var11;
      this.method_37063(
         new IconButton(
            middle - 124,
            var11 = y + lineHeight + 4,
            80,
            24,
            0,
            20,
            20,
            ICONS,
            60,
            40,
            class_2561.method_43470("Discord"),
            null,
            bx -> UIHelper.openURL(FiguraMod.Links.Discord.url).run()
         )
      );
      this.method_37063(
         new IconButton(
            middle - 40,
            var11,
            80,
            24,
            20,
            20,
            20,
            ICONS,
            60,
            40,
            class_2561.method_43470("GitHub"),
            null,
            bx -> UIHelper.openURL(FiguraMod.Links.Github.url).run()
         ) {
            @Override
            public boolean method_25402(double mouseX, double mouseY, int button) {
               if (Configs.EASTER_EGGS.value && this.method_25367() && this.method_25405(mouseX, mouseY) && button == 1) {
                  int dim = this.getTextureSize();
                  int x = (int)(Math.random() * dim) + this.method_46426() + 2;
                  int yx = (int)(Math.random() * dim) + this.method_46427() + 2;
                  HelpScreen.this.method_37060(new ParticleWidget(x, yx, class_2398.field_11201));
                  boolean purr = Math.random() < 0.95;
                  HelpScreen.this.field_22787.method_1483().method_4873(class_1109.method_4758(purr ? class_3417.field_14741 : class_3417.field_15051, 1.0F));
                  return false;
               } else {
                  return super.method_25402(mouseX, mouseY, button);
               }
            }
         }
      );
      this.method_37063(
         this.kofi = new IconButton(
            middle + 44,
            var11,
            80,
            24,
            40,
            20,
            20,
            ICONS,
            60,
            40,
            class_2561.method_43470("Ko-fi"),
            null,
            b -> UIHelper.openURL(FiguraMod.Links.Kofi.url).run()
         )
      );
      class_5250 var17 = FiguraText.of("gui.help.about").method_27696(color);
      y = var11 + 28;
      this.method_37063(new HelpScreen.Title(var17, middle, y, labelWidth));
      int var13;
      this.method_37063(
         new Label(
            FiguraText.of("gui.help.lua_version", class_2561.method_43470("5.2 - Figura").method_27696(color)),
            middle,
            var13 = y + lineHeight + 4,
            TextUtils.Alignment.CENTER
         )
      );
      this.method_37063(
         new Label(
            FiguraText.of("gui.help.figura_version", class_2561.method_43470(FiguraMod.VERSION.toString()).method_27696(color)),
            middle,
            y = var13 + lineHeight + 4,
            TextUtils.Alignment.CENTER
         )
      );
      this.method_37063(new Button(middle - 60, this.field_22790 - 24, 120, 20, FiguraText.of("gui.done"), null, bx -> this.method_25419()));
   }

   @Override
   public void method_25393() {
      super.method_25393();
      if (FiguraMod.ticks % 5 == 0 && this.kofi.method_25367()) {
         int x = (int)(Math.random() * this.kofi.method_25368()) + this.kofi.method_46426();
         int y = (int)(Math.random() * this.kofi.method_25364()) + this.kofi.method_46427();
         this.method_37060(new ParticleWidget(x, y, class_2398.field_11211));
      }
   }

   private static class Title extends Label {
      private final int width;

      public Title(Object text, int x, int y, int width) {
         super(text, x, y, TextUtils.Alignment.CENTER);
         this.width = width;
      }

      @Override
      public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
         int x = this.getRawX();
         int y = this.getRawY();
         int y0 = y + this.method_25364() / 2;
         int y1 = y0 + 1;
         int x0 = x - this.width / 2;
         int x1 = x - this.method_25368() / 2 - 4;
         gui.method_25294(x0, y0, x1, y1, -1);
         x0 = x + this.method_25368() / 2 + 4;
         x1 = x + this.width / 2;
         gui.method_25294(x0, y0, x1, y1, -1);
         super.method_25394(gui, mouseX, mouseY, delta);
      }
   }
}
