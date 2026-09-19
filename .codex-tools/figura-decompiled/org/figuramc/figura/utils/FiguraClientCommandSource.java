package org.figuramc.figura.utils;

import net.minecraft.class_1297;
import net.minecraft.class_2172;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_746;

public interface FiguraClientCommandSource extends class_2172 {
   void figura$sendFeedback(class_2561 var1);

   void figura$sendError(class_2561 var1);

   class_310 figura$getClient();

   class_746 figura$getPlayer();

   default class_1297 figura$getEntity() {
      return this.figura$getPlayer();
   }

   default class_243 figura$getPosition() {
      return this.figura$getPlayer().method_19538();
   }

   default class_241 figura$getRotation() {
      return this.figura$getPlayer().method_5802();
   }

   class_638 figura$getWorld();

   default Object figura$getMeta(String key) {
      return null;
   }
}
