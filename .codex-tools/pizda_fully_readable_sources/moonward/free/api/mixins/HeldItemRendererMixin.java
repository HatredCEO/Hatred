package moonward.free.api.mixins;

import com.google.common.base.MoreObjects;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HandRenderEvent;
import moonward.free.api.events.impl.HeldItemRenderEvent;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HeldItemRenderer.class})
public abstract class HeldItemRendererMixin {
   @Shadow
   private ItemStack mainHand;
   @Shadow
   private float equipProgressMainHand;
   @Shadow
   private float prevEquipProgressMainHand;
   @Shadow
   private float prevEquipProgressOffHand;
   @Shadow
   private float equipProgressOffHand;
   @Shadow
   private ItemStack offHand;

   @Shadow
   protected abstract void renderFirstPersonItem(AbstractClientPlayerEntity var1, float var2, float var3, Hand var4, float var5, ItemStack var6, float var7, MatrixStack var8, VertexConsumerProvider var9, int var10);

   @Inject(
      method = {"applySwingOffset"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onApplySwingOffset(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
      HeldItemRenderEvent var5 = new HeldItemRenderEvent(matrices, arm, swingProgress, HeldItemRenderEvent.Inner01.VALUE_1);
      Moonward.instance.eventHandler.post(var5);
      if (var5.isCancelled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"applyEquipOffset"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void applyEquipOffset(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
      HeldItemRenderEvent var5 = new HeldItemRenderEvent(matrices, arm, equipProgress, HeldItemRenderEvent.Inner01.VALUE_2);
      Moonward.instance.eventHandler.post(var5);
      if (var5.isCancelled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"swingArm"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void swingArm(float swingProgress, float equipProgress, MatrixStack matrices, int armX, Arm arm, CallbackInfo ci) {
      HeldItemRenderEvent var7 = new HeldItemRenderEvent(matrices, arm, equipProgress, HeldItemRenderEvent.Inner01.VALUE_3);
      Moonward.instance.eventHandler.post(var7);
      if (var7.isCancelled()) {
         ci.cancel();
      }

   }

   @Overwrite
   public void renderItem(float tickDelta, MatrixStack matrices, VertexConsumerProvider.Immediate vertexConsumers, ClientPlayerEntity player, int light) {
      float var6 = player.getHandSwingProgress(tickDelta);
      Hand var7 = (Hand)MoreObjects.firstNonNull(player.preferredHand, Hand.MAIN_HAND);
      float var8 = player.getLerpedPitch(tickDelta);
      HeldItemRenderer var10000 = (HeldItemRenderer)this;
      HeldItemRenderer.HandRenderType var9 = HeldItemRenderer.getHandRenderType(player);
      MathHelper.lerp(tickDelta, player.lastRenderPitch, player.renderPitch);
      MathHelper.lerp(tickDelta, player.lastRenderYaw, player.renderYaw);
      HandRenderEvent var14 = new HandRenderEvent(matrices, Hand.MAIN_HAND, tickDelta);
      Moonward.instance.eventHandler.post(var14);
      HandRenderEvent var15 = new HandRenderEvent(matrices, Hand.OFF_HAND, tickDelta);
      Moonward.instance.eventHandler.post(var15);
      if (!var14.isCancelled() || !var15.isCancelled()) {
         if (var9.renderMainHand && !var14.isCancelled()) {
            float var12 = var7 == Hand.MAIN_HAND ? var6 : 0.0F;
            float var13 = 1.0F - MathHelper.lerp(tickDelta, this.prevEquipProgressMainHand, this.equipProgressMainHand);
            this.renderFirstPersonItem(player, tickDelta, var8, Hand.MAIN_HAND, var12, this.mainHand, var13, matrices, vertexConsumers, light);
         }

         if (var9.renderOffHand && !var15.isCancelled()) {
            float var16 = var7 == Hand.OFF_HAND ? var6 : 0.0F;
            float var17 = 1.0F - MathHelper.lerp(tickDelta, this.prevEquipProgressOffHand, this.equipProgressOffHand);
            this.renderFirstPersonItem(player, tickDelta, var8, Hand.OFF_HAND, var16, this.offHand, var17, matrices, vertexConsumers, light);
         }

         vertexConsumers.draw();
      }
   }
}
