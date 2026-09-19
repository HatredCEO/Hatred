package evil.hatred.api.event.events.client;

import evil.hatred.api.event.events.Event;

public class PostTickEvent extends Event<PostTickEvent> {
    private static final PostTickEvent instance = new PostTickEvent();

    public static PostTickEvent getInstance() {
        return instance;
    }
}
