package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.color.ColorUtil;
import evil.hatred.api.utils.color.UIColors;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.display.BoxRender.Render;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@ModuleRegister(name = "Fake Lag", category = Category.PLAYER)
public class FakeLag extends Module {
    private static final FakeLag INSTANCE = new FakeLag();

    private final SliderSetting resetTime = new SliderSetting("Reset time").value(100.0f).range(0.0f, 1000.0f).step(10.0f);
    private final BooleanSetting render = new BooleanSetting("Render").value(true);
    private final BooleanSetting resetOnKnockback = new BooleanSetting("Reset on knockback").value(true);
    private final Queue<Packet<?>> packets = new ConcurrentLinkedQueue<>();
    private final TimerUtil timerUtil = new TimerUtil();

    private Vec3d lastPos = Vec3d.ZERO;
    private boolean releasingPackets;

    private FakeLag() {
        this.addSettings(new Setting<?>[]{this.resetTime, this.render, this.resetOnKnockback});
    }

    @Override
    public void onEvent() {
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> this.onTick()));
        EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<>(this::onPacket));
        EventListener renderEvent = Render3DEvent.getInstance().subscribe(new Listener<>(event -> this.onRender()));
        this.addEvents(tickEvent, packetEvent, renderEvent);
    }

    @Override
    public void onEnable() {
        this.timerUtil.reset();
        this.updateLastPos();
    }

    @Override
    public void onDisable() {
        this.resetFakeLag();
    }

    private void onTick() {
        if (!this.cancelWork() && this.timerUtil.finished(this.resetTime.getValue().longValue())) {
            this.resetFakeLag();
        }
    }

    private void onPacket(PacketEvent.PacketEventData event) {
        if (this.cancelWork()) {
            return;
        }

        Packet<?> packet = event.packet();
        if (event.isReceive()) {
            if (packet instanceof ExplosionS2CPacket) {
                this.resetFakeLag();
                return;
            }

            if (packet instanceof EntityVelocityUpdateS2CPacket velocityPacket
                    && mc.player != null
                    && velocityPacket.getEntityId() == mc.player.getId()
                    && this.resetOnKnockback.getValue()) {
                this.resetFakeLag();
            }
            return;
        }

        if (!event.isSend()) {
            return;
        }

        if (this.shouldReleaseBefore(packet)) {
            this.resetFakeLag();
            return;
        }

        if (!this.releasingPackets) {
            this.packets.add(packet);
            PacketEvent.getInstance().setCancel(true);
        }
    }

    private void onRender() {
        if (this.cancelWork() || !this.render.getValue() || mc.player == null) {
            return;
        }

        Entity player = mc.player;
        float x = (float) this.lastPos.x;
        float y = (float) this.lastPos.y + 1.0f;
        float z = (float) this.lastPos.z;
        float width = player.getWidth();
        float height = player.getHeight();
        RenderUtil.BOX.drawBox(
                x,
                y,
                z,
                x + width,
                y + height,
                z + width,
                3.0f,
                ColorUtil.setAlpha(UIColors.primary(), 200),
                Render.STRIPED,
                width / 5.5f
        );
    }

    private boolean shouldReleaseBefore(Packet<?> packet) {
        return packet instanceof PlayerInteractEntityC2SPacket
                || packet instanceof UpdateSelectedSlotC2SPacket
                || packet instanceof HandSwingC2SPacket
                || packet instanceof PlayerInteractBlockC2SPacket
                || packet instanceof PlayerInteractItemC2SPacket
                || packet instanceof ClickSlotC2SPacket;
    }

    private boolean cancelWork() {
        return mc.isInSingleplayer() || mc.player == null;
    }

    private void resetFakeLag() {
        this.releasingPackets = true;
        while (!this.packets.isEmpty()) {
            this.sendPacket(this.packets.poll());
        }
        this.releasingPackets = false;
        this.timerUtil.reset();
        this.updateLastPos();
    }

    private void updateLastPos() {
        if (mc.player != null) {
            this.lastPos = mc.player.getPos();
        }
    }

    public static FakeLag getInstance() {
        return INSTANCE;
    }
}
