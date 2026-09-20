/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  com.llamalad7.mixinextras.sugar.Local
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.entity.LivingEntityRenderer
 *  net.minecraft.client.render.entity.model.EntityModel
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.MathHelper
 *  org.jetbrains.annotations.Nullable
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package evil.hatred.mixins.render;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import evil.hatred.api.event.events.render.EntityColorEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import evil.hatred.client.cosmetics.CosmeticRenderState;
import evil.hatred.client.modules.impl.render.SeeInvisibles;
import evil.hatred.client.modules.impl.render.Chams;
import evil.hatred.client.render.ChamsRenderLayers;
import evil.hatred.client.render.ChamsGlowRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LivingEntityRenderer.class})
public abstract class MixinLivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
    @Unique
    private T currentEntity;

    @Inject(method={"updateRenderState*"}, at={@At(value="HEAD")})
    private void rememberCurrentEntity(T entity, S state, float tickDelta, CallbackInfo ci) {
        this.currentEntity = entity;
    }

    @ModifyExpressionValue(method={"updateRenderState*"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/LivingEntity;getLerpedPitch(F)F")})
    private float updateVisalPitch(float original, LivingEntity entity, S state, float tickDelta) {
        if (entity != SharedClass.player()) {
            return original;
        }
        RotationManager rotationManager = RotationManager.getInstance();
        Rotation rotation = rotationManager.getRotation();
        Rotation rotationPrev = rotationManager.getPreviousRotation();
        RotationPlan currentRotationPlan = rotationManager.getCurrentRotationPlan();
        if (currentRotationPlan == null) {
            return original;
        }
        return MathHelper.lerpAngleDegrees((float)tickDelta, (float)rotationPrev.getPitch(), (float)rotation.getPitch());
    }

    @ModifyExpressionValue(method={"updateRenderState*"}, at={@At(value="FIELD", target="Lnet/minecraft/entity/LivingEntity;prevHeadYaw:F")})
    private float updateVisualPreviousHeadYaw(float original, LivingEntity entity, S state, float tickDelta) {
        if (entity != SharedClass.player()) {
            return original;
        }
        RotationManager rotationManager = RotationManager.getInstance();
        RotationPlan currentRotationPlan = rotationManager.getCurrentRotationPlan();
        if (currentRotationPlan == null) {
            return original;
        }
        return rotationManager.getPreviousRotation().getYaw();
    }

    @ModifyExpressionValue(method={"updateRenderState*"}, at={@At(value="FIELD", target="Lnet/minecraft/entity/LivingEntity;headYaw:F")})
    private float updateVisualHeadYaw(float original, LivingEntity entity, S state, float tickDelta) {
        if (entity != SharedClass.player()) {
            return original;
        }
        RotationManager rotationManager = RotationManager.getInstance();
        RotationPlan currentRotationPlan = rotationManager.getCurrentRotationPlan();
        if (currentRotationPlan == null) {
            return original;
        }
        return rotationManager.getRotation().getYaw();
    }

    @Shadow
    @Nullable
    protected abstract RenderLayer getRenderLayer(LivingEntityRenderState var1, boolean var2, boolean var3, boolean var4);

    @Shadow
    public abstract Identifier getTexture(S state);

    @Inject(method={"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"}, at={@At("HEAD")})
    private void beginChams(S state, MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider provider, int light, CallbackInfo ci) {
        ChamsRenderLayers.begin(this.currentEntity);
    }

    @Inject(method={"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"}, at={@At("RETURN")})
    private void endChams(S state, MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider provider, int light, CallbackInfo ci) {
        ChamsRenderLayers.end();
    }

    @Redirect(method={"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/render/entity/LivingEntityRenderer;getRenderLayer(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/render/RenderLayer;"))
    private RenderLayer renderHook(LivingEntityRenderer instance, LivingEntityRenderState state, boolean showBody, boolean translucent, boolean showOutline) {
        if (ChamsRenderLayers.active()) {
            return ChamsRenderLayers.entity(this.getTexture((S) state));
        }
        if (!translucent && state.width == 0.6f) {
            int defaultColor = -1;
            EntityColorEvent.EntityColorEventData eventData = new EntityColorEvent.EntityColorEventData(defaultColor);
            boolean modified = EntityColorEvent.getInstance().call(eventData);
            if (modified && eventData.color() != defaultColor) {
                translucent = true;
            }
        }
        return this.getRenderLayer(state, showBody, translucent, showOutline);
    }

    @Inject(method={"isVisible"}, at={@At(value="HEAD")}, cancellable=true)
    private void seeInvisiblePlayers(S state, CallbackInfoReturnable<Boolean> cir) {
        if (shouldSeeInvisiblePlayer(state)) {
            cir.setReturnValue(true);
        }
    }

    @ModifyReturnValue(method={"getMixColor"}, at=@At("RETURN"))
    private int seeInvisiblePlayerAlpha(int original, S state) {
        if (!shouldSeeInvisiblePlayer(state)) {
            return original;
        }

        int alpha = MathHelper.clamp(Math.round(SeeInvisibles.getInstance().getTransparency() * 255.0f), 0, 255);
        return original & 0x00FFFFFF | alpha << 24;
    }

    @Redirect(method={"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"))
    private void renderModelHook(EntityModel<?> instance, MatrixStack matrixStack, VertexConsumer vertexConsumer,
                                 int i, int j, int l, S renderState, MatrixStack renderMatrices,
                                 net.minecraft.client.render.VertexConsumerProvider provider, int renderLight) {
        if (CosmeticRenderState.shouldHideVanillaPlayerModel(renderState)) {
            return;
        }
        EntityColorEvent.EntityColorEventData event = new EntityColorEvent.EntityColorEventData(l);
        if (renderState.invisibleToPlayer) {
            EntityColorEvent.getInstance().call(event);
        }
        instance.render(matrixStack, vertexConsumer, i, j, event.color());
        if (ChamsRenderLayers.active() && ChamsGlowRenderer.active()) {
            RenderLayer glowLayer = ChamsRenderLayers.glow(this.getTexture(renderState));
            VertexConsumer glowConsumer = provider.getBuffer(glowLayer);
            instance.render(matrixStack, glowConsumer, i, j, 0xFFFFFFFF);
            ChamsGlowRenderer.flush(provider, glowLayer);
        }
    }

    @Unique
    private boolean shouldSeeInvisiblePlayer(S state) {
        return SeeInvisibles.getInstance().isEnabled()
                && state.invisible
                && this.currentEntity instanceof PlayerEntity;
    }
}

