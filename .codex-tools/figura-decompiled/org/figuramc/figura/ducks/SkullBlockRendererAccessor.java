package org.figuramc.figura.ducks;

import net.minecraft.class_1297;
import net.minecraft.class_1799;

public abstract class SkullBlockRendererAccessor {
   private static class_1799 stack = null;
   private static class_1297 entity = null;
   private static SkullBlockRendererAccessor.SkullRenderMode renderMode = SkullBlockRendererAccessor.SkullRenderMode.OTHER;

   public static void setItem(class_1799 item) {
      stack = item;
   }

   public static class_1799 getItem() {
      return stack;
   }

   public static void setEntity(class_1297 e) {
      entity = e;
   }

   public static class_1297 getEntity() {
      return entity;
   }

   public static void setRenderMode(SkullBlockRendererAccessor.SkullRenderMode skullRenderMode) {
      renderMode = skullRenderMode;
   }

   public static SkullBlockRendererAccessor.SkullRenderMode getRenderMode() {
      return renderMode;
   }

   public static enum SkullRenderMode {
      HEAD,
      FIRST_PERSON_LEFT_HAND,
      FIRST_PERSON_RIGHT_HAND,
      THIRD_PERSON_LEFT_HAND,
      THIRD_PERSON_RIGHT_HAND,
      BLOCK,
      OTHER;
   }
}
