package evil.hatred.client.modules.impl.combat;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.KeyEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.player.world.AttackEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.combat.CombatTargetUtil;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationManager;
import evil.hatred.api.utils.rotation.manager.RotationStrategy;
import evil.hatred.api.utils.task.TaskPriority;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

@ModuleRegister(name = "Hitbox", category = Category.COMBAT)
public class Hitbox extends Module {
    private static final Hitbox INSTANCE = new Hitbox();
    private static final String TARGET_MOBS = "Mobs";
    private static final String TARGET_PLAYERS = "Players";
    private static final String TARGET_ALL = "All";
    private static final String ROTATION_NORMAL = "Normal";
    private static final String ROTATION_NEW = "New";
    private static final float DEFAULT_SIZE = 0.3F;
    private static final float NEW_MODE_VERTICAL_EXPAND = 0.5F;

    private final ModeSetting targets = new ModeSetting("Targets").value(TARGET_PLAYERS).values(TARGET_MOBS, TARGET_PLAYERS, TARGET_ALL);
    private final BooleanSetting onlyWithWeapon = new BooleanSetting("Only With Weapon").value(false);
    private final BooleanSetting onlyArmored = new BooleanSetting("Only Armored").value(false);
    private final BooleanSetting onlyTarget = new BooleanSetting("Only Target").value(false);
    private final SliderSetting resetTime = new SliderSetting("Reset Time").value(3.0F).range(1.0F, 7.0F).step(0.5F).setVisible(onlyTarget::getValue);
    private final BooleanSetting invisibleHitbox = new BooleanSetting("Invisible Hitbox").value(false);
    private final BooleanSetting hideIndicator = new BooleanSetting("Hide Indicator").value(true);
    private final BooleanSetting fixedSize = new BooleanSetting("Fixed Size").value(true);
    private final SliderSetting fixedSizeValue = new SliderSetting("Fixed Size Value").value(0.7F).range(0.3F, 1.2F).step(0.05F).setVisible(fixedSize::getValue);
    private final SliderSetting minSize = new SliderSetting("Min Size").value(0.3F).range(0.2F, 1.0F).step(0.05F).setVisible(() -> !fixedSize.getValue());
    private final SliderSetting maxSize = new SliderSetting("Max Size").value(2.0F).range(0.5F, 5.0F).step(0.1F).setVisible(() -> !fixedSize.getValue());
    private final SliderSetting step = new SliderSetting("Step").value(0.1F).range(0.05F, 0.5F).step(0.05F).setVisible(() -> !fixedSize.getValue());
    private final BooleanSetting animation = new BooleanSetting("Animation").value(true);
    private final SliderSetting animationSpeed = new SliderSetting("Animation Speed").value(6.0F).range(1.0F, 15.0F).step(0.5F).setVisible(animation::getValue);
    private final SliderSetting size = new SliderSetting("Size").value(DEFAULT_SIZE).range(0.3F, 5.0F).step(0.1F).setVisible(() -> !fixedSize.getValue());
    private final ModeSetting rotationMode = new ModeSetting("Rotation Mode").value(ROTATION_NORMAL).values(ROTATION_NORMAL, ROTATION_NEW);
    private final BooleanSetting bypass = new BooleanSetting("Bypass").value(false);
    private final BooleanSetting antiReach = new BooleanSetting("Anti-Reach").value(false);
    private final SliderSetting antiReachDistance = new SliderSetting("Anti-Reach Distance").value(2.85F).range(1.0F, 3.0F).step(0.01F).setVisible(antiReach::getValue);
    private final BooleanSetting fakeSwing = new BooleanSetting("Fake Swing").value(true);
    private final SliderSetting searchDistance = new SliderSetting("Search Distance").value(5.0F).range(3.0F, 10.0F).step(0.5F).setVisible(bypass::getValue);
    private final SliderSetting aimSpeed = new SliderSetting("Aim Speed").value(0.85F).range(0.1F, 2.0F).step(0.05F).setVisible(bypass::getValue);
    private final SliderSetting trackingSpeed = new SliderSetting("Tracking Speed").value(0.85F).range(0.1F, 2.0F).step(0.05F).setVisible(bypass::getValue);

    private double rememberedSize = DEFAULT_SIZE;
    private LivingEntity onlyTargetEntity;
    private long onlyTargetAt;
    private float animatedSize = DEFAULT_SIZE;
    private long lastAnimationNs;
    private boolean shrinkingForBypass;
    private long restoreSizeAt;
    private Rotation lastBypassRotation;
    private LivingEntity lastBypassTarget;

    private Hitbox() {
        this.fixedSize.onAction(this::syncSize);
        this.fixedSizeValue.onAction(() -> {
            if (this.fixedSize.getValue()) {
                this.size.setValue(this.fixedSizeValue.getValue());
            }
        });
        this.size.onAction(() -> {
            if (!this.fixedSize.getValue() && !this.shrinkingForBypass) {
                this.rememberedSize = this.size.getValue();
            }
        });
        this.minSize.onAction(this::clampDynamicSize);
        this.maxSize.onAction(this::clampDynamicSize);
        this.step.onAction(this::clampDynamicSize);

        this.addSettings(new Setting<?>[]{
                this.targets,
                this.onlyWithWeapon,
                this.onlyArmored,
                this.onlyTarget,
                this.resetTime,
                this.invisibleHitbox,
                this.hideIndicator,
                this.fixedSize,
                this.fixedSizeValue,
                this.minSize,
                this.maxSize,
                this.step,
                this.size,
                this.animation,
                this.animationSpeed,
                this.rotationMode,
                this.bypass,
                this.antiReach,
                this.antiReachDistance,
                this.fakeSwing,
                this.searchDistance,
                this.aimSpeed,
                this.trackingSpeed
        });
    }

    @Override
    public void onEnable() {
        this.syncSize();
        this.animatedSize = DEFAULT_SIZE;
        this.lastAnimationNs = System.nanoTime();
        this.clearBypassState();
        this.clearOnlyTarget();
    }

    @Override
    public void onDisable() {
        this.size.setValue(DEFAULT_SIZE);
        this.animatedSize = DEFAULT_SIZE;
        this.lastAnimationNs = 0L;
        this.clearBypassState();
        this.clearOnlyTarget();
        this.resetAllBoxes();
    }

    @Override
    public void onEvent() {
        EventListener attackEvent = AttackEvent.getInstance().subscribe(new Listener<AttackEvent.AttackEventData>(event -> {
            if (event.entity() instanceof LivingEntity living && this.isValidTarget(living)) {
                this.onlyTargetEntity = living;
                this.onlyTargetAt = System.currentTimeMillis();
            }
        }));
        EventListener tickEvent = TickEvent.getInstance().subscribe(new Listener<TickEvent>(event -> this.onTick()));
        EventListener renderEvent = Render3DEvent.getInstance().subscribe(new Listener<Render3DEvent.Data>(event -> this.onFrame()));
        EventListener keyEvent = KeyEvent.getInstance().subscribe(new Listener<KeyEvent.Data>(this::onKey));
        this.addEvents(attackEvent, tickEvent, renderEvent, keyEvent);
    }

    private void onTick() {
        this.cleanupOnlyTarget();
        this.restoreBypassSizeIfNeeded();
    }

    private void onFrame() {
        if (mc.player == null || mc.world == null) {
            return;
        }

        this.updateAnimatedSize();
        this.applyBoxes();
        this.updateBypassRotation();
    }

    private void onKey(KeyEvent.Data event) {
        if (!this.isEnabled()) {
            return;
        }

        if (!event.mouse()) {
            this.handleSizeKeys(event);
            return;
        }

        if (event.key() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }

        if (event.action() == GLFW.GLFW_PRESS) {
            if (this.bypass.getValue() && this.canUseHitbox() && this.hasExpandedTarget()) {
                this.startBypassShrink();
            }
        } else if (event.action() == GLFW.GLFW_RELEASE && this.shrinkingForBypass) {
            this.restoreSizeAt = System.currentTimeMillis() + 50L;
        }
    }

    private void handleSizeKeys(KeyEvent.Data event) {
        if (this.fixedSize.getValue() || event.action() != GLFW.GLFW_PRESS) {
            return;
        }

        if (event.key() == GLFW.GLFW_KEY_EQUAL) {
            this.setDynamicSize(DEFAULT_SIZE);
        } else if (event.key() == GLFW.GLFW_KEY_UP) {
            this.setDynamicSize(Math.min(this.size.getValue() + this.step.getValue(), this.maxSize.getValue()));
        } else if (event.key() == GLFW.GLFW_KEY_DOWN) {
            this.setDynamicSize(Math.max(this.size.getValue() - this.step.getValue(), this.minSize.getValue()));
        }
    }

    private void setDynamicSize(double value) {
        float clamped = (float) Math.max(this.minSize.getValue(), Math.min(value, this.maxSize.getValue()));
        this.rememberedSize = clamped;
        this.size.setValue(clamped);
    }

    private void syncSize() {
        if (this.fixedSize.getValue()) {
            this.size.setValue(this.fixedSizeValue.getValue());
        } else {
            this.setDynamicSize(this.rememberedSize);
        }
    }

    private void clampDynamicSize() {
        if (!this.fixedSize.getValue()) {
            this.setDynamicSize(this.rememberedSize);
        }
    }

    private void cleanupOnlyTarget() {
        if (!this.onlyTarget.getValue() || this.onlyTargetEntity == null) {
            return;
        }

        long maxAge = (long) (this.resetTime.getValue() * 1000.0F);
        if (!this.onlyTargetEntity.isAlive() || System.currentTimeMillis() - this.onlyTargetAt >= maxAge) {
            this.clearOnlyTarget();
        }
    }

    private void clearOnlyTarget() {
        this.onlyTargetEntity = null;
        this.onlyTargetAt = 0L;
    }

    private void clearBypassState() {
        this.shrinkingForBypass = false;
        this.restoreSizeAt = 0L;
        this.lastBypassRotation = null;
        this.lastBypassTarget = null;
    }

    private void restoreBypassSizeIfNeeded() {
        if (this.restoreSizeAt == 0L || System.currentTimeMillis() < this.restoreSizeAt) {
            return;
        }

        this.restoreSizeAt = 0L;
        this.shrinkingForBypass = false;
        this.syncSize();
    }

    private void startBypassShrink() {
        if (this.getConfiguredSize() <= DEFAULT_SIZE) {
            return;
        }

        this.shrinkingForBypass = true;
        this.restoreSizeAt = System.currentTimeMillis() + 500L;
        this.size.setValue(DEFAULT_SIZE);
        this.lastBypassRotation = null;
    }

    private void updateAnimatedSize() {
        float desired = this.invisibleHitbox.getValue() ? DEFAULT_SIZE : this.getConfiguredSize();
        if (!this.animation.getValue()) {
            this.animatedSize = desired;
            this.lastAnimationNs = System.nanoTime();
            return;
        }

        long now = System.nanoTime();
        float delta = this.lastAnimationNs == 0L ? 0.0F : (now - this.lastAnimationNs) / 1_000_000_000.0F;
        this.lastAnimationNs = now;
        float factor = 1.0F - (float) Math.exp(-delta * this.animationSpeed.getValue());
        this.animatedSize += (desired - this.animatedSize) * factor;
        if (Math.abs(desired - this.animatedSize) < 0.001F) {
            this.animatedSize = desired;
        }
    }

    private void applyBoxes() {
        boolean canUse = this.canUseHitbox();
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || living == mc.player) {
                continue;
            }

            float radius = this.getOriginalRadius(entity);
            if (canUse && this.shouldExpand(living)) {
                radius += Math.max(0.0F, this.animatedSize - DEFAULT_SIZE);
            }

            this.setRadius(living, radius);
        }
    }

    private void resetAllBoxes() {
        if (mc.world == null || mc.player == null) {
            return;
        }

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity living && living != mc.player) {
                this.setRadius(living, this.getOriginalRadius(entity));
            }
        }
    }

    private void setRadius(LivingEntity entity, float radius) {
        entity.setBoundingBox(new Box(
                entity.getX() - radius,
                entity.getBoundingBox().minY,
                entity.getZ() - radius,
                entity.getX() + radius,
                entity.getBoundingBox().maxY,
                entity.getZ() + radius
        ));
    }

    @Compile
    private void updateBypassRotation() {
        if (!this.bypass.getValue() || !this.canUseHitbox()) {
            this.lastBypassTarget = null;
            this.lastBypassRotation = null;
            return;
        }

        LivingEntity target = this.findBypassTarget();
        if (target == null) {
            this.lastBypassTarget = null;
            this.lastBypassRotation = null;
            return;
        }

        Vec3d aimPoint = this.getBypassAimPoint(target);
        Rotation wanted = RotationUtil.rotationAt(aimPoint);
        Rotation current = this.lastBypassRotation != null && this.lastBypassTarget == target
                ? this.lastBypassRotation
                : new Rotation(mc.player.getYaw(), mc.player.getPitch());
        double speed = this.expandedRaycastHit(target) && !this.originalRaycastHit(target)
                ? this.aimSpeed.getValue()
                : this.trackingSpeed.getValue();

        float yaw = this.stepAngle(current.getYaw(), wanted.getYaw(), speed);
        float pitch = Math.max(-90.0F, Math.min(90.0F, this.stepAngle(current.getPitch(), wanted.getPitch(), speed)));
        this.lastBypassRotation = new Rotation(yaw, pitch);
        this.lastBypassTarget = target;

        RotationStrategy strategy = new RotationStrategy().clientLook(false).ticksUntilReset(1);
        RotationManager.getInstance().addRotation(new Rotation.VecRotation(this.lastBypassRotation, aimPoint), target, strategy, TaskPriority.HIGH, this);
    }

    private float stepAngle(float from, float to, double speed) {
        float delta = wrapDegrees(to - from);
        return from + delta * (float) speed;
    }

    private LivingEntity findBypassTarget() {
        LivingEntity best = null;
        double bestDistance = this.searchDistance.getValue();
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || !this.shouldExpand(living)) {
                continue;
            }

            double distance = mc.player.distanceTo(living);
            if (distance > bestDistance || !this.expandedRaycastHit(living)) {
                continue;
            }

            bestDistance = distance;
            best = living;
        }
        return best;
    }

    private boolean hasExpandedTarget() {
        return this.findBypassTarget() != null;
    }

    private boolean expandedRaycastHit(Entity entity) {
        Vec3d start = mc.player.getEyePos();
        Vec3d end = start.add(mc.player.getRotationVec(1.0F).multiply(this.searchDistance.getValue()));
        Box box = this.getExpandedBox(entity);
        return box.contains(start) || box.raycast(start, end).isPresent();
    }

    private boolean originalRaycastHit(Entity entity) {
        Vec3d start = mc.player.getEyePos();
        Vec3d end = start.add(mc.player.getRotationVec(1.0F).multiply(this.searchDistance.getValue()));
        Box box = this.getOriginalBox(entity);
        if (this.rotationMode.is(ROTATION_NEW)) {
            box = box.expand(0.0, NEW_MODE_VERTICAL_EXPAND, 0.0);
        }
        return box.contains(start) || box.raycast(start, end).isPresent();
    }

    private Vec3d getBypassAimPoint(Entity entity) {
        Vec3d eye = mc.player.getEyePos();
        Box original = this.getOriginalBox(entity);
        Box expanded = this.getExpandedBox(entity);
        Vec3d end = eye.add(mc.player.getRotationVec(1.0F).multiply(this.searchDistance.getValue()));
        Vec3d sample = expanded.raycast(eye, end).orElse(expanded.getCenter());
        return new Vec3d(
                Math.max(original.minX, Math.min(sample.x, original.maxX)),
                Math.max(original.minY, Math.min(sample.y, original.maxY)),
                Math.max(original.minZ, Math.min(sample.z, original.maxZ))
        );
    }

    private boolean canUseHitbox() {
        return mc.player != null
                && mc.world != null
                && (!this.onlyWithWeapon.getValue()
                || CombatTargetUtil.isWeapon(mc.player.getMainHandStack())
                || CombatTargetUtil.isWeapon(mc.player.getOffHandStack()));
    }

    private boolean shouldExpand(LivingEntity entity) {
        return this.isValidTarget(entity) && (!this.onlyTarget.getValue() || entity == this.onlyTargetEntity);
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (mc.player == null || entity == mc.player || !entity.isAlive() || entity.isDead()) {
            return false;
        }
        if (!this.matchesTargetMode(entity)) {
            return false;
        }
        if (CombatTargetUtil.isFriend(entity)) {
            return false;
        }
        return !this.onlyArmored.getValue() || !(entity instanceof PlayerEntity) || CombatTargetUtil.hasArmor(entity);
    }

    private boolean matchesTargetMode(LivingEntity entity) {
        if (this.targets.is(TARGET_ALL)) {
            return true;
        }
        if (this.targets.is(TARGET_PLAYERS)) {
            return entity instanceof PlayerEntity;
        }
        return this.targets.is(TARGET_MOBS) && entity instanceof MobEntity;
    }

    private float getConfiguredSize() {
        return this.fixedSize.getValue() ? this.fixedSizeValue.getValue() : this.size.getValue();
    }

    private float getOriginalRadius(Entity entity) {
        return (float) (entity.getType().getDimensions().getBoxAt(entity.getPos()).getLengthX() / 2.0);
    }

    public float getAdditionalMargin(Entity entity) {
        return 0.0F;
    }

    public Box getExpandedBox(Entity entity) {
        if (!(entity instanceof LivingEntity living) || !this.canUseHitbox() || !this.shouldExpand(living)) {
            return entity.getBoundingBox();
        }

        float radius = this.getOriginalRadius(entity) + Math.max(0.0F, this.getConfiguredSize() - DEFAULT_SIZE);
        Box box = new Box(
                entity.getX() - radius,
                entity.getBoundingBox().minY,
                entity.getZ() - radius,
                entity.getX() + radius,
                entity.getBoundingBox().maxY,
                entity.getZ() + radius
        );
        return this.rotationMode.is(ROTATION_NEW) ? box.expand(0.0, NEW_MODE_VERTICAL_EXPAND, 0.0) : box;
    }

    public Box getOriginalBox(Entity entity) {
        return entity.getType().getDimensions().getBoxAt(entity.getPos());
    }

    public float getEffectiveAttackDistance() {
        return 3.0F + Math.max(0.0F, this.getConfiguredSize() - DEFAULT_SIZE);
    }

    public boolean shouldCancelAttack(Entity entity) {
        if (!(entity instanceof LivingEntity living)
                || !this.isEnabled()
                || !this.antiReach.getValue()
                || this.getConfiguredSize() <= DEFAULT_SIZE
                || !this.shouldExpand(living)) {
            return false;
        }

        Vec3d eye = mc.player.getEyePos();
        Box original = this.getOriginalBox(living);
        Vec3d nearest = new Vec3d(
                Math.max(original.minX, Math.min(eye.x, original.maxX)),
                Math.max(original.minY, Math.min(eye.y, original.maxY)),
                Math.max(original.minZ, Math.min(eye.z, original.maxZ))
        );
        return eye.distanceTo(nearest) > this.antiReachDistance.getValue();
    }

    public void performFakeSwing() {
        if (this.fakeSwing.getValue() && mc.player != null) {
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.resetLastAttackedTicks();
        }
    }

    public boolean hideIndicator() {
        return this.isEnabled() && this.hideIndicator.getValue();
    }

    private static float wrapDegrees(float angle) {
        angle %= 360.0F;
        if (angle > 180.0F) {
            angle -= 360.0F;
        }
        if (angle < -180.0F) {
            angle += 360.0F;
        }
        return angle;
    }

    public static Hitbox getInstance() {
        return INSTANCE;
    }
}
