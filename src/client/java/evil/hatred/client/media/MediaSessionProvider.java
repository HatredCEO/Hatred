package evil.hatred.client.media;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MediaSessionProvider {
    public static final MediaSessionProvider INSTANCE = new MediaSessionProvider();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Hatred-MediaSession");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicBoolean refreshing = new AtomicBoolean();
    private volatile MediaInfo current = MediaInfo.EMPTY;
    private volatile long nextRefresh;
    private volatile long anchorPosition;
    private volatile long anchorTime;

    private MediaSessionProvider() {}

    public MediaInfo getCurrent() {
        long now = System.currentTimeMillis();
        if (now >= nextRefresh && refreshing.compareAndSet(false, true)) {
            nextRefresh = now + 150L;
            executor.execute(() -> {
                try {
                    MediaInfo fetched = NativeMediaInfo.getCurrentMedia();
                    anchorPosition = Math.max(0L, fetched.positionSeconds()) * 1000L;
                    anchorTime = System.currentTimeMillis();
                    current = fetched;
                } finally { refreshing.set(false); }
            });
        }
        return current;
    }

    public long positionMillis(MediaInfo media) {
        long value = media == current ? anchorPosition + (media.playing() ? Math.max(0L, System.currentTimeMillis() - anchorTime) : 0L)
                : Math.max(0L, media.positionSeconds()) * 1000L;
        long duration = Math.max(0L, media.durationSeconds()) * 1000L;
        return duration > 0L ? Math.min(value, duration) : value;
    }
}
