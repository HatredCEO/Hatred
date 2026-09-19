package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.move.SprintEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.other.TextUtil;
import evil.hatred.api.utils.other.NetworkUtil;
import evil.hatred.api.utils.player.InventoryUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Formatting;
import net.minecraft.util.PlayerInput;

@ModuleRegister(name = "Dog Fly", category = Category.MOVEMENT)
public class DogFly extends Module {
    private static final DogFly INSTANCE = new DogFly();

    private final TimerUtil timer = new TimerUtil();

    private DogFly() {
    }

    @Override
    public void onEnable() {
        this.timer.reset();
        this.disableSprint();
        this.holdJump();
    }

    @Override
    public void onDisable() {
        mc.options.jumpKey.setPressed(false);
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> this.onUpdate()));
        EventListener sprintEvent = SprintEvent.getInstance().subscribe(new Listener<>(-100, event -> event.setSprint(false)));
        EventListener movementInputEvent = MovementInputEvent.getInstance().subscribe(new Listener<>(-100, event -> event.setJump(true)));
        this.addEvents(updateEvent, sprintEvent, movementInputEvent);
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }

        this.disableSprint();
        this.holdJump();

        if (InventoryUtil.searchItem(Items.ELYTRA) == -1) {
            TextUtil.sendMessage(Formatting.RED + "No elytra found");
            this.setEnabled(false);
            return;
        }

        if (InventoryUtil.searchItem(Items.FIREWORK_ROCKET) == -1) {
            TextUtil.sendMessage(Formatting.RED + "No fireworks found");
            this.setEnabled(false);
            return;
        }

        if (mc.player.isOnGround()
                && !mc.player.isInLava()
                && !mc.player.isSwimming()
                && !mc.player.hasStatusEffect(StatusEffects.LEVITATION)) {
            mc.player.jump();
        }

        if (!this.timer.finished(550L)) {
            return;
        }

        if (mc.player.isOnGround()
                || mc.player.isSwimming()
                || mc.player.hasStatusEffect(StatusEffects.LEVITATION)) {
            return;
        }

        int slot = InventoryUtil.searchItem(Items.ELYTRA);
        int fireworkSlot = InventoryUtil.searchItem(Items.FIREWORK_ROCKET);
        if (slot == -1 || fireworkSlot == -1) {
            return;
        }

        if (slot >= 0 && slot <= 8) {
            InventoryUtil.swapWithBypassGrim(() -> {
                mc.interactionManager.clickSlot(0, 6, slot, SlotActionType.SWAP, mc.player);
                this.startGlidingAndUseFirework();
                mc.interactionManager.clickSlot(0, 6, slot, SlotActionType.SWAP, mc.player);
            });
        } else {
            InventoryUtil.swapWithBypassGrim(() -> {
                mc.interactionManager.clickSlot(0, slot, 8, SlotActionType.SWAP, mc.player);
                mc.interactionManager.clickSlot(0, 6, 8, SlotActionType.SWAP, mc.player);
                this.startGlidingAndUseFirework();
                mc.interactionManager.clickSlot(0, 6, 8, SlotActionType.SWAP, mc.player);
                mc.interactionManager.clickSlot(0, slot, 8, SlotActionType.SWAP, mc.player);
            });
        }
        this.timer.reset();
    }

    private void startGlidingAndUseFirework() {
        NetworkUtil.sendSilentPacket(new CloseHandledScreenC2SPacket(0));
        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
        mc.player.startGliding();
        NetworkUtil.sendSilentPacket(new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, true, false, false)));
        NetworkUtil.sendSilentPacket(new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, false, false, false)));
        InventoryUtil.swapAndUseHvH(Items.FIREWORK_ROCKET);
    }

    private void disableSprint() {
        if (mc.player == null) {
            return;
        }

        mc.options.sprintKey.setPressed(false);
        if (mc.player.isSprinting()) {
            mc.player.setSprinting(false);
            NetworkUtil.sendSilentPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
        }
    }

    private void holdJump() {
        mc.options.jumpKey.setPressed(true);
    }

    public static DogFly getInstance() {
        return INSTANCE;
    }
}
