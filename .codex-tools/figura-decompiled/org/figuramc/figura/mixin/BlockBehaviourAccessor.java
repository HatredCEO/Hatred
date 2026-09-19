package org.figuramc.figura.mixin;

import net.minecraft.class_4970;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_4970.class})
public interface BlockBehaviourAccessor {
   @Accessor("hasCollision")
   @Intrinsic
   boolean hasCollision();
}
