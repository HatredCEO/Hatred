package org.figuramc.figura.mixin.gui;

import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_7845;
import net.minecraft.class_8021;
import net.minecraft.class_7845.class_7939;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.gui.screens.WardrobeScreen;
import org.figuramc.figura.gui.widgets.Button;
import org.figuramc.figura.utils.FiguraIdentifier;
import org.figuramc.figura.utils.FiguraText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin({class_433.class})
public class PauseScreenMixin extends class_437 {
   @Unique
   private static final class_2960 FIGURA_ICON = new FiguraIdentifier("textures/gui/icon.png");
   @Unique
   private class_8021 lanButton;

   protected PauseScreenMixin(class_2561 title) {
      super(title);
   }

   @Inject(
      method = {"createPauseMenu"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;isLocalServer()Z"
      )},
      slice = {@Slice(
         from = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;hasSingleplayerServer()Z"
         ),
         to = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;isLocalServer()Z"
         )
      )},
      locals = LocalCapture.CAPTURE_FAILSOFT
   )
   private void saveLanButton(CallbackInfo ci, class_7845 gridLayout, class_7939 rowHelper) {
      gridLayout.method_48227(element -> this.lanButton = element);
   }

   @Inject(
      method = {"createPauseMenu"},
      at = {@At("RETURN")}
   )
   private void createPauseMenuButton(CallbackInfo ci) {
      int config = Configs.BUTTON_LOCATION.value;
      int x;
      int y;
      switch (config) {
         case 1:
            x = 4;
            y = 4;
            break;
         case 2:
            x = this.field_22789 - 68;
            y = 4;
            break;
         case 3:
            x = 4;
            y = this.field_22790 - 24;
            break;
         case 4:
            x = this.field_22789 - 68;
            y = this.field_22790 - 24;
            break;
         default:
            x = this.lanButton == null ? this.field_22789 / 2 + 106 : this.lanButton.method_46426() + this.lanButton.method_25368() + 4;
            y = this.lanButton == null ? this.field_22790 / 4 + 80 : this.lanButton.method_46427();
      }

      if (config > 0) {
         this.method_37063(new Button(x, y, 64, 20, FiguraText.of(), null, btn -> this.field_22787.method_1507(new WardrobeScreen(this))) {
            @Override
            public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
               class_124 color;
               if (this.method_25367()) {
                  color = class_124.field_1075;
               } else if (AvatarManager.panic) {
                  color = class_124.field_1080;
               } else {
                  color = class_124.field_1068;
               }

               this.method_25355(this.method_25369().method_27661().method_27692(color));
               this.renderVanillaBackground(gui, mouseX, mouseY, delta);
               super.method_48579(gui, mouseX, mouseY, delta);
            }

            @Override
            protected void renderDefaultTexture(class_332 gui, float delta) {
            }
         });
      } else {
         this.method_37063(new Button(x, y, 20, 20, 0, 0, 20, FIGURA_ICON, 60, 20, null, btn -> this.field_22787.method_1507(new WardrobeScreen(this))) {
            @Override
            public void method_48579(class_332 gui, int mouseX, int mouseY, float delta) {
               this.renderVanillaBackground(gui, mouseX, mouseY, delta);
               super.method_48579(gui, mouseX, mouseY, delta);
            }

            @Override
            protected int getU() {
               int u = super.getU();
               return u == 1 && AvatarManager.panic ? 0 : u;
            }
         });
      }
   }
}
