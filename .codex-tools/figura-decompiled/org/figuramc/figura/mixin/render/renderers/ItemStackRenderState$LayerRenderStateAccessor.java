package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_1087;
import net.minecraft.class_10444.class_10446;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_10446.class})
public interface ItemStackRenderState$LayerRenderStateAccessor {
   @Accessor("model")
   @Intrinsic
   class_1087 getModel();
}
