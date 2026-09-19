package org.figuramc.figura.mixin.render.renderers;

import com.llamalad7.mixinextras.sugar.Local;
import java.util.regex.Pattern;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_742;
import net.minecraft.class_922;
import net.minecraft.class_5617.class_5618;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.Badges;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.ducks.EntityRendererAccessor;
import org.figuramc.figura.lua.api.nameplate.EntityNameplateCustomization;
import org.figuramc.figura.lua.api.vanilla_model.VanillaPart;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.RenderUtils;
import org.figuramc.figura.utils.TextUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_1007.class})
public abstract class PlayerRendererMixin extends class_922<class_742, class_10055, class_591> implements EntityRendererAccessor {
   @Unique
   private Avatar avatar;
   @Unique
   boolean isNameRendering;
   @Unique
   boolean hasScore;

   public PlayerRendererMixin(class_5618 context, class_591 entityModel, float shadowRadius) {
      super(context, entityModel, shadowRadius);
   }

   @Inject(
      method = {"renderNameTag(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;renderNameTag(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
         ordinal = 1
      )}
   )
   private void enableModifyPlayerName(
      class_10055 playerRenderState, class_2561 component, class_4587 matrices, class_4597 vertexConsumers, int i, CallbackInfo ci
   ) {
      FiguraMod.popPushProfiler("name");
      this.isNameRendering = true;
   }

   @Override
   public boolean figura$isRenderingName() {
      return this.isNameRendering;
   }

   @Inject(
      method = {"renderNameTag(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At("TAIL")}
   )
   private void disableModifyPlayerName(
      class_10055 playerRenderState, class_2561 component, class_4587 matrices, class_4597 vertexConsumers, int i, CallbackInfo ci
   ) {
      this.isNameRendering = false;
   }

   @Inject(
      method = {"renderNameTag(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;renderNameTag(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
         ordinal = 0
      )}
   )
   private void setHasScore(class_10055 playerRenderState, class_2561 component, class_4587 matrices, class_4597 vertexConsumers, int i, CallbackInfo ci) {
      this.hasScore = playerRenderState.field_53525 != null;
   }

   @Override
   public boolean figura$hasScore() {
      return this.hasScore;
   }

   @ModifyArg(
      method = {"renderNameTag(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;renderNameTag(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
         ordinal = 1
      )
   )
   private class_2561 modifyPlayerNameText(class_2561 text, @Local(argsOnly = true) class_10055 player) {
      int config = Configs.ENTITY_NAMEPLATE.value;
      if (config != 0 && !AvatarManager.panic) {
         Avatar avatar = AvatarManager.getAvatar(player);
         EntityNameplateCustomization custom = avatar != null && avatar.luaRuntime != null ? avatar.luaRuntime.nameplate.ENTITY : null;
         boolean hasCustom = custom != null && avatar.permissions.get(Permissions.NAMEPLATE_EDIT) == 1;
         class_2561 name = class_2561.method_43470(player.field_53529);
         FiguraMod.popPushProfiler("text");
         class_2561 replacement = (class_2561)(hasCustom && custom.getJson() != null ? custom.getJson().method_27661() : name);
         replacement = TextUtils.replaceInText(replacement, "\\$\\{name\\}", name);
         FiguraMod.popPushProfiler("badges");
         if (class_310.method_1551().field_1687.method_8469(player.field_53528) != null) {
            replacement = Badges.appendBadges(replacement, class_310.method_1551().field_1687.method_8469(player.field_53528).method_5667(), config > 1);
         }

         FiguraMod.popPushProfiler("applyName");
         return TextUtils.replaceInText(text, "\\b" + Pattern.quote(player.field_53529) + "\\b", replacement);
      } else {
         return text;
      }
   }

   @Inject(
      method = {"renderNameTag(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"
      )}
   )
   private void pushProfilerForRender(
      class_10055 playerRenderState, class_2561 component, class_4587 matrices, class_4597 vertexConsumers, int i, CallbackInfo ci
   ) {
      FiguraMod.popPushProfiler("render");
      FiguraMod.pushProfiler("scoreboard");
   }

   @Inject(
      method = {"renderNameTag(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At("TAIL")}
   )
   private void popProfiler(class_10055 playerRenderState, class_2561 component, class_4587 matrices, class_4597 vertexConsumers, int i, CallbackInfo ci) {
      FiguraMod.popProfiler(5);
   }

   @Inject(
      method = {"renderNameTag(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void renderNameTag(class_10055 playerRenderState, class_2561 component, class_4587 matrices, class_4597 vertexConsumers, int i, CallbackInfo ci) {
      int config = Configs.ENTITY_NAMEPLATE.value;
      if (config != 0
         && !AvatarManager.panic
         && class_310.method_1551().field_1687.method_8469(playerRenderState.field_53528) instanceof class_1657 player
         && !(this.field_4676.method_23168(player) > 4096.0)) {
         Avatar avatar = AvatarManager.getAvatarForPlayer(player.method_5667());
         EntityNameplateCustomization custom = avatar != null && avatar.luaRuntime != null ? avatar.luaRuntime.nameplate.ENTITY : null;
         boolean hasCustom = custom != null && avatar.permissions.get(Permissions.NAMEPLATE_EDIT) == 1;
         if (custom != null && avatar.permissions.get(Permissions.NAMEPLATE_EDIT) == 0) {
            avatar.noPermissions.add(Permissions.NAMEPLATE_EDIT);
         } else if (avatar != null) {
            avatar.noPermissions.remove(Permissions.NAMEPLATE_EDIT);
         }

         if (hasCustom && !custom.visible) {
            ci.cancel();
         } else {
            if (hasCustom) {
               FiguraMod.pushProfiler("figura");
               FiguraMod.pushProfiler(player.method_5477().getString());
               FiguraMod.pushProfiler("nameplate");
            }
         }
      }
   }

   @Inject(
      at = {@At(
         value = "INVOKE",
         shift = Shift.BEFORE,
         target = "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"
      )},
      method = {"renderHand"}
   )
   private void onRenderHand(class_4587 matrices, class_4597 vertexConsumers, int light, class_2960 id, class_630 arm, boolean bl, CallbackInfo ci) {
      this.avatar = AvatarManager.getAvatarForPlayer(class_310.method_1551().field_1724.method_5667());
      if (this.avatar != null && this.avatar.luaRuntime != null) {
         VanillaPart part = this.avatar.luaRuntime.vanilla_model.PLAYER;
         class_591 model = (class_591)this.method_4038();
         part.save(model);
         if (this.avatar.permissions.get(Permissions.VANILLA_MODEL_EDIT) == 1) {
            part.preTransform(model);
            part.posTransform(model);
         }
      }
   }

   @Inject(
      at = {@At("RETURN")},
      method = {"renderHand"}
   )
   private void postRenderHand(class_4587 stack, class_4597 multiBufferSource, int light, class_2960 id, class_630 arm, boolean bl, CallbackInfo ci) {
      if (this.avatar != null) {
         float delta = class_310.method_1551().method_61966().method_60637(true);
         this.avatar.firstPersonRender(stack, multiBufferSource, class_310.method_1551().field_1724, (class_1007)this, arm, light, delta);
         if (this.avatar.luaRuntime != null) {
            this.avatar.luaRuntime.vanilla_model.PLAYER.restore(this.method_4038());
         }

         this.avatar = null;
      }
   }

   @Inject(
      method = {"setupRotations(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void setupRotations(class_10055 playerRenderState, class_4587 matrices, float f, float g, CallbackInfo cir) {
      Avatar avatar = AvatarManager.getAvatar(playerRenderState);
      if (RenderUtils.vanillaModelAndScript(avatar) && !avatar.luaRuntime.renderer.getRootRotationAllowed()) {
         cir.cancel();
      }
   }
}
