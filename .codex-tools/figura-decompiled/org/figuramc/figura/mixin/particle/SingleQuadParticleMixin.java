package org.figuramc.figura.mixin.particle;

import net.minecraft.class_3940;
import org.figuramc.figura.ducks.SingleQuadParticleAccessor;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({class_3940.class})
public abstract class SingleQuadParticleMixin implements SingleQuadParticleAccessor {
   @Shadow
   protected float field_17867;

   @Intrinsic
   @Override
   public void figura$fixQuadSize() {
      this.field_17867 = 0.2F;
   }
}
