package org.figuramc.figura.mixin.render.renderers;

import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2190;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_759;
import net.minecraft.class_811;
import net.minecraft.class_4597.class_4598;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.ducks.SkullBlockRendererAccessor;
import org.figuramc.figura.lua.api.vanilla_model.VanillaModelPart;
import org.figuramc.figura.math.matrix.FiguraMat4;
import org.figuramc.figura.model.rendering.EntityRenderMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_759.class})
public abstract class ItemInHandRendererMixin {
   @Shadow
   private class_1799 field_4047;
   @Unique
   Avatar avatar;

   @Shadow
   protected abstract void method_3219(class_4587 var1, class_4597 var2, int var3, float var4, float var5, class_1306 var6);

   @Inject(
      method = {"renderHandsWithItems"},
      at = {@At("HEAD")}
   )
   private void onRenderHandsWithItems(float tickDelta, class_4587 matrices, class_4598 vertexConsumers, class_746 player, int light, CallbackInfo ci) {
      this.avatar = AvatarManager.getAvatarForPlayer(player.method_5667());
      if (this.avatar != null) {
         FiguraMod.pushProfiler("figura");
         FiguraMod.pushProfiler(this.avatar);
         FiguraMod.pushProfiler("renderEvent");
         this.avatar.renderMode = EntityRenderMode.FIRST_PERSON;
         this.avatar.renderEvent(tickDelta, new FiguraMat4().set(matrices.method_23760().method_23761()));
         FiguraMod.popProfiler(3);
      }
   }

   @Inject(
      method = {"renderHandsWithItems"},
      at = {@At("RETURN")}
   )
   private void afterRenderHandsWithItems(float tickDelta, class_4587 matrices, class_4598 vertexConsumers, class_746 player, int light, CallbackInfo ci) {
      if (this.avatar != null) {
         FiguraMod.pushProfiler("figura");
         FiguraMod.pushProfiler(this.avatar);
         FiguraMod.pushProfiler("postRenderEvent");
         this.avatar.postRenderEvent(tickDelta, new FiguraMat4().set(matrices.method_23760().method_23761()));
         this.avatar = null;
         FiguraMod.popProfiler(3);
      }
   }

   @Inject(
      method = {"renderArmWithItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void renderArmWithItem(
      class_742 player,
      float tickDelta,
      float pitch,
      class_1268 hand,
      float swingProgress,
      class_1799 item,
      float equipProgress,
      class_4587 matrices,
      class_4597 vertexConsumers,
      int light,
      CallbackInfo ci
   ) {
      if (!player.method_31550() && this.avatar != null && this.avatar.luaRuntime != null) {
         boolean main = hand == class_1268.field_5808;
         class_1306 arm = main ? player.method_6068() : player.method_6068().method_5928();
         Boolean armVisible = arm == class_1306.field_6182 ? this.avatar.luaRuntime.renderer.renderLeftArm : this.avatar.luaRuntime.renderer.renderRightArm;
         boolean willRenderItem = !item.method_7960();
         boolean willRenderArm = !willRenderItem && main
            || item.method_31574(class_1802.field_8204)
            || !willRenderItem && this.field_4047.method_31574(class_1802.field_8204);
         if (willRenderArm && !willRenderItem && armVisible != null && !armVisible) {
            ci.cancel();
         } else {
            if (!willRenderArm && !player.method_5767() && armVisible != null && armVisible) {
               matrices.method_22903();
               this.method_3219(matrices, vertexConsumers, light, equipProgress, swingProgress, arm);
               matrices.method_22909();
            }

            VanillaModelPart part = arm == class_1306.field_6182
               ? this.avatar.luaRuntime.vanilla_model.LEFT_ITEM
               : this.avatar.luaRuntime.vanilla_model.RIGHT_ITEM;
            if (willRenderItem && !part.checkVisible()) {
               ci.cancel();
            }
         }
      }
   }

   @Inject(
      method = {"renderItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V"
      )}
   )
   private void renderItem(
      class_1309 entity,
      class_1799 stack,
      class_811 itemDisplayContext,
      boolean leftHanded,
      class_4587 matrices,
      class_4597 vertexConsumers,
      int light,
      CallbackInfo ci
   ) {
      if (stack.method_7909() instanceof class_1747 bl && bl.method_7711() instanceof class_2190) {
         SkullBlockRendererAccessor.setEntity(entity);

         SkullBlockRendererAccessor.setRenderMode(
            switch (itemDisplayContext) {
               case field_4321 -> SkullBlockRendererAccessor.SkullRenderMode.FIRST_PERSON_LEFT_HAND;
               case field_4322 -> SkullBlockRendererAccessor.SkullRenderMode.FIRST_PERSON_RIGHT_HAND;
               case field_4323 -> SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_LEFT_HAND;
               case field_4320 -> SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_RIGHT_HAND;
               default -> leftHanded
                  ? SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_LEFT_HAND
                  : SkullBlockRendererAccessor.SkullRenderMode.THIRD_PERSON_RIGHT_HAND;
            }
         );
      }
   }
}
