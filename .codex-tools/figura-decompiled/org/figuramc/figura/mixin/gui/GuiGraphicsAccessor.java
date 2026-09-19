package org.figuramc.figura.mixin.gui;

import net.minecraft.class_332;
import net.minecraft.class_4597.class_4598;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_332.class})
public interface GuiGraphicsAccessor {
   @Accessor("bufferSource")
   @Intrinsic
   class_4598 getBufferSource();
}
