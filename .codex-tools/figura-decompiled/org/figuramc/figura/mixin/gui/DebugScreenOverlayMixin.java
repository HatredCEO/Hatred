package org.figuramc.figura.mixin.gui;

import java.util.List;
import net.minecraft.class_124;
import net.minecraft.class_340;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.backend2.NetworkStuff;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_340.class})
public class DebugScreenOverlayMixin {
   @Inject(
      at = {@At("RETURN")},
      method = {"getSystemInformation"}
   )
   protected void getSystemInformation(CallbackInfoReturnable<List<String>> cir) {
      if (!AvatarManager.panic) {
         List<String> lines = (List<String>)cir.getReturnValue();
         int i = 0;

         while (i < lines.size() && !lines.get(i).equals("")) {
            i++;
         }

         lines.add(++i, class_124.field_1075 + "[Figura]" + class_124.field_1070);
         lines.add(++i, "Version: " + FiguraMod.VERSION);
         Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
         if (avatar != null && avatar.nbt != null) {
            lines.add(++i, String.format("Model Complexity: %d", avatar.complexity.pre));
            lines.add(++i, String.format("Animations Complexity: %d", avatar.animationComplexity));
            if (avatar.luaRuntime != null || avatar.scriptError) {
               String color = (avatar.scriptError ? class_124.field_1061 : "").toString();
               lines.add(++i, color + String.format("Animations instructions: %d", avatar.animation.pre));
               lines.add(
                  ++i,
                  color
                     + String.format("Init instructions: %d (W: %d E: %d)", avatar.init.getTotal(), avatar.init.pre, avatar.init.post)
                     + class_124.field_1070
               );
               lines.add(
                  ++i,
                  color
                     + String.format(
                        "Tick instructions: %d (W: %d E: %d)", avatar.tick.getTotal() + avatar.worldTick.getTotal(), avatar.worldTick.pre, avatar.tick.pre
                     )
                     + class_124.field_1070
               );
               lines.add(
                  ++i,
                  color
                     + String.format("Render instructions: %d (E: %d PE: %d)", avatar.render.getTotal(), avatar.render.pre, avatar.render.post)
                     + class_124.field_1070
               );
               lines.add(
                  ++i,
                  color
                     + String.format(
                        "World Render instructions: %d (W: %d PW: %d)", avatar.worldRender.getTotal(), avatar.worldRender.pre, avatar.worldRender.post
                     )
                     + class_124.field_1070
               );
            }
         }

         lines.add(++i, String.format("Pings per second: ↑%d, ↓%d", NetworkStuff.pingsSent, NetworkStuff.pingsReceived));
         lines.add(++i, "");
      }
   }
}
