package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.client.modules.impl.combat.KillAura;
import net.minecraft.entity.LivingEntity;

@ModuleRegister(name = "Elytra Motion", category = Category.MOVEMENT)
public class ElytraMotion extends Module {
    private static final ElytraMotion INSTANCE = new ElytraMotion();

    private boolean waitTarget;

    private ElytraMotion() {
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> onPlayerTick()));
        addEvents(updateEvent);
    }

    private void onPlayerTick() {
        if (mc.player == null) {
            return;
        }

        LivingEntity target = KillAura.getInstance().getTarget();

        if (target == null) {
            if (!waitTarget) {
                mc.player.setNoGravity(false);
                waitTarget = true;
            }
            return;
        } else {
            waitTarget = false;
        }

        double dist = mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter());
        boolean shouldChase = target.isGliding() && target.getVelocity().length() * 20 >= 13;

        float pon;
        if (target.isGliding()) {
            pon = 1.5f;
        } else {
            pon = 3f;
        }

        if (mc.player.isGliding() && dist < pon && !shouldChase) {
            mc.player.setVelocity(0, 0, 0);
            mc.player.setNoGravity(true);
        } else {
            mc.player.setNoGravity(false);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player == null) {
            return;
        }
        waitTarget = false;
        mc.player.setNoGravity(false);
    }

    public static ElytraMotion getInstance() {
        return INSTANCE;
    }
}
