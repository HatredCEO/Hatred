package org.figuramc.figura.mixin.gui;

import net.minecraft.class_124;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_437;
import net.minecraft.class_2558.class_2559;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.utils.TextUtils;
import org.luaj.vm2.LuaValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_437.class})
public class ScreenMixin {
   @Inject(
      at = {@At("HEAD")},
      method = {"handleComponentClicked"},
      cancellable = true
   )
   private void handleComponentClicked(class_2583 style, CallbackInfoReturnable<Boolean> cir) {
      if (style != null) {
         class_2558 event = style.method_10970();
         if (event != null) {
            if (event instanceof TextUtils.FiguraClickEvent figuraEvent) {
               figuraEvent.onClick.run();
               cir.setReturnValue(true);
            } else if (event.method_10845() == class_2559.valueOf("FIGURA_FUNCTION")) {
               cir.setReturnValue(true);
               Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
               if (avatar == null) {
                  return;
               }

               LuaValue value = null;

               try {
                  value = avatar.loadScript("figura_function", event.method_10844());
               } catch (Exception var8) {
                  FiguraMod.sendChatMessage(
                     class_2561.method_43470(var8.getMessage()).method_27696(class_2583.field_24360.method_10977(class_124.field_1061).method_10982(true))
                  );
               }

               if (value != null) {
                  avatar.run(value, avatar.tick);
               }
            }
         }
      }
   }
}
