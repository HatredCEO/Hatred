package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_10444;
import net.minecraft.class_1087;
import net.minecraft.class_1799;
import net.minecraft.class_811;
import net.minecraft.class_10444.class_10446;
import org.figuramc.figura.ducks.FiguraItemStackRenderStateExtension;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({class_10444.class})
public class ItemStackRenderStateMixin implements FiguraItemStackRenderStateExtension {
   @Shadow
   boolean field_55338;
   @Shadow
   class_811 field_55337;
   @Shadow
   private class_10446[] field_55340;
   @Unique
   class_1799 figura$itemStack;

   @Override
   public void figura$setItemStack(@Nullable class_1799 itemStack) {
      this.figura$itemStack = itemStack;
   }

   @Override
   public class_1799 figura$getItemStack() {
      return this.figura$itemStack;
   }

   @Override
   public boolean figura$isLeftHanded() {
      return this.field_55338;
   }

   @Override
   public class_811 figura$getDisplayContext() {
      return this.field_55337;
   }

   @Override
   public class_1087 figura$getModel() {
      for (class_10446 layerRenderState : this.field_55340) {
         if (((ItemStackRenderState$LayerRenderStateAccessor)layerRenderState).getModel() != null) {
            return ((ItemStackRenderState$LayerRenderStateAccessor)layerRenderState).getModel();
         }
      }

      return null;
   }
}
