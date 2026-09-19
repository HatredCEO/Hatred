package evil.hatred.client.modules.impl.player;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.mixins.client.IMinecraftClientAccessor;
import net.minecraft.item.BlockItem;

@ModuleRegister(name = "Fast Place", category = Category.PLAYER)
public final class FastPlace extends Module {
    private static final FastPlace INSTANCE = new FastPlace();

    private final SliderSetting speed = new SliderSetting("Speed")
            .value(5.0f)
            .range(1.0f, 5.0f)
            .step(1.0f);

    private FastPlace() {
        addSettings(speed);
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> updateCooldown()));
        addEvents(updateEvent);
    }

    private void updateCooldown() {
        if (mc.player == null || !(mc.player.getMainHandStack().getItem() instanceof BlockItem)) {
            return;
        }

        IMinecraftClientAccessor client = (IMinecraftClientAccessor) mc;
        int delay = 5 - Math.round(speed.getValue());
        if (client.hatred$getItemUseCooldown() > delay) {
            client.hatred$setItemUseCooldown(delay);
        }
    }

    public static FastPlace getInstance() {
        return INSTANCE;
    }
}
