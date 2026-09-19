package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;

@ModuleRegister(name = "Elytra Recast", category = Category.MOVEMENT)
public class ElytraRecast extends Module {
    private static final ElytraRecast INSTANCE = new ElytraRecast();

    private ElytraRecast() {
    }

    @Override
    public void onEvent() {
        EventListener movementInputEvent = MovementInputEvent.getInstance().subscribe(new Listener<>(2, this::onMovementInput));
        this.addEvents(movementInputEvent);
    }

    private void onMovementInput(MovementInputEvent.MovementInputEventData event) {
        if (mc.player == null || mc.world == null) {
            return;
        }

        if (!mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            return;
        }

        if (mc.player.isOnGround()) {
            event.setJump(true);
            return;
        }

        if (!mc.player.isGliding()) {
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            mc.player.startGliding();
        }
    }

    public static ElytraRecast getInstance() {
        return INSTANCE;
    }
}
