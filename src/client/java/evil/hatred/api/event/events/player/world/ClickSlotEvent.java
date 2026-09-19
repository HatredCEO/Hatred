package evil.hatred.api.event.events.player.world;

import evil.hatred.api.event.events.Event;
import lombok.Generated;
import net.minecraft.screen.slot.SlotActionType;

public class ClickSlotEvent
extends Event<ClickSlotEvent.ClickSlotEventData> {
    private static final ClickSlotEvent instance = new ClickSlotEvent();

    @Generated
    public static ClickSlotEvent getInstance() {
        return instance;
    }

    public record ClickSlotEventData(SlotActionType slotActionType, int slot, int button, int id) {
    }
}
