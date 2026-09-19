package evil.hatred.client.modules.impl.other;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.combat.CombatTargetUtil;
import evil.hatred.api.utils.player.InventoryUtil;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationStrategy;
import evil.hatred.api.utils.rotation.rotations.SmoothRotation;
import evil.hatred.api.utils.task.TaskPriority;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@ModuleRegister(name = "Auto Armadillo", category = Category.OTHER)
public class AutoArmadillo extends Module {
    private static final AutoArmadillo INSTANCE = new AutoArmadillo();

    private final SliderSetting distance = new SliderSetting("Distance").value(6.0F).range(1.0F, 12.0F).step(0.5F);
    private final SliderSetting repairDelay = new SliderSetting("Repair Delay").value(1000.0F).range(50.0F, 5000.0F).step(50.0F);

    private long lastRepairTime;

    private AutoArmadillo() {
        this.addSettings(this.distance, this.repairDelay);
    }

    @Override
    public void onEnable() {
        this.lastRepairTime = 0L;
    }

    @Override
    public void onDisable() {
        RotationManager.getInstance().clearProvider(this);
    }

    @Override
    public void onEvent() {
        EventListener update = UpdateEvent.getInstance().subscribe(new Listener<UpdateEvent>(event -> this.onUpdate()));
        this.addEvents(update);
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null) {
            return;
        }

        this.holdBrush();
        this.aimAtArmadillo();
        this.sendRepair();
    }

    private void holdBrush() {
        int brushSlot = InventoryUtil.findItem(Items.BRUSH, true);
        if (brushSlot != -1) {
            InventoryUtil.swapToSlot(brushSlot);
        }
    }

    private void aimAtArmadillo() {
        LivingEntity target = this.findTarget();
        if (target == null) {
            return;
        }

        Vec3d aimPoint = CombatTargetUtil.getAimPoint(target, 0.55F, 0.0, 0.0, 0.0);
        Rotation rotation = new Rotation(RotationUtil.calculate(aimPoint));
        RotationStrategy strategy = new RotationStrategy(new SmoothRotation(), true)
                .ticksUntilReset(2)
                .clientLook(true);
        RotationManager.getInstance().addRotation(rotation, strategy, TaskPriority.REQUIRED, this);
    }

    private LivingEntity findTarget() {
        Vec3d eyePos = mc.player.getEyePos();
        double maxDistance = this.distance.getValue();
        Box searchBox = mc.player.getBoundingBox().expand(maxDistance);
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;

        for (Entity entity : mc.world.getOtherEntities(mc.player, searchBox, entity -> entity instanceof LivingEntity)) {
            LivingEntity living = (LivingEntity) entity;
            if (!this.isValidArmadillo(living)) {
                continue;
            }

            Vec3d aimPoint = CombatTargetUtil.getAimPoint(living, 0.55F, 0.0, 0.0, 0.0);
            double distanceToTarget = eyePos.distanceTo(aimPoint);
            if (distanceToTarget > maxDistance || !CombatTargetUtil.canSee(eyePos, aimPoint, mc.player)) {
                continue;
            }

            if (distanceToTarget < bestDistance) {
                bestDistance = distanceToTarget;
                best = living;
            }
        }

        return best;
    }

    private boolean isValidArmadillo(LivingEntity entity) {
        return entity != mc.player
                && entity.isAlive()
                && !entity.isDead()
                && entity.getType() == EntityType.ARMADILLO;
    }

    private void sendRepair() {
        long now = System.currentTimeMillis();
        long delay = Math.max(50L, Math.round(this.repairDelay.getValue()));
        if (now - this.lastRepairTime < delay) {
            return;
        }

        mc.player.networkHandler.sendChatCommand("repair");
        this.lastRepairTime = now;
    }

    public static AutoArmadillo getInstance() {
        return INSTANCE;
    }
}
