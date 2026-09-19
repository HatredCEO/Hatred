package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

@ModuleRegister(name = "Velocity", category = Category.COMBAT, description = "Не позволяет игрокам откидывать вас")
public class Velocity extends Module {
    private static final Velocity INSTANCE = new Velocity();

    private final ModeSetting knockback = new ModeSetting("Knockback").value("None").values("None", "Cancel", "Jump reset");

    private boolean isFallDamage = false;

    private Velocity() {
        addSettings(knockback);
    }

    @Override
    public void onEvent() {
        PacketEvent packetInstance = PacketEvent.getInstance();
        EventListener packetEvent = packetInstance.subscribe(new Listener<>(event -> handlePacketEvent(packetInstance, event)));

        EventListener moveInputEvent = MovementInputEvent.getInstance().subscribe(new Listener<>(this::handleMoveInputEvent));

        addEvents(packetEvent, moveInputEvent);
    }

    private void handleMoveInputEvent(MovementInputEvent.MovementInputEventData event) {
        switch (knockback.getValue()) {
            case "Jump reset" -> {
                if (mc.player.hurtTime != 9 || !mc.player.isOnGround() || !mc.player.isSprinting() || isFallDamage) {
                    return;
                }
                event.setJump(true);
            }
        }
    }

    private void handlePacketEvent(PacketEvent event, PacketEvent.PacketEventData data) {
        if (data.packet() instanceof EntityVelocityUpdateS2CPacket velocityPacket && velocityPacket.getEntityId() == mc.player.getId()) {
            switch (knockback.getValue()) {
                case "Cancel" -> event.setCancel(true);
                case "Jump reset" -> {
                    isFallDamage = velocityPacket.getVelocityX() == 0.0
                            && velocityPacket.getVelocityY() == 0.0
                            && velocityPacket.getVelocityZ() < 0;
                }
            }
        }
    }

    public static Velocity getInstance() {
        return INSTANCE;
    }
}
