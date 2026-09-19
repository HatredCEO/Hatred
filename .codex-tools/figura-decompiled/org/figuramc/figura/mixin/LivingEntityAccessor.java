package org.figuramc.figura.mixin;

import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_1309.class})
public interface LivingEntityAccessor {
   @Accessor("jumping")
   @Intrinsic
   boolean isJumping();

   @Invoker("getCurrentSwingDuration")
   @Intrinsic
   int getSwingDuration();

   @Invoker("updateWalkAnimation")
   @Intrinsic
   void invokeUpdateWalkAnimation(float var1);
}
