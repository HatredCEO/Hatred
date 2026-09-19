package org.figuramc.figura.mixin.gui;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_4008;
import net.minecraft.class_5819;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Badges;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.ui.UIHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_4008.class})
public class SplashManagerMixin {
   @Shadow
   @Final
   private static class_5819 field_17905;
   @Shadow
   @Final
   private List<String> field_17906;
   @Unique
   private static final List<class_2561> FIGURA_SPLASHES = List.of(
      class_2561.method_43470("Also try ears ")
         .method_10852(
            class_2561.method_43470("\ud83d\udc3e").method_27696(class_2583.field_24360.method_27704(UIHelper.SPECIAL_FONT).method_10977(class_124.field_1068))
         )
         .method_27693("!")
   );

   @Inject(
      at = {@At("RETURN")},
      method = {"getSplash"}
   )
   private void init(CallbackInfoReturnable<String> cir) {
      FiguraMod.splashText = null;
      if (Configs.EASTER_EGGS.value) {
         Calendar calendar = FiguraMod.CALENDAR;
         calendar.setTime(new Date());
         String who = null;
         int day = calendar.get(5);
         switch (calendar.get(2)) {
            case 2:
               if (day == 24) {
                  who = "Figura";
               }
               break;
            case 6:
               if (day == 4) {
                  who = "Skylar";
               }
         }

         if (who != null) {
            FiguraMod.splashText = class_2561.method_43470("Happy birthday " + who + " ")
               .method_10852(
                  Badges.System.DEFAULT
                     .badge
                     .method_27661()
                     .method_27696(class_2583.field_24360.method_27704(Badges.FONT).method_36139(ColorUtils.Colors.DEFAULT.hex))
               )
               .method_27693("!");
         } else {
            int size = this.field_17906.size();
            int random = field_17905.method_43048(size + FIGURA_SPLASHES.size());
            if (random >= size) {
               FiguraMod.splashText = FIGURA_SPLASHES.get(random - size);
            }
         }
      }
   }
}
