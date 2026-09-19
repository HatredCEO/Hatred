package evil.hatred.api.event.events.other;

import evil.hatred.api.event.events.Event;

public final class FramebufferResizeEvent extends Event<FramebufferResizeEvent> {
	public static final FramebufferResizeEvent INSTANCE = new FramebufferResizeEvent();

	private FramebufferResizeEvent() {
	}
}

