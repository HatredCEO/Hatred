package org.figuramc.figura.gui.widgets;

import net.minecraft.class_124;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_7919;
import net.minecraft.class_4185.class_4241;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.ui.UIHelper;

public class Button extends class_4185 implements FiguraWidget {
   private static final class_2960 TEXTURE = new FiguraIdentifier("textures/gui/button.png");
   protected Integer u;
   protected Integer v;
   protected final Integer textureWidth;
   protected final Integer textureHeight;
   protected final Integer regionSize;
   protected final class_2960 texture;
   protected class_2561 tooltip;
   protected class_7919 actualTooltip;
   private boolean hasBackground = true;

   public Button(
      int x,
      int y,
      int width,
      int height,
      Integer u,
      Integer v,
      Integer regionSize,
      class_2960 texture,
      Integer textureWidth,
      Integer textureHeight,
      class_2561 text,
      class_2561 tooltip,
      class_4241 pressAction
   ) {
      super(x, y, width, height, text, pressAction, field_40754);
      this.u = u;
      this.v = v;
      this.regionSize = regionSize;
      this.texture = texture;
      this.textureWidth = textureWidth;
      this.textureHeight = textureHeight;
      this.tooltip = tooltip;
   }

   public Button(int x, int y, int width, int height, class_2561 text, class_2561 tooltip, class_4241 pressAction) {
      this(x, y, width, height, null, null, null, null, null, null, text, tooltip, pressAction);
   }

   public Button(
      int x,
      int y,
      int width,
      int height,
      int u,
      int v,
      int regionSize,
      class_2960 texture,
      int textureWidth,
      int textureHeight,
      class_2561 tooltip,
      class_4241 pressAction
   ) {
      this(x, y, width, height, u, v, regionSize, texture, textureWidth, textureHeight, class_2561.method_43473(), tooltip, pressAction);
   }

   public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
      if (this.isVisible()) {
         this.setHovered(this.method_25405(mouseX, mouseY));
         if (this.texture != null) {
            this.renderTexture(gui, delta);
         } else {
            this.renderDefaultTexture(gui, delta);
         }

         this.renderText(gui, delta);
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      return this.method_25367() && this.method_25405(mouseX, mouseY) && super.method_25402(mouseX, mouseY, button);
   }

   public boolean method_25405(double mouseX, double mouseY) {
      boolean over = UIHelper.isMouseOver(this.method_46426(), this.method_46427(), this.method_25368(), this.method_25364(), mouseX, mouseY);
      if (over && this.tooltip != null) {
         UIHelper.setTooltip(this.tooltip);
      }

      return over;
   }

   protected void renderDefaultTexture(class_332 gui, float delta) {
      UIHelper.blitSliced(
         gui,
         this.method_46426(),
         this.method_46427(),
         this.method_25368(),
         this.method_25364(),
         this.getU() * 16.0F,
         this.getV() * 16.0F,
         16,
         16,
         48,
         32,
         TEXTURE
      );
   }

   protected void renderTexture(class_332 gui, float delta) {
      int u = this.u + this.getU() * this.regionSize;
      int v = this.v + this.getV() * this.regionSize;
      UIHelper.enableBlend();
      int size = this.regionSize;
      gui.method_25290(
         class_1921::method_62277,
         this.texture,
         this.method_46426() + this.method_25368() / 2 - size / 2,
         this.method_46427() + this.method_25364() / 2 - size / 2,
         u,
         v,
         size,
         size,
         this.textureWidth,
         this.textureHeight
      );
   }

   protected void renderText(class_332 gui, float delta) {
      UIHelper.renderCenteredScrollingText(
         gui, this.method_25369(), this.method_46426() + 1, this.method_46427(), this.method_25368() - 2, this.method_25364(), this.getTextColor()
      );
   }

   protected void renderVanillaBackground(class_332 gui, int mouseX, int mouseY, float delta) {
      class_2561 message = this.method_25369();
      this.method_25355(class_2561.method_43473());
      super.method_48579(gui, mouseX, mouseY, delta);
      this.method_25355(message);
   }

   protected int getU() {
      if (!this.method_37303()) {
         return 0;
      } else {
         return this.method_25367() ? 2 : 1;
      }
   }

   protected int getV() {
      return this.hasBackground ? 0 : 1;
   }

   protected int getTextColor() {
      return (!this.method_37303() ? class_124.field_1063 : class_124.field_1068).method_532();
   }

   public void setTooltip(class_2561 tooltip) {
      this.tooltip = tooltip;
      this.actualTooltip = class_7919.method_47407(tooltip);
   }

   public class_7919 method_51254() {
      return this.actualTooltip;
   }

   public class_2561 tooltip() {
      return this.tooltip;
   }

   public void shouldHaveBackground(boolean bool) {
      this.hasBackground = bool;
   }

   public void setHovered(boolean hovered) {
      this.field_22762 = hovered;
   }

   public void run() {
      this.method_25354(class_310.method_1551().method_1483());
      this.method_25306();
   }

   @Override
   public boolean isVisible() {
      return this.field_22764;
   }

   @Override
   public void setVisible(boolean visible) {
      this.field_22764 = visible;
   }

   @Override
   public int method_46426() {
      return super.method_46426();
   }

   @Override
   public void method_46421(int x) {
      super.method_46421(x);
   }

   @Override
   public int method_46427() {
      return super.method_46427();
   }

   @Override
   public void method_46419(int y) {
      super.method_46419(y);
   }

   @Override
   public int method_25368() {
      return super.method_25368();
   }

   @Override
   public void method_25358(int width) {
      super.method_25358(width);
   }

   @Override
   public int method_25364() {
      return super.method_25364();
   }

   @Override
   public void method_53533(int height) {
      this.field_22759 = height;
   }

   public boolean method_37303() {
      return this.field_22763;
   }

   public void setActive(boolean active) {
      this.field_22763 = active;
   }
}
