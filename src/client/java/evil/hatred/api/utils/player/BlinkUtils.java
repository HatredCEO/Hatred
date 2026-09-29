package evil.hatred.api.utils.player;

import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.other.NetworkUtil;
import net.minecraft.network.packet.Packet;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class BlinkUtils implements QuickImports {
    private static final BlinkUtils INSTANCE = new BlinkUtils();
    private static final String DEFAULT_SESSION = "default";
    private static final String NETWORK_STOP_SESSION = "network_stop";
    private static final ScheduledExecutorService NETWORK_STOP_EXEC = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "BlinkUtils-NetworkStop");
        thread.setDaemon(true);
        return thread;
    });

    private final List<Packet<?>> queuedPackets = new CopyOnWriteArrayList<>();
    private volatile String activeSession = null;
    private volatile long networkStopUntilMs = 0L;
    private volatile long networkStopSequence = 0L;
    private boolean registered = false;

    private BlinkUtils() {
    }

    public static BlinkUtils getInstance() {
        return INSTANCE;
    }

    public synchronized void registerEventListener() {
        if (registered) {
            return;
        }
        PacketEvent.getInstance().subscribe(new Listener<>(this::onPacket));
        registered = true;
    }

    private boolean shouldBypassBlink() {
        if (mc.isInSingleplayer()) {
            return true;
        }
        return mc.player == null || mc.world == null;
    }

    public boolean isBlinking() {
        return this.activeSession != null;
    }

    private String normalizeSessionKey(String session) {
        String s = Objects.requireNonNullElse(session, DEFAULT_SESSION).trim();
        return s.isEmpty() ? DEFAULT_SESSION : s;
    }

    public synchronized boolean startSession(String session) {
        registerEventListener();
        String normalized = normalizeSessionKey(session);
        if (this.activeSession == null) {
            this.activeSession = normalized;
            return true;
        }
        return this.activeSession.equals(normalized);
    }

    public void stopSessionAndFlush(String session) {
        boolean isNetworkStop = NETWORK_STOP_SESSION.equals(this.normalizeSessionKey(session));
        if (!this.deactivateSession(session)) {
            return;
        }
        if (!(isNetworkStop || this.queuedPackets.isEmpty() || this.shouldBypassBlink())) {
            this.queuedPackets.forEach(packet -> {
                if (!this.isPassThroughPacket(packet)) {
                    NetworkUtil.sendSilentPacket(packet);
                }
            });
        }
        this.queuedPackets.clear();
    }

    private synchronized boolean deactivateSession(String session) {
        String normalized = this.normalizeSessionKey(session);
        if (this.activeSession == null || !this.activeSession.equals(normalized)) {
            return false;
        }
        this.activeSession = null;
        if (NETWORK_STOP_SESSION.equals(normalized)) {
            this.networkStopUntilMs = 0L;
        }
        return true;
    }

    private void onPacket(PacketEvent.PacketEventData event) {
        if (this.shouldBypassBlink() || !this.isBlinking()) {
            return;
        }
        if (event.isReceive()) {
            return;
        }
        Packet<?> packet = event.packet();
        if (this.isPassThroughPacket(packet)) {
            return;
        }
        if (this.isNetworkStopActive()) {
            if (this.isNetworkStopExpired()) {
                this.cancelNetworkStop();
                return;
            }
            PacketEvent.getInstance().setCancel(true);
            return;
        }
        this.queuedPackets.add(packet);
        PacketEvent.getInstance().setCancel(true);
    }

    private boolean isPassThroughPacket(Packet<?> packet) {
        if (packet == null) {
            return true;
        }
        String name = packet.getClass().getSimpleName();
        return name.contains("Query") || name.contains("Status") || name.contains("Ping");
    }

    public void suspendNetworkFor(long durationMs) {
        registerEventListener();
        long d = Math.max(1L, durationMs);
        long seq;
        synchronized (this) {
            this.activeSession = NETWORK_STOP_SESSION;
            this.queuedPackets.clear();
            this.networkStopUntilMs = System.currentTimeMillis() + d;
            seq = ++this.networkStopSequence;
        }
        NETWORK_STOP_EXEC.schedule(() -> finishNetworkStop(seq), d, TimeUnit.MILLISECONDS);
    }

    private void finishNetworkStop(long sequence) {
        synchronized (this) {
            if (!this.isNetworkStopActive()) {
                return;
            }
            if (sequence >= 0L && sequence != this.networkStopSequence) {
                return;
            }
            this.activeSession = null;
            this.networkStopUntilMs = 0L;
            this.queuedPackets.clear();
        }
    }

    public void cancelNetworkStop() {
        this.finishNetworkStop(-1L);
    }

    private boolean isNetworkStopActive() {
        return NETWORK_STOP_SESSION.equals(this.activeSession);
    }

    private boolean isNetworkStopExpired() {
        return this.networkStopUntilMs > 0L && System.currentTimeMillis() >= this.networkStopUntilMs;
    }

    public String getActiveSession() {
        return this.activeSession;
    }
}
