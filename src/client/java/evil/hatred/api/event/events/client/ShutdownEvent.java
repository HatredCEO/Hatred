package evil.hatred.api.event.events.client;

import evil.hatred.api.event.events.Event;

public final class ShutdownEvent extends Event<ShutdownEvent> {
	public static final ShutdownEvent INSTANCE = new ShutdownEvent();

	private ShutdownEvent() {
	}
}

