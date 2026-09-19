package evil.hatred.api.event.events.render;

import evil.hatred.api.event.events.Event;
import net.minecraft.client.gui.DrawContext;

public final class Render2DEvent extends Event<Render2DEvent.Data> {
	public static final Render2DEvent INSTANCE = new Render2DEvent();

	private Render2DEvent() {
	}

	public record Data(DrawContext graphics, float partialTick) {
	}
}

