package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.utils.math.TimerUtil;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@ModuleRegister(name = "Crit Utils", category = Category.COMBAT)
public class CritUtils extends Module {
    private static final CritUtils INSTANCE = new CritUtils();

    private final BooleanSetting web = new BooleanSetting("Web").value(true);
    private final BooleanSetting slowFalling = new BooleanSetting("Slow Falling").value(false);
    private final Queue<Packet<?>> packets = new ConcurrentLinkedQueue<>();
    private final TimerUtil timerUtil = new TimerUtil();
    private boolean releasingPackets;

    private CritUtils() {
        this.addSettings(this.web, this.slowFalling);
    }

    @Override
    public void onEvent() {
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<>(event -> this.onTick()));
        EventListener packetEvent = PacketEvent.getInstance().subscribe(new Listener<>(this::onPacket));
        this.addEvents(tickEvent, packetEvent);
    }

    @Override
    public void onEnable() {
        this.timerUtil.reset();
    }

    @Override
    public void onDisable() {
        this.releasePackets();
    }

    private void onTick() {
        if (mc.player == null || mc.isInSingleplayer()) {
            return;
        }

        if (!this.shouldWork()) {
            if (!this.packets.isEmpty()) {
                this.releasePackets();
            }
            return;
        }

        if (this.timerUtil.finished(0L)) {
            this.releasePackets();
        }
    }

    private void onPacket(PacketEvent.PacketEventData event) {
        if (mc.player == null || mc.isInSingleplayer() || !this.shouldWork()) {
            return;
        }

        Packet<?> packet = event.packet();
        if (event.isReceive()) {
            if (packet instanceof ExplosionS2CPacket) {
                this.releasePackets();
                return;
            }

            if (packet instanceof EntityVelocityUpdateS2CPacket velocityPacket && velocityPacket.getEntityId() == mc.player.getId()) {
                this.releasePackets();
            }
            return;
        }

        if (!event.isSend()) {
            return;
        }

        if (this.shouldReleaseBefore(packet)) {
            this.releasePackets();
            return;
        }

        if (!this.releasingPackets) {
            this.packets.add(packet);
            PacketEvent.getInstance().setCancel(true);
        }
    }

    private boolean shouldReleaseBefore(Packet<?> packet) {
        return packet instanceof PlayerInteractEntityC2SPacket
                || packet instanceof UpdateSelectedSlotC2SPacket
                || packet instanceof HandSwingC2SPacket
                || packet instanceof PlayerInteractBlockC2SPacket
                || packet instanceof PlayerInteractItemC2SPacket
                || packet instanceof ClickSlotC2SPacket;
    }

    private boolean shouldWork() {
        if (mc.player == null || mc.world == null) {
            return false;
        }

        return this.web.getValue() && mc.world.getBlockState(mc.player.getBlockPos()).getBlock() == Blocks.COBWEB
                || this.slowFalling.getValue() && mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING);
    }

    private void releasePackets() {
        this.releasingPackets = true;
        while (!this.packets.isEmpty()) {
            this.sendPacket(this.packets.poll());
        }
        this.releasingPackets = false;
        this.timerUtil.reset();
    }

    public static CritUtils getInstance() {
        return INSTANCE;
    }
}
