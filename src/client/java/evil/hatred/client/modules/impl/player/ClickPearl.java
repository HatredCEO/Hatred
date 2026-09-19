package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.system.backend.KeyStorage;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;

@ModuleRegister(name = "Click Pearl", category = Category.PLAYER)
public class ClickPearl extends Module {
    private static final ClickPearl INSTANCE = new ClickPearl();

    private final BindSetting throwKey = new BindSetting("Throw key").value(-999);
    private final BooleanSetting legit = new BooleanSetting("Legit").value(false);

    private boolean wantsThrow = false;
    private boolean readyToThrow = false;
    private int savedSlot = -1;
    private boolean keyWasPressed = false;

    private ClickPearl() {
        addSettings(throwKey, legit);
    }

    @Override
    public void onDisable() {
        wantsThrow = false;
        readyToThrow = false;
        keyWasPressed = false;
        restoreSlot();
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> onUpdate()));
        addEvents(updateEvent);
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null) return;
        if (mc.player.isDead() || mc.player.isSpectator()) return;
        if (mc.currentScreen != null) return;

        boolean keyPressed = isKeyPressed();
        boolean keyJustPressed = keyPressed && !keyWasPressed;
        keyWasPressed = keyPressed;

        if (legit.getValue()) {
            handleLegit(keyJustPressed);
        } else {
            handleSilent(keyJustPressed);
        }
    }

    private void handleLegit(boolean keyJustPressed) {
        if (readyToThrow) {
            readyToThrow = false;
            wantsThrow = false;

            if (isHoldingPearl()) {
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.player.swingHand(Hand.MAIN_HAND);
            }

            restoreSlot();
            return;
        }

        if (wantsThrow) {
            readyToThrow = true;
            return;
        }

        if (keyJustPressed) {
            int pearlSlot = findPearlSlot();
            if (pearlSlot == -1) return;

            savedSlot = mc.player.getInventory().selectedSlot;

            if (pearlSlot != savedSlot) {
                mc.player.getInventory().selectedSlot = pearlSlot;
            } else {
                savedSlot = -1;
            }

            wantsThrow = true;
        }
    }

    private void handleSilent(boolean keyJustPressed) {
        if (readyToThrow) {
            readyToThrow = false;
            wantsThrow = false;

            int currentSlot = mc.player.getInventory().selectedSlot;
            int pearlSlot = findPearlSlot();
            if (pearlSlot == -1) return;

            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);

            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(currentSlot));
            return;
        }

        if (wantsThrow) {
            readyToThrow = true;
            return;
        }

        if (keyJustPressed) {
            int pearlSlot = findPearlSlot();
            if (pearlSlot == -1) return;

            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(pearlSlot));
            wantsThrow = true;
        }
    }

    private boolean isKeyPressed() {
        return KeyStorage.isPressed(throwKey.getValue());
    }

    private int findPearlSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) {
                return i;
            }
        }
        return -1;
    }

    private boolean isHoldingPearl() {
        return mc.player.getInventory().getMainHandStack().isOf(Items.ENDER_PEARL);
    }

    private void restoreSlot() {
        if (savedSlot != -1 && mc.player != null) {
            mc.player.getInventory().selectedSlot = savedSlot;
            savedSlot = -1;
        }
    }

    public static ClickPearl getInstance() {
        return INSTANCE;
    }
}
