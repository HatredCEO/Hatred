package org.figuramc.figura.gui;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_368;
import net.minecraft.class_374;
import net.minecraft.class_5481;
import net.minecraft.class_368.class_369;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.ui.UIHelper;
import org.jetbrains.annotations.NotNull;

public class FiguraToast implements class_368 {
   private final FiguraToast.ToastType type;
   private class_2561 title;
   private class_2561 message;
   private boolean update;
   private long startTime;
   private class_369 visibility;

   public FiguraToast(class_2561 title, class_2561 message, FiguraToast.ToastType type) {
      this.type = type;
      this.update(title, message, false);
   }

   public void update(class_2561 title, class_2561 message, boolean update) {
      this.title = class_2561.method_43473().method_10862(this.type.style).method_10852(title);
      this.message = message;
      this.update = update;
   }

   public void method_1986(class_332 gui, class_327 font, long startTime) {
      int titleTime = Math.round(Configs.TOAST_TITLE_TIME.value * 1000.0F);
      long timeDiff = startTime - this.startTime;
      UIHelper.enableBlend();
      int frame = Configs.REDUCED_MOTION.value ? 0 : (int)(FiguraMod.ticks / 5.0F % this.type.frames);
      gui.method_25290(
         class_1921::method_62277,
         this.type.texture,
         0,
         0,
         0.0F,
         frame * this.method_29050(),
         this.method_29049(),
         this.method_29050(),
         this.method_29049(),
         this.method_29050() * this.type.frames
      );
      if (this.message.getString().isBlank()) {
         this.renderText(this.title, font, gui, 255);
      } else if (this.title.getString().isBlank()) {
         this.renderText(this.message, font, gui, 255);
      } else {
         List<class_5481> a = font.method_1728(this.title, this.method_29049() - this.type.spacing - 1);
         List<class_5481> b = font.method_1728(this.message, this.method_29049() - this.type.spacing - 1);
         if (a.size() == 1 && b.size() == 1) {
            int y = Math.round(this.method_29050() / 2.0F - 9.0F - 1.0F);
            gui.method_27535(font, this.title, this.type.spacing, y, 16777215);
            gui.method_27535(font, this.message, this.type.spacing, y * 2 + 4, 16777215);
         } else if (timeDiff < titleTime) {
            this.renderText(this.title, font, gui, Math.round(Math.min(Math.max((float)(titleTime - timeDiff) / 300.0F, 0.0F), 1.0F) * 255.0F));
         } else {
            this.renderText(this.message, font, gui, Math.round(Math.min(Math.max((float)(timeDiff - titleTime) / 300.0F, 0.0F), 1.0F) * 255.0F));
         }
      }
   }

   @NotNull
   public class_369 method_61988() {
      return this.visibility;
   }

   public void method_61989(class_374 toastManager, long startTime) {
      int time = Math.round(Configs.TOAST_TIME.value * 1000.0F);
      if (this.update) {
         if (startTime - this.startTime < time) {
            class_369.field_2210.method_1988(class_310.method_1551().method_1483());
         }

         this.startTime = startTime;
         this.update = false;
      }

      long timeDiff = startTime - this.startTime;
      this.visibility = timeDiff < time ? class_369.field_2210 : class_369.field_2209;
   }

   public void renderText(class_2561 text, class_327 font, class_332 gui, int alpha) {
      List<class_5481> list = font.method_1728(text, this.method_29049() - this.type.spacing - 1);
      if (list.size() == 1) {
         gui.method_27535(font, text, this.type.spacing, Math.round(this.method_29050() / 2.0F - 9.0F / 2.0F), 16777215 + (alpha << 24));
      } else {
         int y = Math.round(this.method_29050() / 2.0F - 9.0F - 1.0F);

         for (int i = 0; i < list.size(); i++) {
            gui.method_35720(font, list.get(i), this.type.spacing, y * (i + 1) + 4 * i, 16777215 + (alpha << 24));
         }
      }
   }

   public Object method_1987() {
      return this.type;
   }

   public int method_29049() {
      return this.type.width;
   }

   public int method_29050() {
      return 32;
   }

   public static void sendToast(Object title) {
      sendToast(title, class_2561.method_43473());
   }

   public static void sendToast(Object title, FiguraToast.ToastType type) {
      sendToast(title, class_2561.method_43473(), type);
   }

   public static void sendToast(Object title, Object message) {
      sendToast(title, message, FiguraToast.ToastType.DEFAULT);
   }

   public static void sendToast(Object title, Object message, FiguraToast.ToastType type) {
      class_2561 text = (class_2561)(title instanceof class_2561 t ? t : class_2561.method_43471(title.toString()));
      class_2561 text2 = (class_2561)(message instanceof class_2561 m ? m : class_2561.method_43471(message.toString()));
      if (type == FiguraToast.ToastType.DEFAULT && Configs.EASTER_EGGS.value) {
         Calendar calendar = FiguraMod.CALENDAR;
         calendar.setTime(new Date());
         if (calendar.get(5) == 1 && calendar.get(2) == 3 || Math.random() < 1.0E-4) {
            type = FiguraToast.ToastType.CHEESE;
         }
      }

      class_374 toasts = class_310.method_1551().method_1566();
      FiguraToast toast = (FiguraToast)toasts.method_1997(FiguraToast.class, type);
      FiguraMod.debug("Sent toast: \"{}\", \"{}\" of type: \"{}\"", text.getString(), text2.getString(), type.name());
      if (toast != null) {
         toast.update(text, text2, true);
      } else {
         toasts.method_1999(new FiguraToast(text, text2, type));
      }
   }

   public static enum ToastType {
      DEFAULT(new FiguraIdentifier("textures/gui/toast/default.png"), 4, 160, 31, 5636095),
      WARNING(new FiguraIdentifier("textures/gui/toast/warning.png"), 4, 160, 31, 16776960),
      ERROR(new FiguraIdentifier("textures/gui/toast/error.png"), 4, 160, 31, 16711680),
      CHEESE(new FiguraIdentifier("textures/gui/toast/cheese.png"), 1, 160, 31, ColorUtils.Colors.CHEESE.hex);

      private final class_2960 texture;
      private final int frames;
      private final class_2583 style;
      private final int width;
      private final int spacing;

      private ToastType(class_2960 texture, int frames, int width, int spacing, int color) {
         this.texture = texture;
         this.frames = frames;
         this.width = width;
         this.spacing = spacing;
         this.style = class_2583.field_24360.method_36139(color);
      }
   }
}
