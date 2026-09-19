package evil.hatred.client.modules.impl.combat;

import      ru.metaculture.sdk.Compile;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.GameLoopEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.player.move.SprintEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.system.configs.TargetListManager;
import evil.hatred.api.utils.combat.BestPoint;
import evil.hatred.api.utils.math.StopWatch;
import evil.hatred.api.utils.other.TPSTracker;
import evil.hatred.api.utils.player.DirectionalInput;
import evil.hatred.api.utils.player.InventoryUtil;
import evil.hatred.api.utils.player.combat.IdealHitUtils;
import evil.hatred.api.utils.player.combat.RaytraceUtil;
import evil.hatred.api.utils.player.simulate.SimulatedPlayer;
import evil.hatred.api.utils.rotation.GCDFixer;
import evil.hatred.api.utils.rotation.MathAngle;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.RotationComponent;
import evil.hatred.api.utils.rotation.FreeLookComponent;
import evil.hatred.api.utils.rotation.Turns;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.client.modules.impl.movement.ElytraTarget;
import evil.hatred.client.modules.impl.render.SwingAnimations;
import evil.hatred.client.services.AimRecordService;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

@ModuleRegister(name = "Aura", category = Category.COMBAT, description = "Автоматически атакует цели рядом с вами")
public class KillAura extends Module {
    public final ModeSetting rotation = new ModeSetting("Rotation").value("Vanilla").values("Vanilla", "Polar", "Up", "MVG/CraftCube", "Assist", "LonyGrief", "CraftCube2", "Smooth", "NoRot", "Matrix");
    public final ModeSetting priority = new ModeSetting("Priority").value("Distance").values("Health", "Distance", "All");
    private final SliderSetting targetHoldTime = new SliderSetting("Target Hold").value(800.0f).range(0.0f, 3000.0f).step(50.0f);
    private final MultiBooleanSetting targets = new MultiBooleanSetting("Targets").value(
            new BooleanSetting("Players").value(true),
            new BooleanSetting("Naked").value(true),
            new BooleanSetting("Monsters").value(true),
            new BooleanSetting("Animals").value(true)
    );

    public final SliderSetting distance = new SliderSetting("Distance").value(3.0f).range(2.0f, 6.0f).step(0.1f);
    private final SliderSetting preRotation = new SliderSetting("Pre Distance").value(1.5f).range(0.0f, 3.0f).step(0.1f);
    public final BooleanSetting raycastCheck = new BooleanSetting("Raycast Check").value(true);
    public final BooleanSetting raytrace = new BooleanSetting("Raytrace").value(true);
    public final BooleanSetting smartAim = new BooleanSetting("Smart Aim").value(true);

    public final SliderSetting assistRadius = new SliderSetting("Assist Radius").value(0.0f).range(-0.5f, 1.0f).step(0.01f).setVisible(() -> rotation.is("Assist"));
    public final SliderSetting assistSpeedAimed = new SliderSetting("Assist Speed Aimed").value(0.25f).range(0.0f, 5.0f).step(0.01f).setVisible(() -> rotation.is("Assist"));
    public final SliderSetting assistSpeedGround = new SliderSetting("Assist Speed Ground").value(2.0f).range(0.0f, 5.0f).step(0.01f).setVisible(() -> rotation.is("Assist"));
    public final SliderSetting assistSpeedAir = new SliderSetting("Assist Speed Air").value(2.0f).range(0.0f, 5.0f).step(0.01f).setVisible(() -> rotation.is("Assist"));
    private final BooleanSetting slopElytraAcceleration = new BooleanSetting("Slop Elytra Accel").value(false);
    private final SliderSetting slopAccelerationMultiplier = new SliderSetting("Slop Accel Multiplier").value(1.5F).range(1.0F, 5.0F).step(0.1F);
    public final ModeSetting moveFix = new ModeSetting("Move Fix").value("Focused").values("Focused", "Free");

    public final BooleanSetting onlyCrits = new BooleanSetting("Only Crits").value(true);
    private final BooleanSetting autoKruki = new BooleanSetting("Auto Kruki").value(false);
    private final BooleanSetting syncTps = new BooleanSetting("Sync TPS").value(false);
    private final BooleanSetting attackDebug = new BooleanSetting("Attack Debug").value(false);
    private final BooleanSetting shieldBreak = new BooleanSetting("Shield Break").value(true);
    private final BooleanSetting legitShieldBreak = new BooleanSetting("Legit Shield Break").value(true).setVisible(shieldBreak::getValue);
    public final BooleanSetting clientLook = new BooleanSetting("Client Look").value(true);
    public final BooleanSetting recordDatasets = new BooleanSetting("Record datasets").value(false).setVisible(() -> rotation.is("NoRot"));
    private static final KillAura instance = new KillAura();

    private float RANDOM_STRENGTH = 0.75f;
    private static StopWatch stopWatch = new StopWatch();
    private final TPSTracker tpsTracker = TPSTracker.getInstance();
    private long lastSyncedAttackTime;
    private LivingEntity target;
    public static LivingEntity lastTarget;
    public int ticksToAttack;
    private long lastTargetHoldTime;

    private int razvorotikTicks;

    private boolean back;
    public float speedAcceleration;
    public float obhod;
    public static long lastPhysicalMoveTime;

    public float lastYaw;
    public float lastPitch;
    private float slothVisualYaw;
    private float slothVisualPitch;
    private float slothOscillatorTime;

    private LivingEntity slothTrackedTarget;
    private float slothCurrentYaw;
    private float slothCurrentPitch;
    private float slothVelocityYaw;
    private float slothVelocityPitch;
    private double slothAimPointX;
    private double slothAimPointY;
    private double slothAimPointZ;
    private double slothAimVelocityX;
    private double slothAimVelocityY;
    private double slothAimVelocityZ;
    private float slothNoiseAngle;
    private final float slothNoiseAmplitude = 1.8F;
    private int slothHitPhase;
    private int slothHitTimer;
    private float slothPitchBeforeHit;
    private long slothFirstSeenTime;
    private int slothReactionMs;
    private boolean slothReactionComplete;
    private float slothLastSentYaw;
    private float slothLastSentPitch;
    private float slothSmoothYaw;
    private float slothSmoothPitch;
    private float slothOutsideYaw;
    private float slothOutsidePitch;
    private int slothOutsideDuration;
    private int slothJerkCount;
    private long slothNextAimPointUpdate;
    private boolean slothPathActive;
    private float slothPathStartYaw;
    private float slothPathStartPitch;
    private float slothPathProgress;
    private float slothPathSpeed;
    private float slothPathCurveYaw;
    private float slothPathCurvePitch;
    private float slothPathPhase;
    private float slothPathMaxYawStep;
    private float slothPathMaxPitchStep;
    private boolean slothPathShort;
    private long slothLastGroundHitboxTime;
    private boolean slothJumpCorrectionPaused;
    private boolean slothPitchDriftActive;
    private float slothPitchDriftTarget;
    private float slothPitchDriftSpeed;
    private float slothPitchDriftPhase;
    private float polarTick;
    private float polarLastAttackPitch;
    private final StopWatch polarCooldownTimer = new StopWatch();
    private long polarLastLookUpTime;
    private long polarNextLookUpDelay = ThreadLocalRandom.current().nextLong(90000L, 180000L);
    private boolean polarLookingUp;
    private long polarLookUpStartTime;
    private int polarLookUpDuration;
    private long polarAimFrameCounter;
    private long polarCachedAimFrame = -1L;
    private LivingEntity polarCachedAimTarget;
    private Vec3d polarCachedBestVector;
    private final SecureRandom slothRandom = new SecureRandom();
    private final AtomicLong slothTime = new AtomicLong(0);
    private LivingEntity testRotationTarget;
    private float testCurYaw = Float.NaN;
    private float testCurPitch = Float.NaN;
    private float testVelYaw;
    private float testVelPitch;
    private float testLastSentYaw = Float.NaN;
    private float testLastSentPitch = Float.NaN;
    private double testSwayTime = Math.random() * 100.0;
    private double testPitchSwayTime = Math.random() * 100.0;
    private LivingEntity test2RotationTarget;
    private float test2CurrentYaw = Float.NaN;
    private float test2CurrentPitch = Float.NaN;
    private float test2YawVelocity;
    private float test2PitchVelocity;
    private double test2Phase = Math.random() * Math.PI * 2.0;
    private double test2MicroPhase = Math.random() * Math.PI * 2.0;
    private boolean slopAccelerating;
    private boolean slopRotating;
    private LivingEntity slopTarget;
    private float slopSmoothedYaw;
    private float slopSmoothedPitch;
    private float slopYawVelocity;
    private float slopPitchVelocity;
    private float slopSpeedScale = 1.0F;
    private float slopAccelerationProgress;
    private long slopLastNoiseUpdate;
    private double slopAimOffsetX;
    private double slopAimOffsetY;
    private double slopAimOffsetZ;
    private double slopTargetOffsetX;
    private double slopTargetOffsetY;
    private double slopTargetOffsetZ;
    private double slopAimSmooth = 0.08;
    private long slopNextAimPointUpdate;
    private long slopNextAimShakeUpdate;
    private double slopAimShakeX;
    private double slopAimShakeY;
    private double slopAimShakeZ;
    private double slopInfinityPhase = Math.random() * Math.PI * 2.0;
    private double slopInfinitySpeed = 0.12;
    private double slopInfinityTargetSpeed = 0.12;
    private long slopLastInfinityUpdate;
    private long slopNextInfinitySpeedUpdate;
    private float bobaSpeedAcceleration = 0.0F;
    private boolean bobaBack;
    private int bobaTargetId = Integer.MIN_VALUE;
    private Vec3d bobaLastAimPoint;
    private float bobaFilteredYawStep;
    private float bobaFilteredPitchStep;
    private float bobaNoiseYaw;
    private float bobaNoisePitch;
    private boolean bobaInitialized;
    private float bobaJitterOffset;
    private int bobaTickCounter;
    private LivingEntity bobaTrackedTarget;
    private float bobaCurrentYaw;
    private float bobaCurrentPitch;
    private float bobaVelocityYaw;
    private float bobaVelocityPitch;
    private double bobaAimPointX;
    private double bobaAimPointY;
    private double bobaAimPointZ;
    private float bobaNoiseAngle;
    private final float bobaNoiseAmplitude = 1.8F;
    private int bobaHitPhase;
    private int bobaHitTimer;
    private float bobaPitchBeforeHit;
    private long bobaFirstSeenTime;
    private int bobaReactionMs;
    private boolean bobaReactionComplete;
    private float bobaLastSentYaw;
    private float bobaLastSentPitch;
    private float bobaSmoothYaw;
    private float bobaSmoothPitch;
    private boolean noRotDatasetRecording;
    private final AtomicLong matrixTime = new AtomicLong(0);

    public KillAura() {
        this.addSettings(
                rotation, priority, targetHoldTime, targets, distance, preRotation, raycastCheck, raytrace, smartAim,
                assistRadius, assistSpeedAimed, assistSpeedGround,
                assistSpeedAir, moveFix,
                onlyCrits, autoKruki, syncTps, attackDebug, shieldBreak, legitShieldBreak, clientLook, recordDatasets
        );
        rotation.onAction(this::normalizeRemovedRotationModes);
    }

    @Compile
    private void onGameUpdate(GameLoopEvent event) {
        if (mc.player == null) return;
        polarAimFrameCounter++;

        if (ElytraTarget.getInstance().updateResolverRotation(clientLook.getValue())) {
            lastYaw = mc.player.getYaw();
            lastPitch = mc.player.getPitch();
            return;
        }

        normalizeRemovedRotationModes();
        updateNoRotDatasetRecording();
        if (target == null) {
            return;
        }

        switch (rotation.getValue()) {
            case "Vanilla" -> updateVanillaRotation(target);
            case "Polar" -> updatePolarRotation(target, shouldPolarPreHitSnap(), false);
            case "Up" -> updateUpRotation(target);
            case "MVG/CraftCube" -> updateMvgCraftCubeRotation(target);
            case "Assist" -> updateAssistRotation(target);
            case "LonyGrief" -> updateLonyGriefRotation(target);
            case "CraftCube2" -> updateCraftCube2Rotation(target);
            case "Smooth" -> updateSmoothRotation(target);
            case "NoRot" -> updateNoRotRotation();
            case "Matrix" -> updateMatrixRotation(target);
        }
    }

    private void onChangeSprint(SprintEvent.SprintEventData e) {
        if (canStopSprinting()) e.setSprint(false);
    }

    private void onMoveInput(MovementInputEvent.MovementInputEventData event) {
        if (mc.player == null) return;
        if (moveFix.is("Free")) return;
        if (!moveFix.is("Focused")) return;
        if (target == null) return;

        DirectionalInput input = event.getDirectionalInput();
        if (!input.isMoving()) return;

        if (mc.player.isGliding()) {
            setDirectionalInput(input, 1.0f, 0.0f);
            return;
        }

        float yaw = MathHelper.wrapDegrees(mc.player.getYaw());
        double dx = target.getX() - mc.player.getX();
        double dz = target.getZ() - mc.player.getZ();
        double targetAngle = MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);

        float bestForward = 0, bestStrafe = 0;
        float smallestDiff = Float.MAX_VALUE;
        for (float f = -1f; f <= 1f; f++) {
            for (float s = -1f; s <= 1f; s++) {
                if (f == 0 && s == 0) continue;
                double predictedAngle = MathHelper.wrapDegrees(Math.toDegrees(RotationComponent.direction(yaw, f, s)));
                float diff = (float) Math.abs(MathHelper.wrapDegrees((float)(targetAngle - predictedAngle)));
                if (diff < smallestDiff) {
                    smallestDiff = diff;
                    bestForward = f;
                    bestStrafe = s;
                }
            }
        }

        setDirectionalInput(input, bestForward, bestStrafe);
    }

    private void setDirectionalInput(DirectionalInput input, float forward, float strafe) {
        input.setForwards(forward > 0.0f);
        input.setBackwards(forward < 0.0f);
        input.setLeft(strafe > 0.0f);
        input.setRight(strafe < 0.0f);
    }

    private boolean isSlothOrbitInput(DirectionalInput input, LivingEntity target) {
        if (mc.player == null || target == null) return false;
        if (!(input.isLeft() || input.isRight())) return false;

        double maxOrbitDistance = distance.getValue() + preRotation.getValue() + 0.75F;
        if (mc.player.distanceTo(target) > maxOrbitDistance) return false;

        Vec3d toTarget = new Vec3d(
                target.getX() - mc.player.getX(),
                0.0,
                target.getZ() - mc.player.getZ()
        );
        if (toTarget.lengthSquared() < 1.0E-4) return false;

        double targetAngle = MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(toTarget.z, toTarget.x)) - 90.0);
        float yawDiff = Math.abs(MathHelper.wrapDegrees((float) (targetAngle - mc.player.getYaw())));
        return yawDiff > 25.0F;
    }


    private void onUpdate(final TickEvent ignored) {
        if (mc.player == null || mc.world == null) return;

        if (ticksToAttack > 0) ticksToAttack--;
        if (razvorotikTicks > 0) razvorotikTicks--;

        updateTarget();

        if (target != null) {
            lastTarget = target;
            ElytraTarget.getInstance().updateSlowdownState(target, ticksToAttack);

            if (rotation.is("Polar")) {
                updatePolarNightAttack();
                return;
            }

            if (canStopSprinting()) mc.player.setSprinting(false);

            if (breakShieldAndAttack()) {
                ticksToAttack = IdealHitUtils.getInstance().shouldUseTargetHurtCooldown() ? 1 : 10;
                return;
            }

            if (canAttack()) {
                ElytraTarget.getInstance().startResolver();

                logAttackDebug("normal");
                mc.interactionManager.attackEntity(mc.player, target);
                markSyncedAttack();
                SwingAnimations.getInstance().markAuraHit();
                mc.player.swingHand(Hand.MAIN_HAND);
                resetTargetHoldTimer();

                ticksToAttack = IdealHitUtils.getInstance().shouldUseTargetHurtCooldown() ? 1 : 10;
            }
        } else {
            ElytraTarget.getInstance().resetState();
            speedAcceleration = 0;
            razvorotikTicks = 0;
            resetTestRotationState();
            resetTest2RotationState();
            resetSlopRotationState();
            resetBobaRotationState();
            matrixTime.set(0);
        }
    }

    private boolean breakShieldAndAttack() {
        if (!shieldBreak.getValue() || !(target instanceof PlayerEntity playerTarget) || !playerTarget.isBlocking()) {
            return false;
        }
        if (rotation.is("NoRot") && !canNoRotHitCurrentTarget()) {
            return false;
        }
        if (mc.player == null || mc.interactionManager == null || mc.getNetworkHandler() == null) {
            return false;
        }
        if (!isTargetWithinAttackDistance(target)) {
            return false;
        }
        if (!isTpsCooldownReady(500L)) {
            return false;
        }

        int hotbarSlot = InventoryUtil.findAxeInInventory(true);
        int inventorySlot = InventoryUtil.findAxeInInventory(false);
        int previousSlot = mc.player.getInventory().selectedSlot;

        if (hotbarSlot != -1) {
            swapToShieldBreakSlot(hotbarSlot);
            attackCurrentTarget();
            restoreShieldBreakSlot(previousSlot);
            return true;
        }

        if (inventorySlot != -1) {
            int swapSlot = InventoryUtil.findBestSlotInHotBar();
            if (swapSlot == -1) {
                return false;
            }

            InventoryUtil.swapSlots(inventorySlot, swapSlot);
            swapToShieldBreakSlot(swapSlot);
            attackCurrentTarget();
            restoreShieldBreakSlot(previousSlot);
            InventoryUtil.swapSlots(inventorySlot, swapSlot);
            return true;
        }

        return false;
    }

    private void swapToShieldBreakSlot(int slot) {
        if (legitShieldBreak.getValue()) {
            mc.player.getInventory().selectedSlot = slot;
        } else {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    private void restoreShieldBreakSlot(int previousSlot) {
        if (legitShieldBreak.getValue()) {
            mc.player.getInventory().selectedSlot = previousSlot;
        } else {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
        }
    }

    private void attackCurrentTarget() {
        logAttackDebug("shield");
        mc.interactionManager.attackEntity(mc.player, target);
        markSyncedAttack();
        SwingAnimations.getInstance().markAuraHit();
        mc.player.swingHand(Hand.MAIN_HAND);
        resetTargetHoldTimer();
    }

    private void resetTargetHoldTimer() {
        lastTargetHoldTime = System.currentTimeMillis();
    }

    private void logAttackDebug(String source) {
        if (!attackDebug.getValue() || mc.player == null || target == null) return;

        boolean vanillaCritical = isVanillaCriticalLikely();
        boolean idealCritical = IdealHitUtils.getInstance().canCritical();
        float trackedFall = IdealHitUtils.getInstance().getTrackedFallDistance();

        print(String.format(Locale.ROOT,
                "Aura hit[%s] target=%s onlyCrits=%s vanillaCrit=%s idealCrit=%s critUnavailable=%s onGround=%s jumping=%s sprinting=%s fall=%.4f trackedFall=%.4f velY=%.5f hurt=%d ticks=%d cooldown=%.3f",
                source,
                target.getName().getString(),
                onlyCrits.getValue(),
                vanillaCritical,
                idealCritical,
                IdealHitUtils.getInstance().isCriticalUnavailableForAttack(),
                mc.player.isOnGround(),
                mc.options.jumpKey.isPressed(),
                mc.player.isSprinting(),
                mc.player.fallDistance,
                trackedFall,
                mc.player.getVelocity().y,
                target.hurtTime,
                ticksToAttack,
                mc.player.getAttackCooldownProgress(0.5f)
        ));
    }

    private boolean isVanillaCriticalLikely() {
        return mc.player.fallDistance > 0.0f
                && !mc.player.isOnGround()
                && !mc.player.isClimbing()
                && !mc.player.isTouchingWater()
                && !mc.player.isInLava()
                && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                && !mc.player.hasVehicle()
                && !mc.player.isSprinting();
    }

    private boolean isValidEntity(Entity entity) {
        if (!entity.isAlive()) return false;
        PlayerEntity player = mc.player;
                if (entity instanceof ClientPlayerEntity) return false;
        if (entity instanceof ArmorStandEntity) return false;
        if (rotation.is("NoRot") && !(entity instanceof PlayerEntity)) return false;
        if (shouldIgnoreAutoKruki(entity)) return false;
        if (entity instanceof PlayerEntity p && p.getArmor() != 0 && !targets.isEnabled("Players")) return false;
        if (entity instanceof PlayerEntity p && p.getArmor() == 0 && !targets.isEnabled("Naked")) return false;
        if ((entity instanceof HostileEntity || entity instanceof AmbientEntity) && !targets.isEnabled("Monsters"))
            return false;
        if ((entity instanceof PassiveEntity || entity instanceof FishEntity) && !targets.isEnabled("Animals"))
            return false;
        if (entity instanceof PlayerEntity p) {
            if (evil.hatred.api.utils.combat.CombatTargetUtil.isFriend(p)) return false;
            if (!TargetListManager.getInstance().isEmpty() && !TargetListManager.getInstance().contains(p.getName().getString())) return false;
        } else if (!TargetListManager.getInstance().isEmpty()) {
            return false;
        }
        if (distanceToBox(player.getEyePos(), entity.getBoundingBox()) > (player.isGliding() ? 50 : distance.getValue() + preRotation.getValue()))
            return false;
        return true;
    }

    private boolean shouldIgnoreAutoKruki(Entity entity) {
        if (!autoKruki.getValue() || entity == null) {
            return false;
        }

        String name = entity.getName().getString();
        if (name.contains("-50%")) {
            return true;
        }

        return entity.getDisplayName() != null && entity.getDisplayName().getString().contains("-50%");
    }

    public boolean canAttack() {
        if (target == null) return false;
        PlayerEntity player = mc.player;
        if (player == null || !isTargetWithinAttackDistance(target)) return false;
        if (!isTpsCooldownReady(500L)) return false;

        ElytraTarget elytraTarget = ElytraTarget.getInstance();
        elytraTarget.updateTurnaroundState(target);

        if (elytraTarget.shouldHitAfterOvertake(target)) {
            Vec3d predict = elytraTarget.predict(target);
            double distToPredict = player.getEyePos().distanceTo(predict);

            if (distToPredict > elytraTarget.getOvertakeDistance()) return false;
        }

        boolean targetHurtCooldown = IdealHitUtils.getInstance().shouldUseTargetHurtCooldown();
        if (targetHurtCooldown) {
            if (ticksToAttack > 0) return false;
            if (!IdealHitUtils.getInstance().isTargetReadyForNextHit(target)) return false;
        } else {
            if (!IdealHitUtils.getInstance().cooldownIsReached(false)) return false;
            if (ticksToAttack > 0) return false;
        }

        if (rotation.is("NoRot")) {
            return canNoRotHitCurrentTarget() && IdealHitUtils.getInstance().canCritical();
        }

        if (target.isGliding()) {
            if (elytraTarget.isTurnaroundActive()) {
                float targetYaw = new Rotation(RotationUtil.calculate(target.getBoundingBox().getCenter())).getYaw();
                float yawDiff = Math.abs(MathHelper.wrapDegrees(lastYaw - targetYaw));

                if (yawDiff > 5f) {
                    return false;
                }
            }
        } else {
            if (raycastCheck.getValue() && !canReachTargetBox(target, distance.getValue())) {
                return false;
            }

            if (rotation.is("NoRot")) {
                if (!canNoRotHitCurrentTarget()) {
                    return false;
                }
            } else if (raytrace.getValue() && !isCrosshairInTargetBox(target, distance.getValue())) {
                return false;
            }

        }

        return IdealHitUtils.getInstance().canCritical();
    }

    private boolean canNoRotHitCurrentTarget() {
        return target instanceof PlayerEntity
                && mc.player != null
                && isPhysicalCrosshairInTargetBox(target, distance.getValue());
    }

    private boolean isPhysicalCrosshairInTargetBox(Entity entity, double range) {
        if (mc.player == null || entity == null) return false;

        Box box = entity.getBoundingBox().expand(entity.getTargetingMargin());
        return RaytraceUtil.rayTrace(mc.player.getRotationVec(1.0F), range, box);
    }

    private boolean isTargetWithinAttackDistance(Entity entity) {
        if (mc.player == null || entity == null) {
            return false;
        }

        double attackDistance = distance.getValue();
        return mc.player.distanceTo(entity) <= attackDistance
                && distanceToBox(mc.player.getEyePos(), entity.getBoundingBox()) <= attackDistance;
    }

    private boolean canReachTargetBox(Entity entity, double range) {
        Vec3d eyePos = mc.player.getEyePos();
        Box box = entity.getBoundingBox().expand(entity.getTargetingMargin());
        Vec3d closestPoint = closestPointOnBox(eyePos, box);

        if (RaytraceUtil.rayTrace(getAuraRotationVector(), range, box)) {
            return true;
        }

        if (eyePos.distanceTo(closestPoint) > range) {
            return false;
        }

        HitResult blockHit = mc.world.raycast(new RaycastContext(
                eyePos,
                closestPoint,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        ));
        return blockHit.getType() == HitResult.Type.MISS
                || eyePos.squaredDistanceTo(blockHit.getPos()) >= eyePos.squaredDistanceTo(closestPoint) - 1.0E-4;
    }

    private boolean isCrosshairInTargetBox(Entity entity, double range) {
        if (mc.player == null || entity == null) return false;

        Box box = entity.getBoundingBox().expand(entity.getTargetingMargin());
        return RaytraceUtil.rayTrace(getAuraRotationVector(), range, box);
    }

    private Vec3d getAuraRotationVector() {
        float yaw = Float.isFinite(lastYaw) ? lastYaw : Rotation.cameraYaw();
        float pitch = Float.isFinite(lastPitch) ? lastPitch : Rotation.cameraPitch();
        return new Rotation(yaw, pitch).toVector();
    }

    private double distanceToBox(Vec3d point, Box box) {
        return point.distanceTo(closestPointOnBox(point, box));
    }

    private Vec3d closestPointOnBox(Vec3d point, Box box) {
        return new Vec3d(
                MathHelper.clamp(point.x, box.minX, box.maxX),
                MathHelper.clamp(point.y, box.minY, box.maxY),
                MathHelper.clamp(point.z, box.minZ, box.maxZ)
        );
    }

    @Compile
    private boolean shouldPolarPreHitSnap() {
        return shouldPolarPrepareSnap();
    }

    @Compile
    private boolean shouldPolarPrepareSnap() {
        if (target == null || mc.player == null || mc.world == null) return false;
        if (getStrictDistance(target) >= getPolarAttackDistance()) return false;

        long remainingCooldown = getPolarNightCooldown() - polarCooldownTimer.getTime();
        if (remainingCooldown <= 0L) {
            return true;
        }

        int remainingTicks = (int) Math.ceil(remainingCooldown / 50.0);
        return remainingTicks <= getPolarSnapPrepareTicks(target);
    }

    @Compile
    private int getPolarSnapPrepareTicks(LivingEntity target) {
        Vec3d directionVec = getCachedPolarBestVectorOnEntityBox(target).subtract(mc.player.getEyePos());
        float targetYaw = (float) Math.toDegrees(Math.atan2(-directionVec.x, directionVec.z));
        float targetPitch = (float) MathHelper.clamp(
                -Math.toDegrees(Math.atan2(directionVec.y, Math.hypot(directionVec.x, directionVec.z))),
                -90.0,
                90.0
        );

        float yawDelta = Math.abs(MathHelper.wrapDegrees(targetYaw - mc.player.getYaw()));
        float pitchDelta = Math.abs(targetPitch - mc.player.getPitch());
        int yawTicks = (int) Math.ceil(yawDelta / 95.0f);
        int pitchTicks = (int) Math.ceil(pitchDelta / 7.0f);

        return MathHelper.clamp(Math.max(yawTicks, pitchTicks) + 2, 6, 12);
    }

    @Compile
    private void updatePolarNightAttack() {
        if (target == null || mc.player == null || mc.world == null) return;

        if (polarResetSprintTick()) {
            mc.player.setSprinting(false);
            mc.options.sprintKey.setPressed(false);
        }

        float polarAttackDistance = getPolarAttackDistance();
        double strictDistance = getStrictDistance(target);
        if (strictDistance >= polarAttackDistance) {
            return;
        }

        long remainingCooldown = getPolarNightCooldown() - polarCooldownTimer.getTime();
        if (!polarCooldownTimer.finished(getPolarNightCooldown())) {
            return;
        }
        if (!isTpsCooldownReady(500L)) {
            return;
        }
        boolean critical = IdealHitUtils.getInstance().canCritical();
        if (!critical) {
            return;
        }

        boolean ray = polarAnyEntityOnRay();
        if (!ray) {
            return;
        }

        mc.player.setSprinting(false);
        mc.options.sprintKey.setPressed(false);
        logAttackDebug("polar");
        mc.interactionManager.attackEntity(mc.player, target);
        markSyncedAttack();
        SwingAnimations.getInstance().markAuraHit();
        mc.player.swingHand(Hand.MAIN_HAND);
        resetTargetHoldTimer();
        polarCooldownTimer.reset();
    }

    @Compile
    private boolean shouldPolarNightAttack(boolean rayCast, long cooldownOffset) {
        if (target == null || mc.player == null || mc.world == null) return false;
        float polarAttackDistance = getPolarAttackDistance();
        if (getStrictDistance(target) >= polarAttackDistance) return false;
        if (!polarCooldownTimer.finished(getPolarNightCooldown() + cooldownOffset)) return false;
        if (!IdealHitUtils.getInstance().canCritical()) return false;
        return !rayCast || polarAnyEntityOnRay();
    }

    @Compile
    private boolean polarAnyEntityOnRay() {
        if (target == null || mc.player == null) return false;
        return RaytraceUtil.rayTrace(
                getVectorForRotation(mc.player.getPitch(), mc.player.getYaw()),
                getPolarAttackDistance(),
                target.getBoundingBox()
        );
    }

    @Compile
    private float getPolarAttackDistance() {
        return Math.min(distance.getValue(), 2.95f);
    }

    @Compile
    private Vec3d getVectorForRotation(float pitch, float yaw) {
        float yawRadians = -yaw * ((float) Math.PI / 180.0f) - (float) Math.PI;
        float pitchRadians = -pitch * ((float) Math.PI / 180.0f);
        float cosYaw = (float) Math.cos(yawRadians);
        float sinYaw = (float) Math.sin(yawRadians);
        float cosPitch = -(float) Math.cos(pitchRadians);
        float sinPitch = (float) Math.sin(pitchRadians);
        return new Vec3d(sinYaw * cosPitch, sinPitch, cosYaw * cosPitch);
    }

    @Compile
    private long getPolarNightCooldown() {
        if (mc.player == null) return 500L;

        double attackSpeed = mc.player.getAttributeValue(EntityAttributes.ATTACK_SPEED);
        long msCooldown = (long) (1.0 / attackSpeed * 1000.0 * 0.8);
        return getTpsAdjustedCooldown(msCooldown + 40L);
    }

    private long getTpsAdjustedCooldown(long baseCooldown) {
        if (!syncTps.getValue()) {
            return baseCooldown;
        }

        float tps = MathHelper.clamp(tpsTracker.getTps(), 0.1F, 20.0F);
        if (tps >= 20.0F) {
            return baseCooldown;
        }

        float multiplier = 20.0F / tps;
        float additionalFactor = 1.0F + (20.0F - tps) * 0.05F;
        long adjusted = (long) (baseCooldown * multiplier * additionalFactor);
        return Math.min(adjusted, 3000L);
    }

    private boolean isTpsCooldownReady(long baseCooldown) {
        if (!syncTps.getValue()) {
            return true;
        }
        return System.currentTimeMillis() >= lastSyncedAttackTime + getTpsAdjustedCooldown(baseCooldown);
    }

    private void markSyncedAttack() {
        lastSyncedAttackTime = System.currentTimeMillis();
    }

    @Compile
    private boolean polarResetSprintTick() {
        return target != null
                && shouldPolarNightAttack(false, -60L)
                && !mc.player.isOnGround()
                && !mc.player.isSubmergedIn(net.minecraft.registry.tag.FluidTags.WATER)
                && mc.player.getVelocity().y <= 0.16477328182606651;
    }

    public boolean canStopSprinting() {
        if (target == null) return false;
        if (!IdealHitUtils.getInstance().cooldownIsReached(true)) return false;
        if (ticksToAttack > 1) return false;
        if (SimulatedPlayer.simulateLocalPlayer(1).fallDistance == 0) return false;
        return true;
    }

    private void updateTarget() {
        Vec3d eyePos = mc.player.getEyePos();
        List<TargetCandidate> candidates = new ArrayList<>();

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity livingEntity) || !isValidEntity(entity)) continue;

            candidates.add(new TargetCandidate(
                    livingEntity,
                    livingEntity.getHealth(),
                    distanceToBox(eyePos, livingEntity.getBoundingBox())
            ));
        }

        if (candidates.isEmpty()) {
            target = null;
            lastTargetHoldTime = 0L;
            return;
        }

        long now = System.currentTimeMillis();
        boolean currentTargetValid = target != null && candidates.stream().anyMatch(candidate -> candidate.entity() == target);
        if (target != null && !currentTargetValid) {
            lastTargetHoldTime = 0L;
        }

        if (currentTargetValid && now - lastTargetHoldTime < targetHoldTime.getValue().longValue()) {
            return;
        }

        Comparator<TargetCandidate> comparator = switch (priority.getValue()) {
            case "Health" -> Comparator.comparingDouble(TargetCandidate::health)
                    .thenComparingDouble(TargetCandidate::distance);
            case "Distance" -> Comparator.comparingDouble(TargetCandidate::distance)
                    .thenComparingDouble(TargetCandidate::health);
            case "All" -> createCombinedPriorityComparator(candidates);
            default -> Comparator.comparingDouble(TargetCandidate::distance)
                    .thenComparingDouble(TargetCandidate::health);
        };

        LivingEntity nextTarget = candidates.stream()
                .min(comparator)
                .map(TargetCandidate::entity)
                .orElse(null);
        if (target != nextTarget) {
            lastTargetHoldTime = now;
        }
        target = nextTarget;
    }

    private Comparator<TargetCandidate> createCombinedPriorityComparator(List<TargetCandidate> candidates) {
        double minHealth = candidates.stream().mapToDouble(TargetCandidate::health).min().orElse(0.0);
        double maxHealth = candidates.stream().mapToDouble(TargetCandidate::health).max().orElse(minHealth);
        double minDistance = candidates.stream().mapToDouble(TargetCandidate::distance).min().orElse(0.0);
        double maxDistance = candidates.stream().mapToDouble(TargetCandidate::distance).max().orElse(minDistance);

        return Comparator.<TargetCandidate>comparingDouble(candidate ->
                        normalize(candidate.health(), minHealth, maxHealth)
                                + normalize(candidate.distance(), minDistance, maxDistance))
                .thenComparingDouble(TargetCandidate::distance)
                .thenComparingDouble(TargetCandidate::health);
    }

    private double normalize(double value, double min, double max) {
        double range = max - min;
        return range <= 1.0E-6 ? 0.0 : (value - min) / range;
    }

    private record TargetCandidate(LivingEntity entity, double health, double distance) {
    }

    @Compile
    private void updateVanillaRotation(LivingEntity target) {
        if (target == null) return;

        Vec3d targetPoint = resolveMultipoint(target, BestPoint.getNearestPoint(target), distance.getValue());
        var rotation = new Rotation(RotationUtil.calculate(targetPoint));

        RotationComponent.update(rotation, 360, 360, 360, 360, 0, 1, clientLook.getValue());
    }

    @Compile
    private void updatePolarRotation(LivingEntity target, boolean isAttack, boolean check) {
        if (target == null || mc.player == null || mc.world == null) return;

        long currentTime = System.currentTimeMillis();
        if (!polarLookingUp && currentTime - polarLastLookUpTime >= polarNextLookUpDelay) {
            polarLookingUp = true;
            polarLookUpStartTime = currentTime;
            polarLookUpDuration = ThreadLocalRandom.current().nextInt(270, 390);
            polarLastLookUpTime = currentTime;
            polarNextLookUpDelay = ThreadLocalRandom.current().nextLong(10500L, 13200L);
        }

        boolean fastspeed = false;
        if (polarLookingUp && currentTime - polarLookUpStartTime >= polarLookUpDuration) {
            polarLookingUp = false;
        }

        if (currentTime - polarLookUpStartTime >= polarLookUpDuration + 60L) {
            fastspeed = true;
        }

        boolean attackSnap = isAttack && getStrictDistance(target) < distance.getValue() && !check;
        boolean exactHitSnap = attackSnap && polarCooldownTimer.finished(getPolarNightCooldown());
        Vec3d aimPoint = getPolarAimPoint(target);
        Vec3d directionVec = aimPoint.subtract(mc.player.getEyePos());
        boolean playerGliding = mc.player.isGliding();
        float targetYaw = (float) Math.toDegrees(Math.atan2(-directionVec.x, directionVec.z));
        float baseYaw = playerGliding ? targetYaw : FreeLookComponent.getFreeYaw();
        if (attackSnap) {
            polarTick = randomValue(6.0f, 7.0f);
        }

        float fov = (float) calculateFovFromCamera(target);
        float baseFov = 360.0f;
        float yawChangeSpeed = randomValue(22.0f, 29.0f);
        float randomAttackShift = 0.0f;
        float waveA = (float) Math.cos(System.currentTimeMillis() / 40.0);
        float waveB = (float) Math.sin(System.currentTimeMillis() / 70.0);

        if (polarTick > 0.0f && Math.abs(fov) < baseFov) {
            yawChangeSpeed = randomValue(90.0f, 120.0f);
            baseYaw = targetYaw;
            randomAttackShift = (waveA + waveB) * randomLerp(1.0f, 2.0f);
            polarTick--;
        }

        float basePitch = (float) MathHelper.clamp(
                -Math.toDegrees(Math.atan2(directionVec.y, Math.hypot(directionVec.x, directionVec.z))),
                -90.0,
                90.0
        );
        float yawJitter = exactHitSnap ? 0.0f : waveA * randomLerp(11.0f, 14.0f) + randomAttackShift;
        float pitchJitter = exactHitSnap ? 0.0f : waveB * randomLerp(4.0f, 7.0f) + randomAttackShift;
        if (attackSnap) {
            polarLastAttackPitch = basePitch;
        }

        float finalPitch = !playerGliding && polarLookingUp ? -randomValue(85.0f, 90.0f) : basePitch;
        Rotation newRotation = new Rotation(baseYaw + yawJitter, finalPitch + pitchJitter);
        RotationComponent.update(
                newRotation,
                playerGliding ? 360.0f : (attackSnap ? 120.0f : yawChangeSpeed),
                playerGliding ? 360.0f : (attackSnap ? 90.0f : (polarLookingUp ? randomLerp(120.0f, 170.0f) : (fastspeed ? randomLerp(120.0f, 170.0f) : randomLerp(6.0f, 8.0f)))),
                25.0f,
                25.0f,
                0,
                15,
                false
        );
        lastYaw = newRotation.getYaw();
        lastPitch = newRotation.getPitch();
    }

    @Compile
    private Vec3d getPolarAimPoint(LivingEntity target) {
        if (ElytraTarget.getInstance().shouldPredictIgnoringTurnaround(target)) {
            Vec3d predicted = ElytraTarget.getInstance().predict(target);
            double boxHeight = target.getBoundingBox().maxY - target.getBoundingBox().minY;
            return new Vec3d(predicted.x, predicted.y + boxHeight * 0.5, predicted.z);
        }

        return getCachedPolarBestVectorOnEntityBox(target);
    }

    @Compile
    private Vec3d getCachedPolarBestVectorOnEntityBox(LivingEntity target) {
        if (target == null) {
            return mc.player.getEyePos();
        }

        if (polarCachedAimFrame == polarAimFrameCounter
                && polarCachedAimTarget == target
                && polarCachedBestVector != null) {
            return polarCachedBestVector;
        }

        polarCachedBestVector = getPolarBestVectorOnEntityBox(target.getBoundingBox());
        polarCachedAimTarget = target;
        polarCachedAimFrame = polarAimFrameCounter;
        return polarCachedBestVector;
    }

    @Compile
    private double getStrictDistance(Entity entity) {
        Vec3d eyePos = mc.player.getEyePos();
        return getClosestVec(eyePos, entity.getBoundingBox()).subtract(eyePos).length();
    }

    @Compile
    private Vec3d getClosestVec(Vec3d vec, Box box) {
        return new Vec3d(
                MathHelper.clamp(vec.x, box.minX, box.maxX),
                MathHelper.clamp(vec.y, box.minY, box.maxY),
                MathHelper.clamp(vec.z, box.minZ, box.maxZ)
        );
    }

    @Compile
    private double calculateFovFromCamera(LivingEntity target) {
        Vec3d eyePos = mc.player.getCameraPosVec(mc.getRenderTickCounter().getTickDelta(false));
        Vec3d vec = getPolarClosestTargetPoint(target).subtract(eyePos);
        float rawYaw = MathHelper.wrapDegrees((float) (Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0));
        float rawPitch = (float) (-Math.toDegrees(Math.atan2(vec.y, Math.sqrt(vec.x * vec.x + vec.z * vec.z))));
        float yawDelta = MathHelper.wrapDegrees(rawYaw - mc.player.getYaw());
        float pitchDelta = rawPitch - mc.player.getPitch();
        return Math.sqrt(yawDelta * yawDelta + pitchDelta * pitchDelta);
    }

    @Compile
    private Vec3d getPolarClosestTargetPoint(Entity entity) {
        float tickDelta = mc.getRenderTickCounter().getTickDelta(false);
        return getClosestTargetPoint(mc.player.getCameraPosVec(tickDelta), entity, Math.min(entity.getWidth(), entity.getHeight()) / 4.0f);
    }

    @Compile
    private Vec3d getClosestTargetPoint(Vec3d vec, Entity entity, float point) {
        Box box = entity.getBoundingBox().expand(-point);
        Vec3d closestPoint = getClosestVec(vec, box);
        return closestPoint == null ? entity.getBoundingBox().getCenter() : closestPoint;
    }

    @Compile
    private Vec3d getPolarBestVectorOnEntityBox(Box aabb) {
        if (aabb == null) {
            return mc.player.getEyePos();
        }

        double[] whh = new double[]{aabb.maxX - aabb.minX, aabb.maxY - aabb.minY, (aabb.maxY - aabb.minY) / 1.1f};
        double[] xyz = new double[]{aabb.minX + whh[0] / 2.0, aabb.minY, aabb.minZ + whh[0] / 2.0};
        double[] diffs = new double[]{mc.player.getY() - xyz[1], getDistanceXZ(xyz[0], xyz[2])};
        double ddtn = clamp(quartOut((diffs[1] - whh[0] / 2.0) / (5.0 + whh[0] / 2.0)), 0.1, 0.95);
        double pca = clamp(ddtn * ddtn, 0.0, 1.0);
        double pitchPointHeight = clamp(whh[2] / 2.0 * pca + whh[2] / 2.0 * clamp(diffs[0] + pca, 0.0, 1.0), 0.0, whh[2]);
        Vec3d defaultVec = new Vec3d(xyz[0], xyz[1] + pitchPointHeight, xyz[2]);

        if (whh[1] <= 1.0) {
            return defaultVec;
        }

        float factorDown = 1.0f - (float) Math.max(Math.min((diffs[1] - 2.0) / 3.0, 1.0), 0.0);
        Vec3d toSortVec = new Vec3d(
                mc.player.getX(),
                mc.player.getY() + 0.6f + lerp(pitchPointHeight, pitchPointHeight / 2.5, factorDown),
                mc.player.getZ()
        );

        Vec3d closestVisibleVec = closestEntityBoxVec3dAlternate(aabb, toSortVec);
        return closestVisibleVec != null ? closestVisibleVec : defaultVec;
    }

    @Compile
    private Vec3d closestEntityBoxVec3dAlternate(Box aabb, Vec3d toSortVec) {
        double offsetXYZ = 0.01f;
        int maxPointsCountXZ = 17;
        int minPointsCountXZ = 5;
        int maxPointsCountY = 24;
        int minPointsCountY = 6;
        aabb = aabb.offset(-offsetXYZ, -offsetXYZ, -offsetXYZ);
        double[] whh = new double[]{aabb.maxX - aabb.minX, aabb.maxY - aabb.minY, (aabb.maxY - aabb.minY) / 1.05};
        double[] xyz = new double[]{aabb.minX + whh[0] / 2.0, aabb.minY, aabb.minZ + whh[0] / 2.0};
        double[] xyz1 = new double[]{aabb.minX, aabb.minY, aabb.minZ};
        double[] xyz2 = new double[]{aabb.maxX, aabb.maxY, aabb.maxZ};
        float sqrtWHH0CubeD2 = (float) Math.sqrt(whh[0] * whh[0] + whh[0] * whh[0] + whh[0] * whh[0]) / 2.0f;
        float factorCount = (float) ((1.0 - Math.min(mc.player.getPos().distanceTo(new Vec3d(xyz[0], xyz[1], xyz[2])) / 5.0, 1.0))
                * Math.min(mc.player.getPos().distanceTo(new Vec3d(xyz[0], mc.player.getY(), xyz[2])) / 0.6f, 1.0));
        int pointsCountXZ = lerp(minPointsCountXZ, maxPointsCountXZ, factorCount);
        int pointsCountY = lerp(minPointsCountY, maxPointsCountY, factorCount);
        float scaleSeenCheck = 0.0f;
        Vec3d closestVisibleVec = null;
        double closestDistance = Double.MAX_VALUE;

        for (int xsI = 0; xsI < pointsCountXZ; xsI++) {
            boolean edgeX = xsI == 0 || xsI == pointsCountXZ - 1;
            double xs = lerp(xyz1[0], xyz2[0], xsI / (double) (pointsCountXZ - 1));
            for (int zsI = 0; zsI < pointsCountXZ; zsI++) {
                boolean edgeZ = zsI == 0 || zsI == pointsCountXZ - 1;
                double zs = lerp(xyz1[2], xyz2[2], zsI / (double) (pointsCountXZ - 1));
                for (int ysI = 0; ysI < pointsCountY; ysI++) {
                    boolean edgeY = ysI == 0 || ysI == pointsCountY - 1;
                    double ys = lerp(xyz1[1], xyz2[1], ysI / (double) (pointsCountY - 1));
                    Vec3d vec = new Vec3d(xs, ys, zs);
                    if ((edgeX || edgeZ || edgeY)
                            && !(mc.player.getPos().distanceTo(vec.add(0.0, -mc.player.getStandingEyeHeight(), 0.0)) < sqrtWHH0CubeD2)
                            && localSeen(vec, scaleSeenCheck)) {
                        double distance = vec.distanceTo(toSortVec);
                        if (distance < closestDistance) {
                            closestDistance = distance;
                            closestVisibleVec = vec;
                        }
                    }
                }
            }
        }

        return closestVisibleVec;
    }

    @Compile
    private boolean localSeen(Vec3d xyz, float scale) {
        return scale == 0.0f
                ? seenOnce(xyz.x, xyz.y, xyz.z)
                : seenOnce(xyz.x, xyz.y, xyz.z)
                && seenOnce(xyz.x, xyz.y + scale, xyz.z)
                && seenOnce(xyz.x, xyz.y - scale, xyz.z)
                && seenOnce(xyz.x + scale, xyz.y, xyz.z)
                && seenOnce(xyz.x - scale, xyz.y, xyz.z)
                && seenOnce(xyz.x, xyz.y, xyz.z + scale)
                && seenOnce(xyz.x, xyz.y, xyz.z - scale);
    }

    @Compile
    private boolean seenOnce(double x, double y, double z) {
        return mc.world != null && mc.world.raycast(new RaycastContext(
                mc.player.getEyePos(),
                new Vec3d(x, y, z),
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                mc.player
        )).getType() != HitResult.Type.BLOCK;
    }

    @Compile
    private double getDistanceXZ(double x, double z) {
        double dx = mc.player.getX() - x;
        double dz = mc.player.getZ() - z;
        return MathHelper.sqrt((float) (dx * dx + dz * dz));
    }

    @Compile
    private double quartOut(double value) {
        value = clamp(value, 0.0, 1.0);
        return 1.0 - Math.pow(1.0 - value, 4.0);
    }

    @Compile
    private float randomValue(float min, float max) {
        return min + ThreadLocalRandom.current().nextFloat() * (max - min);
    }

    @Compile
    private float randomLerp(float min, float max) {
        return min + ThreadLocalRandom.current().nextFloat() * (max - min);
    }

    @Compile
    private double clamp(double value, double min, double max) {
        return Math.min(max, Math.max(value, min));
    }

    @Compile
    private double lerp(double a, double b, double f) {
        return a + f * (b - a);
    }

    @Compile
    private int lerp(int a, int b, float f) {
        return a + (int) (f * (b - a));
    }

    @Compile
    private void slReset() {
        slothTrackedTarget = null;
        slothVelocityYaw = slothVelocityPitch = 0.0F;
        slothAimPointX = slothAimPointY = slothAimPointZ = 0.0;
        slothAimVelocityX = slothAimVelocityY = slothAimVelocityZ = 0.0;
        slothNoiseAngle = 0.0F;
        slothHitPhase = slothHitTimer = 0;
        slothFirstSeenTime = 0;
        slothReactionComplete = false;
        slothReactionMs = 0;
        slothOutsideYaw = slothOutsidePitch = 0.0F;
        slothOutsideDuration = 0;
        slothJerkCount = 0;
        slothLastGroundHitboxTime = 0L;
        slothJumpCorrectionPaused = false;
        slothPitchDriftActive = false;
        slothPitchDriftTarget = 0.0F;
        slothPitchDriftSpeed = 0.0F;
        slothPitchDriftPhase = 0.0F;
        slothNextAimPointUpdate = 0L;
        slResetSlothPath();
        if (mc.player != null) {
            slothCurrentYaw = mc.player.getYaw();
            slothCurrentPitch = mc.player.getPitch();
            slothLastSentYaw = slothCurrentYaw;
            slothLastSentPitch = slothCurrentPitch;
            slothSmoothYaw = slothCurrentYaw;
            slothSmoothPitch = slothCurrentPitch;
        } else {
            slothCurrentYaw = slothCurrentPitch = 0.0F;
            slothLastSentYaw = slothLastSentPitch = 0.0F;
            slothSmoothYaw = slothSmoothPitch = 0.0F;
        }
    }

    @Compile
    private float slCalcGcd() {
        double s = mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
        return (float) (s * s * s * 1.2);
    }

    @Compile
    private void slPickAimPoint(LivingEntity e) {
        Box bb = e.getBoundingBox();
        double w = bb.maxX - bb.minX;
        double h = bb.maxY - bb.minY;
        double d = bb.maxZ - bb.minZ;

        slothAimPointX = (Math.random() - 0.5) * w * 0.12;
        slothAimPointY = (Math.random() - 0.5) * h * 0.11;
        slothAimPointZ = (Math.random() - 0.5) * d * 0.12;
        slothAimVelocityX = 0.0;
        slothAimVelocityY = 0.0;
        slothAimVelocityZ = 0.0;
    }

    @Compile
    public void slOnAttack() {
        slothHitPhase = 1;
        slothHitTimer = 0;
        slothPitchBeforeHit = slothCurrentPitch;
        slothOutsideDuration = ThreadLocalRandom.current().nextInt(4, 8);
        slothJerkCount = ThreadLocalRandom.current().nextInt(2, 5);

        if (target != null) {
            slPickOutsideRotation(target);
        } else {
            slothOutsideYaw = slothLastSentYaw + randomLerp(12.0F, 24.0F) * (ThreadLocalRandom.current().nextBoolean() ? 1.0F : -1.0F);
            slothOutsidePitch = MathHelper.clamp(slothLastSentPitch + randomLerp(-10.0F, 10.0F), -89.0F, 89.0F);
        }
    }

    @Compile
    private float slMeasureAngle(LivingEntity e) {
        if (mc.player == null) return 0.0F;

        Vec3d eyes = mc.player.getEyePos();
        Vec3d mid = e.getBoundingBox().getCenter();
        Vec3d delta = mid.subtract(eyes);

        float needYaw = (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0F;
        float needPitch = (float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalLength()));

        float dYaw = Math.abs(MathHelper.wrapDegrees(needYaw - mc.player.getYaw()));
        float dPitch = Math.abs(needPitch - mc.player.getPitch());

        return dYaw + dPitch;
    }

    @Compile
    private int slComputeReaction(float angle) {
        if (angle > 130.0F) return 0 + (int) (Math.random() * 10);
        if (angle > 70.0F) return 0 + (int) (Math.random() * 10);
        if (angle > 30.0F) return 0 + (int) (Math.random() * 10);
        return 0 + (int) (Math.random() * 5);
    }

    @Compile
    private boolean slIsMovingForward() {
        if (mc.player == null) return false;
        return mc.options.forwardKey.isPressed();
    }

    @Compile
    private boolean slIsOvertakingTarget(LivingEntity target) {
        if (mc.player == null || target == null) return false;

        Vec3d playerPos = mc.player.getPos();
        Vec3d targetPos = target.getPos();

        Vec3d playerVel = new Vec3d(
                mc.player.getX() - mc.player.prevX,
                mc.player.getY() - mc.player.prevY,
                mc.player.getZ() - mc.player.prevZ
        );

        Vec3d targetVel = new Vec3d(
                target.getX() - target.prevX,
                target.getY() - target.prevY,
                target.getZ() - target.prevZ
        );

        Vec3d toTarget = targetPos.subtract(playerPos).normalize();

        double playerSpeedToTarget = playerVel.dotProduct(toTarget);
        double targetSpeedToPlayer = targetVel.dotProduct(toTarget.multiply(-1));

        double relativeSpeed = playerSpeedToTarget + targetSpeedToPlayer;

        double distance = Math.sqrt(
                Math.pow(playerPos.x - targetPos.x, 2) +
                        Math.pow(playerPos.z - targetPos.z, 2)
        );

        return relativeSpeed > 0.05 && distance < 4.0;
    }

    @Compile
    private float[] slGenerateNoise(float dist) {
        slothNoiseAngle += 0.042F + (float)(Math.random() * 0.018F);

        float scale = MathHelper.clamp(dist / 4.5F, 0.25F, 1.0F);
        float amp = slothNoiseAmplitude * scale;

        float n1 = (float) Math.sin(slothNoiseAngle * 0.87) * 0.38F;
        float n2 = (float) Math.sin(slothNoiseAngle * 1.43 + 0.75) * 0.28F;
        float n3 = (float) Math.cos(slothNoiseAngle * 1.18 + 0.35) * 0.32F;
        float n4 = (float) Math.cos(slothNoiseAngle * 1.76 + 1.42) * 0.23F;

        float yawNoise = (n1 + n2) * amp;
        float pitchNoise = (n3 + n4) * amp * 0.52F;

        yawNoise += ((float) Math.random() - 0.5F) * amp * 0.13F;
        pitchNoise += ((float) Math.random() - 0.5F) * amp * 0.09F;

        return new float[]{yawNoise, pitchNoise};
    }

    @Compile
    private float slSmoothStep(float x) {
        x = MathHelper.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    @Compile
    private float slAccelCurve(float x) {
        x = MathHelper.clamp(x, 0.0F, 1.0F);
        return 1.0F - (1.0F - x) * (1.0F - x);
    }

    @Compile
    private float slSpringInterp(float current, float target, float vel, float stiffness, float damping) {
        float diff = target - current;
        float acc = diff * stiffness - vel * damping;
        return vel + acc;
    }

    @Compile
    private float slSmoothLerp(float from, float to, float alpha) {
        alpha = MathHelper.clamp(alpha, 0.0F, 1.0F);
        float delta = MathHelper.wrapDegrees(to - from);
        return from + delta * alpha;
    }

    @Compile
    private Vec3d slGetTargetPosition(LivingEntity target, boolean bothGliding) {
        return ElytraTarget.getInstance().predict(target);
    }

    @Compile
    private Rotation slRotationTo(Vec3d point) {
        Vec3d direction = point.subtract(mc.player.getEyePos());
        float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalLength()));
        return new Rotation(yaw, MathHelper.clamp(pitch, -89.0F, 89.0F));
    }

    @Compile
    private Rotation slInsideRotation(LivingEntity target, Vec3d targetCenter) {
        Vec3d aimPos = targetCenter.add(slothAimPointX, slothAimPointY, slothAimPointZ);
        return slRotationTo(aimPos);
    }

    @Compile
    private void slPickOutsideRotation(LivingEntity target) {
        if (mc.player == null || target == null) return;

        Vec3d center = slGetTargetPosition(target, mc.player.isGliding() && target.isGliding());
        Rotation base = slInsideRotation(target, center);
        Box box = target.getBoundingBox().expand(target.getTargetingMargin());
        double range = Math.max(distance.getValue() + preRotation.getValue(), mc.player.getEyePos().distanceTo(center) + 0.75);

        for (int i = 0; i < 18; i++) {
            double angle = Math.toRadians(randomLerp(0.0F, 180.0F));
            float radius = randomLerp(8.0F, 34.0F);
            float verticalSide = ThreadLocalRandom.current().nextBoolean() ? 1.0F : -1.0F;
            float yaw = base.getYaw() + (float) Math.cos(angle) * radius + randomLerp(-5.0F, 5.0F);
            float pitch = MathHelper.clamp(base.getPitch() + (float) Math.sin(angle) * radius * verticalSide + randomLerp(-4.0F, 4.0F), -89.0F, 89.0F);

            if (!RaytraceUtil.rayTrace(new Rotation(yaw, pitch).toVector(), range, box)) {
                slothOutsideYaw = yaw;
                slothOutsidePitch = pitch;
                return;
            }
        }

        double angle = Math.toRadians(randomLerp(0.0F, 180.0F));
        float radius = randomLerp(28.0F, 48.0F);
        float verticalSide = ThreadLocalRandom.current().nextBoolean() ? 1.0F : -1.0F;
        slothOutsideYaw = base.getYaw() + (float) Math.cos(angle) * radius;
        slothOutsidePitch = MathHelper.clamp(base.getPitch() + (float) Math.sin(angle) * radius * verticalSide, -89.0F, 89.0F);
    }

    @Compile
    private Rotation slWideHitboxRotation(LivingEntity target, boolean allowOutside) {
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;

        double expandX = allowOutside && ThreadLocalRandom.current().nextInt(3) == 0 ? width * randomLerp(0.18F, 0.42F) : 0.0;
        double expandY = allowOutside && ThreadLocalRandom.current().nextInt(4) == 0 ? height * randomLerp(0.08F, 0.22F) : 0.0;
        double expandZ = allowOutside && ThreadLocalRandom.current().nextInt(3) == 0 ? depth * randomLerp(0.18F, 0.42F) : 0.0;

        double x = randomDouble(box.minX - expandX, box.maxX + expandX);
        double y = randomDouble(box.minY + height * 0.12 - expandY, box.maxY - height * 0.06 + expandY);
        double z = randomDouble(box.minZ - expandZ, box.maxZ + expandZ);

        if (allowOutside && ThreadLocalRandom.current().nextBoolean()) {
            x = ThreadLocalRandom.current().nextBoolean()
                    ? box.minX - expandX + width * randomLerp(0.0F, 0.18F)
                    : box.maxX + expandX - width * randomLerp(0.0F, 0.18F);
        }

        if (allowOutside && ThreadLocalRandom.current().nextInt(3) == 0) {
            z = ThreadLocalRandom.current().nextBoolean()
                    ? box.minZ - expandZ + depth * randomLerp(0.0F, 0.18F)
                    : box.maxZ + expandZ - depth * randomLerp(0.0F, 0.18F);
        }

        return slRotationTo(new Vec3d(x, y, z));
    }

    @Compile
    private double randomDouble(double min, double max) {
        return min + ThreadLocalRandom.current().nextDouble() * (max - min);
    }

    @Compile
    private float slSampleProfile(float[] profile) {
        float position = ThreadLocalRandom.current().nextFloat() * (profile.length - 1);
        int index = (int) position;
        if (index >= profile.length - 1) {
            return profile[profile.length - 1];
        }

        float t = position - index;
        return MathHelper.lerp(t, profile[index], profile[index + 1]);
    }

    @Compile
    private int slTargetCadence(boolean hitPhase, boolean postPhase) {
        if (hitPhase) {
            return ThreadLocalRandom.current().nextInt(3, 5);
        }

        if (postPhase) {
            return ThreadLocalRandom.current().nextInt(4, 7);
        }

        return ThreadLocalRandom.current().nextInt(6, 11);
    }

    @Compile
    private void slApplyRotation(float yaw, float pitch, float gcd) {
        Rotation output = slQuantizeRotation(yaw, pitch, gcd);
        slothLastSentYaw = output.getYaw();
        slothLastSentPitch = output.getPitch();
        lastYaw = output.getYaw();
        lastPitch = output.getPitch();
        RotationComponent.update(output, 360, 360, 360, 360, 0, 1, clientLook.getValue());
    }

    @Compile
    private void slApplyReplayRotation(float yaw, float pitch) {
        pitch = MathHelper.clamp(pitch, -89.0F, 89.0F);
        slothLastSentYaw = yaw;
        slothLastSentPitch = pitch;
        lastYaw = yaw;
        lastPitch = pitch;
        RotationComponent.update(new Rotation(yaw, pitch), 360, 360, 360, 360, 0, 1, clientLook.getValue());
    }

    @Compile
    private Rotation slQuantizeRotation(float yaw, float pitch, float gcd) {
        yaw = MathHelper.wrapDegrees(yaw);
        pitch = MathHelper.clamp(pitch, -89.0F, 89.0F);

        if (gcd > 0.0F) {
            yaw = slothLastSentYaw + Math.round(MathHelper.wrapDegrees(yaw - slothLastSentYaw) / gcd) * gcd;
            pitch = slothLastSentPitch + Math.round((pitch - slothLastSentPitch) / gcd) * gcd;
        }

        return new Rotation(MathHelper.wrapDegrees(yaw), MathHelper.clamp(pitch, -89.0F, 89.0F));
    }

    @Compile
    private boolean slRotationHitsTargetBox(LivingEntity target, Rotation rotation) {
        if (mc.player == null || target == null || rotation == null) {
            return false;
        }

        double range = Math.max(
                distance.getValue() + preRotation.getValue(),
                mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter()) + 0.75
        );

        return RaytraceUtil.rayTrace(
                rotation.toVector(),
                range,
                target.getBoundingBox().expand(target.getTargetingMargin())
        );
    }

    @Compile
    private boolean slIsAimingTargetBox(LivingEntity target) {
        if (mc.player == null || target == null) return false;

        double range = Math.max(
                distance.getValue() + preRotation.getValue(),
                mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter()) + 0.75
        );

        return RaytraceUtil.rayTrace(
                new Rotation(slothLastSentYaw, slothLastSentPitch).toVector(),
                range,
                target.getBoundingBox().expand(target.getTargetingMargin())
        );
    }

    @Compile
    private void updateUpRotation(LivingEntity target) {
        if (mc.player == null || target == null) return;

        boolean playerFlying = mc.player.isGliding();
        boolean targetFlying = target.isGliding();
        boolean bothGliding = playerFlying && targetFlying;

        if (slothTrackedTarget != target) {
            slothTrackedTarget = target;

            slothCurrentYaw = mc.player.getYaw();
            slothCurrentPitch = mc.player.getPitch();
            slothLastSentYaw = slothCurrentYaw;
            slothLastSentPitch = slothCurrentPitch;
            slothSmoothYaw = slothCurrentYaw;
            slothSmoothPitch = slothCurrentPitch;
            slothVelocityYaw = slothVelocityPitch = 0.0F;

            slPickAimPoint(target);

            slothHitPhase = slothHitTimer = 0;
            slothNoiseAngle = (float) (Math.random() * Math.PI * 2);

            float angleDiff = slMeasureAngle(target);
            slothReactionMs = slComputeReaction(angleDiff);
            slothFirstSeenTime = System.currentTimeMillis();
            slothReactionComplete = false;
        }

        Vec3d eyePos = mc.player.getEyePos();
        Vec3d targetCenter = slGetTargetPosition(target, bothGliding);
        float distance = (float) eyePos.distanceTo(targetCenter);

        float gcd = slCalcGcd();

        if (!slothReactionComplete) {
            long elapsed = System.currentTimeMillis() - slothFirstSeenTime;

            if (elapsed < slothReactionMs) {
                float jitterY = ((float) Math.random() - 0.5F) * 0.22F;
                float jitterP = ((float) Math.random() - 0.5F) * 0.14F;

                float outY = slothLastSentYaw + jitterY;
                float outP = MathHelper.clamp(slothLastSentPitch + jitterP, -89.0F, 89.0F);

                slApplyRotation(outY, outP, gcd);
                return;
            }

            slothReactionComplete = true;
        }

        float[] noise = slGenerateNoise(distance);

        if (Math.random() < 0.015) {
            slPickAimPoint(target);
        }

        Rotation wanted = slInsideRotation(target, targetCenter);
        float wantYaw = wanted.getYaw();
        float wantPitch = wanted.getPitch();

        float diffYaw = MathHelper.wrapDegrees(wantYaw - slothCurrentYaw);
        float diffPitch = wantPitch - slothCurrentPitch;

        float speedMultiplier = 1.0F;

        boolean movingForward = slIsMovingForward();
        boolean overtaking = slIsOvertakingTarget(target);

        if (movingForward || overtaking) {
            speedMultiplier = 0.5F;
        }

        if (bothGliding) {
            speedMultiplier = 0.42995F;
        }

        float stiffness = (0.03686F + (float) Math.random() * 0.00873F) * speedMultiplier;
        float damping = 0.68F + (0.12F * (1.0F - speedMultiplier));

        float totalDiff = (float) Math.sqrt(diffYaw * diffYaw + diffPitch * diffPitch);

        if (totalDiff > 32.0F) {
            stiffness += 0.018F * speedMultiplier;
        } else if (totalDiff < 4.2F) {
            stiffness *= 0.48F;
        }

        stiffness += MathHelper.clamp((distance - 1.6F) / 7.5F, 0.0F, 0.045F) * speedMultiplier;

        slothVelocityYaw = slSpringInterp(slothCurrentYaw, slothCurrentYaw + diffYaw, slothVelocityYaw, stiffness, damping);
        slothVelocityPitch = slSpringInterp(slothCurrentPitch, wantPitch, slothVelocityPitch, stiffness * 0.87F, damping);

        float maxVelYaw = 7.1659F * speedMultiplier;
        float maxVelPitch = 5.5416F * speedMultiplier;

        slothVelocityYaw = MathHelper.clamp(slothVelocityYaw, -maxVelYaw, maxVelYaw);
        slothVelocityPitch = MathHelper.clamp(slothVelocityPitch, -maxVelPitch, maxVelPitch);

        slothCurrentYaw += slothVelocityYaw;
        slothCurrentPitch += slothVelocityPitch;

        slothCurrentPitch = MathHelper.clamp(slothCurrentPitch, -89.0F, 89.0F);

        float smoothFactor = bothGliding ? 0.35F : 0.85F;

        slothSmoothYaw = slSmoothLerp(slothSmoothYaw, slothCurrentYaw, smoothFactor);
        slothSmoothPitch = slSmoothLerp(slothSmoothPitch, slothCurrentPitch, smoothFactor * 0.95F);

        float outY = slothSmoothYaw + noise[0];
        float outP = slothSmoothPitch + noise[1];

        slApplyRotation(outY, outP, gcd);
    }

    private void normalizeRemovedRotationModes() {
        if (rotation.is("Recorded")
                || rotation.is("Sloth")
                || rotation.is("Sloth1")
                || rotation.is("Sloth2")
                || rotation.is("Boba")
                || rotation.is("Slop")
                || rotation.is("SlothNew")
                || rotation.is("Test")
                || rotation.is("Test2")
                || rotation.is("Neuro")
                || rotation.is("RiseMine")
                || rotation.is("pizdec")) {
            rotation.setValue("Smooth");
        }
    }

    private void updateNoRotRotation() {
        if (mc.player == null) {
            return;
        }

        lastYaw = mc.player.getYaw();
        lastPitch = mc.player.getPitch();
    }

    private void updateNoRotDatasetRecording() {
        boolean shouldRecord = rotation.is("NoRot") && recordDatasets.getValue() && isEnabled();
        AimRecordService service = AimRecordService.getInstance();
        if (shouldRecord) {
            if (!noRotDatasetRecording && !service.isRecording()) {
                if (service.hasPendingSamples()) {
                    service.resume();
                } else {
                    service.start();
                }
                noRotDatasetRecording = true;
                print("NoRot dataset recording started");
            }
            return;
        }

        pauseNoRotDatasetRecording();
    }

    private void pauseNoRotDatasetRecording() {
        if (!noRotDatasetRecording) {
            return;
        }

        AimRecordService.getInstance().pause();
        noRotDatasetRecording = false;
        print("NoRot dataset recording paused. Use .record stop to save");
    }

    @Compile
    private void updateSlothRotation(LivingEntity target) {
        if (mc.player == null || target == null) {
            return;
        }

        if (slothTrackedTarget != target) {
            slothTrackedTarget = target;
            lastYaw = mc.player.getYaw();
            lastPitch = mc.player.getPitch();
            slothVisualYaw = lastYaw;
            slothVisualPitch = lastPitch;
            slothOscillatorTime = 0.0F;
        }

        Rotation output = updateSlothVisualRotation(target);
        if (mc.player.isGliding()) {
            Vec3d targetPoint = target.getPos().add(0.0, target.getEyeHeight(target.getPose()) - 0.24, 0.0);
            Vec3d diff = targetPoint.subtract(mc.player.getEyePos());
            output = updateSlothElytraFallbackRotation(diff);
        }

        RotationComponent.update(output, 360.0F, 360.0F, 360.0F, 360.0F, 0, 1, clientLook.getValue());
        lastYaw = output.getYaw();
        lastPitch = output.getPitch();
        mc.player.setHeadYaw(slothVisualYaw);
        mc.player.setBodyYaw(slothVisualYaw);
    }

    @Compile
    private Rotation updateSlothVisualRotation(LivingEntity target) {
        Vec3d targetPos = target.getPos().add(0.0, target.getHeight() / 2.0, 0.0);
        Vec3d diff = targetPos.subtract(mc.player.getEyePos());

        float targetYaw = (float) Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0F;
        float targetPitch = (float) -Math.toDegrees(Math.atan2(diff.y, Math.hypot(diff.x, diff.z)));

        slothOscillatorTime += 0.05F;
        float circlePhase = slothOscillatorTime * 2.0F;

        targetYaw += 6.0F * (float) Math.sin(circlePhase);
        targetPitch += 1.9F * (float) Math.cos(circlePhase);

        float yawDiff = MathHelper.wrapDegrees(targetYaw - slothVisualYaw);
        float pitchDiff = targetPitch - slothVisualPitch;

        slothVisualYaw += yawDiff * 0.27F;
        slothVisualPitch = MathHelper.clamp(slothVisualPitch + pitchDiff * 0.27F, -89.0F, 89.0F);

        float gcd = GCDFixer.getGCDValue();
        float outputYaw = slothVisualYaw;
        float outputPitch = slothVisualPitch;
        if (gcd > 0.0F) {
            outputYaw -= (outputYaw - lastYaw) % gcd;
            outputPitch -= (outputPitch - lastPitch) % gcd;
        }

        return new Rotation(MathHelper.wrapDegrees(outputYaw), MathHelper.clamp(outputPitch, -89.0F, 89.0F));
    }

    @Compile
    private Rotation updateSlothElytraFallbackRotation(Vec3d diff) {
        double diffXZ = Math.sqrt(diff.x * diff.x + diff.z * diff.z);

        float targetYaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0);
        float targetPitch = (float) -Math.toDegrees(Math.atan2(diff.y, diffXZ));

        float yawDelta = MathHelper.wrapDegrees(targetYaw - lastYaw);
        float pitchDelta = MathHelper.wrapDegrees(targetPitch - lastPitch);

        float clampedYaw = Math.min(Math.max(Math.abs((long) yawDelta), 0.0F), 300.0F);
        float clampedPitch = Math.max(Math.abs((long) pitchDelta), 0.0F);

        float newYaw = lastYaw + (yawDelta > 0.0F ? clampedYaw : -clampedYaw);
        float newPitch = MathHelper.clamp(lastPitch + (pitchDelta > 0.0F ? clampedPitch : -clampedPitch), -89.0F, 89.0F);

        float gcd = GCDFixer.getGCDValue();
        if (gcd > 0.0F) {
            newYaw -= (newYaw - lastYaw) % gcd;
            newPitch -= (newPitch - lastPitch) % gcd;
        }

        return new Rotation(MathHelper.wrapDegrees(newYaw), MathHelper.clamp(newPitch, -89.0F, 89.0F));
    }

    private boolean slothCanAttack(int ticks) {
        return target != null && canAttack();
    }

    private boolean canSlothHitCurrentTarget() {
        if (target == null || mc.player == null) {
            return false;
        }
        return MathAngle.rayTrace(
                lastYaw,
                lastPitch,
                distance.getValue(),
                distance.getValue() + preRotation.getValue(),
                target
        );
    }

    private boolean canTestHitCurrentTarget() {
        if (target == null || mc.player == null) {
            return false;
        }
        return testRotationHitsTargetBox(target, new Rotation(lastYaw, lastPitch));
    }

    private float slothRandomLerp(float min, float max) {
        return MathHelper.lerp(new SecureRandom().nextFloat(), min, max);
    }

    private void resetSlothRotationState() {
        slReset();
        slothTime.set(0L);
        slothVisualYaw = mc.player != null ? mc.player.getYaw() : 0.0F;
        slothVisualPitch = mc.player != null ? mc.player.getPitch() : 0.0F;
        slothOscillatorTime = 0.0F;
    }

    @Compile
    private void resetBobaRotationState() {
        bobaSpeedAcceleration = 0.0F;
        bobaBack = false;
        bobaTargetId = Integer.MIN_VALUE;
        bobaLastAimPoint = null;
        bobaFilteredYawStep = 0.0F;
        bobaFilteredPitchStep = 0.0F;
        bobaNoiseYaw = 0.0F;
        bobaNoisePitch = 0.0F;
        bobaInitialized = mc.player != null;
        bobaJitterOffset = 0.0F;
        bobaTickCounter = 0;

        bobaTrackedTarget = null;
        bobaVelocityYaw = bobaVelocityPitch = 0.0F;
        bobaAimPointX = bobaAimPointY = bobaAimPointZ = 0.0;
        bobaNoiseAngle = 0.0F;
        bobaHitPhase = bobaHitTimer = 0;
        bobaFirstSeenTime = 0L;
        bobaReactionComplete = false;
        bobaReactionMs = 0;

        if (mc.player != null) {
            bobaCurrentYaw = mc.player.getYaw();
            bobaCurrentPitch = mc.player.getPitch();
            bobaLastSentYaw = bobaCurrentYaw;
            bobaLastSentPitch = bobaCurrentPitch;
            bobaSmoothYaw = bobaCurrentYaw;
            bobaSmoothPitch = bobaCurrentPitch;
        } else {
            bobaCurrentYaw = bobaCurrentPitch = 0.0F;
            bobaLastSentYaw = bobaLastSentPitch = 0.0F;
            bobaSmoothYaw = bobaSmoothPitch = 0.0F;
        }
    }

    @Compile
    private float bobaCalcGcd() {
        double s = mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
        return (float) (s * s * s * 1.2);
    }

    @Compile
    private void bobaPickAimPoint(LivingEntity e) {
        Box bb = e.getBoundingBox();
        double w = bb.maxX - bb.minX;
        double h = bb.maxY - bb.minY;
        double d = bb.maxZ - bb.minZ;

        bobaAimPointX = (Math.random() - 0.5) * w * 0.12;
        bobaAimPointY = (Math.random() - 0.5) * h * 0.11;
        bobaAimPointZ = (Math.random() - 0.5) * d * 0.12;
    }

    @Compile
    public void bobaOnAttack() {
        bobaHitPhase = 1;
        bobaHitTimer = 0;
        bobaPitchBeforeHit = bobaCurrentPitch;
    }

    @Compile
    private float bobaMeasureAngle(LivingEntity e) {
        if (mc.player == null) return 0.0F;

        Vec3d eyes = mc.player.getEyePos();
        Vec3d mid = e.getBoundingBox().getCenter();
        Vec3d delta = mid.subtract(eyes);

        float needYaw = (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0F;
        float needPitch = (float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalLength()));

        float dYaw = Math.abs(MathHelper.wrapDegrees(needYaw - mc.player.getYaw()));
        float dPitch = Math.abs(needPitch - mc.player.getPitch());

        return dYaw + dPitch;
    }

    @Compile
    private int bobaComputeReaction(float angle) {
        if (angle > 130.0F) return 140 + (int) (Math.random() * 90);
        if (angle > 70.0F) return 90 + (int) (Math.random() * 60);
        if (angle > 30.0F) return 45 + (int) (Math.random() * 35);
        return 12 + (int) (Math.random() * 20);
    }

    @Compile
    private boolean bobaIsMovingForward() {
        if (mc.player == null) return false;
        return mc.options.forwardKey.isPressed();
    }

    @Compile
    private boolean bobaIsOvertakingTarget(LivingEntity target) {
        if (mc.player == null || target == null) return false;

        Vec3d playerPos = mc.player.getPos();
        Vec3d targetPos = target.getPos();

        Vec3d playerVel = new Vec3d(
                mc.player.getX() - mc.player.prevX,
                mc.player.getY() - mc.player.prevY,
                mc.player.getZ() - mc.player.prevZ
        );

        Vec3d targetVel = new Vec3d(
                target.getX() - target.prevX,
                target.getY() - target.prevY,
                target.getZ() - target.prevZ
        );

        Vec3d toTarget = targetPos.subtract(playerPos).normalize();
        double playerSpeedToTarget = playerVel.dotProduct(toTarget);
        double targetSpeedToPlayer = targetVel.dotProduct(toTarget.multiply(-1));
        double relativeSpeed = playerSpeedToTarget + targetSpeedToPlayer;
        double distance = Math.sqrt(
                Math.pow(playerPos.x - targetPos.x, 2) +
                        Math.pow(playerPos.z - targetPos.z, 2)
        );

        return relativeSpeed > 0.05 && distance < 4.0;
    }

    @Compile
    private float[] bobaGenerateNoise(float dist) {
        bobaNoiseAngle += 0.042F + (float) (Math.random() * 0.018F);

        float scale = MathHelper.clamp(dist / 4.5F, 0.25F, 1.0F);
        float amp = bobaNoiseAmplitude * scale;

        float n1 = (float) Math.sin(bobaNoiseAngle * 0.87) * 0.38F;
        float n2 = (float) Math.sin(bobaNoiseAngle * 1.43 + 0.75) * 0.28F;
        float n3 = (float) Math.cos(bobaNoiseAngle * 1.18 + 0.35) * 0.32F;
        float n4 = (float) Math.cos(bobaNoiseAngle * 1.76 + 1.42) * 0.23F;

        float yawNoise = (n1 + n2) * amp;
        float pitchNoise = (n3 + n4) * amp * 0.52F;

        yawNoise += ((float) Math.random() - 0.5F) * amp * 0.13F;
        pitchNoise += ((float) Math.random() - 0.5F) * amp * 0.09F;

        return new float[]{yawNoise, pitchNoise};
    }

    @Compile
    private float bobaSmoothStep(float x) {
        x = MathHelper.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    @Compile
    private float bobaAccelCurve(float x) {
        x = MathHelper.clamp(x, 0.0F, 1.0F);
        return 1.0F - (1.0F - x) * (1.0F - x);
    }

    @Compile
    private float bobaSpringInterp(float current, float target, float vel, float stiffness, float damping) {
        float diff = target - current;
        float acc = diff * stiffness - vel * damping;
        return vel + acc;
    }

    @Compile
    private float bobaSmoothLerp(float from, float to, float alpha) {
        alpha = MathHelper.clamp(alpha, 0.0F, 1.0F);
        float delta = MathHelper.wrapDegrees(to - from);
        return from + delta * alpha;
    }

    @Compile
    private float bobaCalculateCurrentAngle(float targetYaw, float targetPitch) {
        float dYaw = Math.abs(MathHelper.wrapDegrees(targetYaw - bobaCurrentYaw));
        float dPitch = Math.abs(targetPitch - bobaCurrentPitch);
        return dYaw + dPitch;
    }

    @Compile
    private boolean bobaShouldUseElytraPredict(LivingEntity target) {
        return ElytraTarget.getInstance().shouldPredictIgnoringTurnaround(target);
    }

    @Compile
    private Vec3d bobaGetPredictedPoint(LivingEntity target, Vec3d point) {
        if (bobaShouldUseElytraPredict(target)) {
            return ElytraTarget.getInstance().predict(target);
        }

        return point;
    }

    @Compile
    private void updateBobaWhiteRiseRotation(LivingEntity target) {
        if (mc.player == null || target == null) return;

        if (mc.player.isBlocking()) {
            lastYaw = mc.player.getYaw();
            lastPitch = mc.player.getPitch();
            return;
        }

        if (!bobaInitialized) {
            lastYaw = mc.player.getYaw();
            lastPitch = mc.player.getPitch();
            bobaInitialized = true;
        }

        if (bobaTrackedTarget != target) {
            bobaTrackedTarget = target;
            bobaSpeedAcceleration = 0.0F;
            bobaBack = false;
            bobaTickCounter = 0;
        }

        bobaTickCounter++;
        bobaJitterOffset = (float) (((Math.sin(bobaTickCounter * 0.17) * 0.12) + (Math.random() * 0.08 - 0.04)) * 0.7F);

        Vec3d point = bobaGetWhiteRiseAimPoint(target);
        Vec2f angle = RotationUtil.calculate(point);
        float targetYaw = angle.x;
        float targetPitch = angle.y;

        float yawDiff = Math.abs(MathHelper.wrapDegrees(targetYaw - lastYaw));
        boolean readyToAttack = mc.player.getAttackCooldownProgress(1.0F) > 0.9F && ticksToAttack <= 1;

        if (!bobaBack) {
            float gain = 0.0055F;
            if (yawDiff > 60.0F) {
                gain += 0.016F * 1.8F;
            } else if (yawDiff > 30.0F) {
                gain += 0.008F * 1.8F;
            } else {
                gain += 0.004F * 1.8F;
            }
            if (readyToAttack) {
                gain += 0.018F / 1.4F;
            }
            bobaSpeedAcceleration += gain * (1.6F + bobaJitterOffset);
            if (bobaSpeedAcceleration >= 0.22F) {
                bobaBack = true;
            }
        } else {
            float loss = readyToAttack ? 0.045F : 0.008F;
            bobaSpeedAcceleration -= loss * (2.1F + bobaJitterOffset);
            if (bobaSpeedAcceleration <= -0.04F) {
                bobaBack = false;
            }
        }

        float smooth = MathHelper.clamp(bobaSpeedAcceleration, 0.0F, mc.player.isGliding() ? 0.38F : 0.26F);
        if (readyToAttack) {
            smooth = Math.min(smooth + 0.1F, mc.player.isGliding() ? 0.46F : 0.34F);
        }
        smooth += bobaJitterOffset * 0.5F;
        if (bobaTickCounter % 7 == 0) {
            smooth += 0.03F;
        }

        float deltaYaw = MathHelper.wrapDegrees(targetYaw - lastYaw);
        float deltaPitch = targetPitch - lastPitch;

        float yawLimit = mc.player.isGliding() ? 42.0F : (readyToAttack ? 28.0F : 20.0F);
        float pitchLimit = mc.player.isGliding() ? 12.0F : (readyToAttack ? 4.5F : 2.8F);

        deltaYaw = MathHelper.clamp(deltaYaw, -yawLimit, yawLimit);
        deltaPitch = MathHelper.clamp(deltaPitch, -pitchLimit, pitchLimit);

        float pitchSpeed = smooth * 0.28F;
        float yawSpeed = smooth * (0.85F + (bobaJitterOffset * 0.4F));

        float newYaw = lastYaw + deltaYaw * yawSpeed;
        float newPitch = lastPitch + deltaPitch * pitchSpeed;

        float gcd = GCDFixer.getGCDValue();
        if (gcd > 0.0F) {
            newYaw = lastYaw + Math.round((newYaw - lastYaw) / gcd) * gcd;
            newPitch = lastPitch + Math.round((newPitch - lastPitch) / gcd) * gcd;
        }

        newPitch = MathHelper.clamp(newPitch, -89.0F, 89.0F);

        Rotation finalRot = new Rotation(newYaw, newPitch);
        float rotSpeed = mc.player.isGliding() && target.isGliding() ? 360.0F : 45.0F;
        RotationComponent.update(finalRot, rotSpeed, rotSpeed, rotSpeed, rotSpeed, 0, 1, clientLook.getValue());

        lastYaw = finalRot.getYaw();
        lastPitch = finalRot.getPitch();
    }

    @Compile
    private Vec3d bobaGetWhiteRiseAimPoint(LivingEntity target) {
        Vec3d point = BestPoint.getMultipoint(target, 128.0);
        if (point == null) {
            point = target.getBoundingBox().getCenter();
        }
        if (bobaShouldUseElytraPredict(target)) {
            return bobaGetPredictedPoint(target, point);
        }
        return point;
    }

    @Compile
    private void bobaApplyRotation(float yaw, float pitch, float gcd) {
        yaw -= (yaw - bobaLastSentYaw) % gcd;
        pitch -= (pitch - bobaLastSentPitch) % gcd;
        pitch = MathHelper.clamp(pitch, -89.0F, 89.0F);

        Rotation output = new Rotation(yaw, pitch);
        bobaLastSentYaw = output.getYaw();
        bobaLastSentPitch = output.getPitch();
        lastYaw = output.getYaw();
        lastPitch = output.getPitch();
        RotationComponent.update(output, 360.0F, 45.0F, 45.0F, 45.0F, 0, 1, clientLook.getValue());
    }

    @Compile
    private void updateBobaWellMineRotation(LivingEntity target) {
        if (mc.player == null || target == null) return;

        if (target.getId() != bobaTargetId) {
            bobaTargetId = target.getId();
            bobaSpeedAcceleration = 0.0F;
            bobaBack = false;
            bobaLastAimPoint = null;
            bobaFilteredYawStep = 0.0F;
            bobaFilteredPitchStep = 0.0F;
        }

        Vec3d aimPoint = bobaGetWellMineAimPoint(target);
        bobaLastAimPoint = aimPoint;

        Vec3d vec = aimPoint.subtract(mc.player.getEyePos());
        float targetYaw = (float) Math.toDegrees(Math.atan2(-vec.x, vec.z));
        float targetPitch = (float) MathHelper.clamp(
                -Math.toDegrees(Math.atan2(vec.y, Math.hypot(vec.x, vec.z))),
                -90.0,
                90.0
        );

        float baseYaw = mc.player.getYaw();
        float basePitch = mc.player.getPitch();

        if (!bobaBack) {
            if (bobaSpeedAcceleration >= 1.0F) {
                bobaSpeedAcceleration = 0.0F;
            } else {
                float diff = Math.abs(MathHelper.wrapDegrees(targetYaw - baseYaw));
                bobaSpeedAcceleration += diff > 40.0F ? 0.0025F : 0.005F;
            }

            boolean aimed = bobaRayTraceSingleEntity(baseYaw, basePitch, 6.0, target);
            if (bobaSpeedAcceleration >= 0.18F || aimed) {
                bobaBack = true;
            }
        } else {
            if (bobaSpeedAcceleration >= -0.01F) {
                float diff = Math.abs(MathHelper.wrapDegrees(targetYaw - baseYaw));
                bobaSpeedAcceleration -= diff > 40.0F ? 0.04F : 0.01F;
            }
            if (bobaSpeedAcceleration <= -0.01F) {
                bobaBack = false;
            }
        }

        float randomYaw = (float) ThreadLocalRandom.current().nextDouble(-0.75, 0.75);
        float randomPitch = (float) ThreadLocalRandom.current().nextDouble(-0.75, 0.75);
        targetYaw += randomYaw;
        targetPitch += randomPitch;

        float smoothVal = MathHelper.clamp(bobaSpeedAcceleration, -1.0F, 1.0F);
        float yawDelta = MathHelper.wrapDegrees(targetYaw - baseYaw) * smoothVal;
        float pitchDelta = (targetPitch - basePitch) * (smoothVal / 2.0F);

        float newYaw = baseYaw + yawDelta;
        float newPitch = MathHelper.clamp(basePitch + pitchDelta, -89.0F, 89.0F);

        float gcd = GCDFixer.getGCDValue();
        float yawStep = MathHelper.wrapDegrees(newYaw - baseYaw);
        float pitchStep = newPitch - basePitch;
        if (gcd > 0.0F) {
            yawStep -= yawStep % gcd;
            pitchStep -= pitchStep % gcd;
        }

        Rotation newRotation = new Rotation(
                baseYaw + yawStep,
                MathHelper.clamp(basePitch + pitchStep, -89.0F, 89.0F)
        );

        lastYaw = newRotation.getYaw();
        lastPitch = newRotation.getPitch();
        RotationComponent.update(newRotation, 360.0F, 360.0F, 360.0F, 360.0F, 1, 15, clientLook.getValue());
    }

    @Compile
    private boolean bobaRayTraceSingleEntity(float yaw, float pitch, double range, LivingEntity target) {
        return RaytraceUtil.rayTrace(new Rotation(yaw, pitch).toVector(), range, target.getBoundingBox());
    }

    @Compile
    private Vec3d bobaGetWellMineAimPoint(LivingEntity target) {
        double dist = mc.player.distanceTo(target) + 2.5;
        Vec3d multipoint = BestPoint.getMultipoint(target, Math.max(6.0, dist));
        if (multipoint != null) {
            return multipoint;
        }
        return target.getBoundingBox().getCenter();
    }

    @Compile
    private void updateBobaRotation(LivingEntity target) {
        if (mc.player == null || target == null) return;

        if (mc.player.isGliding()) {
            Vec3d targetPoint;

            if (bobaShouldUseElytraPredict(target) && target.isGliding()) {
                Vec3d currentPos = target.getBoundingBox().getCenter();
                Vec3d predicted = ElytraTarget.getInstance().predict(target);
                Vec3d eyePos = mc.player.getEyePos();
                double dist = eyePos.distanceTo(predicted);
                double smoothFactor = Math.min(1.0, dist / 10.0);
                targetPoint = currentPos.lerp(predicted, smoothFactor).add(0, target.getHeight() * 0.3F, 0);
            } else {
                targetPoint = target.getPos().add(0, target.getHeight() * 0.6F, 0);
            }

            Vec3d relativePos = targetPoint.subtract(mc.player.getEyePos());
            float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(relativePos.z, relativePos.x)) - 90);
            float pitch = (float) (-Math.toDegrees(Math.atan2(relativePos.y, Math.hypot(relativePos.x, relativePos.z))));

            bobaLastSentYaw = yaw;
            bobaLastSentPitch = MathHelper.clamp(pitch, -89.0F, 89.0F);
            lastYaw = bobaLastSentYaw;
            lastPitch = bobaLastSentPitch;
            RotationComponent.update(new Rotation(lastYaw, lastPitch), 180, 180, 120, 120, 1, 1, clientLook.getValue());
            return;
        }

        boolean playerFlying = mc.player.isGliding();

        if (bobaTrackedTarget != target) {
            bobaTrackedTarget = target;

            bobaCurrentYaw = mc.player.getYaw();
            bobaCurrentPitch = mc.player.getPitch();
            bobaLastSentYaw = bobaCurrentYaw;
            bobaLastSentPitch = bobaCurrentPitch;
            bobaSmoothYaw = bobaCurrentYaw;
            bobaSmoothPitch = bobaCurrentPitch;
            bobaVelocityYaw = bobaVelocityPitch = 0.0F;

            bobaPickAimPoint(target);

            bobaHitPhase = bobaHitTimer = 0;
            bobaNoiseAngle = (float) (Math.random() * Math.PI * 2);

            float angleDiff = bobaMeasureAngle(target);
            bobaReactionMs = bobaComputeReaction(angleDiff);
            bobaFirstSeenTime = System.currentTimeMillis();
            bobaReactionComplete = false;
        }

        Vec3d eyePos = mc.player.getEyePos();
        Vec3d targetCenter = bobaGetPredictedPoint(target, target.getBoundingBox().getCenter());
        float distance = (float) eyePos.distanceTo(targetCenter);

        float gcd = bobaCalcGcd();

        if (!bobaReactionComplete) {
            long elapsed = System.currentTimeMillis() - bobaFirstSeenTime;

            if (elapsed < bobaReactionMs) {
                float jitterY = ((float) Math.random() - 0.5F) * 0.22F;
                float jitterP = ((float) Math.random() - 0.5F) * 0.14F;

                float outY = bobaLastSentYaw + jitterY;
                float outP = MathHelper.clamp(bobaLastSentPitch + jitterP, -89.0F, 89.0F);

                bobaApplyRotation(outY, outP, gcd);
                return;
            }

            bobaReactionComplete = true;
        }

        float[] noise = bobaGenerateNoise(distance);

        if (bobaHitPhase > 0) {
            bobaHitTimer++;

            int upDuration = 25;
            int downDuration = 20;
            float targetPitchUp = -89.0F;

            if (bobaHitPhase == 1) {
                float t = bobaHitTimer / (float) upDuration;
                t = MathHelper.clamp(t, 0.0F, 1.0F);
                float curved = bobaAccelCurve(t);
                bobaCurrentPitch = MathHelper.lerp(curved, bobaPitchBeforeHit, targetPitchUp);

                if (bobaHitTimer >= upDuration) {
                    bobaHitPhase = 2;
                    bobaHitTimer = 0;
                }
            } else if (bobaHitPhase == 2) {
                float goal = bobaPitchBeforeHit;
                float t = bobaHitTimer / (float) downDuration;
                t = MathHelper.clamp(t, 0.0F, 1.0F);
                float curved = bobaSmoothStep(t);
                bobaCurrentPitch = MathHelper.lerp(curved, targetPitchUp, goal);

                if (bobaHitTimer >= downDuration) {
                    bobaHitPhase = 0;
                    bobaHitTimer = 0;
                }
            }

            float outY = bobaCurrentYaw + noise[0];
            float outP = MathHelper.clamp(bobaCurrentPitch + noise[1], -89.0F, 89.0F);

            bobaApplyRotation(outY, outP, gcd);
            return;
        }

        if (Math.random() < 0.015) {
            bobaPickAimPoint(target);
        }

        Vec3d targetVel = new Vec3d(
                target.getX() - target.prevX,
                target.getY() - target.prevY,
                target.getZ() - target.prevZ
        );

        int predictTicks = bobaShouldUseElytraPredict(target) ? 0 : 2;
        Vec3d predictedCenter = targetCenter.add(targetVel.multiply(predictTicks));
        Vec3d aimPos = predictedCenter.add(bobaAimPointX, bobaAimPointY, bobaAimPointZ);
        Vec3d direction = aimPos.subtract(eyePos);

        float wantYaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0);
        float wantPitch = (float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalLength()));

        float diffYaw = MathHelper.wrapDegrees(wantYaw - bobaCurrentYaw);
        float diffPitch = wantPitch - bobaCurrentPitch;

        float speedMultiplier = 1.0F;

        if (playerFlying) {
            float currentAngle = bobaCalculateCurrentAngle(wantYaw, wantPitch);

            if (currentAngle > 120.0F) {
                speedMultiplier = 0.18F;
            } else if (currentAngle > 80.0F) {
                float t = (currentAngle - 80.0F) / 40.0F;
                speedMultiplier = MathHelper.lerp(bobaSmoothStep(t), 0.35F, 0.18F);
            } else if (currentAngle > 25.0F) {
                float t = (currentAngle - 25.0F) / 55.0F;
                speedMultiplier = MathHelper.lerp(bobaSmoothStep(t), 0.65F, 0.35F);
            } else {
                speedMultiplier = 0.65F + (0.35F * (1.0F - currentAngle / 25.0F));
            }
        } else {
            boolean movingForward = bobaIsMovingForward();
            boolean overtaking = bobaIsOvertakingTarget(target);
            if (movingForward || overtaking) {
                speedMultiplier = 0.5F;
            }
        }

        float stiffness = (0.038F + (float) Math.random() * 0.009F) * speedMultiplier;
        float damping = 0.68F + (0.12F * (1.0F - speedMultiplier));

        float totalDiff = (float) Math.sqrt(diffYaw * diffYaw + diffPitch * diffPitch);

        if (totalDiff > 32.0F) {
            stiffness += 0.018F * speedMultiplier;
        } else if (totalDiff < 4.2F) {
            stiffness *= 0.48F;
        }

        stiffness += MathHelper.clamp((distance - 1.6F) / 7.5F, 0.0F, 0.045F) * speedMultiplier;

        bobaVelocityYaw = bobaSpringInterp(bobaCurrentYaw, bobaCurrentYaw + diffYaw, bobaVelocityYaw, stiffness, damping);
        bobaVelocityPitch = bobaSpringInterp(bobaCurrentPitch, wantPitch, bobaVelocityPitch, stiffness * 0.87F, damping);

        float maxVelYaw = 7.5F * speedMultiplier;
        float maxVelPitch = 5.8F * speedMultiplier;

        bobaVelocityYaw = MathHelper.clamp(bobaVelocityYaw, -maxVelYaw, maxVelYaw);
        bobaVelocityPitch = MathHelper.clamp(bobaVelocityPitch, -maxVelPitch, maxVelPitch);

        bobaCurrentYaw += bobaVelocityYaw;
        bobaCurrentPitch += bobaVelocityPitch;
        bobaCurrentPitch = MathHelper.clamp(bobaCurrentPitch, -89.0F, 89.0F);

        float smoothFactor = playerFlying ? (0.3F + speedMultiplier * 0.4F) : 0.85F;

        bobaSmoothYaw = bobaSmoothLerp(bobaSmoothYaw, bobaCurrentYaw, smoothFactor);
        bobaSmoothPitch = bobaSmoothLerp(bobaSmoothPitch, bobaCurrentPitch, smoothFactor * 0.95F);

        float outY = bobaSmoothYaw + noise[0];
        float outP = MathHelper.clamp(bobaSmoothPitch + noise[1], -89.0F, 89.0F);

        bobaApplyRotation(outY, outP, gcd);
    }

    @Compile
    private void slApplySlothCandidate(Rotation candidate) {
        slothCurrentYaw = candidate.getYaw();
        slothCurrentPitch = candidate.getPitch();
        slothSmoothYaw = candidate.getYaw();
        slothSmoothPitch = candidate.getPitch();
        slApplyRotation(candidate.getYaw(), candidate.getPitch(), slCalcGcd());
    }

    @Compile
    private boolean slShouldPrepareSlothAttack(LivingEntity target, Rotation current, float targetDistance) {
        if (mc.player == null || target == null || current == null) {
            return false;
        }

        boolean targetReady = IdealHitUtils.getInstance().shouldUseTargetHurtCooldown()
                || IdealHitUtils.getInstance().isTargetReadyForNextHit(target);
        if (!targetReady || ticksToAttack > 2) {
            return false;
        }

        boolean closeEnough = targetDistance <= distance.getValue() + 0.65F
                && distanceToBox(mc.player.getEyePos(), target.getBoundingBox()) <= distance.getValue() + 0.45F;
        if (!closeEnough) {
            return false;
        }

        float attackCooldown = mc.player.getAttackCooldownProgress(0.5F);
        boolean cooldownSoon = attackCooldown >= 0.78F || IdealHitUtils.getInstance().cooldownIsReached(false);
        if (!cooldownSoon) {
            return false;
        }

        if (!onlyCrits.getValue()) {
            return true;
        }

        if (BoatCrits.getInstance().isEnabled() && (!BoatCrits.getInstance().isOnlyInBoat() || BoatCrits.getInstance().isInBoat())) {
            return true;
        }

        boolean criticalSoon = mc.player.isOnGround()
                || mc.player.getVelocity().y <= 0.06
                || mc.player.fallDistance > 0.0F
                || IdealHitUtils.getInstance().getTrackedFallDistance() > 0.0F;
        return criticalSoon;
    }

    @Compile
    private Rotation slBuildSlothPitchDriftRotation(Box targetBox, Rotation current, float speedScale, float gcd) {
        slResetSlothPath();
        float speed = MathHelper.clamp(speedScale, 0.75F, 1.45F);

        if (!slothPitchDriftActive || Math.abs(slothPitchDriftTarget - current.getPitch()) < 1.6F || ThreadLocalRandom.current().nextInt(140) == 0) {
            slStartSlothPitchDrift(targetBox, current);
        }

        Vec3d center = targetBox.getCenter();
        Rotation yawAnchor = slRotationTo(new Vec3d(
                center.x + (slothAimPointX - 0.5) * (targetBox.maxX - targetBox.minX) * 0.65,
                center.y,
                center.z + (slothAimPointZ - 0.5) * (targetBox.maxZ - targetBox.minZ) * 0.65
        ));

        slothPitchDriftPhase += slothPitchDriftSpeed * 0.72F;
        float pitchWave = (float) Math.sin(slothPitchDriftPhase) * 1.8F
                + (float) Math.cos(slothPitchDriftPhase * 0.57F) * 0.85F;
        float yawWave = (float) Math.sin(slothPitchDriftPhase * 0.43F) * 1.15F;

        float yawDelta = MathHelper.wrapDegrees(yawAnchor.getYaw() + yawWave - current.getYaw());
        float pitchDelta = slothPitchDriftTarget + pitchWave - current.getPitch();
        float yawStep = randomLerp(0.8F, 2.4F) * speed;
        float pitchStep = randomLerp(1.2F, 3.6F) * speed;

        return slQuantizeRotation(
                current.getYaw() + MathHelper.clamp(yawDelta, -yawStep, yawStep),
                current.getPitch() + MathHelper.clamp(pitchDelta, -pitchStep, pitchStep),
                gcd
        );
    }

    @Compile
    private void slStartSlothPitchDrift(Box targetBox, Rotation current) {
        slothPitchDriftActive = true;
        slothPitchDriftPhase = randomLerp(0.0F, (float) (Math.PI * 2.0));
        slothPitchDriftSpeed = randomLerp(0.13F, 0.28F);
        slothAimPointX = randomDouble(0.08, 0.92);
        slothAimPointZ = randomDouble(0.08, 0.92);

        double height = targetBox.maxY - targetBox.minY;
        double x = MathHelper.lerp(slothAimPointX, targetBox.minX, targetBox.maxX);
        double z = MathHelper.lerp(slothAimPointZ, targetBox.minZ, targetBox.maxZ);
        boolean upper = ThreadLocalRandom.current().nextBoolean();
        double y = upper
                ? targetBox.maxY + height * randomDouble(0.12, 0.42)
                : targetBox.minY - height * randomDouble(0.10, 0.34);
        slothPitchDriftTarget = slRotationTo(new Vec3d(x, y, z)).getPitch();

        if (Math.abs(slothPitchDriftTarget - current.getPitch()) < 3.0F) {
            double fallbackY = upper
                    ? targetBox.minY - height * randomDouble(0.14, 0.38)
                    : targetBox.maxY + height * randomDouble(0.16, 0.46);
            slothPitchDriftTarget = slRotationTo(new Vec3d(x, fallbackY, z)).getPitch();
        }
    }

    @Compile
    private void slHoldCurrentSlothRotation(Rotation current) {
        slResetSlothPath();
        slothVelocityYaw = 0.0F;
        slothVelocityPitch = 0.0F;
        slothCurrentYaw = current.getYaw();
        slothCurrentPitch = current.getPitch();
        slothSmoothYaw = current.getYaw();
        slothSmoothPitch = current.getPitch();
        slothLastSentYaw = current.getYaw();
        slothLastSentPitch = current.getPitch();
        lastYaw = current.getYaw();
        lastPitch = current.getPitch();
        RotationComponent.getInstance().stopRotation();
    }

    @Compile
    private boolean slShouldPauseSlothJumpCorrection(long now, LivingEntity target, Rotation current, float targetDistance) {
        if (mc.player == null || mc.player.isGliding()) {
            return false;
        }

        if (mc.player.isOnGround()) {
            slothJumpCorrectionPaused = false;
            return false;
        }

        if (slothJumpCorrectionPaused) {
            return slIsSlothCriticalPauseWindow(target, current, targetDistance);
        }

        boolean recentlyInsideOnGround = now - slothLastGroundHitboxTime <= 550L;
        if (recentlyInsideOnGround && slIsSlothCriticalPauseWindow(target, current, targetDistance)) {
            slothJumpCorrectionPaused = true;
            return true;
        }

        return false;
    }

    @Compile
    private boolean slIsSlothCriticalPauseWindow(LivingEntity target, Rotation current, float targetDistance) {
        if (mc.player == null || target == null || current == null) {
            return false;
        }

        boolean closeEnough = targetDistance <= distance.getValue() + 0.35F
                && distanceToBox(mc.player.getEyePos(), target.getBoundingBox()) <= distance.getValue() + 0.25F;
        if (!closeEnough) {
            return false;
        }

        Rotation centerRotation = slRotationTo(target.getBoundingBox().getCenter());
        float yawDiff = Math.abs(MathHelper.wrapDegrees(centerRotation.getYaw() - current.getYaw()));
        float pitchDiff = Math.abs(centerRotation.getPitch() - current.getPitch());
        boolean facingTarget = yawDiff <= 12.0F && pitchDiff <= 28.0F;
        if (!facingTarget) {
            return false;
        }

        boolean fallCritTiming = mc.player.getVelocity().y <= 0.03
                && (mc.player.fallDistance > 0.0F || IdealHitUtils.getInstance().getTrackedFallDistance() > 0.0F);
        boolean cooldownReady = IdealHitUtils.getInstance().cooldownIsReached(false) && ticksToAttack <= 1;
        boolean targetReady = IdealHitUtils.getInstance().shouldUseTargetHurtCooldown()
                || IdealHitUtils.getInstance().isTargetReadyForNextHit(target);
        return fallCritTiming && cooldownReady && targetReady && IdealHitUtils.getInstance().canCritical();
    }

    @Compile
    private void slResetSlothPath() {
        slothPathActive = false;
        slothPathStartYaw = 0.0F;
        slothPathStartPitch = 0.0F;
        slothPathProgress = 0.0F;
        slothPathSpeed = 0.0F;
        slothPathCurveYaw = 0.0F;
        slothPathCurvePitch = 0.0F;
        slothPathPhase = 0.0F;
        slothPathMaxYawStep = 0.0F;
        slothPathMaxPitchStep = 0.0F;
        slothPathShort = false;
    }

    @Compile
    private boolean slShouldUseShortSlothPath(LivingEntity target, Rotation current, float targetDistance) {
        if (mc.player == null || target == null || current == null) {
            return false;
        }

        Rotation centerRotation = slRotationTo(target.getBoundingBox().getCenter());
        float yawDiff = Math.abs(MathHelper.wrapDegrees(centerRotation.getYaw() - current.getYaw()));
        boolean close = targetDistance <= distance.getValue() + 1.15F;
        boolean overtaking = slIsOvertakingTarget(target);
        boolean alreadyNearLine = yawDiff <= 42.0F;
        return close && (overtaking || alreadyNearLine);
    }

    @Compile
    private void slPickNearestSlothAimPoint(Box box, Rotation current) {
        double[] xSteps = {0.08, 0.22, 0.36, 0.5, 0.64, 0.78, 0.92};
        double[] ySteps = {0.12, 0.28, 0.44, 0.60, 0.76, 0.92};
        double[] zSteps = {0.08, 0.22, 0.36, 0.5, 0.64, 0.78, 0.92};
        double bestX = 0.5;
        double bestY = 0.6;
        double bestZ = 0.5;
        float bestScore = Float.MAX_VALUE;

        for (double x : xSteps) {
            for (double y : ySteps) {
                for (double z : zSteps) {
                    Rotation rotation = slRotationTo(slSlothWanderAimPoint(box, x, y, z));
                    float yawDiff = Math.abs(MathHelper.wrapDegrees(rotation.getYaw() - current.getYaw()));
                    float pitchDiff = Math.abs(rotation.getPitch() - current.getPitch());
                    float score = yawDiff * 1.35F + pitchDiff * 0.82F;
                    if (score < bestScore) {
                        bestScore = score;
                        bestX = x;
                        bestY = y;
                        bestZ = z;
                    }
                }
            }
        }

        slothAimPointX = bestX;
        slothAimPointY = bestY;
        slothAimPointZ = bestZ;
    }

    @Compile
    private void slStartSlothPath(Box targetBox, Rotation current, float speedScale, boolean shortPath) {
        slothPathActive = true;
        slothPathShort = shortPath;
        slothPitchDriftActive = false;
        slothPathStartYaw = current.getYaw();
        slothPathStartPitch = current.getPitch();
        slothPathProgress = 0.0F;
        float speed = MathHelper.clamp(speedScale, 0.7F, 1.9F);
        slothLastSentYaw = current.getYaw();
        slothLastSentPitch = current.getPitch();
        slothPathSpeed = randomLerp(shortPath ? 0.032F : 0.014F, shortPath ? 0.072F : 0.034F) * speed;
        slothPathCurveYaw = randomLerp(shortPath ? 1.2F : 6.0F, shortPath ? 5.2F : 18.0F) * (ThreadLocalRandom.current().nextBoolean() ? 1.0F : -1.0F);
        slothPathCurvePitch = randomLerp(shortPath ? 2.6F : 5.5F, shortPath ? 8.5F : 15.0F) * (ThreadLocalRandom.current().nextBoolean() ? 1.0F : -1.0F);
        slothPathPhase = randomLerp(0.0F, (float) (Math.PI * 2.0));
        slothPathMaxYawStep = randomLerp(shortPath ? 3.2F : 1.4F, shortPath ? 7.8F : 3.6F);
        slothPathMaxPitchStep = randomLerp(shortPath ? 2.2F : 1.0F, shortPath ? 5.8F : 3.0F);
        if (shortPath) {
            slPickNearestSlothAimPoint(targetBox, current);
        } else {
            slothAimPointX = randomDouble(0.0, 1.0);
            slothAimPointY = randomDouble(-0.22, 1.22);
            slothAimPointZ = randomDouble(0.0, 1.0);
        }
    }

    @Compile
    private Rotation slBuildSlothPathRotation(Box targetBox, Rotation current, float speedScale, float gcd) {
        Rotation targetRotation = slRotationTo(slSlothWanderAimPoint(targetBox));
        slothPathProgress = MathHelper.clamp(slothPathProgress + slothPathSpeed, 0.0F, 1.0F);
        float t = slSmoothStep(slothPathProgress);
        float envelope = (float) Math.sin(t * Math.PI);
        float waveYaw = envelope * (
                (float) Math.sin(slothPathPhase + t * Math.PI * 2.0) * slothPathCurveYaw
                        + (float) Math.cos(slothPathPhase * 0.73F + t * Math.PI * 4.0) * slothPathCurveYaw * 0.28F
        );
        float wavePitch = envelope * (
                (float) Math.cos(slothPathPhase + t * Math.PI * 2.0) * slothPathCurvePitch
                        + (float) Math.sin(slothPathPhase * 0.61F + t * Math.PI * 3.0) * slothPathCurvePitch * 0.24F
        );

        float pathYaw = slothPathStartYaw + MathHelper.wrapDegrees(targetRotation.getYaw() - slothPathStartYaw) * t + waveYaw;
        float pitchDeltaTotal = targetRotation.getPitch() - slothPathStartPitch;
        float pitchOvershoot = (float) Math.sin(t * Math.PI) * MathHelper.clamp(Math.abs(pitchDeltaTotal) * 0.22F, 1.2F, slothPathShort ? 6.5F : 11.0F)
                * (pitchDeltaTotal >= 0.0F ? 1.0F : -1.0F);
        float pathPitch = MathHelper.lerp(t, slothPathStartPitch, targetRotation.getPitch()) + wavePitch + pitchOvershoot;
        float stepScale = MathHelper.clamp(speedScale, 0.75F, 1.25F);
        float entryRamp = MathHelper.clamp(0.28F + slothPathProgress * 1.45F, 0.28F, 1.0F);
        float yawDelta = MathHelper.wrapDegrees(pathYaw - current.getYaw());
        float pitchDelta = pathPitch - current.getPitch();
        Rotation limited = slQuantizeRotation(
                current.getYaw() + MathHelper.clamp(yawDelta, -slothPathMaxYawStep * stepScale * entryRamp, slothPathMaxYawStep * stepScale * entryRamp),
                current.getPitch() + MathHelper.clamp(pitchDelta, -slothPathMaxPitchStep * stepScale * entryRamp, slothPathMaxPitchStep * stepScale * entryRamp),
                gcd
        );

        if (slothPathProgress >= 1.0F && !slRotationHitsTargetBox(slothTrackedTarget, limited)) {
            slothPathActive = false;
        }
        return limited;
    }

    @Compile
    private float slDistanceSpeedScale(float distance, boolean bothGliding) {
        float scale = MathHelper.clamp(0.56F + distance / 3.55F, 0.68F, bothGliding ? 2.08F : 1.78F);
        if (distance < 2.2F) {
            scale *= MathHelper.clamp(distance / 2.2F, 0.62F, 1.0F);
        }
        return scale;
    }

    @Compile
    private Rotation slKeepAttackRotationInside(
            LivingEntity target,
            Rotation current,
            Rotation candidate,
            Vec3d preferredPoint,
            float maxYawStep,
            float maxPitchStep,
            float gcd
    ) {
        if (slRotationHitsTargetBox(target, candidate)) {
            return candidate;
        }
        if (slRotationHitsTargetBox(target, current)) {
            return current;
        }

        Rotation nearest = slFindNearestInsideRotation(target, candidate, preferredPoint);
        if (nearest == null) {
            nearest = slRotationTo(slothInnerAimPoint(target, target.getBoundingBox().getCenter()));
        }

        float yawDelta = MathHelper.wrapDegrees(nearest.getYaw() - current.getYaw());
        float pitchDelta = nearest.getPitch() - current.getPitch();
        Rotation limited = slQuantizeRotation(
                current.getYaw() + MathHelper.clamp(yawDelta, -maxYawStep, maxYawStep),
                current.getPitch() + MathHelper.clamp(pitchDelta, -maxPitchStep, maxPitchStep),
                gcd
        );

        if (slRotationHitsTargetBox(target, limited)) {
            return limited;
        }
        return slRotationHitsTargetBox(target, nearest) ? nearest : limited;
    }

    @Compile
    private void slUpdateWanderAimPoint(LivingEntity target, boolean attackReady, float speedScale) {
        double boundedSpeed = MathHelper.clamp(speedScale, 0.65F, 1.85F);
        double impulse = (attackReady ? 0.006 : 0.0105) * boundedSpeed;
        double centerPull = attackReady ? 0.010 : 0.0045;

        slothNoiseAngle += (float) randomDouble(0.045, 0.095) * boundedSpeed;
        slothAimVelocityX = slothAimVelocityX * (attackReady ? 0.84 : 0.88)
                + randomDouble(-1.0, 1.0) * impulse
                + (0.5 - slothAimPointX) * centerPull;
        slothAimVelocityY = slothAimVelocityY * (attackReady ? 0.82 : 0.86)
                + randomDouble(-1.0, 1.0) * impulse * 0.82
                + (0.58 - slothAimPointY) * centerPull * 0.72;
        slothAimVelocityZ = slothAimVelocityZ * (attackReady ? 0.84 : 0.88)
                + randomDouble(-1.0, 1.0) * impulse
                + (0.5 - slothAimPointZ) * centerPull;

        double maxXZStep = (attackReady ? 0.034 : 0.052) * boundedSpeed;
        double maxYStep = (attackReady ? 0.026 : 0.046) * boundedSpeed;
        slothAimVelocityX = MathHelper.clamp(slothAimVelocityX, -maxXZStep, maxXZStep);
        slothAimVelocityY = MathHelper.clamp(slothAimVelocityY, -maxYStep, maxYStep);
        slothAimVelocityZ = MathHelper.clamp(slothAimVelocityZ, -maxXZStep, maxXZStep);

        slothAimPointX += slothAimVelocityX;
        slothAimPointY += slothAimVelocityY;
        slothAimPointZ += slothAimVelocityZ;

        if (slothAimPointX < 0.0 || slothAimPointX > 1.0) {
            slothAimPointX = MathHelper.clamp(slothAimPointX, 0.0, 1.0);
            slothAimVelocityX *= -0.45;
        }
        if (slothAimPointY < 0.0 || slothAimPointY > 1.0) {
            slothAimPointY = MathHelper.clamp(slothAimPointY, 0.0, 1.0);
            slothAimVelocityY *= -0.42;
        }
        if (slothAimPointZ < 0.0 || slothAimPointZ > 1.0) {
            slothAimPointZ = MathHelper.clamp(slothAimPointZ, 0.0, 1.0);
            slothAimVelocityZ *= -0.45;
        }
    }

    @Compile
    private Box slSlothAimBox(LivingEntity target, boolean bothGliding) {
        Box box = target.getBoundingBox();
        if (!bothGliding || !ElytraTarget.getInstance().shouldPredict(target)) {
            return box;
        }

        Vec3d predicted = ElytraTarget.getInstance().predict(target);
        return box.offset(predicted.subtract(box.getCenter()));
    }

    @Compile
    private Vec3d slSlothWanderAimPoint(Box box) {
        return slSlothWanderAimPoint(box, slothAimPointX, slothAimPointY, slothAimPointZ);
    }

    @Compile
    private Vec3d slSlothWanderAimPoint(Box box, double pointX, double pointY, double pointZ) {
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        return new Vec3d(
                box.minX + width * MathHelper.clamp(pointX, 0.0, 1.0),
                box.minY + height * MathHelper.clamp(pointY, -0.24, 1.24),
                box.minZ + depth * MathHelper.clamp(pointZ, 0.0, 1.0)
        );
    }

    @Compile
    private Rotation slFindNearestInsideRotation(LivingEntity target, Rotation preferred, Vec3d preferredPoint) {
        Rotation best = null;
        float bestScore = Float.MAX_VALUE;

        Vec3d innerPreferred = slothInnerAimPoint(target, preferredPoint);
        Rotation preferredRotation = slRotationTo(innerPreferred);
        if (slRotationHitsTargetBox(target, preferredRotation)) {
            best = preferredRotation;
            bestScore = slRotationScore(preferred, preferredRotation);
        }

        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double[] xSteps = {0.16, 0.30, 0.44, 0.56, 0.70, 0.84};
        double[] ySteps = {0.28, 0.40, 0.52, 0.64, 0.76, 0.88};
        double[] zSteps = {0.16, 0.30, 0.44, 0.56, 0.70, 0.84};

        for (double xStep : xSteps) {
            for (double yStep : ySteps) {
                for (double zStep : zSteps) {
                    Vec3d point = new Vec3d(
                            box.minX + width * xStep,
                            box.minY + height * yStep,
                            box.minZ + depth * zStep
                    );
                    Rotation rotation = slRotationTo(point);
                    if (!slRotationHitsTargetBox(target, rotation)) {
                        continue;
                    }

                    float score = slRotationScore(preferred, rotation);
                    if (score < bestScore) {
                        best = rotation;
                        bestScore = score;
                    }
                }
            }
        }

        return best;
    }

    @Compile
    private float slRotationScore(Rotation preferred, Rotation candidate) {
        float yawDiff = Math.abs(MathHelper.wrapDegrees(candidate.getYaw() - preferred.getYaw()));
        float pitchDiff = Math.abs(candidate.getPitch() - preferred.getPitch());
        return yawDiff * yawDiff + pitchDiff * pitchDiff;
    }

    @Compile
    private void updateRecordedRotation(LivingEntity target) {
        if (mc.player == null || target == null) {
            return;
        }

        Rotation currentRotation = new Rotation(lastYaw, lastPitch);
        Rotation output = AimRecordService.getInstance().nextRotation(currentRotation, target, canAttack());
        if (output == null) {
            updateSmoothRotation(target);
            return;
        }

        RotationComponent.update(output, 360.0F, 360.0F, 360.0F, 360.0F, 0, 1, clientLook.getValue());
        lastYaw = output.getYaw();
        lastPitch = output.getPitch();
    }

    @Compile
    private Vec3d slothInnerAimPoint(LivingEntity target, Vec3d point) {
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double centerX = (box.minX + box.maxX) * 0.5;
        double centerZ = (box.minZ + box.maxZ) * 0.5;
        double insetX = Math.min(width * 0.08, 0.035);
        double insetZ = Math.min(depth * 0.08, 0.035);

        if (point == null) {
            return new Vec3d(centerX, box.minY + height * 0.62, centerZ);
        }

        return new Vec3d(
                MathHelper.clamp(point.x, box.minX + insetX, box.maxX - insetX),
                MathHelper.clamp(point.y, box.minY + height * 0.18, box.minY + height * 0.92),
                MathHelper.clamp(point.z, box.minZ + insetZ, box.maxZ - insetZ)
        );
    }

    @Compile
    private void updateSmoothRotation(LivingEntity target) {
        if (target == null) return;

        Vec3d targetPoint;
        if (ElytraTarget.getInstance().shouldPredictIgnoringTurnaround(target)) {
            Vec3d predicted = ElytraTarget.getInstance().predict(target);
            double boxHeight = target.getBoundingBox().maxY - target.getBoundingBox().minY;
            targetPoint = new Vec3d(predicted.x, predicted.y + boxHeight * 0.8, predicted.z);
        } else {
            targetPoint = target.getEyePos();
        }

        var angle = new Rotation(RotationUtil.calculate(targetPoint));
        float targetYaw = angle.getYaw();
        float targetPitch = angle.getPitch();

        float deltaYaw = MathHelper.wrapDegrees(targetYaw - lastYaw);
        float deltaPitch = targetPitch - lastPitch;

        float speed = 1f;

        float newYaw = lastYaw + deltaYaw * speed;
        float newPitch = lastPitch + deltaPitch * speed;

        float gcd = GCDFixer.getGCDValue();
        newYaw -= (newYaw - lastYaw) % gcd;
        newPitch -= (newPitch - lastPitch) % gcd;

        newPitch = MathHelper.clamp(newPitch, -90f, 90f);

        var smoothRot = new Rotation(newYaw, newPitch);
        RotationComponent.update(smoothRot, 360, 360, 360, 360, 0, 1, clientLook.getValue());

        lastYaw = smoothRot.getYaw();
        lastPitch = smoothRot.getPitch();
    }


    @Compile
    private void updateCraftCube2Rotation(LivingEntity target) {
        if (target == null) return;

        Vec3d point = resolveMultipoint(target, BestPoint.getPoint2(target), 6);
        if (ElytraTarget.getInstance().shouldPredict(target)) {
            point = ElytraTarget.getInstance().predict(target);
        }
        boolean isLooking = RaytraceUtil.rayTrace(mc.player.getRotationVector(), 6, target.getBoundingBox().expand(-0,-1,-0));
        var idealRotation = new Rotation(RotationUtil.calculate(point));
        float targetYaw = idealRotation.getYaw();
        float targetPitch = idealRotation.getPitch();
        float randomFactor = (float) Math.random();

        float deltaYaw = MathHelper.wrapDegrees(targetYaw - lastYaw);
        float deltaPitch = targetPitch - lastPitch;

        float distance = mc.player.distanceTo(target) / 30 ;
        if(!isLooking && mc.player.getAttackCooldownProgress(1) >= 0.7f){
            distance += 0.03f / 1.5f;

            stopWatch.reset();
        }
        if(!isLooking ){
            distance += 0.0075f / 1.5f;

            stopWatch.reset();
        }
        else{
            distance *= 0.15f + (randomFactor * 0.2f);

        }
        var smooth = Math.min(Math.max(distance, 0), 0.12f);

        float newYaw = lastYaw + (deltaYaw) * smooth;
        float newPitch = lastPitch + (deltaPitch * 0.5f) * smooth;

        float gcd = GCDFixer.getGCDValue();
        newYaw -= (newYaw - lastYaw) % gcd;
        newPitch -= (newPitch - lastPitch) % gcd;

        newPitch = MathHelper.clamp(newPitch, -90f, 90f);

        var legitRot = new Rotation(newYaw, newPitch);

        RotationComponent.update(legitRot, 360, 360, 360, 360, 0, 1, clientLook.getValue());

        lastYaw = legitRot.getYaw();
        lastPitch = legitRot.getPitch();
    }

    @Compile
    private void updateLonyGriefRotation(LivingEntity target) {
        Vec3d point = ElytraTarget.getInstance().shouldPredict(target) ? ElytraTarget.getInstance().predict(target) : resolveMultipoint(target, BestPoint.getPoint(target), 6);

        var angle = new Rotation(RotationUtil.calculate(point));
        float targetYaw = angle.getYaw();
        float targetPitch = angle.getPitch();

        if (!back) {
            float pon = mc.player.isGliding() ? 1.35f : 1f;
            speedAcceleration += (Math.abs(MathHelper.wrapDegrees(targetYaw - lastYaw)) > 40 ? 0.005f / pon : 0.0038f / pon);

            boolean isLooking = RaytraceUtil.rayTrace(mc.player.getRotationVector(), 6, target.getBoundingBox().expand(-0.2, -0.3, -0.2));
            if (speedAcceleration >= 0.16f / pon || isLooking) {
                back = true;
            }
        } else {
            if (speedAcceleration >= -0.01f) {
                speedAcceleration -= (Math.abs(MathHelper.wrapDegrees(targetYaw - lastYaw)) > 60 ? 0.06f : 0.01f);
            }
            if (speedAcceleration <= -0.01f) {
                back = false;
            }
        }

        float deltaYaw = MathHelper.wrapDegrees(targetYaw - lastYaw);
        float deltaPitch = targetPitch - lastPitch;
        float smooth = Math.max(speedAcceleration, 0);

        float newYaw = lastYaw + deltaYaw * Math.min(Math.max(smooth, 0), 1);
        float newPitch = lastPitch + deltaPitch * Math.min(Math.max(smooth / 2, 0), 1);

        float gcdValue = GCDFixer.getGCDValue();
        newYaw -= (newYaw - lastYaw) % gcdValue;
        newPitch -= (newPitch - lastPitch) % gcdValue;

        var smoothRot = new Rotation(newYaw, newPitch);
        RotationComponent.update(smoothRot, 360, 360, 360, 360, 0, 1, clientLook.getValue());

        lastYaw = smoothRot.getYaw();
        lastPitch = smoothRot.getPitch();
    }

    @Compile
    private void updateMvgCraftCubeRotation(LivingEntity target) {
        var box = target.getBoundingBox();
        Vec3d vector = resolveMultipoint(target, BestPoint.getMultipoint(target, 6), 6);

        if (ElytraTarget.getInstance().shouldPredict(target)) {
            vector = ElytraTarget.getInstance().predict(target);
        }

        var angle = RotationUtil.calculate(vector);

        float targetYaw = angle.x;
        float targetPitch = angle.y;

        if (!back) {
            if (speedAcceleration >= 1f) {
                speedAcceleration = 0 ;
            } else {
                if(mc.player.isGliding()){
                    float diff = Math.abs(MathHelper.wrapDegrees(angle.x - mc.player.getYaw()));
                    speedAcceleration += (diff > 40 ? 0.0025f : 0.005f);
                }
                else{
                    speedAcceleration += 0.005f ;

                }
            }

            Vec3d offset = Vec3d.ZERO;
            if (mc.player.isGliding() && target instanceof PlayerEntity && ElytraTarget.getInstance().shouldPredictIgnoringTurnaround(target)) {
                offset = ElytraTarget.getInstance().predict(target);
            }

            if (speedAcceleration >= 0.18 || RaytraceUtil.rayTrace(mc.player.getRotationVector(), 6, box.offset(offset).expand(-0.5, -1, -0.5))) {
                back = true;
            }
        } else {
            if (speedAcceleration >= -0.01f) {
                float diff = Math.abs(MathHelper.wrapDegrees(targetYaw - mc.player.getYaw()));
                speedAcceleration -= (diff > 40 ? 0.04f : 0.01f);
            }
            if (speedAcceleration <= -0.01f) back = false;
        }

        float randomYaw = (float) java.util.concurrent.ThreadLocalRandom.current().nextDouble(-RANDOM_STRENGTH, RANDOM_STRENGTH);
        float randomPitch = (float) java.util.concurrent.ThreadLocalRandom.current().nextDouble(-RANDOM_STRENGTH, RANDOM_STRENGTH);

        targetYaw += randomYaw;
        targetPitch += randomPitch;

        float smoothVal = Math.min(Math.max(speedAcceleration, -1), 1);

        float changeYaw = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw()) * smoothVal;
        float changePitch = (targetPitch - mc.player.getPitch()) * (smoothVal / 2f);

        var smoothRot = new Rotation(
                mc.player.getYaw() + changeYaw,
                MathHelper.clamp(mc.player.getPitch() + changePitch, -90, 90)
        );

        RotationComponent.update(smoothRot, 360, 360, 360, 360, 0, 1, clientLook.getValue());

        lastYaw = smoothRot.getYaw();
        lastPitch = smoothRot.getPitch();
    }

    @Compile
    private Vec3d resolveMultipoint(LivingEntity target, Vec3d point, double range) {
        if (!smartAim.getValue() || target == null) {
            return point;
        }

        return BestPoint.getNearestVisiblePoint(target, point, range);
    }

    @Compile
    private void updateTestRotation(LivingEntity target) {
        if (mc.player == null || target == null) {
            return;
        }

        if (this.testRotationTarget != target) {
            resetTestRotationState();
            this.testRotationTarget = target;
        }

        Turns currentAngle = new Turns(lastYaw, lastPitch);

        Vec3d aimPoint = BestPoint.getPoint(target);
        if (aimPoint == null) {
            aimPoint = target.getBoundingBox().getCenter();
        }
        aimPoint = testInnerHitboxPoint(target, aimPoint);

        Turns targetAngle = MathAngle.calculateAngle(aimPoint);
        Turns angleDelta = MathAngle.calculateDelta(currentAngle, targetAngle);
        float yawDelta = angleDelta.getYaw();
        float pitchDelta = angleDelta.getPitch();
        float rotationDifference = (float) Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));

        boolean attack = slothCanAttack(0);
        boolean pa = MathAngle.rayTrace(
                currentAngle.getYaw(),
                currentAngle.getPitch(),
                distance.getValue(),
                distance.getValue() + preRotation.getValue(),
                target
        );

        float pitch = (float) (22.0F * Math.cos(System.currentTimeMillis() / 25.0D));
        float yaw = 0.0F;
        if (!attack) {
            yaw = (float) (22.0F * Math.sin(System.currentTimeMillis() / 25.0D));
        }

        float speed = attack ? 67.0F : (slothCanAttack(0) ? 1.0F : 0.7F);
        if (attack && !pa) {
            speed = 67.0F;
        }

        float lineYaw = rotationDifference < 1.0E-4F ? 0.0F : Math.abs(yawDelta / rotationDifference) * 180.0F;
        float linePitch = Math.abs(pitchDelta) * 180.0F;
        float moveYaw = MathHelper.clamp(yawDelta, -lineYaw, lineYaw);
        float movePitch = MathHelper.clamp(pitchDelta, -linePitch, linePitch);
        float targetYaw = currentAngle.getYaw() + moveYaw;

        Turns moveAngle = new Turns(currentAngle.getYaw(), currentAngle.getPitch());
        moveAngle.setYaw(MathHelper.lerp(MathHelper.clamp(slothRandomLerp(speed, speed), 0.0F, 1.0F), currentAngle.getYaw(), targetYaw) + yaw);

        float calculatedPitch = MathHelper.lerp(
                MathHelper.clamp(slothRandomLerp(speed, speed), 0.0F, 1.0F),
                currentAngle.getPitch(),
                currentAngle.getPitch() + movePitch
        ) + pitch;

        float clampedPitch = MathHelper.clamp(calculatedPitch, -90.0F, 90.0F);
        moveAngle.setPitch(clampedPitch);

        Rotation output = keepTestRotationInsideHitbox(target, moveAngle.getYaw(), moveAngle.getPitch(), aimPoint);

        RotationComponent.update(output, 360.0F, 360.0F, 360.0F, 360.0F, 0, 1, clientLook.getValue());
        lastYaw = output.getYaw();
        lastPitch = output.getPitch();
    }

    @Compile
    private void updateMatrixRotation(LivingEntity target) {
        if (mc.player == null || target == null) {
            return;
        }

        Turns currentAngle = new Turns(lastYaw, lastPitch);

        Vec3d aimPoint = getMatrixCircleAimPoint(target);
        Turns targetAngle = MathAngle.calculateAngle(aimPoint);
        Turns moveAngle = limitMatrixAngleChange(currentAngle, targetAngle, aimPoint, target);

        Rotation output = keepMatrixRotationInsideHitbox(target, moveAngle.getYaw(), moveAngle.getPitch(), aimPoint);
        RotationComponent.update(output, 360.0F, 360.0F, 360.0F, 360.0F, 0, 1, clientLook.getValue());
        lastYaw = output.getYaw();
        lastPitch = output.getPitch();
    }

    private Vec3d getMatrixCircleAimPoint(LivingEntity target) {
        Box box = target.getBoundingBox();
        Vec3d center = new Vec3d(
                (box.minX + box.maxX) * 0.5,
                box.minY + (box.maxY - box.minY) * 0.52,
                (box.minZ + box.maxZ) * 0.5
        );

        if (mc.player == null) {
            return center;
        }

        Vec3d eyePos = mc.player.getEyePos();
        Vec3d toTarget = center.subtract(eyePos);
        double dist = toTarget.length();
        if (dist < 0.01) {
            return center;
        }

        Vec3d dir = toTarget.normalize();
        Vec3d worldUp = new Vec3d(0.0, 1.0, 0.0);
        Vec3d right = dir.crossProduct(worldUp);
        if (right.lengthSquared() < 1e-4) {
            right = new Vec3d(1.0, 0.0, 0.0);
        } else {
            right = right.normalize();
        }
        Vec3d up = right.crossProduct(dir).normalize();

        double boxWidth = Math.min(box.getLengthX(), box.getLengthZ());
        double boxHeight = box.getLengthY();
        double radiusX = Math.min(0.12, boxWidth * 0.22);
        double radiusY = Math.min(0.15, boxHeight * 0.16);

        double time = System.currentTimeMillis() / 70.0;
        double circleX = Math.cos(time) * radiusX;
        double circleY = Math.sin(time) * radiusY;

        Vec3d circlePos = center.add(right.multiply(circleX)).add(up.multiply(circleY));

        double marginX = Math.max(boxWidth * 0.15, 0.04);
        double marginY = Math.max(boxHeight * 0.15, 0.06);
        double marginZ = Math.max(boxWidth * 0.15, 0.04);

        return new Vec3d(
                MathHelper.clamp(circlePos.x, box.minX + marginX, box.maxX - marginX),
                MathHelper.clamp(circlePos.y, box.minY + marginY, box.maxY - marginY),
                MathHelper.clamp(circlePos.z, box.minZ + marginZ, box.maxZ - marginZ)
        );
    }

    private Rotation keepMatrixRotationInsideHitbox(LivingEntity target, float yaw, float pitch, Vec3d aimPoint) {
        Rotation candidate = new Rotation(yaw, pitch);
        double range = getTestHitboxRayRange(target);
        Box box = target.getBoundingBox();

        Box strictBox = box.expand(-0.02, -0.02, -0.02);
        if (RaytraceUtil.rayTrace(candidate.toVector(), range, strictBox)) {
            return candidate;
        }

        Rotation aimRotation = new Rotation(RotationUtil.calculate(mc.player.getEyePos(), aimPoint));
        if (RaytraceUtil.rayTrace(aimRotation.toVector(), range, strictBox)) {
            return aimRotation;
        }

        return new Rotation(RotationUtil.calculate(mc.player.getEyePos(), box.getCenter()));
    }

    @Compile
    public Turns limitMatrixAngleChange(Turns currentAngle, Turns targetAngle, Vec3d vec3d, Entity entity) {
        Turns angleDelta = MathAngle.calculateDelta(currentAngle, targetAngle);
        float yawDelta = angleDelta.getYaw(), pitchDelta = angleDelta.getPitch();
        float rotationDifference = (float) Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));

        Entity currentTarget = entity != null ? entity : target;
        boolean attack = canAttack();
        boolean pa = currentTarget != null && MathAngle.rayTrace(
                currentAngle.getYaw(),
                currentAngle.getPitch(),
                distance.getValue(),
                distance.getValue() + preRotation.getValue(),
                currentTarget
        );

        if (currentTarget == null) {
            if (matrixTime.get() == 0) {
                matrixTime.set(System.currentTimeMillis());
            }

            if (System.currentTimeMillis() - matrixTime.get() < 1500) {
                float pitch = (float) (0 * Math.cos(System.currentTimeMillis() / 10F));
                float yaw = (float) (0 * Math.sin(System.currentTimeMillis() / 10F));

                Turns moveAngle = new Turns(currentAngle.getYaw(), currentAngle.getPitch());
                moveAngle.setYaw(currentAngle.getYaw() + yaw);
                moveAngle.setPitch(MathHelper.clamp(currentAngle.getPitch() + pitch, -90.0f, 90.0f));
                return moveAngle;
            }
        } else {
            matrixTime.set(0);
        }

        float speed = attack ? 67.0F : (canAttack() ? 1.0F : 0.7F);
        if (attack && !pa) {
            speed = 67.0F;
        }

        float lineYaw = rotationDifference < 1.0E-4F ? 0.0F : (Math.abs(yawDelta / rotationDifference) * 180.0F);
        float linePitch = (Math.abs(pitchDelta) * 180.0F);
        float moveYaw = MathHelper.clamp(yawDelta, -lineYaw, lineYaw);
        float movePitch = MathHelper.clamp(pitchDelta, -linePitch, linePitch);
        float targetYaw = currentAngle.getYaw() + moveYaw;

        Turns moveAngle = new Turns(currentAngle.getYaw(), currentAngle.getPitch());
        moveAngle.setYaw(MathHelper.lerp(MathHelper.clamp(randomLerp(speed, speed), 0.0F, 1.0F), currentAngle.getYaw(), targetYaw));

        float calculatedPitch = MathHelper.lerp(
                MathHelper.clamp(randomLerp(speed, speed), 0.0F, 1.0F),
                currentAngle.getPitch(),
                currentAngle.getPitch() + movePitch
        );

        float clampedPitch = MathHelper.clamp(calculatedPitch, -90.0f, 90.0f);
        moveAngle.setPitch(clampedPitch);

        return moveAngle;
    }

    @Compile
    private void updateTest2Rotation(LivingEntity target) {
        if (mc.player == null || target == null) {
            return;
        }

        if (test2RotationTarget != target) {
            resetTest2RotationState();
            test2RotationTarget = target;
        }

        boolean inside = testRotationHitsTargetBox(target, new Rotation(lastYaw, lastPitch));
        boolean attackReady = slothCanAttack(0);
        Vec3d aimPoint = getTest2AimPoint(target, inside, attackReady);
        Rotation wanted = testRotationToPoint(aimPoint, false);

        if (Float.isNaN(test2CurrentYaw)) {
            test2CurrentYaw = Float.isFinite(lastYaw) ? lastYaw : mc.player.getYaw();
            test2CurrentPitch = Float.isFinite(lastPitch) ? lastPitch : mc.player.getPitch();
            test2YawVelocity = 0.0F;
            test2PitchVelocity = 0.0F;
        }

        float yawDelta = MathHelper.wrapDegrees(wanted.getYaw() - test2CurrentYaw);
        float pitchDelta = wanted.getPitch() - test2CurrentPitch;
        float angleDistance = (float) Math.hypot(yawDelta, pitchDelta);
        boolean bothGliding = mc.player.isGliding() && target.isGliding();

        float distanceFactor = MathHelper.clamp(angleDistance / 42.0F, 0.0F, 1.0F);
        float stiffness = (inside ? 0.155F : 0.315F) + distanceFactor * (inside ? 0.09F : 0.18F);
        float damping = inside ? 0.52F : 0.44F;
        if (attackReady) {
            stiffness += inside ? 0.09F : 0.16F;
            damping -= 0.06F;
        }
        if (bothGliding) {
            stiffness *= 1.38F;
            damping = Math.max(0.36F, damping - 0.07F);
        }

        float waveYaw = (float) (Math.sin(test2Phase * 1.31) * (inside ? 0.18F : 0.46F))
                + (float) (Math.cos(test2MicroPhase * 0.73) * (inside ? 0.09F : 0.24F));
        float wavePitch = (float) (Math.cos(test2Phase * 1.08 + 0.45) * (inside ? 0.12F : 0.32F))
                + (float) (Math.sin(test2MicroPhase * 0.61) * (inside ? 0.055F : 0.15F));

        test2YawVelocity = test2YawVelocity * damping + yawDelta * stiffness + waveYaw;
        test2PitchVelocity = test2PitchVelocity * damping + pitchDelta * stiffness + wavePitch;

        float maxYaw = (inside ? 14.0F : 34.0F) + distanceFactor * (inside ? 16.0F : 32.0F);
        float maxPitch = (inside ? 8.0F : 18.0F) + distanceFactor * (inside ? 8.0F : 18.0F);
        if (attackReady) {
            maxYaw += inside ? 12.0F : 24.0F;
            maxPitch += inside ? 6.0F : 12.0F;
        }
        if (bothGliding) {
            maxYaw *= 1.65F;
            maxPitch *= 1.48F;
        }

        test2YawVelocity = MathHelper.clamp(test2YawVelocity, -maxYaw, maxYaw);
        test2PitchVelocity = MathHelper.clamp(test2PitchVelocity, -maxPitch, maxPitch);

        test2CurrentYaw += test2YawVelocity;
        test2CurrentPitch = MathHelper.clamp(test2CurrentPitch + test2PitchVelocity, -89.0F, 89.0F);

        float settle = inside ? 0.22F : 0.36F;
        test2CurrentYaw = slSmoothLerp(test2CurrentYaw, wanted.getYaw(), settle * MathHelper.clamp(angleDistance / 14.0F, 0.2F, 1.0F));
        test2CurrentPitch += (wanted.getPitch() - test2CurrentPitch) * settle * 0.86F;

        float outputYaw = test2CurrentYaw
                + (float) (Math.sin(test2MicroPhase * 1.42) * (inside ? 2.4F : 4.6F))
                + (float) (Math.sin(test2Phase * 0.86) * (inside ? 1.2F : 2.7F));
        float outputPitch = test2CurrentPitch
                + (float) (Math.cos(test2MicroPhase * 1.18) * (inside ? 1.1F : 2.2F))
                + (float) (Math.cos(test2Phase * 0.94 + 0.45) * (inside ? 0.65F : 1.45F));

        Rotation output = quantizeTestRotation(outputYaw, outputPitch);
        if (testRotationHitsTargetBox(target, output)) {
            output = forceTest2OutsideHitbox(target, output, attackReady, bothGliding);
        }
        rememberTestRotation(output);

        test2CurrentYaw = output.getYaw();
        test2CurrentPitch = output.getPitch();

        RotationComponent.update(output, 360.0F, 360.0F, 360.0F, 360.0F, 0, 1, clientLook.getValue());
        lastYaw = output.getYaw();
        lastPitch = output.getPitch();
    }

    private Rotation forceTest2OutsideHitbox(LivingEntity target, Rotation base, boolean attackReady, boolean bothGliding) {
        float side = Math.sin(test2Phase + target.getId() * 0.17) >= 0.0 ? 1.0F : -1.0F;
        float speedBoost = bothGliding ? 1.35F : 1.0F;
        if (attackReady) {
            speedBoost += 0.22F;
        }

        float[] yawOffsets = {7.0F, 11.0F, 16.0F, 22.0F, 30.0F, 40.0F, 54.0F};
        float[] pitchOffsets = {
                0.0F,
                4.0F,
                -4.0F,
                8.0F,
                -8.0F,
                14.0F,
                -14.0F,
                21.0F,
                -21.0F
        };

        for (float yawOffset : yawOffsets) {
            for (float pitchOffset : pitchOffsets) {
                float yawWave = (float) Math.sin(test2MicroPhase * 0.91 + yawOffset) * 2.6F;
                float pitchWave = (float) Math.cos(test2Phase * 0.77 + pitchOffset) * 1.6F;
                Rotation candidate = quantizeTestRotation(
                        base.getYaw() + side * yawOffset * speedBoost + yawWave,
                        base.getPitch() + pitchOffset * speedBoost + pitchWave
                );

                if (!testRotationHitsTargetBox(target, candidate)) {
                    return candidate;
                }
            }
        }

        return quantizeTestRotation(
                base.getYaw() + side * 68.0F * speedBoost,
                base.getPitch() + (Math.sin(test2MicroPhase) >= 0.0 ? 28.0F : -28.0F) * speedBoost
        );
    }

    private Vec3d getTest2AimPoint(LivingEntity target, boolean inside, boolean attackReady) {
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double centerX = (box.minX + box.maxX) * 0.5;
        double centerZ = (box.minZ + box.maxZ) * 0.5;

        double phaseSpeed = inside ? 0.102 : 0.158;
        double microSpeed = inside ? 0.225 : 0.335;
        if (attackReady) {
            phaseSpeed += 0.042;
            microSpeed += 0.058;
        }
        if (mc.player != null && mc.player.isGliding() && target.isGliding()) {
            phaseSpeed += 0.054;
            microSpeed += 0.072;
        }

        test2Phase += phaseSpeed + ThreadLocalRandom.current().nextDouble(-0.006, 0.006);
        test2MicroPhase += microSpeed + ThreadLocalRandom.current().nextDouble(-0.01, 0.01);

        double ribbon = Math.sin(test2Phase);
        double cross = Math.cos(test2Phase * 0.82 + target.getId() * 0.09);
        double x = centerX
                + ribbon * width * 1.18
                + Math.sin(test2MicroPhase * 0.67 + target.getId()) * width * 0.34;
        double y = box.minY + height * (
                0.58
                        + Math.sin(test2Phase * 1.47 + 0.35) * 0.43
                        + Math.cos(test2MicroPhase * 0.52) * 0.18
        );
        double z = centerZ
                + ribbon * cross * depth * 1.28
                + Math.cos(test2MicroPhase * 0.58 + target.getId() * 0.4) * depth * 0.34;

        if (attackReady) {
            y = lerp(y, box.minY + height * 0.62, 0.18);
        }

        double expandedX = width * 1.1;
        double expandedY = height * 0.48;
        double expandedZ = depth * 1.1;
        return new Vec3d(
                MathHelper.clamp(x, box.minX - expandedX, box.maxX + expandedX),
                MathHelper.clamp(y, box.minY - expandedY, box.maxY + expandedY),
                MathHelper.clamp(z, box.minZ - expandedZ, box.maxZ + expandedZ)
        );
    }

    private Rotation keepTestRotationInsideHitbox(LivingEntity target, float yaw, float pitch, Vec3d preferredPoint) {
        Rotation preferred = quantizeTestRotation(yaw, pitch);
        if (testRotationHitsTargetBox(target, preferred)) {
            rememberTestRotation(preferred);
            return preferred;
        }

        Rotation nearest = findNearestTestHitboxRotation(target, preferred, preferredPoint);
        if (nearest != null) {
            rememberTestRotation(nearest);
            return nearest;
        }

        Rotation center = testRotationToPoint(testInnerHitboxPoint(target, target.getBoundingBox().getCenter()), true);
        if (testRotationHitsTargetBox(target, center)) {
            rememberTestRotation(center);
            return center;
        }

        Rotation exactCenter = testRotationToPoint(testInnerHitboxPoint(target, target.getBoundingBox().getCenter()), false);
        rememberTestRotation(exactCenter);
        return exactCenter;
    }

    private Rotation findNearestTestHitboxRotation(LivingEntity target, Rotation preferred, Vec3d preferredPoint) {
        Rotation best = null;
        float bestScore = Float.MAX_VALUE;

        Vec3d innerPreferred = testInnerHitboxPoint(target, preferredPoint);
        Rotation preferredPointRotation = testRotationToPoint(innerPreferred, true);
        if (testRotationHitsTargetBox(target, preferredPointRotation)) {
            best = preferredPointRotation;
            bestScore = testRotationScore(preferred, preferredPointRotation);
        }

        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double insetX = testHitboxInset(width);
        double insetY = testHitboxInset(height);
        double insetZ = testHitboxInset(depth);

        double[] xSteps = {0.18, 0.34, 0.5, 0.66, 0.82};
        double[] ySteps = {0.35, 0.5, 0.65, 0.78};
        double[] zSteps = {0.18, 0.34, 0.5, 0.66, 0.82};

        for (double xStep : xSteps) {
            double x = MathHelper.clamp(box.minX + width * xStep, box.minX + insetX, box.maxX - insetX);
            for (double yStep : ySteps) {
                double y = MathHelper.clamp(box.minY + height * yStep, box.minY + insetY, box.maxY - insetY);
                for (double zStep : zSteps) {
                    double z = MathHelper.clamp(box.minZ + depth * zStep, box.minZ + insetZ, box.maxZ - insetZ);
                    Rotation candidate = testRotationToPoint(new Vec3d(x, y, z), true);
                    if (!testRotationHitsTargetBox(target, candidate)) {
                        continue;
                    }

                    float score = testRotationScore(preferred, candidate);
                    if (score < bestScore) {
                        best = candidate;
                        bestScore = score;
                    }
                }
            }
        }

        return best;
    }

    private Vec3d testInnerHitboxPoint(LivingEntity target, Vec3d point) {
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double insetX = testHitboxInset(width);
        double insetY = testHitboxInset(height);
        double insetZ = testHitboxInset(depth);
        Vec3d base = point == null ? box.getCenter() : point;

        return new Vec3d(
                MathHelper.clamp(base.x, box.minX + insetX, box.maxX - insetX),
                MathHelper.clamp(base.y, box.minY + height * 0.34 + insetY * 0.25, box.minY + height * 0.82 - insetY * 0.25),
                MathHelper.clamp(base.z, box.minZ + insetZ, box.maxZ - insetZ)
        );
    }

    private double testHitboxInset(double size) {
        return Math.min(size * 0.12, 0.04);
    }

    private Rotation testRotationToPoint(Vec3d point, boolean quantize) {
        Vec2f angle = RotationUtil.calculate(mc.player.getEyePos(), point);
        if (quantize) {
            return quantizeTestRotation(angle.x, angle.y);
        }
        return new Rotation(MathHelper.wrapDegrees(angle.x), MathHelper.clamp(angle.y, -90.0F, 90.0F));
    }

    private boolean testRotationHitsTargetBox(LivingEntity target, Rotation rotation) {
        if (mc.player == null || target == null || rotation == null) {
            return false;
        }

        return RaytraceUtil.rayTrace(
                rotation.toVector(),
                getTestHitboxRayRange(target),
                target.getBoundingBox()
        );
    }

    private double getTestHitboxRayRange(LivingEntity target) {
        if (mc.player == null || target == null) {
            return 0.0;
        }

        return Math.max(
                distance.getValue() + preRotation.getValue(),
                mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter()) + 0.75
        );
    }

    private float testRotationScore(Rotation preferred, Rotation candidate) {
        float yawDiff = Math.abs(MathHelper.wrapDegrees(candidate.getYaw() - preferred.getYaw()));
        float pitchDiff = Math.abs(candidate.getPitch() - preferred.getPitch());
        return yawDiff * yawDiff + pitchDiff * pitchDiff;
    }

    private Rotation applyTestGcd(float yaw, float pitch) {
        Rotation rotation = quantizeTestRotation(yaw, pitch);
        rememberTestRotation(rotation);
        return rotation;
    }

    private Rotation quantizeTestRotation(float yaw, float pitch) {
        double gcd = getTestGcd();
        yaw = MathHelper.wrapDegrees(yaw);
        pitch = MathHelper.clamp(pitch, -90.0F, 90.0F);

        if (gcd < 1.0E-6F) {
            return new Rotation(yaw, pitch);
        }

        if (!Float.isNaN(testLastSentYaw)) {
            float deltaYaw = MathHelper.wrapDegrees(yaw - testLastSentYaw);
            float deltaPitch = pitch - testLastSentPitch;
            deltaYaw = (float) (Math.round(deltaYaw / gcd) * gcd);
            deltaPitch = (float) (Math.round(deltaPitch / gcd) * gcd);
            yaw = MathHelper.wrapDegrees(testLastSentYaw + deltaYaw);
            pitch = MathHelper.clamp(testLastSentPitch + deltaPitch, -90.0F, 90.0F);
        } else {
            yaw = (float) (Math.round(yaw / gcd) * gcd);
            pitch = (float) (Math.round(pitch / gcd) * gcd);
        }

        return new Rotation(MathHelper.wrapDegrees(yaw), MathHelper.clamp(pitch, -90.0F, 90.0F));
    }

    private void rememberTestRotation(Rotation rotation) {
        testLastSentYaw = rotation.getYaw();
        testLastSentPitch = rotation.getPitch();
    }

    private double getTestGcd() {
        if (mc.options == null) {
            return 0.0;
        }

        double sensitivity = mc.options.getMouseSensitivity().getValue();
        double factor = sensitivity * 0.6 + 0.2;
        return factor * factor * factor * 1.2;
    }

    private void resetTestRotationState() {
        testRotationTarget = null;
        testCurYaw = Float.NaN;
        testCurPitch = Float.NaN;
        testVelYaw = 0.0F;
        testVelPitch = 0.0F;
        testLastSentYaw = Float.NaN;
        testLastSentPitch = Float.NaN;
        testSwayTime = Math.random() * 100.0;
        testPitchSwayTime = Math.random() * 100.0;
    }

    private void resetTest2RotationState() {
        test2RotationTarget = null;
        test2CurrentYaw = Float.NaN;
        test2CurrentPitch = Float.NaN;
        test2YawVelocity = 0.0F;
        test2PitchVelocity = 0.0F;
        test2Phase = Math.random() * Math.PI * 2.0;
        test2MicroPhase = Math.random() * Math.PI * 2.0;
        testLastSentYaw = Float.NaN;
        testLastSentPitch = Float.NaN;
    }

    @Compile
    private void updateSlopRotation(LivingEntity target) {
        if (mc.player == null || target == null) {
            return;
        }

        if (slopTarget != null && slopTarget != target) {
            resetSlopRotationState();
        }

        boolean attackReady = mc.player.getAttackCooldownProgress(1.0F) >= 0.95F;
        Vec3d aimPoint = getSlopAimPoint(target);
        Vec2f angles = RotationUtil.calculate(mc.player.getEyePos(), aimPoint);
        updateSlopRotation(new Rotation(angles.x, angles.y), target.getId(), attackReady, target);
    }

    @Compile
    private void updateSlopRotation(Rotation rotation, int entityId, boolean attackReady, LivingEntity target) {
        boolean elytra = mc.player.isGliding();
        float elytraSpeed = getSlopElytraSpeedMultiplier(elytra, target);
        float targetYaw = rotation.getYaw();
        float targetPitch = rotation.getPitch();
        float baseYaw = lastYaw;
        float basePitch = lastPitch;
        float yawDistance = Math.abs(MathHelper.wrapDegrees(targetYaw - baseYaw));
        float pitchDistance = Math.abs(targetPitch - basePitch);
        boolean crosshairInside = isSlopCrosshairInsideTarget(target, -0.1, -0.2, -0.1);
        float randomTiny = (float) ThreadLocalRandom.current().nextDouble(-0.004F, 0.004F);
        double time = (double) System.currentTimeMillis() / (elytra ? 52.0 : 64.0);
        float waveA = (float) Math.sin(time + (float) entityId * 0.18F);
        float wavePositive = Math.max((float) Math.sin(time * 0.92 + (float) entityId * 0.14F), 0.0F);
        float waveB = (float) Math.cos(time * 1.46 + (float) entityId * 0.09F);
        float waveC = (float) Math.sin(time * 2.35 + (float) entityId * 0.31F);
        float yawFactor = MathHelper.clamp(yawDistance / (elytra ? 54.0F : 28.0F), 0.0F, 1.0F);
        float pitchFactor = MathHelper.clamp(pitchDistance / (elytra ? 22.0F : 13.0F), 0.0F, 1.0F);
        float yawSign = Math.signum(MathHelper.wrapDegrees(targetYaw - baseYaw));

        if (!slopAccelerating || slopTarget != target) {
            slopAccelerating = true;
            slopTarget = target;
            slopSmoothedYaw = baseYaw;
            slopSmoothedPitch = basePitch;
            slopYawVelocity = yawSign * MathHelper.clamp(yawDistance * 0.0085F, 0.0F, elytra ? 0.92F : 0.46F);
            slopPitchVelocity = Math.signum(targetPitch - basePitch) * MathHelper.clamp(pitchDistance * 0.0048F, 0.0F, elytra ? 0.18F : 0.085F);
            slopSpeedScale = 0.9F;
            slopLastNoiseUpdate = System.currentTimeMillis();
        }

        if (!slopRotating) {
            float accel = crosshairInside ? 0.0034F : 0.0061F;
            if (yawDistance > 54.0F) {
                accel += 0.0154F + wavePositive * 0.0062F + randomTiny;
            } else if (yawDistance > 19.0F) {
                accel += 0.0078F + Math.abs(waveB) * 0.0034F + randomTiny * 0.8F;
            } else {
                accel += 0.0018F + Math.abs(waveA) * 0.0012F + randomTiny * 0.35F;
            }
            if (attackReady) {
                accel += 0.0027F + yawFactor * 0.0038F;
            }
            if (elytra) {
                accel *= 1.27F;
            }
            slopAccelerationProgress += accel * (crosshairInside ? 0.92F : 1.47F) * elytraSpeed;
            float threshold = elytra ? 0.215F : (crosshairInside ? 0.112F : 0.195F);
            if (slopAccelerationProgress >= threshold) {
                slopRotating = true;
            }
        } else {
            float decel = attackReady ? 0.0106F : 0.0138F;
            decel += crosshairInside ? 0.0046F : 0.0022F;
            slopAccelerationProgress -= decel * (waveA > 0.12F ? 1.08F : 0.82F);
            float minProgress = crosshairInside ? -0.026F : -0.042F;
            if (slopAccelerationProgress <= minProgress) {
                slopRotating = false;
            }
        }

        if (System.currentTimeMillis() - slopLastNoiseUpdate > getSlopNoiseUpdateDelay(crosshairInside, elytra, elytraSpeed)) {
            float yawVelocity = (0.008F + yawFactor * (crosshairInside ? 0.014F : (elytra ? 0.145F : 0.105F)))
                    * (float) ThreadLocalRandom.current().nextDouble(0.52, 0.92);
            float pitchVelocity = (0.003F + pitchFactor * (crosshairInside ? 0.006F : (elytra ? 0.038F : 0.027F)))
                    * (float) ThreadLocalRandom.current().nextDouble(0.5, 0.86);
            slopYawVelocity = yawSign * yawVelocity * (ThreadLocalRandom.current().nextBoolean() ? 1.0F : (elytra ? 0.72F : 0.58F));
            slopPitchVelocity = Math.signum(targetPitch - basePitch) * pitchVelocity * (ThreadLocalRandom.current().nextBoolean() ? 1.0F : (elytra ? 0.68F : 0.55F));
            slopSpeedScale = crosshairInside ? 0.88F : (float) ThreadLocalRandom.current().nextDouble(elytra ? 1.04 : 0.96, elytra ? 1.18 : 1.09);
            slopLastNoiseUpdate = System.currentTimeMillis();
        } else {
            slopYawVelocity *= crosshairInside ? 0.24F : (elytra ? 0.56F : 0.61F);
            slopPitchVelocity *= crosshairInside ? 0.22F : (elytra ? 0.48F : 0.52F);
            slopSpeedScale += (1.0F - slopSpeedScale) * 0.24F;
        }

        float smoothYawFactor = crosshairInside ? 0.34F : (elytra ? 0.72F * elytraSpeed : 0.54F);
        float smoothPitchFactor = crosshairInside ? 0.27F : (elytra ? 0.52F * elytraSpeed : 0.38F);
        slopSmoothedYaw += MathHelper.wrapDegrees(targetYaw - slopSmoothedYaw) * Math.min(smoothYawFactor, 1.0F);
        slopSmoothedPitch += (targetPitch - slopSmoothedPitch) * Math.min(smoothPitchFactor, 1.0F);

        float progress = MathHelper.clamp(slopAccelerationProgress, 0.0F, elytra ? Math.min(0.78F * elytraSpeed, 1.0F) : 0.58F);
        if (!crosshairInside && yawFactor > 0.52F) {
            progress = Math.min(progress + (elytra ? 0.064F * elytraSpeed : 0.046F), elytra ? Math.min(0.86F * elytraSpeed, 1.0F) : 0.66F);
        }
        if (attackReady) {
            float readyBoost = crosshairInside ? 0.075F : 0.16F;
            if (elytra) {
                readyBoost *= elytraSpeed;
            }
            progress = Math.min(progress + readyBoost, elytra ? Math.min(0.92F * elytraSpeed, 1.0F) : 0.72F);
        }
        progress = Math.min(progress * slopSpeedScale, elytra ? Math.min(0.95F * elytraSpeed, 1.0F) : 0.74F);

        float yawWave = waveA * (crosshairInside ? 0.018F : (elytra ? 0.115F : 0.095F))
                + waveB * (crosshairInside ? 0.012F : (elytra ? 0.078F : 0.064F))
                + waveC * (crosshairInside ? 0.008F : (elytra ? 0.04F : 0.034F));
        float pitchWave = waveB * (crosshairInside ? 0.008F : (elytra ? 0.034F : 0.028F))
                + waveA * (crosshairInside ? 0.006F : (elytra ? 0.026F : 0.021F))
                + waveC * (crosshairInside ? 0.004F : (elytra ? 0.018F : 0.014F));
        float yawBias = yawSign * yawFactor * (crosshairInside ? 0.014F : (elytra ? 0.17F + wavePositive * 0.07F : 0.14F + wavePositive * 0.09F));
        float snapDistance = crosshairInside ? (elytra ? 2.9F : 1.65F) : (elytra ? 5.1F : 2.65F);
        float wantedYaw = slopSmoothedYaw + slopYawVelocity + yawWave + yawBias;
        float wantedPitch = slopSmoothedPitch + slopPitchVelocity + pitchWave;
        if (yawDistance < snapDistance) {
            wantedYaw = targetYaw + slopYawVelocity * 0.16F + yawWave * 0.31F;
            wantedPitch = targetPitch + slopPitchVelocity * 0.14F + pitchWave * 0.28F;
        }

        float deltaYaw = MathHelper.wrapDegrees(wantedYaw - baseYaw);
        float deltaPitch = wantedPitch - basePitch;
        float maxYaw = elytra ? 120.0F * elytraSpeed : (attackReady ? 82.0F : 58.0F) + yawFactor * 34.0F;
        float maxPitch = elytra ? 48.0F * elytraSpeed : (attackReady ? 32.0F : 23.0F) + pitchFactor * 12.0F;
        if (crosshairInside) {
            maxYaw *= 0.9F;
            maxPitch *= 0.84F;
        }
        deltaYaw = MathHelper.clamp(deltaYaw, -maxYaw, maxYaw);
        deltaPitch = MathHelper.clamp(deltaPitch, -maxPitch, maxPitch);

        float yawProgress = progress * (Math.abs(deltaYaw) > (crosshairInside ? 2.0F : 8.4F) ? 1.0F : 0.72F);
        float pitchProgress = progress * (attackReady ? 0.8F : 0.66F);
        if (elytra) {
            yawProgress = Math.min(yawProgress * elytraSpeed, 1.0F);
            pitchProgress = Math.min(pitchProgress * elytraSpeed, 1.0F);
        }
        if (!crosshairInside && yawFactor > 0.68F) {
            yawProgress = Math.min(yawProgress + 0.075F, elytra ? 0.92F : 0.74F);
        }
        if (yawDistance < snapDistance) {
            yawProgress *= 0.82F;
            pitchProgress *= 0.78F;
        }

        float outYaw = baseYaw + deltaYaw * yawProgress;
        float outPitch = basePitch + deltaPitch * pitchProgress * 0.88F;
        float gcd = getSlopGcd();
        if (gcd > 0.0F) {
            outYaw = baseYaw + Math.round((outYaw - baseYaw) / gcd) * gcd;
            outPitch = basePitch + Math.round((outPitch - basePitch) / gcd) * gcd;
        }
        outPitch = MathHelper.clamp(outPitch, -89.0F, 89.0F);

        Rotation output = new Rotation(outYaw, outPitch);
        RotationComponent.update(output, 360.0F, 360.0F, 360.0F, 360.0F, 0, 1, false);
        lastYaw = output.getYaw();
        lastPitch = output.getPitch();
    }

    private Vec3d getSlopAimPoint(LivingEntity target) {
        Vec3d point = createSlopWorldAimPoint(target);
        if (mc.player != null && mc.player.isGliding() && target.isGliding() && ElytraTarget.getInstance().shouldPredict(target)) {
            Vec3d predicted = ElytraTarget.getInstance().predict(target);
            point = point.add(predicted.subtract(target.getBoundingBox().getCenter()));
        }
        return point;
    }

    private Vec3d createSlopWorldAimPoint(Entity target) {
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double centerX = box.minX + width / 2.0;
        double centerZ = box.minZ + depth / 2.0;
        boolean gliding = target instanceof LivingEntity living && living.isGliding();
        long now = System.currentTimeMillis();
        if (slopLastInfinityUpdate == 0L) {
            slopLastInfinityUpdate = now;
        }
        if (now >= slopNextInfinitySpeedUpdate) {
            slopInfinityTargetSpeed = ThreadLocalRandom.current().nextDouble(gliding ? 0.13 : 0.075, gliding ? 0.26 : 0.18);
            slopNextInfinitySpeedUpdate = now + ThreadLocalRandom.current().nextLong(gliding ? 90L : 130L, gliding ? 230L : 340L);
        }

        double elapsedTicks = Math.min(4.0, (double) (now - slopLastInfinityUpdate) / 50.0);
        slopLastInfinityUpdate = now;
        slopInfinitySpeed += (slopInfinityTargetSpeed - slopInfinitySpeed) * 0.08;
        double speedWave = 1.0
                + Math.sin(slopInfinityPhase * 0.7 + (double) target.getId() * 0.13) * 0.32
                + Math.cos(slopInfinityPhase * 1.9) * 0.16;
        slopInfinityPhase += slopInfinitySpeed * MathHelper.clamp(speedWave, 0.48, 1.58) * elapsedTicks;

        double routeX = Math.sin(slopInfinityPhase) * 0.44;
        double routeY = Math.sin(slopInfinityPhase * 2.0) * (gliding ? 0.28 : 0.31);
        double routeZ = Math.cos(slopInfinityPhase) * Math.sin(slopInfinityPhase) * 0.26;

        double tremorX = Math.sin(slopInfinityPhase * 5.2 + (double) target.getId()) * (gliding ? 0.025 : 0.018);
        double tremorY = Math.cos(slopInfinityPhase * 4.6 + (double) target.getId() * 0.4) * (gliding ? 0.02 : 0.016);
        double tremorZ = Math.cos(slopInfinityPhase * 4.9 + (double) target.getId() * 0.7) * (gliding ? 0.025 : 0.018);

        slopAimOffsetX = MathHelper.clamp(routeX + tremorX, -0.46, 0.46);
        slopAimOffsetY = MathHelper.clamp(routeY + tremorY, gliding ? -0.44 : -0.36, gliding ? 0.34 : 0.36);
        slopAimOffsetZ = MathHelper.clamp(routeZ + tremorZ, -0.46, 0.46);

        double baseHeight = gliding ? 0.62 : 0.62;
        double x = centerX + slopAimOffsetX * width;
        double y = box.minY + height * MathHelper.clamp(baseHeight + slopAimOffsetY, 0.24, 0.92);
        double z = centerZ + slopAimOffsetZ * depth;
        Vec3d point = new Vec3d(
                MathHelper.clamp(x, box.minX + width * 0.08, box.maxX - width * 0.08),
                MathHelper.clamp(y, box.minY + height * 0.12, box.maxY - height * 0.04),
                MathHelper.clamp(z, box.minZ + depth * 0.08, box.maxZ - depth * 0.08)
        );
        return target instanceof LivingEntity living
                ? resolveMultipoint(living, point, mc.player != null && mc.player.isGliding() ? 50.0 : distance.getValue() + preRotation.getValue())
                : point;
    }

    private float getSlopElytraSpeedMultiplier(boolean elytra, LivingEntity target) {
        if (!elytra || target == null || !target.isGliding() || !slopElytraAcceleration.getValue()) {
            return 1.0F;
        }
        return slopAccelerationMultiplier.getValue();
    }

    private boolean isSlopCrosshairInsideTarget(LivingEntity target, double x, double y, double z) {
        if (mc.player == null || mc.world == null || target == null) {
            return false;
        }

        boolean elytraRotation = mc.player.isGliding() && target.isGliding();
        double range = elytraRotation ? 50.0 : distance.getValue() + preRotation.getValue();
        Vec3d start = mc.player.getCameraPosVec(1.0F);
        Vec3d end = start.add(mc.player.getRotationVec(1.0F).multiply(range));
        Box box = target.getBoundingBox().expand(x, y, z);
        if (elytraRotation && ElytraTarget.getInstance().shouldPredict(target)) {
            Vec3d predicted = ElytraTarget.getInstance().predict(target);
            box = box.offset(predicted.subtract(box.getCenter()));
        }
        return box.raycast(start, end).isPresent();
    }

    private long getSlopNoiseUpdateDelay(boolean crosshairInside, boolean elytra, float speed) {
        long delay = crosshairInside ? 185L : (elytra ? 74L : 128L);
        if (!elytra || speed <= 1.0F) {
            return delay;
        }
        return Math.max(25L, (long) ((float) delay / speed));
    }

    private void resetSlopRotationState() {
        slopAccelerating = false;
        slopRotating = false;
        slopTarget = null;
        if (mc.player != null) {
            if (mc.options.getPerspective() == Perspective.THIRD_PERSON_FRONT) {
                slopSmoothedYaw = mc.gameRenderer.getCamera().getYaw() - 180.0F;
                slopSmoothedPitch = -mc.gameRenderer.getCamera().getPitch();
            } else {
                slopSmoothedYaw = mc.gameRenderer.getCamera().getYaw();
                slopSmoothedPitch = mc.gameRenderer.getCamera().getPitch();
            }
        } else {
            slopSmoothedYaw = lastYaw;
            slopSmoothedPitch = lastPitch;
        }
        slopYawVelocity = 0.0F;
        slopPitchVelocity = 0.0F;
        slopSpeedScale = 1.0F;
        slopAccelerationProgress = 0.0F;
        slopLastNoiseUpdate = 0L;
        slopAimOffsetX = 0.0;
        slopAimOffsetY = 0.0;
        slopAimOffsetZ = 0.0;
        slopTargetOffsetX = 0.0;
        slopTargetOffsetY = 0.0;
        slopTargetOffsetZ = 0.0;
        slopAimSmooth = 0.08;
        slopNextAimPointUpdate = 0L;
        slopNextAimShakeUpdate = 0L;
        slopAimShakeX = 0.0;
        slopAimShakeY = 0.0;
        slopAimShakeZ = 0.0;
        slopInfinityPhase = Math.random() * Math.PI * 2.0;
        slopInfinitySpeed = 0.12;
        slopInfinityTargetSpeed = 0.12;
        slopLastInfinityUpdate = 0L;
        slopNextInfinitySpeedUpdate = 0L;
    }

    private float getSlopGcd() {
        if (mc.options == null) {
            return 0.0F;
        }
        float factor = (float) (mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2);
        return factor * factor * factor * 8.0F * 0.15F;
    }

    @Compile
    private float applyGCD(float deltaRotation) {
        float sensitivity = (float) (mc.options.getMouseSensitivity().getValue() * 0.6f + 0.2f);
        float multiplier = sensitivity * sensitivity * sensitivity * 8.0f * 0.15f;
        return (Math.round(deltaRotation / multiplier) * multiplier);
    }

    @Compile
    private void updateAssistRotation(LivingEntity target) {
        if (target == null) return;

        boolean elytraDuel = mc.player.isGliding();

        if (!elytraDuel && System.currentTimeMillis() - lastPhysicalMoveTime > 100) {
            return;
        } else if (System.currentTimeMillis() - lastPhysicalMoveTime < 100) {
            this.lastYaw = mc.player.getYaw();
            this.lastPitch = mc.player.getPitch();
        }

        Vec3d point = resolveMultipoint(target, BestPoint.getPoint(target), 6);

        if (elytraDuel && ElytraTarget.getInstance().shouldPredict(target)) {
            point = ElytraTarget.getInstance().predict(target);
        }

        Vec3d eyePos = mc.player.getEyePos();
        double deltaX = point.x - eyePos.x;
        double deltaY = point.y - eyePos.y;
        double deltaZ = point.z - eyePos.z;
        double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(deltaY, distance)));

        float radius = (float) assistRadius.getValue();
        var box = target.getBoundingBox();
        boolean isAimed = RaytraceUtil.rayTrace(mc.player.getRotationVector(), 6, box.expand(radius, radius, radius));
        float speed;
        if (isAimed) {
            speed = (float) assistSpeedAimed.getValue()* 0.25f;
        } else if (mc.player.isGliding()) {
            speed = ElytraTarget.getInstance().getAssistElytraSpeed() * 4;
        } else if (mc.player.isOnGround()) {
            speed = (float) assistSpeedGround.getValue() * 0.25f;
        } else {
            speed = (float) assistSpeedAir.getValue() * 0.25f;
        }

        float cooldownMultiplier = (mc.player.getAttackCooldownProgress(0.5f) > 0.85f) ? 1.2f : 0.4f;
        speed *= cooldownMultiplier;

        if (!RaytraceUtil.rayTrace(mc.player.getRotationVector(), 6, box.expand(radius + 0.1f, radius + 0.1f, radius + 0.1f))) {
            speedAcceleration += 0.0005f * cooldownMultiplier;
        } else if (speedAcceleration >= -0.01f) {
            speedAcceleration -= 0.0004f;
        }

        float smooth = Math.max(speedAcceleration, 0);
        speed += smooth + (float) ((Math.random() - 0.5) * 0.02);

        float yawDelta = MathHelper.wrapDegrees(targetYaw - lastYaw);
        float pitchDelta = targetPitch - lastPitch;

        float clampedYawDelta = MathHelper.clamp(yawDelta, -speed, speed);
        float clampedPitchDelta = MathHelper.clamp(pitchDelta, -speed, speed);

        float newYaw = lastYaw + clampedYawDelta;
        float newPitch = MathHelper.clamp(lastPitch + clampedPitchDelta, -89.9F, 89.9F);

        float gcd = GCDFixer.getGCDValue();
        if (gcd > 0.0F) {
            newYaw = lastYaw + (float) Math.round((newYaw - lastYaw) / gcd) * gcd;
            newPitch = lastPitch + (float) Math.round((newPitch - lastPitch) / gcd) * gcd;
        }

        var smoothRot = new Rotation(newYaw, newPitch);
        RotationComponent.update(smoothRot, 360, 360, 360, 360, 0, 1, clientLook.getValue());

        this.lastYaw = smoothRot.getYaw();
        this.lastPitch = smoothRot.getPitch();
    }

    @Override
    public void onEvent() {
        tpsTracker.load();
        EventListener gameLoop = GameLoopEvent.getInstance().subscribe(new Listener<>(this::onGameUpdate));
        EventListener sprint = SprintEvent.getInstance().subscribe(new Listener<SprintEvent.SprintEventData>(this::onChangeSprint));
        EventListener move = MovementInputEvent.getInstance().subscribe(new Listener<MovementInputEvent.MovementInputEventData>(this::onMoveInput));
        EventListener tick = TickEvent.getInstance().subscribe(new Listener<TickEvent>(this::onUpdate));
        this.addEvents(gameLoop, sprint, move, tick);
    }

    @Override
    public void onEnable() {
        target = null;
        lastSyncedAttackTime = 0L;
        lastTargetHoldTime = 0L;
        razvorotikTicks = 0;
        resetSlothRotationState();
        resetTestRotationState();
        resetTest2RotationState();
        resetSlopRotationState();
        resetBobaRotationState();
        polarCooldownTimer.reset();
        if (mc.player != null) {
            lastYaw = mc.player.getYaw();
            lastPitch = mc.player.getPitch();
        }
        super.onEnable();
    }

    public LivingEntity getTarget() {
        return target;
    }

    public float getAttackDistance() {
        return distance.getValue();
    }

    public float getPreDistance() {
        return preRotation.getValue();
    }

    public boolean isFocusedMoveCorrection() {
        return isEnabled() && target != null && moveFix.is("Focused");
    }

    public boolean isFreeMoveCorrection() {
        return isEnabled() && target != null && moveFix.is("Free");
    }

    public static KillAura getInstance() {
        return instance;
    }

    @Override
    public void onDisable() {
        pauseNoRotDatasetRecording();
        target = null;
        lastSyncedAttackTime = 0L;
        lastTargetHoldTime = 0L;
        ticksToAttack = 0;
        speedAcceleration = 0;
        razvorotikTicks = 0;
        resetSlothRotationState();
        resetTestRotationState();
        resetTest2RotationState();
        resetSlopRotationState();
        resetBobaRotationState();
        ElytraTarget.getInstance().resetState();
        matrixTime.set(0);
        super.onDisable();
    }
}
