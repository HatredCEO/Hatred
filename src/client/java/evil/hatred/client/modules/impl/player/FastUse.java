package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.mixins.client.IMinecraftClientAccessor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

@ModuleRegister(name = "Fast Use", category = Category.PLAYER)
public final class FastUse extends Module {
    private static final FastUse INSTANCE = new FastUse();

    private final SliderSetting delay = new SliderSetting("Delay")
            .value(0.0f)
            .range(0.0f, 5.0f)
            .step(1.0f);
    private final BooleanSetting crystals = new BooleanSetting("Crystals").value(false);
    private final BooleanSetting experience = new BooleanSetting("XP Bottles").value(false);
    private final BooleanSetting all = new BooleanSetting("All Items").value(true);

    private FastUse() {
        addSettings(delay, crystals, experience, all);
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> updateCooldown()));
        addEvents(updateEvent);
    }

    private void updateCooldown() {
        if (mc.player == null) {
            return;
        }

        Item item = mc.player.getMainHandStack().getItem();
        if (!isAllowed(item)) {
            return;
        }

        IMinecraftClientAccessor client = (IMinecraftClientAccessor) mc;
        int configuredDelay = Math.round(delay.getValue());
        if (client.hatred$getItemUseCooldown() > configuredDelay) {
            client.hatred$setItemUseCooldown(configuredDelay);
        }
    }

    private boolean isAllowed(Item item) {
        return !(item instanceof BlockItem)
                && (all.getValue()
                || item == Items.END_CRYSTAL && crystals.getValue()
                || item == Items.EXPERIENCE_BOTTLE && experience.getValue());
    }

    public static FastUse getInstance() {
        return INSTANCE;
    }
}
