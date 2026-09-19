/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.MovementType
 *  net.minecraft.util.math.Vec3d
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package evil.hatred.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import evil.hatred.api.event.events.player.move.VelocityEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.player.MoveUtil;
import evil.hatred.client.modules.impl.combat.Hitbox;
import evil.hatred.client.modules.impl.movement.NoPush;
import evil.hatred.client.modules.impl.other.AntiTrap;
import evil.hatred.client.modules.impl.other.FakePlayer;
import evil.hatred.client.modules.impl.render.Removals;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Entity.class})
public abstract class MixinEntity {
    @Inject(method={"canHit"}, at={@At(value="HEAD")}, cancellable=true)
    private void antiTrapCanHitHook(CallbackInfoReturnable<Boolean> cir) {
        AntiTrap antiTrap = AntiTrap.getInstance();
        if (antiTrap.shouldIgnore((Entity)(Object)this) && !antiTrap.allowAttack()) {
            cir.setReturnValue(false);
        }
    }

    @ModifyExpressionValue(method={"updateMovementInFluid"}, at={@At(value="INVOKE", target="Lnet/minecraft/fluid/FluidState;getVelocity(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/Vec3d;")})
    private Vec3d noPushInLiquidsHook(Vec3d original) {
        if ((Entity)(Object)this != SharedClass.player()) {
            return original;
        }
        return !NoPush.getInstance().cancelLiquids() ? original : Vec3d.ZERO;
    }

    @Inject(method={"isGlowing"}, at={@At(value="HEAD")}, cancellable=true)
    public void cancelGlowingHook(CallbackInfoReturnable<Boolean> cir) {
        if (Removals.getInstance().isGlowEffect()) {
            cir.setReturnValue(false);
        }
    }

    @ModifyExpressionValue(method={"move"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/Entity;isControlledByPlayer()Z")})
    private boolean fixFallDistance(boolean original) {
        if ((Entity)(Object)this == SharedClass.player()) {
            return false;
        }
        return original;
    }

    @Redirect(method={"updateVelocity"}, at=@At(value="INVOKE", target="Lnet/minecraft/entity/Entity;movementInputToVelocity(Lnet/minecraft/util/math/Vec3d;FF)Lnet/minecraft/util/math/Vec3d;"))
    public Vec3d updateVelocityHook(Vec3d movementInput, float speed, float yaw) {
        if ((Entity)(Object)this == SharedClass.player()) {
            VelocityEvent.VelocityEventData event = new VelocityEvent.VelocityEventData(movementInput, speed, yaw, MoveUtil.movementInputToVelocity(movementInput, speed, yaw));
            VelocityEvent.getInstance().call(event);
            return event.getVelocity();
        }
        return MoveUtil.movementInputToVelocity(movementInput, speed, yaw);
    }

    @Inject(method={"pushAwayFrom"}, at={@At(value="HEAD")}, cancellable=true)
    private void noPushEntitiesHook(Entity entity, CallbackInfo ci) {
        FakePlayer fakePlayerModule = FakePlayer.getInstance();
        if (fakePlayerModule.isFakePlayer((Entity)(Object)this) || fakePlayerModule.isFakePlayer(entity)) {
            ci.cancel();
            return;
        }

        if ((Entity)(Object)this != SharedClass.player()) {
            return;
        }
        if (NoPush.getInstance().cancelEntity()) {
            ci.cancel();
        }
    }

    @Inject(method={"scheduleVelocityUpdate"}, at={@At(value="HEAD")}, cancellable=true)
    private void noPushBlocksHook(CallbackInfo ci) {
        if ((Entity)(Object)this != SharedClass.player()) {
            return;
        }
        if (NoPush.getInstance().cancelBlock()) {
            ci.cancel();
        }
    }

    @Inject(method={"move"}, at={@At(value="HEAD")}, cancellable=true)
    private void noPushOutOfBlockHook(MovementType type, Vec3d movement, CallbackInfo ci) {
        if ((Entity)(Object)this != SharedClass.player()) {
            return;
        }
        if (!NoPush.getInstance().cancelBlock()) {
            return;
        }
        if (type == MovementType.SELF && movement.lengthSquared() < 0.001 && ((Entity)(Object)this).isInsideWall()) {
            ci.cancel();
        }
    }

    @Inject(method={"getTargetingMargin"}, at={@At(value="RETURN")}, cancellable=true)
    private void hitboxMarginHook(CallbackInfoReturnable<Float> cir) {
        float extraMargin = Hitbox.getInstance().getAdditionalMargin((Entity)(Object)this);
        if (extraMargin > 0.0f) {
            cir.setReturnValue(cir.getReturnValue() + extraMargin);
        }
    }
}

