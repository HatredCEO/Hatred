package org.figuramc.figura.gui.widgets;

import java.util.List;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_364;
import net.minecraft.class_4587;
import net.minecraft.class_6379;
import net.minecraft.class_6381;
import net.minecraft.class_6382;
import net.minecraft.class_6379.class_6380;
import org.figuramc.figura.utils.MathUtils;
import org.figuramc.figura.utils.TextUtils;
import org.figuramc.figura.utils.ui.UIHelper;

public class Label implements FiguraWidget, class_364, class_6379 {
   private final class_327 font;
   private class_2561 rawText;
   private List<class_2561> formattedText;
   public TextUtils.Alignment alignment;
   public Integer outlineColor;
   public Integer backgroundColor;
   private Integer alpha;
   private int alphaPrecise = 255;
   public int maxWidth;
   public boolean wrap;
   private class_2583 hovered;
   private int x;
   private int y;
   private int width;
   private int height;
   private float scale;
   private boolean visible = true;
   public boolean centerVertically;

   public Label(Object text, int x, int y, float scale, int maxWidth, boolean wrap, TextUtils.Alignment alignment, Integer outlineColor) {
      this.font = class_310.method_1551().field_1772;
      this.rawText = (class_2561)(text instanceof class_2561 c ? c : class_2561.method_43470(String.valueOf(text)));
      this.x = x;
      this.y = y;
      this.scale = scale;
      this.maxWidth = maxWidth;
      this.wrap = wrap;
      this.alignment = alignment;
      this.outlineColor = outlineColor;
      this.updateText();
   }

   public Label(Object text, int x, int y, int outlineColor) {
      this(text, x, y, 1.0F, -1, false, TextUtils.Alignment.LEFT, outlineColor);
   }

   public Label(Object text, int x, int y, TextUtils.Alignment alignment) {
      this(text, x, y, 1.0F, -1, false, alignment, null);
   }

   public Label(Object text, int x, int y, TextUtils.Alignment alignment, int outlineColor) {
      this(text, x, y, 1.0F, -1, false, alignment, outlineColor);
   }

   public Label(Object text, int x, int y, int maxWidth, boolean wrap, TextUtils.Alignment alignment) {
      this(text, x, y, 1.0F, maxWidth, wrap, alignment, null);
   }

   public void method_25394(class_332 gui, int mouseX, int mouseY, float delta) {
      this.hovered = null;
      if (this.isVisible()) {
         this.renderBackground(gui);
         this.renderText(gui, mouseX, mouseY, delta);
      }
   }

   private void renderBackground(class_332 gui) {
      if (this.backgroundColor != null) {
         int x = this.method_46426();
         int y = this.method_46427();
         gui.method_25294(x, y, x + this.width, y + this.height, this.backgroundColor);
      }
   }

   private void renderText(class_332 gui, int mouseX, int mouseY, float delta) {
      class_4587 pose = gui.method_51448();
      pose.method_22903();
      pose.method_46416(this.x, this.method_46427(), 0.0F);
      pose.method_22905(this.scale, this.scale, this.scale);
      if (this.alpha != null) {
         float lerpDelta = MathUtils.magicDelta(0.6F, delta);
         this.alphaPrecise = (int)class_3532.method_16439(lerpDelta, this.alphaPrecise, this.method_25405(mouseX, mouseY) ? 255.0F : this.alpha.intValue());
      }

      int y = 0;
      int height = 9;

      for (class_2561 text : this.formattedText) {
         int x = -this.alignment.apply(this.font, text);
         int width = this.font.method_27525(text);
         if (mouseX >= this.x + x * this.scale
            && mouseX < this.x + (x + width) * this.scale
            && mouseY >= this.y + y * this.scale
            && mouseY < this.y + (y + height) * this.scale) {
            int pos = (int)((mouseX - this.x - x * this.scale) / this.scale);
            this.hovered = this.font.method_27527().method_27489(text, pos);
            class_2558 event = this.hovered != null ? this.hovered.method_10970() : null;
            if (event != null) {
               text = TextUtils.replaceStyle(text, class_2583.field_24360.method_30938(true), style -> event.equals(style.method_10970()));
            }

            UIHelper.setTooltip(this.hovered);
         }

         if (this.outlineColor != null) {
            UIHelper.renderOutlineText(gui, this.font, text, x, y, 16777215, this.outlineColor);
         } else {
            gui.method_27535(this.font, text, x, y, 16777215 + (this.alphaPrecise << 24));
         }

         y += height;
      }

      pose.method_22909();
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (this.hovered != null && class_310.method_1551().field_1755 != null) {
         class_310.method_1551().field_1755.method_25430(this.hovered);
         return true;
      } else {
         return super.method_25402(mouseX, mouseY, button);
      }
   }

   public boolean method_25405(double mouseX, double mouseY) {
      if (!this.isVisible()) {
         return false;
      } else {
         int x = this.method_46426();
         int y = this.method_46427();
         return mouseX >= x && mouseX < x + this.width && mouseY >= y && mouseY < y + this.height ? true : super.method_25405(mouseX, mouseY);
      }
   }

   public void method_25365(boolean focused) {
   }

   public boolean method_25370() {
      return false;
   }

   @Override
   public boolean isVisible() {
      return this.visible;
   }

   @Override
   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   public class_6380 method_37018() {
      return class_6380.field_33785;
   }

   public void method_37020(class_6382 builder) {
      builder.method_37034(class_6381.field_33789, this.rawText);
   }

   @Override
   public int method_25368() {
      return this.width;
   }

   @Override
   public int method_25364() {
      return this.height;
   }

   public void setScale(float scale) {
      this.scale = scale;
      this.updateText();
   }

   public void setText(class_2561 text) {
      this.rawText = text;
      this.updateText();
   }

   private void updateText() {
      this.formattedText = TextUtils.formatInBounds(this.rawText, this.font, (int)(this.maxWidth / this.scale), this.wrap);
      this.width = (int)(TextUtils.getWidth(this.formattedText, this.font) * this.scale);
      this.height = (int)(9 * this.formattedText.size() * this.scale);
   }

   @Override
   public int method_46426() {
      int x = this.x;
      if (this.alignment == TextUtils.Alignment.RIGHT) {
         x -= this.width;
      } else if (this.alignment == TextUtils.Alignment.CENTER) {
         x -= this.width / 2;
      }

      return x;
   }

   public int getRawX() {
      return this.x;
   }

   @Override
   public void method_46421(int x) {
      this.x = x;
   }

   @Override
   public int method_46427() {
      int y = this.y;
      if (this.centerVertically) {
         y -= this.height / 2;
      }

      return y;
   }

   public int getRawY() {
      return this.y;
   }

   @Override
   public void method_46419(int y) {
      this.y = y;
   }

   @Override
   public void method_25358(int width) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void method_53533(int height) {
      throw new UnsupportedOperationException();
   }

   public void setAlpha(int alpha) {
      this.alpha = this.alphaPrecise = alpha;
   }
}
