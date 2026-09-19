package org.figuramc.figura.mixin.render;

import java.util.Map;
import net.minecraft.class_1092;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1092.class})
public interface ModelManagerAccessor {
   @Accessor("VANILLA_ATLASES")
   @Intrinsic
   static Map<class_2960, class_2960> getVanillaAtlases() {
      throw new AssertionError();
   }
}
