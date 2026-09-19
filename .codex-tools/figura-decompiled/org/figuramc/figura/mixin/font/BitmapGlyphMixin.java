package org.figuramc.figura.mixin.font;

import net.minecraft.class_386.class_388;
import org.figuramc.figura.ducks.BitmapProviderGlyphAccessor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({class_388.class})
public class BitmapGlyphMixin implements BitmapProviderGlyphAccessor {
   @Final
   @Mutable
   @Shadow
   private int comp_609;

   @Override
   public void figura$setAdvance(int advance) {
      this.comp_609 = advance;
   }
}
