package evil.hatred.client.modules.impl.combat;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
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
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.concurrent.ThreadLocalRandom;

@ModuleRegister(name = "Aim Assist", category = Category.COMBAT)
public class AimAssist extends Module {
    private static final AimAssist INSTANCE = new AimAssist();
    private static final String DISTANCE = "Distance";
    private static final String HEALTH = "Health";

    private final SliderSetting distance = new SliderSetting("Distance").value(4.0F).range(1.0F, 6.0F).step(0.1F);
    private final SliderSetting fov = new SliderSetting("FOV").value(90.0F).range(20.0F, 360.0F).step(1.0F);
    private final SliderSetting speed = new SliderSetting("Speed").value(4.0F).range(0.5F, 10.0F).step(0.1F);
    private final SliderSetting aimHeight = new SliderSetting("Aim Height").value(0.85F).range(0.0F, 1.0F).step(0.05F);
    private final ModeSetting priority = new ModeSetting("Priority").value(DISTANCE).values(DISTANCE, HEALTH);
    private final MultiBooleanSetting targets = new MultiBooleanSetting("Targets").value(
            new BooleanSetting("Players").value(true),
            new BooleanSetting("Monsters").value(true),
            new BooleanSetting("Animals").value(true),
            new BooleanSetting("Armored").value(true),
            new BooleanSetting("Naked").value(true),
            new BooleanSetting("Invisible").value(false)
    );
    private final BooleanSetting onlyWithWeapon = new BooleanSetting("Only With Weapon").value(false);
    private final BooleanSetting noAimInInventory = new BooleanSetting("No Aim In Inventory").value(true);
    private final BooleanSetting onlyX = new BooleanSetting("Only X").value(false);
    private final BooleanSetting multipoint = new BooleanSetting("Multipoint").value(true);
    private final BooleanSetting wallCheck = new BooleanSetting("Wall Check").value(true);
    private final BooleanSetting disableOnDeath = new BooleanSetting("Disable On Death").value(false);
    private final BooleanSetting microMovements = new BooleanSetting("Micro Movements").value(true);

    private LivingEntity target;
    private long lastFrameNs;
    private long targetSince;
    private long multipointAt;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private double smoothOffsetX;
    private double smoothOffsetY;
    private double smoothOffsetZ;
    private double noiseYawPhase;
    private double noisePitchPhase;
    private double noiseYawSpeed;
    private double noisePitchSpeed;
    private double speedJitter;
    private double heightNoise;
    private long heightNoiseAt;

    private AimAssist() {
        this.addSettings(new Setting<?>[]{
                this.distance,
                this.fov,
                this.speed,
                this.aimHeight,
                this.priority,
                this.targets,
                this.onlyWithWeapon,
                this.noAimInInventory,
                this.onlyX,
                this.multipoint,
                this.wallCheck,
                this.disableOnDeath,
                this.microMovements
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
        EventListener renderEvent = Render3DEvent.getInstance().subscribe(new Listener<>(event -> this.onFrame()));
        this.addEvents(renderEvent);
    }

    private void reset() {
        this.target = null;
        this.lastFrameNs = 0L;
        this.targetSince = 0L;
        this.smoothOffsetX = 0.0;
        this.smoothOffsetY = 0.0;
        this.smoothOffsetZ = 0.0;
        this.heightNoise = 0.0;
        this.heightNoiseAt = 0L;
        this.randomizePattern();
        this.randomizeMultipoint();
    }

    private void onFrame() {
        if (mc.player != null && this.disableOnDeath.getValue() && (mc.player.isDead() || mc.player.getHealth() <= 0.0F)) {
            this.setEnabled(false);
            return;
        }

        if (!this.canWork()) {
            this.target = null;
            this.lastFrameNs = 0L;
            return;
        }

        long nowNs = System.nanoTime();
        double frameScale = this.lastFrameNs > 0L ? (double) (nowNs - this.lastFrameNs) / 16_666_666.7 : 1.0;
        frameScale = MathHelper.clamp(frameScale, 0.05, 3.0);
        this.lastFrameNs = nowNs;

        LivingEntity found = this.findTarget();
        if (found == null) {
            this.target = null;
            this.targetSince = 0L;
            this.smoothOffsetX *= 0.75;
            this.smoothOffsetY *= 0.75;
            this.smoothOffsetZ *= 0.75;
            return;
        }

        if (found != this.target) {
            this.target = found;
            this.targetSince = System.currentTimeMillis();
            this.randomizePattern();
            this.randomizeMultipoint();
        }

        this.updateMicroMovements();
        this.updateMultipoint();
        this.rotateTo(found, frameScale);
    }

    private boolean canWork() {
        return mc.player != null
                && mc.world != null
                && (!this.onlyWithWeapon.getValue() || CombatTargetUtil.isWeapon(mc.player.getMainHandStack()))
                && (!this.noAimInInventory.getValue() || !(mc.currentScreen instanceof HandledScreen));
    }

    private LivingEntity findTarget() {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d look = mc.player.getRotationVec(1.0F);
        double maxDistance = this.distance.getValue();
        double maxFov = this.fov.getValue() / 2.0;
        boolean byHealth = this.priority.is(HEALTH);
        LivingEntity best = null;
        double bestValue = Double.MAX_VALUE;

        Box searchBox = mc.player.getBoundingBox().expand(maxDistance);
        for (Entity entity : mc.world.getOtherEntities(mc.player, searchBox, entity -> entity instanceof LivingEntity)) {
            LivingEntity living = (LivingEntity) entity;
            if (!this.isValidTarget(living)) {
                continue;
            }

            double distanceToTarget = mc.player.distanceTo(living);
            if (distanceToTarget > maxDistance || distanceToTarget < 0.5) {
                continue;
            }

            Vec3d aimPoint = this.getAimPoint(living);
            if (this.wallCheck.getValue() && !CombatTargetUtil.canSee(eyePos, aimPoint, mc.player)) {
                continue;
            }

            double angle = this.angleTo(eyePos, look, aimPoint);
            if (angle > maxFov) {
                continue;
            }

            double value = byHealth ? living.getHealth() + living.getAbsorptionAmount() : distanceToTarget;
            if (value < bestValue) {
                bestValue = value;
                best = living;
            }
        }

        return best;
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

        if (living.isInvisible() && !this.targets.isEnabled("Invisible")) {
            return false;
        }

        boolean armored = CombatTargetUtil.hasArmor(living);
        if (armored && !this.targets.isEnabled("Armored")) {
            return false;
        }

        return armored || this.targets.isEnabled("Naked");
    }

    private boolean matchesTargetType(LivingEntity living) {
        if (living instanceof PlayerEntity) {
            return this.targets.isEnabled("Players");
        }

        if (living instanceof AnimalEntity) {
            return this.targets.isEnabled("Animals");
        }

        if (living instanceof MobEntity) {
            return this.targets.isEnabled("Monsters");
        }

        return this.targets.isEnabled("Monsters");
    }

    private Vec3d getAimPoint(LivingEntity living) {
        double height = this.aimHeight.getValue() + (this.microMovements.getValue() ? this.heightNoise : 0.0);
        double x = this.multipoint.getValue() ? this.smoothOffsetX : 0.0;
        double y = this.multipoint.getValue() ? this.smoothOffsetY : 0.0;
        double z = this.multipoint.getValue() ? this.smoothOffsetZ : 0.0;
        return CombatTargetUtil.getAimPoint(living, (float) MathHelper.clamp(height, 0.05, 0.95), x, y, z);
    }

    private void rotateTo(LivingEntity living, double frameScale) {
        Vec3d aimPoint = this.getAimPoint(living);
        Vec3d eyePos = mc.player.getEyePos();
        double dx = aimPoint.x - eyePos.x;
        double dy = aimPoint.y - eyePos.y;
        double dz = aimPoint.z - eyePos.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 0.001) {
            return;
        }

        float currentYaw = mc.player.getYaw();
        float currentPitch = mc.player.getPitch();
        double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
        double targetPitch = -Math.toDegrees(Math.atan2(dy, horizontal));
        double yawDelta = MathHelper.wrapDegrees(targetYaw - currentYaw);
        double pitchDelta = this.onlyX.getValue() ? 0.0 : targetPitch - currentPitch;
        double angle = this.onlyX.getValue() ? Math.abs(yawDelta) : Math.sqrt(yawDelta * yawDelta + pitchDelta * pitchDelta);
        if (angle < 0.05) {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        boolean micro = this.microMovements.getValue();
        double lockedFor = MathHelper.clamp((double) (System.currentTimeMillis() - this.targetSince) / (micro ? 500.0 : 350.0), 0.0, 1.0);
        double ease = 1.0 - Math.pow(1.0 - lockedFor, micro ? 2.2 : 2.5);
        double multiplier = this.getAngleMultiplier(angle, micro);
        double factor = MathHelper.clamp(this.speed.getValue() * ease * multiplier * frameScale * 0.028, 0.005, angle > 30.0 ? 0.96 : 0.92);

        double yawMove = yawDelta * factor;
        double pitchMove = pitchDelta * factor * (micro ? 0.85 + random.nextDouble(0.3) : 1.0);

        if (micro) {
            this.noiseYawPhase += this.noiseYawSpeed + random.nextDouble(-0.03, 0.03);
            this.noisePitchPhase += this.noisePitchSpeed + random.nextDouble(-0.025, 0.025);
            double noise = 0.06 + random.nextDouble(0.08);
            yawMove += Math.sin(this.noiseYawPhase) * noise;
            pitchMove += Math.cos(this.noisePitchPhase) * noise * 0.55;
            yawMove *= this.speedJitter;
        }

        yawMove = MathHelper.clamp(yawMove, -3.5, 3.5);
        pitchMove = MathHelper.clamp(pitchMove, -2.5, 2.5);

        float newYaw = currentYaw + (float) yawMove;
        float newPitch = MathHelper.clamp(currentPitch + (float) pitchMove, -90.0F, 90.0F);
        if (!Float.isNaN(newYaw) && !Float.isNaN(newPitch) && !Float.isInfinite(newYaw) && !Float.isInfinite(newPitch)) {
            mc.player.setYaw(newYaw);
            mc.player.setPitch(newPitch);
        }
    }

    private double getAngleMultiplier(double angle, boolean micro) {
        if (micro) {
            if (angle < 3.0) {
                return 0.35 + ThreadLocalRandom.current().nextDouble(0.25);
            }
            if (angle < 10.0) {
                return 0.7 + ThreadLocalRandom.current().nextDouble(0.3);
            }
            if (angle < 25.0) {
                return 0.85 + ThreadLocalRandom.current().nextDouble(0.3);
            }
            if (angle < 50.0) {
                return 1.15 + ThreadLocalRandom.current().nextDouble(0.35);
            }
            return 1.4 + ThreadLocalRandom.current().nextDouble(0.4);
        }

        if (angle < 3.0) {
            return 0.45;
        }
        if (angle < 10.0) {
            return 0.85;
        }
        if (angle < 25.0) {
            return 1.0;
        }
        if (angle < 50.0) {
            return 1.3;
        }
        return 1.6;
    }

    private double angleTo(Vec3d eyePos, Vec3d look, Vec3d aimPoint) {
        Vec3d toTarget = aimPoint.subtract(eyePos);
        double length = toTarget.length();
        if (length < 0.001) {
            return 0.0;
        }

        double dot = look.dotProduct(toTarget.multiply(1.0 / length));
        return Math.toDegrees(Math.acos(MathHelper.clamp(dot, -1.0, 1.0)));
    }

    private void updateMicroMovements() {
        if (!this.microMovements.getValue()) {
            return;
        }

        long now = System.currentTimeMillis();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (now >= this.heightNoiseAt) {
            this.heightNoise = MathHelper.clamp(this.heightNoise + random.nextDouble(-0.06, 0.06), -0.2, 0.15);
            this.heightNoiseAt = now + random.nextLong(180L, 450L);
        }

        if (random.nextDouble() < 0.015) {
            this.speedJitter = random.nextDouble(0.7, 1.3);
        }
    }

    private void updateMultipoint() {
        if (!this.multipoint.getValue()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now >= this.multipointAt) {
            this.randomizeMultipoint();
        }

        double smooth = this.microMovements.getValue()
                ? this.randomBetween(0.02, 0.07)
                : 0.05;
        this.smoothOffsetX += (this.offsetX - this.smoothOffsetX) * smooth;
        this.smoothOffsetY += (this.offsetY - this.smoothOffsetY) * smooth;
        this.smoothOffsetZ += (this.offsetZ - this.smoothOffsetZ) * smooth;
    }

    private void randomizePattern() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        this.noiseYawPhase = random.nextDouble(Math.PI * 2.0);
        this.noisePitchPhase = random.nextDouble(Math.PI * 2.0);
        this.noiseYawSpeed = random.nextDouble(0.08, 0.25);
        this.noisePitchSpeed = random.nextDouble(0.06, 0.2);
        this.speedJitter = random.nextDouble(0.75, 1.25);
        this.heightNoise = random.nextDouble(-0.1, 0.2);
        this.heightNoiseAt = System.currentTimeMillis() + random.nextLong(180L, 450L);
    }

    private void randomizeMultipoint() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        this.offsetX = random.nextDouble(-0.35, 0.35);
        this.offsetY = random.nextDouble(-0.12, 0.12);
        this.offsetZ = random.nextDouble(-0.35, 0.35);
        this.multipointAt = System.currentTimeMillis() + random.nextLong(300L, 900L);
    }

    private double randomBetween(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    public static AimAssist getInstance() {
        return INSTANCE;
    }
}
