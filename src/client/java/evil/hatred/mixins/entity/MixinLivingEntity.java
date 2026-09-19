/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Vec3d
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package evil.hatred.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import evil.hatred.api.event.events.player.move.JumpEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import evil.hatred.client.modules.impl.movement.NoPush;
import evil.hatred.client.modules.impl.render.SwingAnimations;
import evil.hatred.mixins.entity.MixinEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LivingEntity.class})
public abstract class MixinLivingEntity
extends MixinEntity {
    @Shadow
    public int jumpingCooldown;

    @Shadow
    public abstract boolean isUsingItem();

    @Inject(method={"jump"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/LivingEntity;getJumpVelocity()F")})
    public void onJumping(CallbackInfo ci) {
        if ((LivingEntity)(Object)this != SharedClass.player()) {
            return;
        }
        JumpEvent.getInstance().call();
    }

    @Inject(method={"pushAwayFrom"}, at={@At(value="HEAD")}, cancellable=true)
    private void noPushHookByEntity(CallbackInfo ci) {
        if (NoPush.getInstance().cancelEntity()) {
            ci.cancel();
        }
    }

    @Inject(method = "getHandSwingDuration", at = @At("HEAD"), cancellable = true)
    private void onGetHandSwingDuration(CallbackInfoReturnable<Integer> cir) {
        SwingAnimations swingAnimations = SwingAnimations.getInstance();
        if (swingAnimations.shouldModifySwingDuration()) {
            cir.setReturnValue(25 - (int) swingAnimations.speed.getValue().floatValue() * 2);
        }
    }

    @ModifyExpressionValue(method={"jump"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/LivingEntity;getYaw()F")})
    public float fixJumpVelocity(float original) {
        if ((LivingEntity)(Object)this != SharedClass.player()) {
            return original;
        }
        RotationManager rotationManager = RotationManager.getInstance();
        Rotation rotation = rotationManager.getRotation();
        RotationPlan currentRotationPlan = rotationManager.getCurrentRotationPlan();
        if (currentRotationPlan == null || !currentRotationPlan.moveCorrection()) {
            return original;
        }
        return rotation.getYaw();
    }

    @ModifyExpressionValue(method={"calcGlidingVelocity"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/LivingEntity;getPitch()F")})
    private float fixGlidingVelocity(float original) {
        if ((LivingEntity)(Object)this != SharedClass.player()) {
            return original;
        }
        RotationManager rotationManager = RotationManager.getInstance();
        Rotation rotation = rotationManager.getRotation();
        RotationPlan currentRotationPlan = rotationManager.getCurrentRotationPlan();
        if (currentRotationPlan == null || !currentRotationPlan.moveCorrection()) {
            return original;
        }
        return rotation.getPitch();
    }

    @ModifyExpressionValue(method={"calcGlidingVelocity"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;")})
    private Vec3d fixGlidingVelocityVector(Vec3d original) {
        if ((LivingEntity)(Object)this != SharedClass.player()) {
            return original;
        }
        RotationManager rotationManager = RotationManager.getInstance();
        Rotation rotation = rotationManager.getRotation();
        RotationPlan currentRotationPlan = rotationManager.getCurrentRotationPlan();
        if (currentRotationPlan == null || !currentRotationPlan.moveCorrection()) {
            return original;
        }
        return rotation.getVector();
    }
}

