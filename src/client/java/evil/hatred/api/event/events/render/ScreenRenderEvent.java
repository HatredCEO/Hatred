package evil.hatred.api.event.events.render;

import evil.hatred.api.event.events.Event;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public final class ScreenRenderEvent extends Event<ScreenRenderEvent.Data> {
    public static final ScreenRenderEvent INSTANCE = new ScreenRenderEvent();

    private ScreenRenderEvent() {
    }

    public record Data(Screen screen, DrawContext graphics, int mouseX, int mouseY, float partialTick) {
    }
}
