/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.client.input.KeyboardInput
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.util.math.Vec3d
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 */
package evil.hatred.mixins.input;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import evil.hatred.api.event.events.player.move.SprintEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.player.DirectionalInput;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import evil.hatred.client.modules.impl.combat.KillAura;
import evil.hatred.mixins.input.MixinInput;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={KeyboardInput.class})
public class MixinKeyboardInput
extends MixinInput {
    @ModifyExpressionValue(method={"tick"}, at={@At(value="NEW", target="(ZZZZZZZ)Lnet/minecraft/util/PlayerInput;")})
    private PlayerInput onTick(PlayerInput original) {
        MovementInputEvent.MovementInputEventData movementInputEvent = new MovementInputEvent.MovementInputEventData(original, original.jump(), original.sneak(), new DirectionalInput(original));
        MovementInputEvent.getInstance().call(movementInputEvent);
        DirectionalInput untransformedDirectionalInput = movementInputEvent.getDirectionalInput();
        DirectionalInput directionalInput = this.transformDirection(untransformedDirectionalInput);
        SprintEvent.SprintEventData sprintEvent = new SprintEvent.SprintEventData(directionalInput, original.sprint());
        SprintEvent.getInstance().call(sprintEvent);
        this.untransformed = new PlayerInput(untransformedDirectionalInput.isForwards(), untransformedDirectionalInput.isBackwards(), untransformedDirectionalInput.isLeft(), untransformedDirectionalInput.isRight(), original.jump(), original.sneak(), sprintEvent.isSprint());
        return new PlayerInput(directionalInput.isForwards(), directionalInput.isBackwards(), directionalInput.isLeft(), directionalInput.isRight(), movementInputEvent.isJump(), movementInputEvent.isSneak(), sprintEvent.isSprint());
    }

    @Unique
    private DirectionalInput transformDirection(DirectionalInput input) {
        ClientPlayerEntity player = SharedClass.player();
        RotationManager rotationManager = RotationManager.getInstance();
        Rotation rotation = rotationManager.getCurrentRotation();
        RotationPlan rotationPlan = rotationManager.getCurrentRotationPlan();
        if (rotationPlan == null || rotation == null || player == null || !rotationPlan.moveCorrection()) {
            return input;
        }
        float z = KeyboardInput.getMovementMultiplier((boolean)input.isForwards(), (boolean)input.isBackwards());
        float x = KeyboardInput.getMovementMultiplier((boolean)input.isLeft(), (boolean)input.isRight());
        float yaw = rotation.getYaw();
        float direction = player.getYaw();
        if (rotationPlan.provider() instanceof KillAura killAura && killAura.isFocusedMoveCorrection() && (z != 0.0f || x != 0.0f)) {
            Vec3d position = killAura.getTarget() != null ? killAura.getTarget().getPos() : null;
            if (position == null) {
                return input;
            }

            double deltaX = position.x - player.getX();
            double deltaZ = position.z - player.getZ();
            double angleToTarget = MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
            float bestForward = 0.0f;
            float bestStrafe = 0.0f;
            float minDifference = Float.MAX_VALUE;

            for (float forward = -1.0f; forward <= 1.0f; forward += 1.0f) {
                for (float strafe = -1.0f; strafe <= 1.0f; strafe += 1.0f) {
                    if (forward == 0.0f && strafe == 0.0f) {
                        continue;
                    }

                    double moveAngle = MathHelper.wrapDegrees(Math.toDegrees(evil.hatred.api.utils.player.MoveUtil.direction(yaw, forward, strafe)));
                    double difference = Math.abs(MathHelper.wrapDegrees(angleToTarget - moveAngle));
                    difference = Math.min(difference, 360.0 - difference);
                    if (difference < minDifference) {
                        minDifference = (float) difference;
                        bestForward = forward;
                        bestStrafe = strafe;
                    }
                }
            }

            return new DirectionalInput(bestForward, bestStrafe);
        }
        if (rotationPlan.freeMoveCorrection()) {
            float deltaYaw = direction - yaw;
            float radians = deltaYaw * ((float)Math.PI / 180);
            float newX = x * MathHelper.cos((float)radians) - z * MathHelper.sin((float)radians);
            float newZ = z * MathHelper.cos((float)radians) + x * MathHelper.sin((float)radians);
            int movementSideways = Math.round(newX);
            int movementForward = Math.round(newZ);
            return new DirectionalInput(movementForward, movementSideways);
        }
        return input;
    }
}
