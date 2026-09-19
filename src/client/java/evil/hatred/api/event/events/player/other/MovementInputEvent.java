package evil.hatred.api.event.events.player.other;

import evil.hatred.api.event.events.Event;
import evil.hatred.api.utils.player.DirectionalInput;
import lombok.Generated;
import net.minecraft.util.PlayerInput;

public class MovementInputEvent
extends Event<MovementInputEvent.MovementInputEventData> {
    private static final MovementInputEvent instance = new MovementInputEvent();

    @Generated
    public static MovementInputEvent getInstance() {
        return instance;
    }

    public static class MovementInputEventData {
        private final PlayerInput playerInput;
        private boolean jump;
        private boolean sneak;
        private DirectionalInput directionalInput;

        @Generated
        public PlayerInput getPlayerInput() {
            return this.playerInput;
        }

        @Generated
        public boolean isJump() {
            return this.jump;
        }

        @Generated
        public boolean isSneak() {
            return this.sneak;
        }

        @Generated
        public DirectionalInput getDirectionalInput() {
            return this.directionalInput;
        }

        @Generated
        public MovementInputEventData(PlayerInput playerInput, boolean jump, boolean sneak, DirectionalInput directionalInput) {
            this.playerInput = playerInput;
            this.jump = jump;
            this.sneak = sneak;
            this.directionalInput = directionalInput;
        }

        @Generated
        public void setJump(boolean jump) {
            this.jump = jump;
        }

        @Generated
        public void setSneak(boolean sneak) {
            this.sneak = sneak;
        }
    }
}
