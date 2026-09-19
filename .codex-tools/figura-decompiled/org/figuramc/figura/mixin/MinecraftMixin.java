package org.figuramc.figura.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_315;
import net.minecraft.class_437;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_434.class_9678;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.backend2.NetworkStuff;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.gui.ActionWheel;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.gui.PopupMenu;
import org.figuramc.figura.gui.screens.WardrobeScreen;
import org.figuramc.figura.lua.FiguraLuaPrinter;
import org.figuramc.figura.utils.FiguraText;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin({class_310.class})
public abstract class MinecraftMixin {
   @Shadow
   @Final
   public class_312 field_1729;
   @Shadow
   @Final
   public class_315 field_1690;
   @Shadow
   public class_746 field_1724;
   @Shadow
   public class_1297 field_1719;
   @Unique
   private boolean scriptMouseUnlock = false;

   @Shadow
   public abstract void method_1507(@Nullable class_437 var1);

   @Inject(
      at = {@At("RETURN")},
      method = {"handleKeybinds"}
   )
   private void handleKeybinds(CallbackInfo ci) {
      if (!AvatarManager.panic) {
         if (Configs.RELOAD_BUTTON.keyBind.method_1436()) {
            AvatarManager.reloadAvatar(FiguraMod.getLocalPlayerUUID());
            FiguraToast.sendToast(FiguraText.of("toast.reload"));
         }

         if (Configs.WARDROBE_BUTTON.keyBind.method_1436()) {
            this.method_1507(new WardrobeScreen(null));
         }

         Boolean wheel = null;
         if (Configs.ACTION_WHEEL_MODE.value % 2 == 1) {
            if (Configs.ACTION_WHEEL_BUTTON.keyBind.method_1436()) {
               wheel = !ActionWheel.isEnabled();
            }
         } else if (Configs.ACTION_WHEEL_BUTTON.keyBind.method_1434()) {
            wheel = true;
         } else if (ActionWheel.isEnabled()) {
            wheel = false;
         }

         if (wheel != null) {
            if (wheel) {
               ActionWheel.setEnabled(true);
               this.field_1729.method_1610();
            } else {
               if (Configs.ACTION_WHEEL_MODE.value >= 2) {
                  ActionWheel.execute(ActionWheel.getSelected(), true);
               }

               ActionWheel.setEnabled(false);
               this.field_1729.method_1612();
            }
         }

         if (Configs.POPUP_BUTTON.keyBind.method_1434()) {
            PopupMenu.setEnabled(true);
            if (!PopupMenu.hasEntity()) {
               class_1297 target = FiguraMod.extendedPickEntity;
               if (this.field_1724 != null && target instanceof class_1657 && !target.method_5756(this.field_1724)) {
                  PopupMenu.setEntity(target);
               } else if (!this.field_1690.method_31044().method_31034()) {
                  PopupMenu.setEntity(this.field_1719);
               }
            }
         } else if (PopupMenu.isEnabled()) {
            PopupMenu.run();
         }

         Avatar avatar = AvatarManager.getAvatarForPlayer(FiguraMod.getLocalPlayerUUID());
         if (avatar != null && avatar.luaRuntime != null && avatar.luaRuntime.host.unlockCursor) {
            this.field_1729.method_1610();
            this.scriptMouseUnlock = true;
         } else if (this.scriptMouseUnlock) {
            this.field_1729.method_1612();
            this.scriptMouseUnlock = false;
         }
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;getInventory()Lnet/minecraft/world/entity/player/Inventory;"
      )},
      method = {"handleKeybinds"},
      locals = LocalCapture.CAPTURE_FAILSOFT
   )
   private void handleHotbarSlots(CallbackInfo ci, int i) {
      if (PopupMenu.isEnabled()) {
         PopupMenu.hotbarKeyPressed(i);
      }

      if (ActionWheel.isEnabled()) {
         ActionWheel.hotbarKeyPressed(i);
      }
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"setScreen"}
   )
   private void setScreen(class_437 screen, CallbackInfo ci) {
      if (ActionWheel.isEnabled()) {
         ActionWheel.setEnabled(false);
      }

      if (PopupMenu.isEnabled()) {
         PopupMenu.run();
      }
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"clearClientLevel"}
   )
   private void clearLevel(class_437 screen, CallbackInfo ci) {
      AvatarManager.clearAllAvatars();
      FiguraLuaPrinter.clearPrintQueue();
      NetworkStuff.unsubscribeAll();
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"setLevel"}
   )
   private void setLevel(class_638 world, class_9678 reason, CallbackInfo ci) {
      NetworkStuff.auth();
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"runTick"}
   )
   private void preTick(boolean tick, CallbackInfo ci) {
      AvatarManager.executeAll("applyBBAnimations", Avatar::applyAnimations);
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"runTick"}
   )
   private void afterTick(boolean tick, CallbackInfo ci) {
      AvatarManager.executeAll("clearBBAnimations", Avatar::clearAnimations);
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"tick"}
   )
   private void startTick(CallbackInfo ci) {
      FiguraMod.pushProfiler("figura");
      FiguraMod.tick();
      FiguraMod.popProfiler();
   }
}
