package evil.hatred.api.event.events.player.other;

import evil.hatred.api.event.events.Event;

public final class CloseScreenEvent extends Event<CloseScreenEvent> {
	public static final CloseScreenEvent INSTANCE = new CloseScreenEvent();

	private CloseScreenEvent() {
	}

	public static CloseScreenEvent getInstance() {
		return INSTANCE;
	}
}

