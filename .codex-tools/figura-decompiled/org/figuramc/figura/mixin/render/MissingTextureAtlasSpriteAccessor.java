package org.figuramc.figura.mixin.render;

import net.minecraft.class_1011;
import net.minecraft.class_1047;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_1047.class})
public interface MissingTextureAtlasSpriteAccessor {
   @Invoker("generateMissingImage")
   @Intrinsic
   static class_1011 generateImage(int width, int height) {
      throw new AssertionError();
   }
}
