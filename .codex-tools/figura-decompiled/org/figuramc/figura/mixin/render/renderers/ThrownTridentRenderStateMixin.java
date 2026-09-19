package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_10073;
import org.figuramc.figura.ducks.FiguraProjectileRenderStateExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({class_10073.class})
public class ThrownTridentRenderStateMixin implements FiguraProjectileRenderStateExtension {
   @Unique
   float figura$delta;

   @Override
   public float figura$getTickDelta() {
      return this.figura$delta;
   }

   @Override
   public void figura$setTickDelta(float tickDelta) {
      this.figura$delta = tickDelta;
   }
}
