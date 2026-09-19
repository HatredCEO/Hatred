/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package evil.hatred.api.event.events.player.move;

import evil.hatred.api.event.events.Event;
import lombok.Generated;

public class TravelEvent
extends Event<TravelEvent> {
    private static final TravelEvent instance = new TravelEvent();

    @Generated
    public static TravelEvent getInstance() {
        return instance;
    }
}

