package org.figuramc.figura.mixin.sound;

import net.minecraft.class_1140;
import net.minecraft.class_1144;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1144.class})
public interface SoundManagerAccessor {
   @Accessor("soundEngine")
   @Intrinsic
   class_1140 getSoundEngine();
}
