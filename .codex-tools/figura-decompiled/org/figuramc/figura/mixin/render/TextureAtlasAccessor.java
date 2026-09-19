package org.figuramc.figura.mixin.render;

import java.util.Map;
import net.minecraft.class_1058;
import net.minecraft.class_1059;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(
   value = {class_1059.class},
   priority = 900
)
public interface TextureAtlasAccessor {
   @Accessor("texturesByName")
   @Intrinsic
   Map<class_2960, class_1058> getTexturesByName();

   @Invoker("getWidth")
   @Intrinsic
   int getWidth();

   @Invoker("getHeight")
   @Intrinsic
   int getHeight();
}
