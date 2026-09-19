package org.figuramc.figura.gui.widgets;

import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.ui.UIHelper;

public class SliderWidget extends ScrollBarWidget {
   public static final class_2960 SLIDER_TEXTURE = new FiguraIdentifier("textures/gui/slider.png");
   protected final int headHeight = 11;
   protected final int headWidth = 11;
   protected final boolean showSteps;
   private int max;
   private double stepSize;
   private double steppedPos;

   public SliderWidget(int x, int y, int width, int height, double initialValue, int maxValue, boolean showSteps) {
      super(x, y, width, height, initialValue);
      this.vertical = false;
      this.showSteps = showSteps;
      this.steppedPos = initialValue;
      this.setMax(maxValue);
   }

   @Override
   public boolean method_25401(double mouseX, double mouseY, double amount, double d) {
      if (!this.method_37303()) {
         return false;
      } else {
         this.scroll(this.stepSize * Math.signum(-amount - d) * (this.method_25368() - 11 + 2.0));
         return true;
      }
   }

   @Override
   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (!this.method_37303()) {
         return false;
      } else if (keyCode > 261 && keyCode < 266) {
         this.scroll(this.stepSize * (keyCode % 2 == 0 ? 1 : -1) * Math.max(modifiers * 10, 1) * (this.method_25368() - 11 + 2.0));
         return true;
      } else {
         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   @Override
   protected void scroll(double amount) {
      super.scroll(amount);
      this.steppedPos = this.getClosestStep();
   }

   private double getClosestStep() {
      double lowest = this.scrollPrecise - this.scrollPrecise % this.stepSize;
      double highest = lowest + this.stepSize;
      double distanceLow = Math.abs(lowest - this.scrollPrecise);
      double distanceHigh = Math.abs(highest - this.scrollPrecise);
      return distanceLow < distanceHigh ? lowest : highest;
   }

   @Override
   public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
      this.field_22762 = this.method_25405(mouseX, mouseY);
      UIHelper.enableBlend();
      int x = this.method_46426();
      int y = this.method_46427();
      int width = this.method_25368();
      gui.method_25302(class_1921::method_62277, SLIDER_TEXTURE, x, y + 3, this.isScrolling ? 10.0F : 0.0F, 0.0F, width, 5, 5, 5, 33, 16);
      if (this.showSteps) {
         for (int i = 0; i < this.max; i++) {
            gui.method_25302(
               class_1921::method_62277,
               SLIDER_TEXTURE,
               (int)Math.floor(x + 3 + this.stepSize * i * (width - 11)),
               y + 3,
               this.isScrolling ? 15.0F : 5.0F,
               0.0F,
               5,
               5,
               5,
               5,
               33,
               16
            );
         }
      }

      this.lerpPos(delta);
      gui.method_25290(
         class_1921::method_62277,
         SLIDER_TEXTURE,
         (int)(x + Math.round(class_3532.method_16436(this.scrollPos, 0.0, width - 11))),
         y,
         this.method_37303() ? (!this.method_25367() && !this.isScrolling ? 11 : 22) : 0.0F,
         5.0F,
         11,
         11,
         33,
         16
      );
   }

   @Override
   public double getScrollProgress() {
      return this.steppedPos;
   }

   @Override
   public void setScrollProgress(double amount, boolean force) {
      this.steppedPos = force ? amount : class_3532.method_15350(amount, 0.0, 1.0);
      super.setScrollProgress(amount, force);
   }

   public int getMax() {
      return this.max;
   }

   public void setMax(int maxValue) {
      this.max = maxValue;
      this.stepSize = 1.0 / (maxValue - 1);
   }

   public int getIntValue() {
      return (int)Math.round(this.getScrollProgress() * (this.getMax() - 1));
   }
}
