package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.world.AttackEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.combat.CombatTargetUtil;
import evil.hatred.api.utils.rotation.GCDFixer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.concurrent.ThreadLocalRandom;

@ModuleRegister(name = "Aim Assist2", category = Category.COMBAT, bind = 82, description = "Доводит прицел до цели")
public final class AimAssist2 extends Module {
    private static final AimAssist2 INSTANCE = new AimAssist2();

    private static final String SORT_DISTANCE = "Distance";
    private static final String SORT_ANGLE = "Angle";
    private static final String TARGET_DYNAMIC = "Dynamic";
    private static final String TARGET_LAST_HIT = "Last Hit";
    private static final String BIND_TOGGLE = "Toggle";
    private static final String BIND_HOLD = "Hold";

    private final SliderSetting range = new SliderSetting("Range").value(4.3F).range(1.0F, 6.0F).step(0.1F);
    private final SliderSetting fov = new SliderSetting("FOV").value(140.0F).range(5.0F, 180.0F).step(5.0F);
    private final SliderSetting hitboxExpand = new SliderSetting("Hitbox Expand").value(-0.21F).range(-0.25F, 0.25F).step(0.01F);
    private final SliderSetting smoothing = new SliderSetting("Smoothing").value(200.0F).range(5.0F, 300.0F).step(5.0F);
    private final SliderSetting strength = new SliderSetting("Strength").value(0.8F).range(0.0F, 1.0F).step(0.05F);
    private final SliderSetting acceleration = new SliderSetting("Acceleration").value(0.8F).range(0.05F, 1.0F).step(0.05F);
    private final SliderSetting mousePriority = new SliderSetting("Mouse Priority").value(0.35F).range(0.0F, 1.0F).step(0.05F);
    private final SliderSetting verticalStrength = new SliderSetting("Vertical Strength").value(0.6F).range(0.0F, 1.0F).step(0.05F);
    private final SliderSetting whileDelayDelay = new SliderSetting("While Delay Delay").value(840.0F).range(200.0F, 1000.0F).step(10.0F);
    private final SliderSetting speedMin = new SliderSetting("Speed Min").value(620.0F).range(10.0F, 1080.0F).step(10.0F);
    private final SliderSetting speedMax = new SliderSetting("Speed Max").value(980.0F).range(10.0F, 1080.0F).step(10.0F);

    private final BooleanSetting visible = new BooleanSetting("Visible").value(true);
    private final BooleanSetting toHitbox = new BooleanSetting("To Hitbox").value(true);
    private final BooleanSetting vertical = new BooleanSetting("Vertical").value(false);
    private final BooleanSetting wind = new BooleanSetting("Wind").value(false);
    private final BooleanSetting ignoreNaked = new BooleanSetting("Ignore Naked").value(false);
    private final BooleanSetting whileDelay = new BooleanSetting("While Delay").value(false);
    private final BooleanSetting weaponOnly = new BooleanSetting("Weapon Only").value(false);

    private final ModeSetting bindMode = new ModeSetting("Bind Mode").value(BIND_TOGGLE).values(BIND_TOGGLE, BIND_HOLD);
    private final ModeSetting sort = new ModeSetting("Sort").value(SORT_ANGLE).values(SORT_DISTANCE, SORT_ANGLE);
    private final ModeSetting targetMode = new ModeSetting("Target Mode").value(TARGET_LAST_HIT).values(TARGET_DYNAMIC, TARGET_LAST_HIT);
    private final MultiBooleanSetting targets = new MultiBooleanSetting("Targets").value(
            new BooleanSetting("Players").value(true),
            new BooleanSetting("Animals").value(false),
            new BooleanSetting("Mobs").value(false),
            new BooleanSetting("Invisibles").value(true)
    );

    private LivingEntity target;
    private LivingEntity lastHitTarget;
    private long targetSince;
    private long lastFrameNs;
    private double accelerationProgress;
    private double lastManualMovement;
    private boolean hasExpectedRotation;
    private float expectedYaw;
    private float expectedPitch;
    private float currentSpeed;
    private long nextSpeedUpdate;
    private double windPhase;
    private double windSpeed;

    private AimAssist2() {
        this.whileDelayDelay.setVisible(this.whileDelay::getValue);
        this.verticalStrength.setVisible(this.vertical::getValue);
        this.addSettings(new Setting<?>[]{
                this.range,
                this.fov,
                this.hitboxExpand,
                this.smoothing,
                this.strength,
                this.acceleration,
                this.mousePriority,
                this.verticalStrength,
                this.whileDelayDelay,
                this.speedMin,
                this.speedMax,
                this.visible,
                this.toHitbox,
                this.vertical,
                this.wind,
                this.ignoreNaked,
                this.whileDelay,
                this.weaponOnly,
                this.bindMode,
                this.sort,
                this.targetMode,
                this.targets
        });
    }

    @Override
    public void onEnable() {
        this.reset();
    }

    @Override
    public void onDisable() {
        this.reset();
    }

    @Override
    public void onEvent() {
        EventListener attackEvent = AttackEvent.getInstance().subscribe(new Listener<AttackEvent.AttackEventData>(this::onAttack));
        EventListener renderEvent = Render3DEvent.getInstance().subscribe(new Listener<Render3DEvent.Data>(event -> this.onFrame()));
        this.addEvents(attackEvent, renderEvent);
    }

    private void reset() {
        this.target = null;
        this.lastHitTarget = null;
        this.targetSince = 0L;
        this.lastFrameNs = 0L;
        this.accelerationProgress = 0.0;
        this.lastManualMovement = 0.0;
        this.hasExpectedRotation = false;
        this.expectedYaw = 0.0F;
        this.expectedPitch = 0.0F;
        this.currentSpeed = 0.0F;
        this.nextSpeedUpdate = 0L;
        this.randomizeWind();
    }

    private void onAttack(AttackEvent.AttackEventData event) {
        Entity entity = event.entity();
        if (entity instanceof LivingEntity living && this.isValidTarget(living)) {
            this.lastHitTarget = living;
        }
    }

    private void onFrame() {
        if (!this.canWork()) {
            this.clearActiveTarget();
            return;
        }

        long nowNs = System.nanoTime();
        double deltaSeconds = this.lastFrameNs > 0L ? (nowNs - this.lastFrameNs) / 1_000_000_000.0 : 1.0 / 60.0;
        deltaSeconds = MathHelper.clamp(deltaSeconds, 0.001, 0.1);
        this.lastFrameNs = nowNs;

        RotationState current = new RotationState(mc.player.getYaw(), mc.player.getPitch());
        this.lastManualMovement = this.estimateManualMovement(current);

        Vec3d eyePos = mc.player.getEyePos();
        AimSolution solution = this.selectAimSolution(eyePos, current);
        if (solution == null) {
            this.decayState(true);
            this.expectedYaw = current.yaw();
            this.expectedPitch = current.pitch();
            this.hasExpectedRotation = true;
            return;
        }

        if (solution.target() != this.target) {
            this.target = solution.target();
            this.targetSince = System.currentTimeMillis();
            this.accelerationProgress = 0.0;
            this.randomizeWind();
        }

        if (this.whileDelay.getValue() && System.currentTimeMillis() - this.targetSince < this.whileDelayDelay.getValue()) {
            this.decayState(false);
            this.expectedYaw = current.yaw();
            this.expectedPitch = current.pitch();
            this.hasExpectedRotation = true;
            return;
        }

        if (this.toHitbox.getValue() && this.rayHitsBox(eyePos, current, solution.box(), this.range.getValue())) {
            this.decayState(false);
            this.expectedYaw = current.yaw();
            this.expectedPitch = current.pitch();
            this.hasExpectedRotation = true;
            return;
        }

        this.updateSpeed();
        RotationState next = this.smoothRotation(current, solution.rotation(), deltaSeconds);
        if (next.isValid()) {
            mc.player.setYaw(next.yaw());
            if (this.vertical.getValue()) {
                mc.player.setPitch(next.pitch());
            }
            this.expectedYaw = next.yaw();
            this.expectedPitch = this.vertical.getValue() ? next.pitch() : current.pitch();
            this.hasExpectedRotation = true;
        }
    }

    private boolean canWork() {
        return mc.player != null
                && mc.world != null
                && (!this.weaponOnly.getValue() || CombatTargetUtil.isWeapon(mc.player.getMainHandStack()));
    }

    private void clearActiveTarget() {
        this.target = null;
        this.targetSince = 0L;
        this.lastFrameNs = 0L;
        this.accelerationProgress = 0.0;
        this.hasExpectedRotation = false;
    }

    private void decayState(boolean clearTarget) {
        if (clearTarget) {
            this.target = null;
            this.targetSince = 0L;
        }
        this.accelerationProgress *= 0.65;
    }

    private AimSolution selectAimSolution(Vec3d eyePos, RotationState current) {
        if (this.targetMode.is(TARGET_LAST_HIT)) {
            AimSolution lastHit = this.createSolution(this.lastHitTarget, eyePos, current);
            if (lastHit != null) {
                return lastHit;
            }
        }

        Box searchBox = mc.player.getBoundingBox().expand(this.range.getValue() + 1.0F);
        AimSolution best = null;
        double bestScore = Double.MAX_VALUE;
        double bestDistance = Double.MAX_VALUE;

        for (Entity entity : mc.world.getOtherEntities(mc.player, searchBox, entity -> entity instanceof LivingEntity)) {
            AimSolution solution = this.createSolution((LivingEntity) entity, eyePos, current);
            if (solution == null) {
                continue;
            }

            double score = this.sort.is(SORT_ANGLE) ? solution.angle() : solution.distance();
            if (score < bestScore || score == bestScore && solution.distance() < bestDistance) {
                best = solution;
                bestScore = score;
                bestDistance = solution.distance();
            }
        }

        return best;
    }

    private AimSolution createSolution(LivingEntity living, Vec3d eyePos, RotationState current) {
        if (living == null || !this.isValidTarget(living)) {
            return null;
        }

        Box box = this.getExpandedBox(living);
        double distance = this.distanceToBox(eyePos, box);
        if (distance > this.range.getValue() || distance < 0.1) {
            return null;
        }

        Vec3d aimPoint = this.getAimPoint(living, box, eyePos, current);
        if (this.visible.getValue() && !CombatTargetUtil.canSee(eyePos, aimPoint, mc.player)) {
            return null;
        }

        RotationState rotation = this.rotationTo(eyePos, aimPoint);
        double angle = current.deltaTo(rotation);
        if (angle > this.fov.getValue()) {
            return null;
        }

        return new AimSolution(living, box, aimPoint, rotation, distance, angle);
    }

    private boolean isValidTarget(LivingEntity living) {
        if (living == mc.player || !living.isAlive() || living.isDead() || living.getHealth() <= 0.0F) {
            return false;
        }

        if (CombatTargetUtil.isFriend(living)) {
            return false;
        }

        if (!this.matchesTargetType(living)) {
            return false;
        }

        if (living.isInvisible() && !this.targets.isEnabled("Invisibles")) {
            return false;
        }

        return !this.ignoreNaked.getValue() || !(living instanceof PlayerEntity) || CombatTargetUtil.hasArmor(living);
    }

    private boolean matchesTargetType(LivingEntity living) {
        if (living instanceof PlayerEntity) {
            return this.targets.isEnabled("Players");
        }
        if (living instanceof AnimalEntity) {
            return this.targets.isEnabled("Animals");
        }
        if (living instanceof MobEntity) {
            return this.targets.isEnabled("Mobs");
        }
        return this.targets.isEnabled("Mobs");
    }

    private Vec3d getAimPoint(LivingEntity living, Box box, Vec3d eyePos, RotationState current) {
        if (this.toHitbox.getValue()) {
            Vec3d projected = this.projectCurrentLookToBox(eyePos, current, box);
            return CombatTargetUtil.clampToBox(projected, box);
        }

        double height = living.isGliding() ? 0.5 : 0.62;
        return CombatTargetUtil.clampToBox(new Vec3d(living.getX(), box.minY + (box.maxY - box.minY) * height, living.getZ()), box);
    }

    private Vec3d projectCurrentLookToBox(Vec3d eyePos, RotationState current, Box box) {
        Vec3d direction = current.toVector();
        Vec3d center = box.getCenter();
        double projection = Math.max(0.0, center.subtract(eyePos).dotProduct(direction));
        return eyePos.add(direction.multiply(projection));
    }

    private RotationState smoothRotation(RotationState current, RotationState targetRotation, double deltaSeconds) {
        float yawDelta = MathHelper.wrapDegrees(targetRotation.yaw() - current.yaw());
        float pitchDelta = targetRotation.pitch() - current.pitch();
        if (!this.vertical.getValue()) {
            pitchDelta = 0.0F;
        }

        this.accelerationProgress = MathHelper.clamp(
                this.accelerationProgress + deltaSeconds * (0.75 + this.acceleration.getValue() * 3.25),
                0.0,
                1.0
        );

        double smoothingFactor = MathHelper.clamp((deltaSeconds * 1000.0) / Math.max(5.0F, this.smoothing.getValue()), 0.001, 1.0);
        double accelFactor = 0.25 + this.accelerationProgress * 0.75;
        double manualFactor = 1.0 - this.mousePriority.getValue() * MathHelper.clamp(this.lastManualMovement / 8.0, 0.0, 1.0);
        double factor = smoothingFactor * this.strength.getValue() * accelFactor * manualFactor;

        float maxYawMove = Math.max(0.05F, this.currentSpeed * (float) deltaSeconds);
        float maxPitchMove = Math.max(0.03F, maxYawMove * this.verticalStrength.getValue());
        float yawMove = (float) MathHelper.clamp(yawDelta * factor, -maxYawMove, maxYawMove);
        float pitchMove = (float) MathHelper.clamp(pitchDelta * factor * this.verticalStrength.getValue(), -maxPitchMove, maxPitchMove);

        if (this.wind.getValue()) {
            this.windPhase += this.windSpeed * deltaSeconds;
            yawMove += (float) (Math.sin(this.windPhase) * 0.035);
            pitchMove += (float) (Math.cos(this.windPhase * 0.7) * 0.02);
        }

        float fixedYawMove = GCDFixer.getFixRotate(yawMove);
        float fixedPitchMove = GCDFixer.getFixRotate(pitchMove);
        float yaw = current.yaw() + fixedYawMove;
        float pitch = MathHelper.clamp(current.pitch() + fixedPitchMove, -90.0F, 90.0F);
        return new RotationState(yaw, pitch);
    }

    private void updateSpeed() {
        long now = System.currentTimeMillis();
        float min = Math.min(this.speedMin.getValue(), this.speedMax.getValue());
        float max = Math.max(this.speedMin.getValue(), this.speedMax.getValue());
        if (this.currentSpeed <= 0.0F || now >= this.nextSpeedUpdate) {
            this.currentSpeed = min == max ? min : (float) ThreadLocalRandom.current().nextDouble(min, max);
            this.nextSpeedUpdate = now + ThreadLocalRandom.current().nextLong(120L, 260L);
        }
    }

    private double estimateManualMovement(RotationState current) {
        if (!this.hasExpectedRotation) {
            return 0.0;
        }

        double yawDelta = MathHelper.wrapDegrees(current.yaw() - this.expectedYaw);
        double pitchDelta = current.pitch() - this.expectedPitch;
        return Math.hypot(yawDelta, pitchDelta);
    }

    private Box getExpandedBox(LivingEntity living) {
        Box box = living.getBoundingBox();
        double expand = this.hitboxExpand.getValue();
        if (expand < 0.0) {
            double maxShrink = Math.min(Math.min(box.getLengthX(), box.getLengthY()), box.getLengthZ()) * 0.5 - 0.01;
            expand = Math.max(expand, -Math.max(0.0, maxShrink));
        }
        return box.expand(expand);
    }

    private boolean rayHitsBox(Vec3d eyePos, RotationState rotation, Box box, double maxDistance) {
        if (box.contains(eyePos)) {
            return true;
        }

        Vec3d end = eyePos.add(rotation.toVector().multiply(maxDistance));
        return box.raycast(eyePos, end).isPresent();
    }

    private RotationState rotationTo(Vec3d from, Vec3d to) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 1.0E-4) {
            return new RotationState(mc.player.getYaw(), mc.player.getPitch());
        }

        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        return new RotationState(yaw, MathHelper.clamp(pitch, -90.0F, 90.0F));
    }

    private double distanceToBox(Vec3d vec, Box box) {
        double x = MathHelper.clamp(vec.x, box.minX, box.maxX);
        double y = MathHelper.clamp(vec.y, box.minY, box.maxY);
        double z = MathHelper.clamp(vec.z, box.minZ, box.maxZ);
        return vec.distanceTo(new Vec3d(x, y, z));
    }

    private void randomizeWind() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        this.windPhase = random.nextDouble(Math.PI * 2.0);
        this.windSpeed = random.nextDouble(4.0, 9.0);
    }

    public static AimAssist2 getInstance() {
        return INSTANCE;
    }

    public boolean isHoldBindMode() {
        return this.bindMode.is(BIND_HOLD);
    }

    private record AimSolution(
            LivingEntity target,
            Box box,
            Vec3d aimPoint,
            RotationState rotation,
            double distance,
            double angle
    ) {
    }

    private record RotationState(float yaw, float pitch) {
        private double deltaTo(RotationState target) {
            double yawDelta = MathHelper.wrapDegrees(target.yaw - this.yaw);
            double pitchDelta = target.pitch - this.pitch;
            return Math.hypot(yawDelta, pitchDelta);
        }

        private Vec3d toVector() {
            float pitchRadians = this.pitch * ((float) Math.PI / 180.0F);
            float yawRadians = -this.yaw * ((float) Math.PI / 180.0F);
            float cosYaw = MathHelper.cos(yawRadians);
            float sinYaw = MathHelper.sin(yawRadians);
            float cosPitch = MathHelper.cos(pitchRadians);
            float sinPitch = MathHelper.sin(pitchRadians);
            return new Vec3d(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
        }

        private boolean isValid() {
            return Float.isFinite(this.yaw) && Float.isFinite(this.pitch);
        }
    }
}
