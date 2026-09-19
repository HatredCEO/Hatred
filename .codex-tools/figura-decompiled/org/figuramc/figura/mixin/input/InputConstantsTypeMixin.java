package org.figuramc.figura.mixin.input;

import net.minecraft.class_3675.class_307;
import org.figuramc.figura.lua.docs.FiguraListDocs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_307.class})
public class InputConstantsTypeMixin {
   @Inject(
      at = {@At("HEAD")},
      method = {"addKey"}
   )
   private static void addKey(class_307 type, String translationKey, int keyCode, CallbackInfo ci) {
      FiguraListDocs.KEYBINDS.add(translationKey);
   }
}
