package org.figuramc.figura.gui.widgets;

import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_4185.class_4241;

public class ParentedButton extends Button {
   private final AbstractContainerElement parent;

   public ParentedButton(int x, int y, int width, int height, class_2561 text, AbstractContainerElement parent, class_4241 pressAction) {
      super(x, y, width, height, text, null, pressAction);
      this.parent = parent;
   }

   public ParentedButton(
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
      AbstractContainerElement parent,
      class_4241 pressAction
   ) {
      super(x, y, width, height, u, v, regionSize, texture, textureWidth, textureHeight, tooltip, pressAction);
      this.parent = parent;
   }

   @Override
   public boolean method_25405(double mouseX, double mouseY) {
      return this.parent.isHovered() && super.method_25405(mouseX, mouseY);
   }
}
