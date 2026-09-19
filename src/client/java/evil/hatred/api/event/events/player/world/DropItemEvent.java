package evil.hatred.api.event.events.player.world;

import evil.hatred.api.event.events.Event;
import lombok.Generated;

public class DropItemEvent extends Event<DropItemEvent.DropItemEventData> {
    private static final DropItemEvent INSTANCE = new DropItemEvent();

    @Generated
    public static DropItemEvent getInstance() {
        return INSTANCE;
    }

    public record DropItemEventData(int slot) {
    }
}
