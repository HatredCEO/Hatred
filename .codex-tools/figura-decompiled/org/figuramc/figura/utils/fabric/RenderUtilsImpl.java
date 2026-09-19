package org.figuramc.figura.utils.fabric;

import net.minecraft.class_10034;
import net.minecraft.class_2960;
import net.minecraft.class_979;
import org.figuramc.figura.mixin.fabric.ElytraLayerAccessor;

public class RenderUtilsImpl {
   public static class_2960 getPlayerSkinTexture(class_979<?, ?> wingsLayer, class_10034 humanoidRenderState) {
      return ElytraLayerAccessor.invoke$getPlayerElytraTexture(humanoidRenderState);
   }
}
