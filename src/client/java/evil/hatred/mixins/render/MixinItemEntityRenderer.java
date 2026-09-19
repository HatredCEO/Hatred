package evil.hatred.mixins.render;

import evil.hatred.api.mixin.IItemEntityRenderState;
import evil.hatred.client.modules.impl.render.ItemPhysic;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class MixinItemEntityRenderer {
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"))
    private void captureGround(ItemEntity entity, ItemEntityRenderState state, float tickDelta, CallbackInfo ci) {
        ((IItemEntityRenderState) state).hatred$setOnGround(entity.isOnGround());
    }

    @Redirect(method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V"))
    private void redirectTranslate(MatrixStack matrices, float x, float y, float z) {
        matrices.translate(x, ItemPhysic.getInstance().isEnabled() ? 0.0f : y, z);
    }

    @Redirect(method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionf;)V"))
    private void redirectHoverRotation(MatrixStack matrices, Quaternionf quaternion) {
        if (!ItemPhysic.getInstance().isEnabled()) {
            matrices.multiply(quaternion);
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/ItemEntityRenderer;renderStack(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/state/ItemStackEntityRenderState;Lnet/minecraft/util/math/random/Random;)V", shift = At.Shift.BEFORE))
    private void applyPhysics(ItemEntityRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        ItemPhysic itemPhysic = ItemPhysic.getInstance();
        if (!itemPhysic.isEnabled()) {
            return;
        }

        if (itemPhysic.smallItems()) {
            matrices.scale(0.5f, 0.5f, 0.5f);
        }
        if (((IItemEntityRenderState) state).hatred$isOnGround()) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));
        } else {
            float spin = ItemEntity.getRotation(state.age, state.uniqueOffset) * 300.0f;
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(spin));
        }
    }
}
