package evil.hatred.api.event.events.player.world;

import evil.hatred.api.event.events.Event;
import lombok.Generated;
import net.minecraft.entity.Entity;

public class AttackEvent
extends Event<AttackEvent.AttackEventData> {
    private static final AttackEvent instance = new AttackEvent();

    @Generated
    public static AttackEvent getInstance() {
        return instance;
    }

    public record AttackEventData(Entity entity) {
    }
}
