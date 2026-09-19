package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.world.ClickSlotEvent;
import evil.hatred.api.event.events.player.world.DropItemEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.api.utils.other.TextUtil;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Formatting;

@ModuleRegister(name = "Lock Slot", category = Category.PLAYER, description = "Запрещает выбрасывать предметы из выбранных слотов")
public final class LockSlot extends Module {
    private static final LockSlot INSTANCE = new LockSlot();

    private final BooleanSetting onlyPvp = new BooleanSetting("Only PVP").value(true);
    private final MultiBooleanSetting lockedSlots = new MultiBooleanSetting("Locked Slots").value(
            new BooleanSetting("1").value(false),
            new BooleanSetting("2").value(false),
            new BooleanSetting("3").value(false),
            new BooleanSetting("4").value(false),
            new BooleanSetting("5").value(false),
            new BooleanSetting("6").value(false),
            new BooleanSetting("7").value(false),
            new BooleanSetting("8").value(false),
            new BooleanSetting("9").value(false)
    );

    private LockSlot() {
        addSettings(onlyPvp, lockedSlots);
    }

    @Override
    public void onEvent() {
        EventListener dropItem = DropItemEvent.getInstance().subscribe(new Listener<>(this::onDropItem));
        EventListener clickSlot = ClickSlotEvent.getInstance().subscribe(new Listener<>(this::onClickSlot));
        addEvents(dropItem, clickSlot);
    }

    private void onDropItem(DropItemEvent.DropItemEventData event) {
        cancelLockedSlot(event.slot());
    }

    private void onClickSlot(ClickSlotEvent.ClickSlotEventData event) {
        if (event.slotActionType() != SlotActionType.THROW) {
            return;
        }

        int hotbarSlot = screenSlotToHotbarSlot(event.slot());
        if (hotbarSlot == -1) {
            return;
        }

        cancelLockedSlot(hotbarSlot);
    }

    private void cancelLockedSlot(int slot) {
        if (slot < 0 || slot > 8 || onlyPvp.getValue() && !SharedClass.inPvp()) {
            return;
        }

        if (!lockedSlots.isEnabled(String.valueOf(slot + 1))) {
            return;
        }

        TextUtil.sendMessage("Drop from slot \"" + Formatting.RED + (slot + 1) + Formatting.RESET + "\" was blocked");
        DropItemEvent.getInstance().setCancel(true);
        ClickSlotEvent.getInstance().setCancel(true);
    }

    private int screenSlotToHotbarSlot(int slot) {
        if (slot >= 36 && slot <= 44) {
            return slot - 36;
        }
        if (mc.player != null && slot == mc.player.getInventory().selectedSlot) {
            return slot;
        }
        return -1;
    }

    public static LockSlot getInstance() {
        return INSTANCE;
    }
}
