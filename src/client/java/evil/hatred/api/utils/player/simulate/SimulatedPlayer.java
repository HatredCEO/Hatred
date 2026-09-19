package evil.hatred.api.utils.player.simulate;

import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.client.input.Input;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class SimulatedPlayer implements QuickImports {
    public final PlayerEntity player;
    public final SimulatedPlayerInput input;
    public Vec3d pos;
    public Vec3d velocity;
    public Box boundingBox;
    public float yaw;
    public float pitch;
    public boolean sprinting;
    public float fallDistance;
    public int jumpingCooldown;
    public boolean isJumping;
    public boolean isFallFlying;
    public boolean onGround;
    public boolean horizontalCollision;
    public boolean verticalCollision;
    public boolean touchingWater;
    public boolean isSwimming;
    public boolean submergedInWater;

    public SimulatedPlayer(PlayerEntity player, SimulatedPlayerInput input) {
        this.player = player;
        this.input = input;
        this.pos = player.getPos();
        this.velocity = player.getVelocity();
        this.boundingBox = player.getBoundingBox();
        this.yaw = player.getYaw();
        this.pitch = player.getPitch();
        this.sprinting = player.isSprinting();
        this.fallDistance = player.fallDistance;
        this.isFallFlying = player.isGliding();
        this.onGround = player.isOnGround();
        this.horizontalCollision = player.horizontalCollision;
        this.verticalCollision = player.verticalCollision;
        this.touchingWater = player.isTouchingWater();
        this.isSwimming = player.isSwimming();
        this.submergedInWater = player.isSubmergedInWater();
    }

    public static SimulatedPlayer simulateLocalPlayer(int ticks) {
        SimulatedPlayer simulatedPlayer = fromClientPlayer(SimulatedPlayerInput.fromClientPlayer(mc.player.input.playerInput));

        for (int i = 0; i < ticks; i++) {
            simulatedPlayer.tick();
        }

        return simulatedPlayer;
    }

    public static SimulatedPlayer fromClientPlayer(SimulatedPlayerInput input) {
        return new SimulatedPlayer(mc.player, input);
    }

    public void tick() {
        input.update();
        isJumping = input.playerInput.jump();

        if (onGround && isJumping && jumpingCooldown == 0) {
            velocity = new Vec3d(velocity.x, 0.42, velocity.z);
            onGround = false;
            jumpingCooldown = 10;
        }

        Vec3d requestedVelocity = velocity;
        Vec3d allowedVelocity = player.adjustMovementForCollisions(requestedVelocity);

        horizontalCollision = allowedVelocity.x != requestedVelocity.x || allowedVelocity.z != requestedVelocity.z;
        verticalCollision = allowedVelocity.y != requestedVelocity.y;

        if (jumpingCooldown > 0) {
            jumpingCooldown--;
        }

        pos = pos.add(allowedVelocity);
        boundingBox = boundingBox.offset(allowedVelocity);
        onGround = verticalCollision && requestedVelocity.y < 0.0;

        if (onGround) {
            fallDistance = 0.0f;
            velocity = new Vec3d(allowedVelocity.x * 0.91, 0.0, allowedVelocity.z * 0.91);
            return;
        }

        if (allowedVelocity.y < 0.0) {
            fallDistance -= (float) allowedVelocity.y;
        }

        double nextY = verticalCollision ? 0.0 : (allowedVelocity.y - 0.08) * 0.98;
        velocity = new Vec3d(allowedVelocity.x * 0.91, nextY, allowedVelocity.z * 0.91);
    }

    public Vec3d pos() {
        return pos;
    }

    @Override
    public SimulatedPlayer clone() {
        SimulatedPlayer clone = new SimulatedPlayer(player, input);
        clone.pos = pos;
        clone.velocity = velocity;
        clone.boundingBox = boundingBox;
        clone.yaw = yaw;
        clone.pitch = pitch;
        clone.sprinting = sprinting;
        clone.fallDistance = fallDistance;
        clone.jumpingCooldown = jumpingCooldown;
        clone.isJumping = isJumping;
        clone.isFallFlying = isFallFlying;
        clone.onGround = onGround;
        clone.horizontalCollision = horizontalCollision;
        clone.verticalCollision = verticalCollision;
        clone.touchingWater = touchingWater;
        clone.isSwimming = isSwimming;
        clone.submergedInWater = submergedInWater;
        return clone;
    }

    public static class SimulatedPlayerInput extends Input {
        public boolean forceSafeWalk = false;
        public float movementForward;
        public float movementSideways;
        public PlayerInput playerInput;
        public static final double MAX_WALKING_SPEED = 0.121;

        public SimulatedPlayerInput(PlayerInput input) {
            this.playerInput = input;
        }

        public void update() {
            if (playerInput.forward() != playerInput.backward()) {
                movementForward = playerInput.forward() ? 1.0f : -1.0f;
            } else {
                movementForward = 0.0f;
            }
            if (playerInput.left() == playerInput.right()) {
                movementSideways = 0.0f;
            } else {
                movementSideways = playerInput.left() ? 1.0f : -1.0f;
            }
            if (playerInput.sneak()) {
                movementSideways *= 0.3f;
                movementForward *= 0.3f;
            }
        }

        public static SimulatedPlayerInput fromClientPlayer(PlayerInput input) {
            return new SimulatedPlayerInput(input);
        }
    }
}
