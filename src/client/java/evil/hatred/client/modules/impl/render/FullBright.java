package evil.hatred.client.modules.impl.render;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

@ModuleRegister(name = "Full Bright", category = Category.RENDER, description = "Полностью освещает мир через гамму или ночное зрение")
public class FullBright extends Module {
    private static final FullBright instance = new FullBright();
    private static final int NIGHT_VISION_DURATION = 20 * 60 * 60;

    @Override
    public void onEvent() {
        EventListener tick = TickEvent.getInstance().subscribe(new Listener<TickEvent>(event -> applyNightVision()));
        this.addEvents(tick);
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    private void applyNightVision() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, NIGHT_VISION_DURATION, 0, false, false, false));
    }

    public static FullBright getInstance() {
        return instance;
    }
}
