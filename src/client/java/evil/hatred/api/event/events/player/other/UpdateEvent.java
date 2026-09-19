package evil.hatred.api.event.events.player.other;

import evil.hatred.api.event.events.Event;

public final class UpdateEvent extends Event<UpdateEvent> {
	public static final UpdateEvent INSTANCE = new UpdateEvent();

	private UpdateEvent() {
	}

	public static UpdateEvent getInstance() {
		return INSTANCE;
	}
}

