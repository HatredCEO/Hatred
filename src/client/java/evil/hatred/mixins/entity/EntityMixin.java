package evil.hatred.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import evil.hatred.api.event.events.player.move.VelocityEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.client.modules.impl.movement.NoPush;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Shadow
	protected static Vec3d movementInputToVelocity(Vec3d movementInput, float speed, float yaw) {
		throw new AssertionError();
	}

	@ModifyExpressionValue(
		method = "updateMovementInFluid",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/fluid/FluidState;getVelocity(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/Vec3d;"
		)
	)
	private Vec3d noPushInLiquidsHook(Vec3d original) {
		if ((Object) this != SharedClass.player()) {
			return original;
		}
		return NoPush.getInstance().cancelLiquids() ? Vec3d.ZERO : original;
	}

	@ModifyExpressionValue(
		method = "move",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/Entity;isControlledByPlayer()Z"
		)
	)
	private boolean fixFallDistance(boolean original) {
		if ((Object) this == SharedClass.player()) {
			return false;
		}
		return original;
	}

	@Redirect(
		method = "updateVelocity",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/Entity;movementInputToVelocity(Lnet/minecraft/util/math/Vec3d;FF)Lnet/minecraft/util/math/Vec3d;"
		)
	)
	public Vec3d updateVelocityHook(Vec3d movementInput, float speed, float yaw) {
		if ((Object) this == SharedClass.player()) {
			VelocityEvent.VelocityEventData event = new VelocityEvent.VelocityEventData(movementInput, speed, yaw, movementInputToVelocity(movementInput, speed, yaw));
			VelocityEvent.getInstance().call(event);
			return event.getVelocity();
		}
		return movementInputToVelocity(movementInput, speed, yaw);
	}

	@Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
	private void noPushEntitiesHook(Entity entity, CallbackInfo ci) {
		if ((Object) this != SharedClass.player()) {
			return;
		}
		if (NoPush.getInstance().cancelEntity()) {
			ci.cancel();
		}
	}

	@Inject(method = "scheduleVelocityUpdate", at = @At("HEAD"), cancellable = true)
	private void noPushBlocksHook(CallbackInfo ci) {
		if ((Object) this != SharedClass.player()) {
			return;
		}
		if (NoPush.getInstance().cancelBlock()) {
			ci.cancel();
		}
	}

	@Inject(method = "move", at = @At("HEAD"), cancellable = true)
	private void noPushOutOfBlockHook(MovementType type, Vec3d movement, CallbackInfo ci) {
		if ((Object) this != SharedClass.player()) {
			return;
		}
		if (!NoPush.getInstance().cancelBlock()) {
			return;
		}
		if (type == MovementType.PISTON && movement.lengthSquared() < 0.001D && ((Entity) (Object) this).isInsideWall()) {
			ci.cancel();
		}
	}
}


