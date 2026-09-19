package org.figuramc.figura.mixin;

import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_1657.class})
public interface PlayerAccessor {
   @Invoker("getPermissionLevel")
   @Intrinsic
   int getPermissionLevel();
}
