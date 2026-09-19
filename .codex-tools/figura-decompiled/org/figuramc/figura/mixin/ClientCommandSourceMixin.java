package org.figuramc.figura.mixin;

import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_637;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.figuramc.figura.utils.FiguraClientCommandSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({class_637.class})
abstract class ClientCommandSourceMixin implements FiguraClientCommandSource {
   @Shadow
   @Final
   private class_310 field_3725;

   @Override
   public void figura$sendFeedback(class_2561 message) {
      this.field_3725.field_1705.method_1743().method_1812(message);
      this.field_3725.method_44713().method_37015(message);
   }

   @Override
   public void figura$sendError(class_2561 message) {
      this.figura$sendFeedback(class_2561.method_43470("").method_10852(message).method_27692(class_124.field_1061));
   }

   @Override
   public class_310 figura$getClient() {
      return this.field_3725;
   }

   @Override
   public class_746 figura$getPlayer() {
      return this.field_3725.field_1724;
   }

   @Override
   public class_638 figura$getWorld() {
      return this.field_3725.field_1687;
   }
}
