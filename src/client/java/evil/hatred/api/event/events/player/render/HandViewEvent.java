package evil.hatred.api.event.events.player.render;

import evil.hatred.api.event.events.Event;
import lombok.Generated;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public class HandViewEvent extends Event<HandViewEvent.HandViewEventData> {
    private static final HandViewEvent INSTANCE = new HandViewEvent();

    @Generated
    public static HandViewEvent getInstance() {
        return INSTANCE;
    }

    public record HandViewEventData(MatrixStack matrices, ItemStack stack, Hand hand) {
    }
}
