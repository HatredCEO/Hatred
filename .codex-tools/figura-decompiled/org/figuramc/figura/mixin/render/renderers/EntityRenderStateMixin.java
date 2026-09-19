package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_10017;
import org.figuramc.figura.ducks.FiguraEntityRenderStateExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({class_10017.class})
public class EntityRenderStateMixin implements FiguraEntityRenderStateExtension {
   @Unique
   Integer figura$entityId = null;
   @Unique
   float figura$tickDelta = 1.0F;

   @Override
   public Integer figura$getEntityId() {
      return this.figura$entityId;
   }

   @Override
   public void figura$setEntityId(int id) {
      this.figura$entityId = id;
   }

   @Override
   public float figura$getTickDelta() {
      return this.figura$tickDelta;
   }

   @Override
   public void figura$setTickDelta(float tickDelta) {
      this.figura$tickDelta = tickDelta;
   }
}
