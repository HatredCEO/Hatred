package evil.hatred.api.event.events.other;

import evil.hatred.api.event.events.Event;

public final class WindowResizeEvent extends Event<WindowResizeEvent> {
	public static final WindowResizeEvent INSTANCE = new WindowResizeEvent();

	private WindowResizeEvent() {
	}
}

