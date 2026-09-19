package evil.hatred.api.event.events.other;

import evil.hatred.api.event.events.Event;
import net.minecraft.client.gui.screen.Screen;
import org.jetbrains.annotations.Nullable;

public final class ScreenEvent extends Event<ScreenEvent.Data> {
	public static final ScreenEvent INSTANCE = new ScreenEvent();

	private ScreenEvent() {
	}

	public record Data(@Nullable Screen screen) {
	}
}

