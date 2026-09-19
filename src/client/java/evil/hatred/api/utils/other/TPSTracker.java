package evil.hatred.api.utils.other;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.util.math.MathHelper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayDeque;

public final class TPSTracker implements QuickImports {
    private static final TPSTracker INSTANCE = new TPSTracker();
    private final ArrayDeque<Float> tpsSamples = new ArrayDeque<>(20);
    private long lastPacketTime;
    private long tickInterval = 1000L;
    private float currentTps = 20.0f;
    private boolean loaded;

    @Compile
    public void load() {
        if (this.loaded) {
            return;
        }
        EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<PacketEvent.PacketEventData>(event -> {
            if (event.isReceive() && event.packet() instanceof WorldTimeUpdateS2CPacket) {
                long now = System.currentTimeMillis();
                if (this.lastPacketTime != 0L) {
                    long delta = now - this.lastPacketTime;
                    this.tickInterval = Math.max(250L, Math.min(10000L, delta));
                    if (this.tpsSamples.size() >= 20) {
                        this.tpsSamples.poll();
                    }
                    this.tpsSamples.add(20.0f * (1000.0f / (float)this.tickInterval));
                    float sum = 0.0f;
                    for (Float sample : this.tpsSamples) {
                        sum += MathHelper.clamp(sample, 0.0f, 20.0f);
                    }
                    if (!this.tpsSamples.isEmpty()) {
                        this.currentTps = sum / this.tpsSamples.size();
                    }
                }
                this.lastPacketTime = now;
            }
        }));
        this.loaded = true;
    }

    public float getTps() {
        return round(MathHelper.clamp(this.currentTps, 0.0f, 20.0f));
    }

    public float getTickMultiplier() {
        if (this.tickInterval <= 0L) {
            return 1.0f;
        }
        return MathHelper.clamp((float)this.tickInterval / 1000.0f, 1.0f, 3.0f);
    }

    public long adjustForTps(long delay) {
        if (delay <= 0L) {
            return 0L;
        }
        return Math.max(1L, Math.round(delay * this.getTickMultiplier()));
    }

    public int getPing() {
        if (mc.getNetworkHandler() == null || mc.player == null) {
            return 0;
        }
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    private static float round(double value) {
        return new BigDecimal(value).setScale(2, RoundingMode.HALF_UP).floatValue();
    }

    public static TPSTracker getInstance() {
        return INSTANCE;
    }

    private TPSTracker() {
    }
}
