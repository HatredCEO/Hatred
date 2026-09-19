/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.input.Input
 *  net.minecraft.client.network.AbstractClientPlayerEntity
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.entity.MovementType
 *  net.minecraft.util.math.Vec3d
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package evil.hatred.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import evil.hatred.api.event.events.player.move.MotionEvent;
import evil.hatred.api.event.events.player.move.MoveEvent;
import evil.hatred.api.event.events.player.move.SprintEvent;
import evil.hatred.api.event.events.player.other.CloseScreenEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.event.events.player.world.DropItemEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.player.DirectionalInput;
import evil.hatred.api.utils.rotation.FreeLookComponent;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import evil.hatred.client.modules.impl.movement.NoPush;
import evil.hatred.client.modules.impl.movement.noslow.NoSlow;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayerEntity.class})
public class MixinClientPlayerEntity
extends AbstractClientPlayerEntity {
    @Shadow
    public Input input;

    public MixinClientPlayerEntity(ClientWorld world, GameProfile profile) {
        super(world, profile);
    }

    @Inject(method={"tick"}, at={@At(value="HEAD")})
    public void tickHook(CallbackInfo ci) {
        UpdateEvent.getInstance().call();
    }

    @Inject(method={"dropSelectedItem"}, at={@At(value="HEAD")}, cancellable=true)
    private void onDropSelectedItem(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
        if (DropItemEvent.getInstance().call(new DropItemEvent.DropItemEventData(this.getInventory().selectedSlot))) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method={"move"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/AbstractClientPlayerEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V")}, cancellable=true)
    public void moveHook(MovementType movementType, Vec3d movement, CallbackInfo ci) {
        MoveEvent.MoveEventData event = new MoveEvent.MoveEventData(movement.x, movement.y, movement.z);
        if (MoveEvent.getInstance().call(event)) {
            super.move(movementType, new Vec3d(event.getX(), event.getY(), event.getZ()));
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method={"sendMovementPackets", "tick"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F")})
    private float silentRotationYaw(float original) {
        RotationManager rotationManager = RotationManager.getInstance();
        RotationPlan currentRotationPlan = rotationManager.getCurrentRotationPlan();
        if (currentRotationPlan == null) {
            return original;
        }
        Rotation rotation = rotationManager.getRotation();
        if (!rotation.isValid()) {
            return original;
        }
        float yaw = rotation.getYaw();
        if (currentRotationPlan.clientLook() && SharedClass.player() != null) {
            this.setHeadYaw(yaw);
            this.setBodyYaw(yaw);
        }
        return yaw;
    }

    @ModifyExpressionValue(method={"sendMovementPackets", "tick"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getPitch()F")})
    private float silentRotationPitch(float original) {
        RotationPlan rotation = RotationManager.getInstance().getCurrentRotationPlan();
        if (rotation == null) {
            return original;
        }
        Rotation currentRotation = RotationManager.getInstance().getRotation();
        if (!currentRotation.isValid()) {
            return original;
        }
        return currentRotation.getPitch();
    }

    @Redirect(method={"tickMovementInput"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F"), require=0)
    private float freeLookRenderYaw(ClientPlayerEntity instance) {
        if (FreeLookComponent.isActive()) {
            return MinecraftClient.getInstance().gameRenderer.getCamera().getYaw();
        }

        return instance.getYaw();
    }

    @Redirect(method={"tickMovementInput"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getPitch()F"), require=0)
    private float freeLookRenderPitch(ClientPlayerEntity instance) {
        if (FreeLookComponent.isActive()) {
            return MinecraftClient.getInstance().gameRenderer.getCamera().getPitch();
        }

        return instance.getPitch();
    }

    @Inject(method={"sendMovementPackets"}, at={@At(value="HEAD")}, cancellable=true)
    private void preMotion(CallbackInfo ci) {
        MotionEvent.MotionEventData event = new MotionEvent.MotionEventData(this.getX(), this.getY(), this.getZ(), this.getYaw(1.0f), this.getPitch(1.0f), this.isOnGround());
        if (MotionEvent.getInstance().call(event)) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method={"tickMovement"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;canSprint()Z")})
    private boolean sprintEventTick(boolean original) {
        return this.sprintHook(original);
    }

    @ModifyExpressionValue(method={"tickMovement"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/KeyBinding;isPressed()Z")})
    private boolean sprintEventInput(boolean original) {
        return this.sprintHook(original);
    }

    @Inject(method={"pushOutOfBlocks"}, at={@At(value="HEAD")}, cancellable=true)
    private void noPushByBlocksHook(double x, double d, CallbackInfo ci) {
        if (NoPush.getInstance().cancelBlock()) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method={"tickMovement"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z")}, require=0)
    private boolean tickMovementHook(boolean original) {
        if (NoSlow.getInstance().doUseNoSlow()) {
            return false;
        }
        return original;
    }

    @ModifyExpressionValue(method={"canStartSprinting"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z")})
    private boolean sprintAffectStartHook(boolean original) {
        if (NoSlow.getInstance().isEnabled()) {
            return false;
        }
        return original;
    }

    @Inject(method={"closeHandledScreen"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayNetworkHandler;sendPacket(Lnet/minecraft/network/packet/Packet;)V")}, cancellable=true)
    private void onCloseHandledScreen(CallbackInfo ci) {
        if (CloseScreenEvent.getInstance().call()) {
            ci.cancel();
        }
    }

    @Unique
    private boolean sprintHook(boolean origin) {
        return SprintEvent.getInstance().call(new SprintEvent.SprintEventData(new DirectionalInput(this.input), origin));
    }
}

