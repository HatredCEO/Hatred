package evil.hatred.mixins.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import evil.hatred.api.event.events.player.move.JumpEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import evil.hatred.client.modules.impl.movement.NoPush;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(
		method = "jump",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;getJumpVelocity()F"
		)
	)
	public void onJumping(CallbackInfo ci) {
		if ((Object) this != SharedClass.player()) {
			return;
		}
		JumpEvent.INSTANCE.call();
	}

	@Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
	private void noPushHookByEntity(CallbackInfo ci) {
		if (NoPush.getInstance().cancelEntity()) {
			ci.cancel();
		}
	}

	@ModifyExpressionValue(
		method = "jump",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"
		)
	)
	public float fixJumpVelocity(float original) {
		if ((Object) this != SharedClass.player()) {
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

	@ModifyExpressionValue(
		method = "calcGlidingVelocity",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;getPitch()F"
		)
	)
	private float fixGlidingVelocity(float original) {
		if ((Object) this != SharedClass.player()) {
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

	@ModifyExpressionValue(
		method = "calcGlidingVelocity",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"
		)
	)
	private Vec3d fixGlidingVelocityVector(Vec3d original) {
		if ((Object) this != SharedClass.player()) {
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
