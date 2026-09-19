package org.figuramc.figura.gui.widgets;

import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4185.class_4241;
import org.figuramc.figura.utils.ui.UIHelper;

public class IconButton extends Button {
   public IconButton(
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
      class_2561 text,
      class_2561 tooltip,
      class_4241 pressAction
   ) {
      super(x, y, width, height, u, v, regionSize, texture, textureWidth, textureHeight, text, tooltip, pressAction);
   }

   @Override
   protected void renderTexture(class_332 gui, float delta) {
      this.renderDefaultTexture(gui, delta);
      UIHelper.enableBlend();
      int size = this.getTextureSize();
      gui.method_25302(
         class_1921::method_62277,
         this.texture,
         this.method_46426() + 2,
         this.method_46427() + (this.method_25364() - size) / 2,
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
      int size = this.getTextureSize();
      UIHelper.renderCenteredScrollingText(
         gui,
         this.method_25369(),
         this.method_46426() + 4 + size,
         this.method_46427(),
         this.method_25368() - 6 - size,
         this.method_25364(),
         this.getTextColor()
      );
   }

   protected int getTextureSize() {
      return Math.min(this.method_25368(), this.method_25364()) - 4;
   }
}
