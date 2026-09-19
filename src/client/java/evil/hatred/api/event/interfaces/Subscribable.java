/*
 * Decompiled with CFR 0.152.
 */
package evil.hatred.api.event.interfaces;

import evil.hatred.api.event.EventListener;

public interface Subscribable<L, T> {
    public EventListener subscribe(L var1);

    public void unsubscribe(L var1);
}
