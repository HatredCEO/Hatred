package org.figuramc.figura.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.font.Emojis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {class_1799.class},
   priority = 999
)
public class ItemStackMixin {
   @ModifyReturnValue(
      method = {"getHoverName"},
      at = {@At("RETURN")}
   )
   private class_2561 getHoverName(class_2561 original) {
      return (class_2561)(Configs.EMOJIS.value > 0 ? Emojis.applyEmojis(original) : original);
   }
}
