package org.figuramc.figura.mixin.input;

import net.minecraft.class_304;
import net.minecraft.class_309;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.lua.api.keybind.FiguraKeybind;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_309.class})
public class KeyboardHandlerMixin {
   @Shadow
   @Final
   private class_310 field_1678;

   @Inject(
      method = {"keyPress"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void keyPress(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
      if (window == this.field_1678.method_22683().method_4490()) {
         if (action == 1 && Configs.PANIC_BUTTON.keyBind.method_1417(key, scancode)) {
            AvatarManager.togglePanic();
            ci.cancel();
         }

         Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
         if (avatar != null && avatar.luaRuntime != null) {
            if (!avatar.keyPressEvent(key, action, modifiers) || !this.field_1678.field_1729.method_1613() && this.field_1678.field_1755 != null) {
               if (avatar.luaRuntime != null
                  && FiguraKeybind.set(avatar.luaRuntime.keybinds.keyBindings, class_3675.method_15985(key, scancode), action != 0, modifiers)) {
                  class_304.method_1424();
                  ci.cancel();
               }
            } else {
               ci.cancel();
            }
         }
      }
   }

   @Inject(
      method = {"charTyped"},
      at = {@At("HEAD")}
   )
   private void charTyped(long window, int codePoint, int modifiers, CallbackInfo ci) {
      Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
      if (avatar != null) {
         avatar.charTypedEvent(Character.toString(codePoint), modifiers, codePoint);
      }
   }
}
