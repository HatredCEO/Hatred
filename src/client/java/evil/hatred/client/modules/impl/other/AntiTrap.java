package evil.hatred.client.modules.impl.other;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.block.BlockState;
import net.minecraft.block.CobwebBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.HashMap;
import java.util.Map;

@ModuleRegister(name = "Anti Trap", category = Category.OTHER)
public class AntiTrap extends Module {
    private static final AntiTrap INSTANCE = new AntiTrap();
    private static final double AUTO_BREAK_RANGE_SQ = 9.0D;
    private static final long AUTO_BREAK_COOLDOWN_MS = 350L;

    private final BooleanSetting itemFrame = new BooleanSetting("Item Frame").value(true);
    private final BooleanSetting itemFrameAutoBreak = new BooleanSetting("Item Frame AutoBreak").value(true);
    private final BooleanSetting painting = new BooleanSetting("Painting").value(true);
    private final BooleanSetting paintingAutoBreak = new BooleanSetting("Painting AutoBreak").value(true);
    private final BooleanSetting minecart = new BooleanSetting("Minecart").value(true);
    private final BooleanSetting armorStand = new BooleanSetting("Armor Stand").value(true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs/NPC").value(false);

    private final Map<Integer, Long> recentBreaks = new HashMap<>();
    private boolean allowAttack;

    private AntiTrap() {
        this.addSettings(
                this.itemFrame,
                this.itemFrameAutoBreak,
                this.painting,
                this.paintingAutoBreak,
                this.minecart,
                this.armorStand,
                this.mobs
        );
    }

    @Override
    public void onDisable() {
        this.recentBreaks.clear();
        this.allowAttack = false;
    }

    @Override
    public void onEvent() {
        EventListener update = UpdateEvent.getInstance().subscribe(new Listener<UpdateEvent>(event -> this.onUpdate()));
        this.addEvents(update);
    }

    private void onUpdate() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }

        boolean breakItemFrame = this.itemFrame.getValue() && this.itemFrameAutoBreak.getValue();
        boolean breakPainting = this.painting.getValue() && this.paintingAutoBreak.getValue();
        if (!breakItemFrame && !breakPainting) {
            return;
        }

        long now = System.currentTimeMillis();
        this.recentBreaks.entrySet().removeIf(entry -> now - entry.getValue() > AUTO_BREAK_COOLDOWN_MS);

        Entity target = this.findBreakTarget(breakItemFrame, breakPainting);
        if (target == null) {
            return;
        }

        Rotation rotation = RotationUtil.rotationAt(target.getBoundingBox().getCenter());
        mc.player.setYaw(rotation.getYaw());
        mc.player.setPitch(rotation.getPitch());
        mc.player.setHeadYaw(rotation.getYaw());
        mc.player.setBodyYaw(rotation.getYaw());

        this.allowAttack = true;
        try {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        } finally {
            this.allowAttack = false;
        }
        this.recentBreaks.put(target.getId(), now);
    }

    private Entity findBreakTarget(boolean breakItemFrame, boolean breakPainting) {
        Entity best = null;
        double bestDist = Double.MAX_VALUE;
        Vec3d eye = mc.player.getEyePos();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == null || entity.isRemoved()) {
                continue;
            }

            boolean valid = breakItemFrame && entity instanceof ItemFrameEntity
                    || breakPainting && entity instanceof PaintingEntity;
            if (!valid || this.recentBreaks.containsKey(entity.getId())) {
                continue;
            }

            double dist = mc.player.squaredDistanceTo(entity);
            if (dist > AUTO_BREAK_RANGE_SQ || dist >= bestDist) {
                continue;
            }

            if (!this.canSeeThroughCobwebs(eye, entity.getBoundingBox().getCenter())) {
                continue;
            }

            bestDist = dist;
            best = entity;
        }

        return best;
    }

    private boolean canSeeThroughCobwebs(Vec3d start, Vec3d end) {
        Vec3d direction = end.subtract(start);
        if (direction.lengthSquared() < 1.0E-6D) {
            return true;
        }

        Vec3d currentStart = start;
        Vec3d stepDirection = direction.normalize();
        for (int i = 0; i < 8; i++) {
            BlockHitResult hit = mc.world.raycast(new RaycastContext(
                    currentStart,
                    end,
                    RaycastContext.ShapeType.OUTLINE,
                    RaycastContext.FluidHandling.NONE,
                    mc.player
            ));
            if (hit == null || hit.getType() == HitResult.Type.MISS) {
                return true;
            }

            BlockPos pos = hit.getBlockPos();
            BlockState state = mc.world.getBlockState(pos);
            if (!(state.getBlock() instanceof CobwebBlock)) {
                return false;
            }

            currentStart = this.advancePastHit(hit, stepDirection);
            if (currentStart == null) {
                return false;
            }
        }

        return false;
    }

    private Vec3d advancePastHit(BlockHitResult hit, Vec3d direction) {
        BlockPos hitPos = hit.getBlockPos();
        Vec3d step = direction.multiply(0.2D);
        Vec3d point = hit.getPos();
        for (int i = 0; i < 10; i++) {
            point = point.add(step);
            if (!BlockPos.ofFloored(point).equals(hitPos)) {
                return point;
            }
        }
        return point;
    }

    public boolean shouldIgnore(Entity entity) {
        if (!this.isEnabled() || entity == null) {
            return false;
        }

        if (this.itemFrame.getValue() && entity instanceof ItemFrameEntity) {
            return true;
        }
        if (this.painting.getValue() && entity instanceof PaintingEntity) {
            return true;
        }
        if (this.minecart.getValue() && entity instanceof AbstractMinecartEntity) {
            return true;
        }
        if (this.armorStand.getValue() && entity instanceof ArmorStandEntity) {
            return true;
        }
        return this.mobs.getValue()
                && (entity instanceof MobEntity
                || entity instanceof VillagerEntity
                || entity instanceof WanderingTraderEntity);
    }

    public boolean allowAttack() {
        return this.allowAttack;
    }

    public static AntiTrap getInstance() {
        return INSTANCE;
    }
}
