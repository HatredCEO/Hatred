package org.figuramc.figura.mixin.gui;

import net.minecraft.class_303.class_7590;
import org.figuramc.figura.ducks.GuiMessageAccessor;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({class_7590.class})
public class GuiMessageLineMixin implements GuiMessageAccessor {
   @Unique
   private int color = 0;

   @Intrinsic
   @Override
   public void figura$setColor(int color) {
      this.color = color;
   }

   @Intrinsic
   @Override
   public int figura$getColor() {
      return this.color;
   }
}
