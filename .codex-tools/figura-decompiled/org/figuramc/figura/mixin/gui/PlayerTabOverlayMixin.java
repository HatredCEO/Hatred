package org.figuramc.figura.mixin.gui;

import java.util.UUID;
import java.util.regex.Pattern;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_355;
import net.minecraft.class_640;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.Badges;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.lua.api.nameplate.NameplateCustomization;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.TextUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_355.class})
public class PlayerTabOverlayMixin {
   @Unique
   private UUID uuid;

   @Inject(
      at = {@At("RETURN")},
      method = {"getNameForDisplay"},
      cancellable = true
   )
   private void getPlayerName(class_640 playerInfo, CallbackInfoReturnable<class_2561> cir) {
      int config = Configs.LIST_NAMEPLATE.value;
      if (config != 0 && !AvatarManager.panic) {
         class_2561 text = (class_2561)cir.getReturnValue();
         class_2561 name = class_2561.method_43470(playerInfo.method_2966().getName());
         UUID uuid = playerInfo.method_2966().getId();
         Avatar avatar = AvatarManager.getAvatarForPlayer(uuid);
         NameplateCustomization custom = avatar != null && avatar.luaRuntime != null ? avatar.luaRuntime.nameplate.LIST : null;
         class_2561 replacement = custom != null && custom.getJson() != null && avatar.permissions.get(Permissions.NAMEPLATE_EDIT) == 1
            ? TextUtils.replaceInText(custom.getJson().method_27661(), "\n|\\\\n", " ")
            : name;
         replacement = TextUtils.replaceInText(replacement, "\\$\\{name\\}", name);
         replacement = Badges.appendBadges(replacement, uuid, config > 1);
         replacement = TextUtils.trim(replacement);
         text = TextUtils.replaceInText(text, "\\b" + Pattern.quote(playerInfo.method_2966().getName()) + "\\b", replacement);
         cir.setReturnValue(text);
      }
   }

   @ModifyArg(
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;getPlayerByUUID(Ljava/util/UUID;)Lnet/minecraft/world/entity/player/Player;"
      ),
      method = {"render"}
   )
   private UUID getPlayerByUUID(UUID id) {
      this.uuid = id;
      return id;
   }

   @ModifyArg(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/PlayerFaceRenderer;draw(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;IIIZZI)V"
      ),
      index = 4
   )
   private int doNotDrawFace(class_332 guiGraphics, class_2960 id, int x, int y, int size, boolean hasHatLayer, boolean upsideDown, int color) {
      if (this.uuid != null) {
         Avatar avatar = AvatarManager.getAvatarForPlayer(this.uuid);
         if (avatar != null && avatar.renderPortrait(guiGraphics, x, y, size, 16.0F, upsideDown)) {
            return 0;
         }
      }

      return size;
   }
}
