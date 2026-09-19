package evil.hatred.api.utils.combat;

import evil.hatred.api.event.events.player.move.SprintEvent;
import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;

public class SprintManager
implements QuickImports {
    public SprintType sprintType;

    public SprintManager(SprintType sprintType) {
        this.sprintType = sprintType;
    }

    public void legitSprint(SprintEvent.SprintEventData event, boolean rule) {
        if (this.sprintType == SprintType.LEGIT && rule) {
            event.setSprint(false);
        }
    }

    public void packetSprint(boolean enable) {
        if (this.sprintType == SprintType.PACKET && SprintManager.mc.player.lastSprinting && !SprintManager.mc.player.isTouchingWater()) {
            this.sprintPacketState(enable);
        }
    }

    private void sprintPacketState(boolean enable) {
        this.sendPacket((Packet<?>)new ClientCommandC2SPacket((Entity)SprintManager.mc.player, enable ? ClientCommandC2SPacket.Mode.START_SPRINTING : ClientCommandC2SPacket.Mode.STOP_SPRINTING));
        SprintManager.mc.player.setSprinting(enable);
        SprintManager.mc.options.sprintKey.setPressed(enable);
    }

    public static enum SprintType {
        LEGIT,
        PACKET,
        NONE;

    }
}

