
package evil.hatred.api.event.events.client;

import evil.hatred.api.event.events.Event;
import lombok.Generated;

public class GameLoopEvent
extends Event<GameLoopEvent> {
    private static final GameLoopEvent instance = new GameLoopEvent();

    @Generated
    public static GameLoopEvent getInstance() {
        return instance;
    }
}

