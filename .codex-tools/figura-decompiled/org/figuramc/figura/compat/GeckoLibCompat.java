package org.figuramc.figura.compat;

import java.util.Map;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_10186.class_10190;
import org.figuramc.figura.compat.wrappers.ClassWrapper;
import org.figuramc.figura.compat.wrappers.FieldWrapper;
import org.figuramc.figura.compat.wrappers.MethodWrapper;

public class GeckoLibCompat {
   private static ClassWrapper GLRenderUtil;
   private static MethodWrapper getGeoModelForArmor;
   private static ClassWrapper GLGeoArmorRenderer;
   private static FieldWrapper renderers;

   public static void init() {
      GLRenderUtil = new ClassWrapper("software.bernie.geckolib.util.RenderUtil");
      getGeoModelForArmor = GLRenderUtil.getMethod("getGeoModelForArmor", class_1799.class, class_1304.class, class_10190.class);
      GLGeoArmorRenderer = new ClassWrapper("software.bernie.geckolib3.renderers.geo.GeoArmorRenderer");
      renderers = GLGeoArmorRenderer.getField("renderers");
   }

   public static boolean armorHasCustomModel(class_1799 stack, class_1304 slot, class_10190 layerType) {
      if (GLRenderUtil.isLoaded) {
         return getGeoModelForArmor.exists() ? getGeoModelForArmor.invoke(null, stack, slot, layerType) != null : false;
      } else if (GLGeoArmorRenderer.isLoaded) {
         if (renderers.exists()) {
            if (renderers.getValue(null) instanceof Map<?, ?> map) {
               return map.containsKey(stack.method_7909().getClass());
            }

            renderers.markErrored();
         }

         return false;
      } else {
         return false;
      }
   }
}
