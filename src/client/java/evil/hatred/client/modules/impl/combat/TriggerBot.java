package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.other.RotationEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.combat.CombatTargetUtil;
import evil.hatred.api.utils.other.TPSTracker;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@ModuleRegister(name = "Trigger Bot", category = Category.COMBAT, description = "Автоматически наносит удар при наведении прицела на цель")
public class TriggerBot extends Module {
    private static final TriggerBot INSTANCE = new TriggerBot();
    private static final String CRITS = "Crits";
    private static final String SMART = "Smart";
    private static final String VERSION_18 = "1.8";
    private static final String VERSION_19 = "1.9+";
    private static final Set<Block> BLOCKING_BLOCKS = new HashSet<>(Arrays.asList(
            Blocks.TALL_GRASS,
            Blocks.LARGE_FERN,
            Blocks.SUNFLOWER,
            Blocks.LILAC,
            Blocks.ROSE_BUSH,
            Blocks.PEONY,
            Blocks.TALL_SEAGRASS,
            Blocks.SUGAR_CANE,
            Blocks.KELP,
            Blocks.KELP_PLANT,
            Blocks.CRIMSON_FUNGUS,
            Blocks.WARPED_FUNGUS,
            Blocks.CRIMSON_ROOTS,
            Blocks.WARPED_ROOTS,
            Blocks.NETHER_SPROUTS,
            Blocks.TWISTING_VINES,
            Blocks.TWISTING_VINES_PLANT,
            Blocks.WEEPING_VINES,
            Blocks.WEEPING_VINES_PLANT
    ));
    private static final long SPRINT_RESTORE_TIMEOUT = 300L;

    private final MultiBooleanSetting targetsSetting = new MultiBooleanSetting("Targets").value(
            new BooleanSetting("Players").value(true),
            new BooleanSetting("Mobs").value(true),
            new BooleanSetting("Animals").value(true),
            new BooleanSetting("Armored").value(true),
            new BooleanSetting("Naked").value(true),
            new BooleanSetting("Invisible").value(false)
    );
    private final ModeSetting attackModeSetting = new ModeSetting("Attack Mode").value(SMART).values(CRITS, SMART);
    private final ModeSetting rotationModeSetting = new ModeSetting("PvP Mode").value(VERSION_19).values(VERSION_18, VERSION_19);
    private final BooleanSetting sprintControlSetting = new BooleanSetting("Sprint Control").value(true);
    private final BooleanSetting tpsSyncSetting = new BooleanSetting("TPS Sync").value(true);
    private final BooleanSetting customDelaySetting = new BooleanSetting("Custom Delay").value(false);
    private final SliderSetting extraDelaySetting = new SliderSetting("Extra Delay").value(0.0F).range(0.0F, 1000.0F).step(1.0F);
    private final BooleanSetting onlyWithWeaponSetting = new BooleanSetting("Only With Weapon").value(false);
    private final BooleanSetting hitboxSyncSetting = new BooleanSetting("Hitbox Sync").value(false);
    private final SliderSetting attackDistanceSetting = new SliderSetting("Attack Distance").value(3.0F).range(2.0F, 10.0F).step(0.1F);
    private final BooleanSetting lineOfSightCheckSetting = new BooleanSetting("Raytrace").value(true);
    private final BooleanSetting blockCheckSetting = new BooleanSetting("Blocks Check").value(true);
    private final BooleanSetting noiseSetting = new BooleanSetting("Noise").value(false);
    private final SliderSetting noiseRangeSetting = new SliderSetting("Noise Range").value(50.0F).range(1.0F, 200.0F).step(1.0F);
    private final BooleanSetting missesSetting = new BooleanSetting("Misses").value(false);
    private final SliderSetting missChanceSetting = new SliderSetting("Miss Chance").value(5.0F).range(1.0F, 100.0F).step(1.0F);

    private long attackAt;
    private LivingEntity queuedTarget;
    private LivingEntity lastAttackedTarget;
    private long lastAttackTime;
    private boolean waitingForMiss;
    private long missAt;
    private boolean sprintControlled;
    private boolean sprintKeyWasPressed;
    private boolean playerWasSprinting;
    private long sprintStoppedAt;
    private final TPSTracker tpsTracker = TPSTracker.getInstance();

    private TriggerBot() {
        this.extraDelaySetting.setVisible(this.customDelaySetting::getValue);
        this.attackDistanceSetting.setVisible(() -> !this.hitboxSyncSetting.getValue());
        this.noiseRangeSetting.setVisible(this.noiseSetting::getValue);
        this.missChanceSetting.setVisible(this.missesSetting::getValue);
        this.addSettings(new Setting<?>[]{
                this.targetsSetting,
                this.attackModeSetting,
                this.rotationModeSetting,
                this.sprintControlSetting,
                this.tpsSyncSetting,
                this.customDelaySetting,
                this.extraDelaySetting,
                this.onlyWithWeaponSetting,
                this.hitboxSyncSetting,
                this.attackDistanceSetting,
                this.lineOfSightCheckSetting,
                this.blockCheckSetting,
                this.noiseSetting,
                this.noiseRangeSetting,
                this.missesSetting,
                this.missChanceSetting
        });
    }

    @Override
    public void onEnable() {
        this.reset();
    }

    @Override
    public void onDisable() {
        if (this.sprintControlled) {
            this.restoreSprint();
        }

        this.reset();
    }

    @Override
    public void onEvent() {
        this.tpsTracker.load();
        EventListener rotationEvent = RotationEvent.getInstance().subscribe(new Listener<RotationEvent>(this::onRotation));
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<TickEvent>(event -> this.tickTriggerBot()));
        this.addEvents(rotationEvent, tickEvent);
    }

    private void reset() {
        this.attackAt = -1L;
        this.queuedTarget = null;
        this.lastAttackedTarget = null;
        this.lastAttackTime = 0L;
        this.waitingForMiss = false;
        this.missAt = -1L;
        this.sprintControlled = false;
        this.sprintKeyWasPressed = false;
        this.playerWasSprinting = false;
        this.sprintStoppedAt = -1L;
    }

    private void onRotation(RotationEvent event) {
    }

    private void tickTriggerBot() {
        if (this.isEnabled() && this.canWork()) {
            if (this.sprintControlled && this.sprintStoppedAt != -1L && System.currentTimeMillis() - this.sprintStoppedAt > SPRINT_RESTORE_TIMEOUT) {
                this.restoreSprint();
                this.attackAt = -1L;
                this.queuedTarget = null;
            }

            if (this.queuedTarget != null && this.attackAt != -1L) {
                if (System.currentTimeMillis() >= this.attackAt) {
                    boolean shouldCancel = !this.queuedTarget.isAlive() || !this.canWork();
                    if (!shouldCancel) {
                        double range = this.hitboxSyncSetting.getValue() ? this.getSyncedAttackDistance() : this.attackDistanceSetting.getValue();
                        double distance = this.distanceToBox(mc.player.getEyePos(), this.getOriginalBox(this.queuedTarget));
                        if (distance > range) {
                            shouldCancel = true;
                        } else if (this.canAttack(this.queuedTarget, this.isCriticalReady())) {
                            try {
                                this.attack(this.queuedTarget);
                            } finally {
                                this.restoreSprint();
                                this.attackAt = -1L;
                                this.queuedTarget = null;
                            }
                        }
                    }

                    if (shouldCancel) {
                        this.restoreSprint();
                        this.attackAt = -1L;
                        this.queuedTarget = null;
                    }
                }
            } else {
                if (this.queuedTarget != null && (!this.queuedTarget.isAlive() || this.queuedTarget.isDead())) {
                    this.restoreSprint();
                    this.attackAt = -1L;
                    this.queuedTarget = null;
                }

                this.searchAndAttack();
            }
        } else if (this.sprintControlled) {
            this.restoreSprint();
        }
    }

    private LivingEntity getTargetFromCrosshair() {
        if (mc.player == null || mc.world == null) {
            return null;
        }

        HitResult hit = mc.crosshairTarget;
        if (hit instanceof EntityHitResult entityHitResult) {
            Entity entity = entityHitResult.getEntity();
            if (entity instanceof LivingEntity living && living.isAlive() && living != mc.player) {
                if (mc.player.distanceTo(living) > this.attackDistanceSetting.getValue()) {
                    return null;
                }

                if (!this.isValidTarget(living)) {
                    return null;
                }

                return living;
            }
        }

        return null;
    }

    private void searchAndAttack() {
        LivingEntity living = this.getTargetFromCrosshair();
        if (living == null) {
            living = this.findRaycastTarget();
        }

        if (living == null) {
            if (this.sprintControlled) {
                this.restoreSprint();
            }

            this.handleMisses();
            return;
        }

        boolean criticalReady = this.isCriticalReady();
        boolean shouldControlSprint = this.sprintControlSetting.getValue();
        if (this.canAttack(living, criticalReady)) {
            boolean sprintStoppedNow = false;
            if (shouldControlSprint && !this.sprintControlled) {
                this.stopSprint();
                sprintStoppedNow = true;
            }

            long delay = this.customDelaySetting.getValue() ? this.extraDelaySetting.getValue().longValue() : 0L;
            if (this.noiseSetting.getValue()) {
                delay += (long) (Math.random() * this.noiseRangeSetting.getValue());
            }

            if (this.tpsSyncSetting.getValue()) {
                float multiplier = this.tpsTracker.getTickMultiplier();
                if (multiplier > 1.0F) {
                    long tpsDelay = (long) ((multiplier - 1.0F) * 500.0F);
                    delay = Math.max(delay, tpsDelay);
                }

                if (delay > 0L) {
                    delay = this.tpsTracker.adjustForTps(delay);
                }
            }

            if (delay == 0L) {
                if (sprintStoppedNow) {
                    this.queuedTarget = living;
                    this.attackAt = System.currentTimeMillis();
                    return;
                }

                this.attack(living);
                if (shouldControlSprint) {
                    this.restoreSprint();
                }
            } else {
                this.queuedTarget = living;
                this.attackAt = System.currentTimeMillis() + delay;
            }
        } else if (this.sprintControlled) {
            this.restoreSprint();
        }
    }

    private void attack(LivingEntity living) {
        if (mc.player == null || mc.interactionManager == null || living == null || !living.isAlive()) {
            return;
        }

        if (this.sprintControlSetting.getValue()) {
            mc.options.sprintKey.setPressed(false);
            mc.player.setSprinting(false);
        }

        mc.interactionManager.attackEntity(mc.player, living);
        mc.player.swingHand(Hand.MAIN_HAND);
        this.lastAttackedTarget = living;
        this.lastAttackTime = System.currentTimeMillis();
        this.waitingForMiss = true;
        this.missAt = -1L;
    }

    private void handleMisses() {
        if (!this.missesSetting.getValue() || this.lastAttackedTarget == null || !this.lastAttackedTarget.isAlive() || mc.player == null) {
            return;
        }

        if (System.currentTimeMillis() - this.lastAttackTime > 2000L) {
            this.lastAttackedTarget = null;
            return;
        }

        if (mc.player.distanceTo(this.lastAttackedTarget) > this.attackDistanceSetting.getValue() + 1.0F) {
            return;
        }

        if (this.waitingForMiss) {
            this.waitingForMiss = false;
            float chance = this.missChanceSetting.getValue();
            if (chance > 0.0F && mc.player.getRandom().nextFloat() * 100.0F < chance) {
                this.missAt = System.currentTimeMillis();
            }
        }

        if (this.missAt != -1L && System.currentTimeMillis() >= this.missAt && mc.player.getAttackCooldownProgress(0.0F) >= 0.8F) {
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.resetLastAttackedTicks();
            this.missAt = -1L;
        }
    }

    private void stopSprint() {
        this.sprintKeyWasPressed = mc.options.sprintKey.isPressed();
        this.playerWasSprinting = mc.player.isSprinting();
        mc.player.setSprinting(false);
        mc.options.sprintKey.setPressed(false);
        this.sprintControlled = true;
        this.sprintStoppedAt = System.currentTimeMillis();
    }

    private void restoreSprint() {
        if (!this.sprintControlled) {
            return;
        }

        try {
            if (mc.player != null && (this.playerWasSprinting || this.sprintKeyWasPressed)) {
                mc.options.sprintKey.setPressed(true);
                mc.player.setSprinting(true);
            }
        } finally {
            this.sprintControlled = false;
            this.sprintKeyWasPressed = false;
            this.playerWasSprinting = false;
            this.sprintStoppedAt = -1L;
        }
    }

    private boolean canWork() {
        return mc.player != null
                && mc.world != null
                && !mc.player.isUsingItem()
                && (!this.onlyWithWeaponSetting.getValue() || this.hasWeapon());
    }

    private boolean hasWeapon() {
        if (mc.player == null) {
            return false;
        }

        ItemStack stack = mc.player.getMainHandStack();
        if (stack.isEmpty()) {
            return false;
        }

        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof MaceItem;
    }

    private LivingEntity findRaycastTarget() {
        Vec3d start = mc.player.getEyePos();
        Vec3d direction = mc.player.getRotationVec(1.0F);
        double range = this.attackDistanceSetting.getValue();
        Vec3d end = start.add(direction.multiply(range));
        Box searchBox = mc.player.getBoundingBox().stretch(direction.multiply(range)).expand(1.0F);
        Entity found = null;
        double bestDistance = Double.MAX_VALUE;

        for (Entity entity : mc.world.getOtherEntities(mc.player, searchBox, entity -> entity.canHit() && entity instanceof LivingEntity)) {
            if (entity != mc.player && this.isValidTarget((LivingEntity) entity)) {
                Box box = this.getRaycastBox(entity);
                Optional<Vec3d> hit = box.raycast(start, end);
                if (hit.isPresent()) {
                    double hitDistance = start.distanceTo(hit.get());
                    double distance = this.distanceToBox(start, this.getOriginalBox(entity));
                    if (distance <= range && hitDistance < bestDistance) {
                        found = entity;
                        bestDistance = hitDistance;
                    }
                } else if (box.contains(start)) {
                    found = entity;
                    bestDistance = 0.0F;
                }
            }
        }

        if (found instanceof LivingEntity living) {
            if (this.hitboxSyncSetting.getValue()) {
                Hitbox hitboxModule = Hitbox.getInstance();
                if (hitboxModule.isEnabled()) {
                    double distance = this.distanceToBox(start, this.getOriginalBox(living));
                    if (distance > hitboxModule.getEffectiveAttackDistance()) {
                        return null;
                    }
                }
            }

            return living;
        }

        return null;
    }

    private Box getRaycastBox(Entity entity) {
        Box box = this.hitboxSyncSetting.getValue() ? entity.getBoundingBox() : this.getOriginalBox(entity);
        return box.expand(entity.getTargetingMargin());
    }

    private boolean isValidTarget(LivingEntity living) {
        if (CombatTargetUtil.isFriend(living)) {
            return false;
        }

        if (!this.matchesTargetType(living)) {
            return false;
        }

        if (!this.canTargetInvisible(living)) {
            return false;
        }

        boolean armored = this.hasArmor(living);
        if (armored && !this.targetsSetting.isEnabled("Armored")) {
            return false;
        }

        if (!armored && !this.targetsSetting.isEnabled("Naked")) {
            return false;
        }

        return !this.lineOfSightCheckSetting.getValue() || this.hasLineOfSight(mc.player.getEyePos(), living);
    }

    private boolean matchesTargetType(LivingEntity living) {
        if (living instanceof PlayerEntity) {
            return this.targetsSetting.isEnabled("Players");
        }

        if (living instanceof AnimalEntity) {
            return this.targetsSetting.isEnabled("Animals");
        }

        if (living instanceof MobEntity) {
            return this.targetsSetting.isEnabled("Mobs");
        }

        return this.targetsSetting.isEnabled("Mobs");
    }

    private boolean canTargetInvisible(LivingEntity living) {
        if (!living.isInvisible()) {
            return true;
        }

        return this.targetsSetting.isEnabled("Invisible");
    }

    private boolean hasArmor(LivingEntity living) {
        for (ItemStack stack : living.getArmorItems()) {
            if (!stack.isEmpty()) {
                return true;
            }
        }

        return false;
    }

    private boolean hasLineOfSight(Vec3d start, Entity entity) {
        RaycastContext context = new RaycastContext(start, entity.getBoundingBox().getCenter(), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player);
        return mc.world.raycast(context).getType() == HitResult.Type.MISS;
    }

    private boolean canAttack(LivingEntity living, boolean criticalReady) {
        if (this.blockCheckSetting.getValue() && this.isInsideBlockingBlocks()) {
            return false;
        }

        if (this.hitboxSyncSetting.getValue() && !this.isHitboxSynced(living)) {
            return false;
        }

        boolean oldCombat = VERSION_18.equals(this.rotationModeSetting.getValue());
        if (!oldCombat) {
            float requiredCooldown = this.tpsSyncSetting.getValue() ? Math.min(1.0F, 0.8F * this.tpsTracker.getTickMultiplier()) : 0.8F;
            if (mc.player.getAttackCooldownProgress(0.0F) < requiredCooldown) {
                return false;
            }
        }

        String attackMode = this.attackModeSetting.getValue();
        if (CRITS.equals(attackMode)) {
            return this.isCombatState() || criticalReady;
        }

        if (oldCombat) {
            return true;
        }

        return !this.isCombatState() && mc.player.getVelocity().y > 0.0F ? false : mc.player.isOnGround() || this.isCombatState() || criticalReady;
    }

    private boolean isInsideBlockingBlocks() {
        BlockPos blockPos = mc.player.getBlockPos();
        BlockPos blockPosUp = blockPos.up();
        BlockPos eyeBlockPos = BlockPos.ofFloored(mc.player.getEyePos());
        return this.isBlockingBlock(blockPos) || this.isBlockingBlock(blockPosUp) || this.isBlockingBlock(eyeBlockPos);
    }

    private boolean isBlockingBlock(BlockPos blockPos) {
        BlockState state = mc.world.getBlockState(blockPos);
        Block block = state.getBlock();
        if (BLOCKING_BLOCKS.contains(block) || block instanceof TallPlantBlock) {
            return true;
        }

        return state.isFullCube(mc.world, blockPos) && !state.isTransparent();
    }

    private boolean isCombatState() {
        return mc.player.isTouchingWater()
                || mc.player.isSwimming()
                || mc.player.isGliding()
                || mc.player.isClimbing()
                || mc.player.isInsideWall()
                || mc.player.isInLava()
                || mc.player.hasVehicle();
    }

    private boolean isCriticalReady() {
        if (mc.player.isOnGround() || mc.player.isTouchingWater() || mc.player.isInLava() || mc.player.hasVehicle()) {
            return false;
        }

        double velocityY = mc.player.getVelocity().y;
        if (this.hasBlockTwoAbove() && velocityY < -0.01) {
            double heightFromBlock = mc.player.getY() - (mc.player.getBlockPos().down().getY() + 1.0F);
            if (heightFromBlock > 0.4) {
                return true;
            }
        }

        return velocityY < -0.15;
    }

    private boolean hasBlockTwoAbove() {
        BlockPos blockPos = mc.player.getBlockPos().up(2);
        BlockState state = mc.world.getBlockState(blockPos);
        return !state.isAir() && state.isFullCube(mc.world, blockPos);
    }

    private boolean isHitboxSynced(LivingEntity living) {
        Hitbox hitboxModule = Hitbox.getInstance();
        if (!hitboxModule.isEnabled()) {
            return true;
        }

        Vec3d start = mc.player.getEyePos();
        Box box = this.getOriginalBox(living);
        if (box.contains(start)) {
            return true;
        }

        double range = hitboxModule.getEffectiveAttackDistance();
        Vec3d currentEnd = start.add(mc.player.getRotationVec(1.0F).multiply(range));
        if (box.raycast(start, currentEnd).isPresent()) {
            return true;
        }

        Box expanded = hitboxModule.getExpandedBox(living);
        return expanded.raycast(start, currentEnd).isPresent();
    }

    private Box getOriginalBox(Entity entity) {
        return entity.getType().getDimensions().getBoxAt(entity.getPos());
    }

    private double getSyncedAttackDistance() {
        Hitbox hitboxModule = Hitbox.getInstance();
        return hitboxModule.isEnabled() ? hitboxModule.getEffectiveAttackDistance() : this.attackDistanceSetting.getValue();
    }

    private double distanceToBox(Vec3d vec, Box box) {
        double x = Math.max(box.minX, Math.min(vec.x, box.maxX));
        double y = Math.max(box.minY, Math.min(vec.y, box.maxY));
        double z = Math.max(box.minZ, Math.min(vec.z, box.maxZ));
        return vec.distanceTo(new Vec3d(x, y, z));
    }

    public boolean isSprintControlled() {
        return this.isEnabled() && this.sprintControlSetting.getValue() && this.sprintControlled;
    }

    public static TriggerBot getInstance() {
        return INSTANCE;
    }
}
