package org.figuramc.figura.ducks;

import net.minecraft.class_1087;
import net.minecraft.class_1799;
import net.minecraft.class_811;
import org.jetbrains.annotations.Nullable;

public interface FiguraItemStackRenderStateExtension {
   void figura$setItemStack(@Nullable class_1799 var1);

   class_1799 figura$getItemStack();

   boolean figura$isLeftHanded();

   class_811 figura$getDisplayContext();

   class_1087 figura$getModel();
}
