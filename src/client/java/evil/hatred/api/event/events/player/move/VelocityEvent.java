package evil.hatred.api.event.events.player.move;

import evil.hatred.api.event.events.Event;
import lombok.Generated;
import net.minecraft.util.math.Vec3d;

public class VelocityEvent
extends Event<VelocityEvent.VelocityEventData> {
    private static final VelocityEvent instance = new VelocityEvent();

    @Generated
    public static VelocityEvent getInstance() {
        return instance;
    }

    public static class VelocityEventData {
        private Vec3d movementInput;
        private float speed;
        private float yaw;
        private Vec3d velocity;

        @Generated
        public Vec3d getMovementInput() {
            return this.movementInput;
        }

        @Generated
        public float getSpeed() {
            return this.speed;
        }

        @Generated
        public float getYaw() {
            return this.yaw;
        }

        @Generated
        public Vec3d getVelocity() {
            return this.velocity;
        }

        @Generated
        public VelocityEventData(Vec3d movementInput, float speed, float yaw, Vec3d velocity) {
            this.movementInput = movementInput;
            this.speed = speed;
            this.yaw = yaw;
            this.velocity = velocity;
        }

        @Generated
        public void setMovementInput(Vec3d movementInput) {
            this.movementInput = movementInput;
        }

        @Generated
        public void setVelocity(Vec3d velocity) {
            this.velocity = velocity;
        }
    }
}
