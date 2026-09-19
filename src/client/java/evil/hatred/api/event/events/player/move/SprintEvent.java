package evil.hatred.api.event.events.player.move;

import evil.hatred.api.event.events.Event;
import evil.hatred.api.utils.player.DirectionalInput;
import lombok.Generated;

public class SprintEvent
extends Event<SprintEvent.SprintEventData> {
    private static final SprintEvent instance = new SprintEvent();

    @Override
    public boolean call(SprintEventData any) {
        super.call(any);
        return any.isSprint();
    }

    @Generated
    public static SprintEvent getInstance() {
        return instance;
    }

    public static class SprintEventData {
        private boolean sprint = false;
        private final DirectionalInput directionalInput;

        @Generated
        public void setSprint(boolean sprint) {
            this.sprint = sprint;
        }

        @Generated
        public boolean isSprint() {
            return this.sprint;
        }

        @Generated
        public DirectionalInput getDirectionalInput() {
            return this.directionalInput;
        }

        @Generated
        public SprintEventData(DirectionalInput directionalInput) {
            this(directionalInput, false);
        }

        public SprintEventData(DirectionalInput directionalInput, boolean sprint) {
            this.directionalInput = directionalInput;
            this.sprint = sprint;
        }
    }
}
