package org.figuramc.figura.mixin;

import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_238.class})
public interface AABBInvoker {
   @Invoker("getDirection")
   @Intrinsic
   static class_2350 getDirection(
      class_238 box,
      class_243 intersectingVector,
      double[] traceDistanceResult,
      @Nullable class_2350 approachDirection,
      double deltaX,
      double deltaY,
      double deltaZ
   ) {
      throw new AssertionError();
   }
}
