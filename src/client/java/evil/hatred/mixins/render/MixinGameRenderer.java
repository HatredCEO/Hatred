/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.render.Camera
 *  net.minecraft.client.render.GameRenderer
 *  net.minecraft.client.render.RenderTickCounter
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.util.math.RotationAxis
 *  net.minecraft.util.math.Vec3d
 *  org.joml.Matrix4fc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package evil.hatred.mixins.render;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.rotation.RaytracingUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.client.modules.impl.render.AspectRatio;
import evil.hatred.client.modules.impl.render.HandsShader;
import evil.hatred.client.modules.impl.render.Removals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GameRenderer.class})
public class MixinGameRenderer {
    @ModifyArg(method={"getBasicProjectionMatrix"}, at=@At(value="INVOKE", target="Lorg/joml/Matrix4f;perspective(FFFF)Lorg/joml/Matrix4f;"), index=1)
    private float modifyAspectRatio(float ratio) {
        AspectRatio aspectRatio = AspectRatio.getInstance();
        return aspectRatio.isEnabled() ? aspectRatio.getRatio() : ratio;
    }

    @ModifyExpressionValue(method={"findCrosshairTarget"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;")})
    private EntityHitResult traceEntityHook(EntityHitResult original, Entity camera, double blockInteractionRange, double entityInteractionRange, float tickDelta) {
        if (original == null || original.getEntity() == null || SharedClass.player() == null) {
            return original;
        }
        return original;
    }

    @ModifyExpressionValue(method={"findCrosshairTarget"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/Entity;getRotationVec(F)Lnet/minecraft/util/math/Vec3d;")})
    private Vec3d rotationVectorHook(Vec3d original, Entity camera, double blockInteractionRange, double entityInteractionRange, float tickDelta) {
        if (camera != SharedClass.player()) {
            return original;
        }
        Rotation rotation = RotationManager.getInstance().getCurrentRotation();
        return rotation != null ? rotation.getVector() : original;
    }

    @ModifyExpressionValue(method={"findCrosshairTarget"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/Entity;raycast(DFZ)Lnet/minecraft/util/hit/HitResult;")})
    private HitResult hookRaycast(HitResult original, Entity camera, double blockInteractionRange, double entityInteractionRange, float tickDelta) {
        if (camera != SharedClass.player()) {
            return original;
        }
        Rotation cameraRotation = new Rotation(camera.getYaw(tickDelta), camera.getPitch(tickDelta));
        Rotation rotation = RotationManager.getInstance().getCurrentRotation() != null ? RotationManager.getInstance().getCurrentRotation() : cameraRotation;
        return RaytracingUtil.raycast(rotation, Math.max(blockInteractionRange, entityInteractionRange), false, tickDelta);
    }

    @Inject(method={"renderWorld"}, at={@At(value="FIELD", target="Lnet/minecraft/client/render/GameRenderer;renderHand:Z", opcode=180, ordinal=0)})
    void render3D(RenderTickCounter renderTickCounter, CallbackInfo ci, @Local(ordinal = 2) Matrix4f matrix4f) {
        if (SharedClass.player() == null || MinecraftClient.getInstance().world == null) {
            return;
        }
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.multiplyPositionMatrix(matrix4f);
        Render3DEvent.getInstance().call(new Render3DEvent.Render3DEventData(matrixStack, renderTickCounter.getTickDelta(false)));
        RenderUtil.BOX.setup3DRender(matrixStack);
    }

    @Inject(method={"renderHand"}, at={@At("HEAD")})
    private void beforeHandRender(Camera camera, float tickDelta, Matrix4f matrix4f, CallbackInfo ci) {
        HandsShader.getInstance().beforeHandRender();
    }

    @Inject(method={"renderHand"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/hud/InGameOverlayRenderer;renderOverlays(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V")})
    private void afterHandRender(Camera camera, float tickDelta, Matrix4f matrix4f, CallbackInfo ci) {
        HandsShader.getInstance().afterHandRender();
    }

    @Inject(method={"tiltViewWhenHurt"}, at={@At(value="HEAD")}, cancellable=true)
    private void onTiltViewWhenHurt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (MinecraftClient.getInstance().player == null) {
            return;
        }
        if (Removals.getInstance().isHurtCamera()) {
            ci.cancel();
        }
    }

    @Redirect(method={"renderWorld"}, at=@At(value="INVOKE", target="Lnet/minecraft/util/math/MathHelper;lerp(FFF)F"))
    private float onRenderWorld(float delta, float first, float second) {
        if (MinecraftClient.getInstance().player == null) {
            return 0.0f;
        }
        if (Removals.getInstance().isNausea()) {
            return 0.0f;
        }
        return MathHelper.lerp((float)delta, (float)first, (float)second);
    }
}
