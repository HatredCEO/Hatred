/*
 * Decompiled with CFR 0.152.
 */
package evil.hatred.api.event.interfaces;

import evil.hatred.api.event.Listener;

public interface Cacheable<T> {
    public Listener<T>[] getCache();
}
