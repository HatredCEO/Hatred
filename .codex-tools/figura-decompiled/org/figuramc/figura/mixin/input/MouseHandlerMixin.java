package org.figuramc.figura.mixin.input;

import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_3675.class_307;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.gui.ActionWheel;
import org.figuramc.figura.gui.PopupMenu;
import org.figuramc.figura.lua.api.keybind.FiguraKeybind;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_312.class})
public class MouseHandlerMixin {
   @Shadow
   @Final
   private class_310 field_1779;
   @Shadow
   private double field_1795;
   @Shadow
   private double field_1794;
   @Shadow
   private boolean field_1783;

   @Inject(
      method = {"onPress"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onPress(long window, int button, int action, int modifiers, CallbackInfo ci) {
      if (window == this.field_1779.method_22683().method_4490()) {
         Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
         if (avatar != null && avatar.luaRuntime != null) {
            if (!avatar.mousePressEvent(button, action, modifiers) || !this.field_1783 && this.field_1779.field_1755 != null) {
               boolean pressed = action != 0;
               if (avatar.luaRuntime != null
                  && FiguraKeybind.set(avatar.luaRuntime.keybinds.keyBindings, class_307.field_1672.method_1447(button), pressed, modifiers)) {
                  ci.cancel();
               }

               if (avatar.luaRuntime != null && pressed && avatar.luaRuntime.host.unlockCursor && this.field_1779.field_1755 == null) {
                  ci.cancel();
               }

               if (avatar.luaRuntime != null && pressed && ActionWheel.isEnabled()) {
                  if (button <= 1) {
                     ActionWheel.execute(ActionWheel.getSelected(), button == 0);
                  }

                  ci.cancel();
               }
            } else {
               ci.cancel();
            }
         }
      }
   }

   @Inject(
      method = {"onScroll"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onScroll(long window, double scrollDeltaX, double scrollDeltaY, CallbackInfo ci) {
      Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
      if (avatar == null || !avatar.mouseScrollEvent(scrollDeltaY) || !this.field_1783 && this.field_1779.field_1755 != null) {
         if (ActionWheel.isEnabled()) {
            ActionWheel.scroll(scrollDeltaY);
            ci.cancel();
         } else if (PopupMenu.isEnabled() && PopupMenu.hasEntity()) {
            PopupMenu.scroll(Math.signum(scrollDeltaY));
            ci.cancel();
         }
      } else {
         ci.cancel();
      }
   }

   @Inject(
      method = {"onMove"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onMove(long window, double x, double y, CallbackInfo ci) {
      Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
      if (avatar != null && avatar.mouseMoveEvent(x - this.field_1795, y - this.field_1794) && (this.field_1783 || this.field_1779.field_1755 == null)) {
         this.field_1795 = x;
         this.field_1794 = y;
         ci.cancel();
      }
   }

   @Inject(
      method = {"grabMouse"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void grabMouse(CallbackInfo ci) {
      Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
      if (ActionWheel.isEnabled() || avatar != null && avatar.luaRuntime != null && avatar.luaRuntime.host.unlockCursor) {
         ci.cancel();
      }
   }
}
