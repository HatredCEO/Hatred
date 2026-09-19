/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package evil.hatred.api.event.events.client;

import evil.hatred.api.event.events.Event;
import lombok.Generated;

public class TickEvent
extends Event<TickEvent> {
    private static final TickEvent instance = new TickEvent();

    @Generated
    public static TickEvent getInstance() {
        return instance;
    }
}

