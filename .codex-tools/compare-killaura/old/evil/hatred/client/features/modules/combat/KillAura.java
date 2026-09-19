/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  evil.hatred.api.event.EventListener
 *  evil.hatred.api.event.Listener
 *  evil.hatred.api.event.events.client.GameLoopEvent
 *  evil.hatred.api.event.events.client.TickEvent
 *  evil.hatred.api.event.events.player.move.SprintEvent
 *  evil.hatred.api.event.events.player.move.SprintEvent$SprintEventData
 *  evil.hatred.api.event.events.player.other.MovementInputEvent
 *  evil.hatred.api.event.events.player.other.MovementInputEvent$MovementInputEventData
 *  evil.hatred.api.module.Category
 *  evil.hatred.api.module.Module
 *  evil.hatred.api.module.ModuleRegister
 *  evil.hatred.api.module.setting.BooleanSetting
 *  evil.hatred.api.module.setting.ModeSetting
 *  evil.hatred.api.module.setting.MultiBooleanSetting
 *  evil.hatred.api.module.setting.Setting
 *  evil.hatred.api.module.setting.SliderSetting
 *  evil.hatred.api.utils.combat.BestPoint
 *  evil.hatred.api.utils.combat.CombatTargetUtil
 *  evil.hatred.api.utils.math.StopWatch
 *  evil.hatred.api.utils.player.DirectionalInput
 *  evil.hatred.api.utils.player.InventoryUtil
 *  evil.hatred.api.utils.player.combat.IdealHitUtils
 *  evil.hatred.api.utils.player.combat.RaytraceUtil
 *  evil.hatred.api.utils.player.simulate.SimulatedPlayer
 *  evil.hatred.api.utils.rotation.FreeLookComponent
 *  evil.hatred.api.utils.rotation.GCDFixer
 *  evil.hatred.api.utils.rotation.MathAngle
 *  evil.hatred.api.utils.rotation.RotationComponent
 *  evil.hatred.api.utils.rotation.RotationUtil
 *  evil.hatred.api.utils.rotation.Turns
 *  evil.hatred.api.utils.rotation.manager.Rotation
 *  evil.hatred.client.features.modules.combat.KillAura$TargetCandidate
 *  evil.hatred.client.features.modules.movement.ElytraTargetTest
 *  evil.hatred.client.features.modules.render.SwingAnimations
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.client.option.Perspective
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.attribute.EntityAttributes
 *  net.minecraft.entity.decoration.ArmorStandEntity
 *  net.minecraft.entity.effect.StatusEffects
 *  net.minecraft.entity.mob.AmbientEntity
 *  net.minecraft.entity.mob.HostileEntity
 *  net.minecraft.entity.passive.FishEntity
 *  net.minecraft.entity.passive.PassiveEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket
 *  net.minecraft.registry.tag.FluidTags
 *  net.minecraft.util.Hand
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.util.math.Vec2f
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  ru.metaculture.sdk.Compile
 */
package evil.hatred.client.features.modules.combat;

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
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.combat.BestPoint;
import evil.hatred.api.utils.combat.CombatTargetUtil;
import evil.hatred.api.utils.math.StopWatch;
import evil.hatred.api.utils.player.DirectionalInput;
import evil.hatred.api.utils.player.InventoryUtil;
import evil.hatred.api.utils.player.combat.IdealHitUtils;
import evil.hatred.api.utils.player.combat.RaytraceUtil;
import evil.hatred.api.utils.player.simulate.SimulatedPlayer;
import evil.hatred.api.utils.rotation.FreeLookComponent;
import evil.hatred.api.utils.rotation.GCDFixer;
import evil.hatred.api.utils.rotation.MathAngle;
import evil.hatred.api.utils.rotation.RotationComponent;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.Turns;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.client.features.modules.combat.KillAura;
import evil.hatred.client.features.modules.movement.ElytraTargetTest;
import evil.hatred.client.features.modules.render.SwingAnimations;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.Perspective;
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
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import ru.metaculture.sdk.Compile;

@ModuleRegister(name="Aura", category=Category.COMBAT)
public class KillAura
extends Module {
    public final ModeSetting rotation = new ModeSetting("Rotation").value("Vanilla").values(new String[]{"Vanilla", "Polar", "Up", "MVG/CraftCube", "Assist", "LonyGrief", "CraftCube2", "Smooth", "Sloth"});
    public final ModeSetting priority = new ModeSetting("Priority").value("Distance").values(new String[]{"Health", "Distance", "All"});
    private final SliderSetting targetHoldTime = new SliderSetting("Target Hold").value(Float.valueOf(800.0f)).range(0.0f, 3000.0f).step(50.0f);
    private final MultiBooleanSetting targets = new MultiBooleanSetting("Targets").value(new BooleanSetting[]{new BooleanSetting("Players").value(Boolean.valueOf(true)), new BooleanSetting("Naked").value(Boolean.valueOf(true)), new BooleanSetting("Monsters").value(Boolean.valueOf(true)), new BooleanSetting("Animals").value(Boolean.valueOf(true))});
    public final SliderSetting distance = new SliderSetting("Distance").value(Float.valueOf(3.0f)).range(2.0f, 6.0f).step(0.1f);
    private final SliderSetting preRotation = new SliderSetting("Pre Distance").value(Float.valueOf(1.5f)).range(0.0f, 3.0f).step(0.1f);
    public final BooleanSetting raycastCheck = new BooleanSetting("Raycast Check").value(Boolean.valueOf(true));
    public final BooleanSetting raytrace = new BooleanSetting("Raytrace").value(Boolean.valueOf(true));
    public final BooleanSetting smartAim = new BooleanSetting("Smart Aim").value(Boolean.valueOf(true));
    public final SliderSetting assistRadius = new SliderSetting("Assist Radius").value(Float.valueOf(0.0f)).range(-0.5f, 1.0f).step(0.01f).setVisible(() -> this.rotation.is("Assist"));
    public final SliderSetting assistSpeedAimed = new SliderSetting("Assist Speed Aimed").value(Float.valueOf(0.25f)).range(0.0f, 5.0f).step(0.01f).setVisible(() -> this.rotation.is("Assist"));
    public final SliderSetting assistSpeedGround = new SliderSetting("Assist Speed Ground").value(Float.valueOf(2.0f)).range(0.0f, 5.0f).step(0.01f).setVisible(() -> this.rotation.is("Assist"));
    public final SliderSetting assistSpeedAir = new SliderSetting("Assist Speed Air").value(Float.valueOf(2.0f)).range(0.0f, 5.0f).step(0.01f).setVisible(() -> this.rotation.is("Assist"));
    private final BooleanSetting slopElytraAcceleration = new BooleanSetting("Slop Elytra Accel").value(Boolean.valueOf(false));
    private final SliderSetting slopAccelerationMultiplier = new SliderSetting("Slop Accel Multiplier").value(Float.valueOf(1.5f)).range(1.0f, 5.0f).step(0.1f);
    public final ModeSetting moveFix = new ModeSetting("Move Fix").value("Focused").values(new String[]{"Focused", "Free"});
    public final BooleanSetting onlyCrits = new BooleanSetting("Only Crits").value(Boolean.valueOf(true));
    private final BooleanSetting attackDebug = new BooleanSetting("Attack Debug").value(Boolean.valueOf(false));
    private final BooleanSetting shieldBreak = new BooleanSetting("Shield Break").value(Boolean.valueOf(true));
    private final BooleanSetting legitShieldBreak = new BooleanSetting("Legit Shield Break").value(Boolean.valueOf(true)).setVisible(() -> ((BooleanSetting)this.shieldBreak).getValue());
    public final BooleanSetting clientLook = new BooleanSetting("Client Look").value(Boolean.valueOf(true));
    private static final KillAura instance = new KillAura();
    private float RANDOM_STRENGTH = 0.75f;
    private static StopWatch stopWatch = new StopWatch();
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
    private LivingEntity slothTrackedTarget;
    private float slothCurrentYaw;
    private float slothCurrentPitch;
    private float slothVelocityYaw;
    private float slothVelocityPitch;
    private double slothAimPointX;
    private double slothAimPointY;
    private double slothAimPointZ;
    private float slothNoiseAngle;
    private final float slothNoiseAmplitude = 1.8f;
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
    private float polarTick;
    private float polarLastAttackPitch;
    private final StopWatch polarCooldownTimer = new StopWatch();
    private long polarLastLookUpTime;
    private long polarNextLookUpDelay = ThreadLocalRandom.current().nextLong(90000L, 180000L);
    private boolean polarLookingUp;
    private long polarLookUpStartTime;
    private int polarLookUpDuration;
    private int fastRandomSeed = (int)System.nanoTime();
    private int polarCachedAimTargetId = -1;
    private long polarCachedAimTime;
    private Vec3d polarCachedAimPoint;
    private final SecureRandom pizdecRandom = new SecureRandom();
    private final AtomicLong pizdecTime = new AtomicLong(0L);
    private LivingEntity testRotationTarget;
    private float testCurYaw = Float.NaN;
    private float testCurPitch = Float.NaN;
    private float testVelYaw;
    private float testVelPitch;
    private float testLastSentYaw = Float.NaN;
    private float testLastSentPitch = Float.NaN;
    private double testSwayTime = Math.random() * 100.0;
    private double testPitchSwayTime = Math.random() * 100.0;
    private boolean slopAccelerating;
    private boolean slopRotating;
    private LivingEntity slopTarget;
    private float slopSmoothedYaw;
    private float slopSmoothedPitch;
    private float slopYawVelocity;
    private float slopPitchVelocity;
    private float slopSpeedScale = 1.0f;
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

    public KillAura() {
        this.addSettings(new Setting[]{this.rotation, this.priority, this.targetHoldTime, this.targets, this.distance, this.preRotation, this.raycastCheck, this.raytrace, this.smartAim, this.assistRadius, this.assistSpeedAimed, this.assistSpeedGround, this.assistSpeedAir, this.moveFix, this.onlyCrits, this.attackDebug, this.shieldBreak, this.legitShieldBreak, this.clientLook});
        this.rotation.onAction(this::normalizeRemovedRotationModes);
    }

    @Compile
    private void onGameUpdate(GameLoopEvent event) {
        if (KillAura.mc.player == null) {
            return;
        }
        if (ElytraTargetTest.getInstance().updateResolverRotation(((Boolean)this.clientLook.getValue()).booleanValue())) {
            this.lastYaw = KillAura.mc.player.getYaw();
            this.lastPitch = KillAura.mc.player.getPitch();
            return;
        }
        this.normalizeRemovedRotationModes();
        if (this.target == null) {
            if (this.rotation.is("Sloth")) {
                this.updatePizdecRotation(null);
            }
            return;
        }
        switch ((String)this.rotation.getValue()) {
            case "Vanilla": {
                this.updateVanillaRotation(this.target);
                break;
            }
            case "Polar": {
                this.updatePolarRotation(this.target, this.shouldPolarPreHitSnap(), false);
                break;
            }
            case "Up": {
                this.updateUpRotation(this.target);
                break;
            }
            case "MVG/CraftCube": {
                this.updateMvgCraftCubeRotation(this.target);
                break;
            }
            case "Assist": {
                this.updateAssistRotation(this.target);
                break;
            }
            case "LonyGrief": {
                this.updateLonyGriefRotation(this.target);
                break;
            }
            case "CraftCube2": {
                this.updateCraftCube2Rotation(this.target);
                break;
            }
            case "Smooth": {
                this.updateSmoothRotation(this.target);
                break;
            }
            case "Sloth": {
                this.updatePizdecRotation(this.target);
            }
        }
    }

    private void onChangeSprint(SprintEvent.SprintEventData e) {
        if (this.canStopSprinting()) {
            e.setSprint(false);
        }
    }

    private void onMoveInput(MovementInputEvent.MovementInputEventData event) {
        if (KillAura.mc.player == null) {
            return;
        }
        if (this.moveFix.is("Free")) {
            return;
        }
        if (!this.moveFix.is("Focused")) {
            return;
        }
        if (this.target == null) {
            return;
        }
        DirectionalInput input = event.getDirectionalInput();
        if (!input.isMoving()) {
            return;
        }
        if (KillAura.mc.player.isGliding()) {
            this.setDirectionalInput(input, 1.0f, 0.0f);
            return;
        }
        float yaw = MathHelper.wrapDegrees((float)KillAura.mc.player.getYaw());
        double dx = this.target.getX() - KillAura.mc.player.getX();
        double dz = this.target.getZ() - KillAura.mc.player.getZ();
        double targetAngle = MathHelper.wrapDegrees((double)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        float bestForward = 0.0f;
        float bestStrafe = 0.0f;
        float smallestDiff = Float.MAX_VALUE;
        for (float f = -1.0f; f <= 1.0f; f += 1.0f) {
            for (float s = -1.0f; s <= 1.0f; s += 1.0f) {
                double predictedAngle;
                float diff;
                if (f == 0.0f && s == 0.0f || !((diff = Math.abs(MathHelper.wrapDegrees((float)((float)(targetAngle - (predictedAngle = MathHelper.wrapDegrees((double)Math.toDegrees(RotationComponent.direction((float)yaw, (float)f, (float)s))))))))) < smallestDiff)) continue;
                smallestDiff = diff;
                bestForward = f;
                bestStrafe = s;
            }
        }
        this.setDirectionalInput(input, bestForward, bestStrafe);
    }

    private void setDirectionalInput(DirectionalInput input, float forward, float strafe) {
        input.setForwards(forward > 0.0f);
        input.setBackwards(forward < 0.0f);
        input.setLeft(strafe > 0.0f);
        input.setRight(strafe < 0.0f);
    }

    private boolean isSlothOrbitInput(DirectionalInput input, LivingEntity target) {
        if (KillAura.mc.player == null || target == null) {
            return false;
        }
        if (!input.isLeft() && !input.isRight()) {
            return false;
        }
        double maxOrbitDistance = ((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue() + 0.75f;
        if ((double)KillAura.mc.player.distanceTo((Entity)target) > maxOrbitDistance) {
            return false;
        }
        Vec3d toTarget = new Vec3d(target.getX() - KillAura.mc.player.getX(), 0.0, target.getZ() - KillAura.mc.player.getZ());
        if (toTarget.lengthSquared() < 1.0E-4) {
            return false;
        }
        double targetAngle = MathHelper.wrapDegrees((double)(Math.toDegrees(Math.atan2(toTarget.z, toTarget.x)) - 90.0));
        float yawDiff = Math.abs(MathHelper.wrapDegrees((float)((float)(targetAngle - (double)KillAura.mc.player.getYaw()))));
        return yawDiff > 25.0f;
    }

    private void onUpdate(TickEvent ignored) {
        if (KillAura.mc.player == null || KillAura.mc.world == null) {
            return;
        }
        if (this.ticksToAttack > 0) {
            --this.ticksToAttack;
        }
        if (this.razvorotikTicks > 0) {
            --this.razvorotikTicks;
        }
        this.updateTarget();
        if (this.target != null) {
            lastTarget = this.target;
            ElytraTargetTest.getInstance().updateSlowdownState(this.target, this.ticksToAttack);
            if (this.rotation.is("Polar")) {
                this.updatePolarNightAttack();
                return;
            }
            if (this.canStopSprinting()) {
                KillAura.mc.player.setSprinting(false);
            }
            if (this.rotation.is("Sloth") && !this.canPizdecHitCurrentTarget()) {
                return;
            }
            if (this.breakShieldAndAttack()) {
                this.ticksToAttack = IdealHitUtils.getInstance().shouldUseTargetHurtCooldown() ? 1 : 10;
                return;
            }
            if (this.canAttack()) {
                ElytraTargetTest.getInstance().startResolver();
                this.logAttackDebug("normal");
                KillAura.mc.interactionManager.attackEntity((PlayerEntity)KillAura.mc.player, (Entity)this.target);
                SwingAnimations.getInstance().markAuraHit();
                KillAura.mc.player.swingHand(Hand.MAIN_HAND);
                this.resetTargetHoldTimer();
                this.ticksToAttack = IdealHitUtils.getInstance().shouldUseTargetHurtCooldown() ? 1 : 10;
            }
        } else {
            ElytraTargetTest.getInstance().resetState();
            this.speedAcceleration = 0.0f;
            this.razvorotikTicks = 0;
            this.resetPolarRotationState();
            this.resetTestRotationState();
            this.resetSlopRotationState();
        }
    }

    private boolean breakShieldAndAttack() {
        PlayerEntity playerTarget;
        LivingEntity livingEntity;
        if (!(((Boolean)this.shieldBreak.getValue()).booleanValue() && (livingEntity = this.target) instanceof PlayerEntity && (playerTarget = (PlayerEntity)livingEntity).isBlocking())) {
            return false;
        }
        if (KillAura.mc.player == null || KillAura.mc.interactionManager == null || mc.getNetworkHandler() == null) {
            return false;
        }
        if (!this.isTargetWithinAttackDistance((Entity)this.target)) {
            return false;
        }
        int hotbarSlot = InventoryUtil.findAxeInInventory((boolean)true);
        int inventorySlot = InventoryUtil.findAxeInInventory((boolean)false);
        int previousSlot = KillAura.mc.player.getInventory().selectedSlot;
        if (hotbarSlot != -1) {
            this.swapToShieldBreakSlot(hotbarSlot);
            this.attackCurrentTarget();
            this.restoreShieldBreakSlot(previousSlot);
            return true;
        }
        if (inventorySlot != -1) {
            int swapSlot = InventoryUtil.findBestSlotInHotBar();
            if (swapSlot == -1) {
                return false;
            }
            InventoryUtil.swapSlots((int)inventorySlot, (int)swapSlot);
            this.swapToShieldBreakSlot(swapSlot);
            this.attackCurrentTarget();
            this.restoreShieldBreakSlot(previousSlot);
            InventoryUtil.swapSlots((int)inventorySlot, (int)swapSlot);
            return true;
        }
        return false;
    }

    private void swapToShieldBreakSlot(int slot) {
        if (((Boolean)this.legitShieldBreak.getValue()).booleanValue()) {
            KillAura.mc.player.getInventory().selectedSlot = slot;
        } else {
            mc.getNetworkHandler().sendPacket((Packet)new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    private void restoreShieldBreakSlot(int previousSlot) {
        if (((Boolean)this.legitShieldBreak.getValue()).booleanValue()) {
            KillAura.mc.player.getInventory().selectedSlot = previousSlot;
        } else {
            mc.getNetworkHandler().sendPacket((Packet)new UpdateSelectedSlotC2SPacket(previousSlot));
        }
    }

    private void attackCurrentTarget() {
        this.logAttackDebug("shield");
        KillAura.mc.interactionManager.attackEntity((PlayerEntity)KillAura.mc.player, (Entity)this.target);
        SwingAnimations.getInstance().markAuraHit();
        KillAura.mc.player.swingHand(Hand.MAIN_HAND);
        this.resetTargetHoldTimer();
    }

    private void resetTargetHoldTimer() {
        this.lastTargetHoldTime = System.currentTimeMillis();
    }

    private void logAttackDebug(String source) {
        if (!((Boolean)this.attackDebug.getValue()).booleanValue() || KillAura.mc.player == null || this.target == null) {
            return;
        }
        boolean vanillaCritical = this.isVanillaCriticalLikely();
        boolean idealCritical = IdealHitUtils.getInstance().canCritical();
        float trackedFall = IdealHitUtils.getInstance().getTrackedFallDistance();
        this.print(String.format(Locale.ROOT, "Aura hit[%s] target=%s onlyCrits=%s vanillaCrit=%s idealCrit=%s critUnavailable=%s onGround=%s jumping=%s sprinting=%s fall=%.4f trackedFall=%.4f velY=%.5f hurt=%d ticks=%d cooldown=%.3f", source, this.target.getName().getString(), this.onlyCrits.getValue(), vanillaCritical, idealCritical, IdealHitUtils.getInstance().isCriticalUnavailableForAttack(), KillAura.mc.player.isOnGround(), KillAura.mc.options.jumpKey.isPressed(), KillAura.mc.player.isSprinting(), Float.valueOf(KillAura.mc.player.fallDistance), Float.valueOf(trackedFall), KillAura.mc.player.getVelocity().y, this.target.hurtTime, this.ticksToAttack, Float.valueOf(KillAura.mc.player.getAttackCooldownProgress(0.5f))));
    }

    private boolean isVanillaCriticalLikely() {
        return KillAura.mc.player.fallDistance > 0.0f && !KillAura.mc.player.isOnGround() && !KillAura.mc.player.isClimbing() && !KillAura.mc.player.isTouchingWater() && !KillAura.mc.player.isInLava() && !KillAura.mc.player.hasStatusEffect(StatusEffects.BLINDNESS) && !KillAura.mc.player.hasVehicle() && !KillAura.mc.player.isSprinting();
    }

    private boolean isValidEntity(Entity entity) {
        PlayerEntity p;
        if (!entity.isAlive()) {
            return false;
        }
        ClientPlayerEntity player = KillAura.mc.player;
        if (entity instanceof ClientPlayerEntity) {
            return false;
        }
        if (entity instanceof ArmorStandEntity) {
            return false;
        }
        if (entity instanceof PlayerEntity && (p = (PlayerEntity)entity).getArmor() != 0 && !this.targets.isEnabled("Players")) {
            return false;
        }
        if (entity instanceof PlayerEntity && (p = (PlayerEntity)entity).getArmor() == 0 && !this.targets.isEnabled("Naked")) {
            return false;
        }
        if ((entity instanceof HostileEntity || entity instanceof AmbientEntity) && !this.targets.isEnabled("Monsters")) {
            return false;
        }
        if ((entity instanceof PassiveEntity || entity instanceof FishEntity) && !this.targets.isEnabled("Animals")) {
            return false;
        }
        if (entity instanceof PlayerEntity && CombatTargetUtil.isFriend((Entity)(p = (PlayerEntity)entity))) {
            return false;
        }
        double d = this.distanceToBox(player.getEyePos(), entity.getBoundingBox());
        float f = player.isGliding() ? 50.0f : ((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue();
        return !(d > (double)f);
    }

    public boolean canAttack() {
        boolean targetHurtCooldown;
        if (this.target == null) {
            return false;
        }
        ClientPlayerEntity player = KillAura.mc.player;
        if (player == null || !this.isTargetWithinAttackDistance((Entity)this.target)) {
            return false;
        }
        ElytraTargetTest elytraTarget = ElytraTargetTest.getInstance();
        elytraTarget.updateTurnaroundState(this.target);
        if (elytraTarget.shouldHitAfterOvertake(this.target)) {
            Vec3d predict = elytraTarget.predict(this.target);
            double distToPredict = player.getEyePos().distanceTo(predict);
            if (distToPredict > (double)elytraTarget.getOvertakeDistance()) {
                return false;
            }
        }
        if (targetHurtCooldown = IdealHitUtils.getInstance().shouldUseTargetHurtCooldown()) {
            if (this.ticksToAttack > 0) {
                return false;
            }
            if (!IdealHitUtils.getInstance().isTargetReadyForNextHit(this.target)) {
                return false;
            }
        } else {
            if (!IdealHitUtils.getInstance().cooldownIsReached(false)) {
                return false;
            }
            if (this.ticksToAttack > 0) {
                return false;
            }
        }
        if (this.target.isGliding()) {
            float targetYaw;
            float yawDiff;
            if (elytraTarget.isTurnaroundActive() && (yawDiff = Math.abs(MathHelper.wrapDegrees((float)(this.lastYaw - (targetYaw = new Rotation(RotationUtil.calculate((Vec3d)this.target.getBoundingBox().getCenter())).getYaw()))))) > 5.0f) {
                return false;
            }
        } else {
            if (((Boolean)this.raycastCheck.getValue()).booleanValue() && !this.canReachTargetBox((Entity)this.target, ((Float)this.distance.getValue()).floatValue())) {
                return false;
            }
            if (((Boolean)this.raytrace.getValue()).booleanValue() && !this.isCrosshairInTargetBox((Entity)this.target, ((Float)this.distance.getValue()).floatValue())) {
                return false;
            }
        }
        return IdealHitUtils.getInstance().canCritical();
    }

    private boolean isTargetWithinAttackDistance(Entity entity) {
        if (KillAura.mc.player == null || entity == null) {
            return false;
        }
        double attackDistance = ((Float)this.distance.getValue()).floatValue();
        return (double)KillAura.mc.player.distanceTo(entity) <= attackDistance && this.distanceToBox(KillAura.mc.player.getEyePos(), entity.getBoundingBox()) <= attackDistance;
    }

    private boolean canReachTargetBox(Entity entity, double range) {
        Vec3d eyePos = KillAura.mc.player.getEyePos();
        Box box = entity.getBoundingBox().expand((double)entity.getTargetingMargin());
        Vec3d closestPoint = this.closestPointOnBox(eyePos, box);
        if (RaytraceUtil.rayTrace((Vec3d)this.getAuraRotationVector(), (double)range, (Box)box)) {
            return true;
        }
        if (eyePos.distanceTo(closestPoint) > range) {
            return false;
        }
        BlockHitResult blockHit = KillAura.mc.world.raycast(new RaycastContext(eyePos, closestPoint, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)KillAura.mc.player));
        return blockHit.getType() == HitResult.Type.MISS || eyePos.squaredDistanceTo(blockHit.getPos()) >= eyePos.squaredDistanceTo(closestPoint) - 1.0E-4;
    }

    private boolean isCrosshairInTargetBox(Entity entity, double range) {
        if (KillAura.mc.player == null || entity == null) {
            return false;
        }
        Box box = entity.getBoundingBox().expand((double)entity.getTargetingMargin());
        return RaytraceUtil.rayTrace((Vec3d)this.getAuraRotationVector(), (double)range, (Box)box);
    }

    private Vec3d getAuraRotationVector() {
        float yaw = Float.isFinite(this.lastYaw) ? this.lastYaw : Rotation.cameraYaw();
        float pitch = Float.isFinite(this.lastPitch) ? this.lastPitch : Rotation.cameraPitch();
        return new Rotation(yaw, pitch).toVector();
    }

    private double distanceToBox(Vec3d point, Box box) {
        return point.distanceTo(this.closestPointOnBox(point, box));
    }

    private Vec3d closestPointOnBox(Vec3d point, Box box) {
        return new Vec3d(MathHelper.clamp((double)point.x, (double)box.minX, (double)box.maxX), MathHelper.clamp((double)point.y, (double)box.minY, (double)box.maxY), MathHelper.clamp((double)point.z, (double)box.minZ, (double)box.maxZ));
    }

    @Compile
    private boolean shouldPolarPreHitSnap() {
        return this.shouldPolarPrepareSnap();
    }

    @Compile
    private boolean shouldPolarPrepareSnap() {
        if (this.target == null || KillAura.mc.player == null || KillAura.mc.world == null) {
            return false;
        }
        if (this.getStrictDistance((Entity)this.target) >= (double)this.getPolarAttackDistance()) {
            return false;
        }
        long remainingCooldown = this.getPolarNightCooldown() - this.polarCooldownTimer.getTime();
        if (remainingCooldown <= 0L) {
            return true;
        }
        int remainingTicks = (int)Math.ceil((double)remainingCooldown / 50.0);
        if (remainingTicks > 12) {
            return false;
        }
        return remainingTicks <= this.getPolarSnapPrepareTicks(this.target);
    }

    @Compile
    private int getPolarSnapPrepareTicks(LivingEntity target) {
        Vec3d directionVec = this.getPolarBestVectorOnEntityBox(target.getBoundingBox()).subtract(KillAura.mc.player.getEyePos());
        float targetYaw = (float)Math.toDegrees(Math.atan2(-directionVec.x, directionVec.z));
        float targetPitch = (float)MathHelper.clamp((double)(-Math.toDegrees(Math.atan2(directionVec.y, Math.hypot(directionVec.x, directionVec.z)))), (double)-90.0, (double)90.0);
        float yawDelta = Math.abs(MathHelper.wrapDegrees((float)(targetYaw - KillAura.mc.player.getYaw())));
        float pitchDelta = Math.abs(targetPitch - KillAura.mc.player.getPitch());
        int yawTicks = (int)Math.ceil(yawDelta / 95.0f);
        int pitchTicks = (int)Math.ceil(pitchDelta / 7.0f);
        return MathHelper.clamp((int)(Math.max(yawTicks, pitchTicks) + 2), (int)6, (int)12);
    }

    @Compile
    private void updatePolarNightAttack() {
        if (this.target == null || KillAura.mc.player == null || KillAura.mc.world == null) {
            return;
        }
        if (this.polarResetSprintTick()) {
            KillAura.mc.player.setSprinting(false);
            KillAura.mc.options.sprintKey.setPressed(false);
        }
        float polarAttackDistance = this.getPolarAttackDistance();
        double strictDistance = this.getStrictDistance((Entity)this.target);
        if (strictDistance >= (double)polarAttackDistance) {
            return;
        }
        long remainingCooldown = this.getPolarNightCooldown() - this.polarCooldownTimer.getTime();
        if (!this.polarCooldownTimer.finished((double)this.getPolarNightCooldown())) {
            return;
        }
        boolean critical = IdealHitUtils.getInstance().canCritical();
        if (!critical) {
            return;
        }
        boolean ray = this.polarAnyEntityOnRay();
        if (!ray) {
            return;
        }
        KillAura.mc.player.setSprinting(false);
        KillAura.mc.options.sprintKey.setPressed(false);
        this.logAttackDebug("polar");
        KillAura.mc.interactionManager.attackEntity((PlayerEntity)KillAura.mc.player, (Entity)this.target);
        SwingAnimations.getInstance().markAuraHit();
        KillAura.mc.player.swingHand(Hand.MAIN_HAND);
        this.resetTargetHoldTimer();
        this.polarCooldownTimer.reset();
    }

    @Compile
    private boolean shouldPolarNightAttack(boolean rayCast, long cooldownOffset) {
        if (this.target == null || KillAura.mc.player == null || KillAura.mc.world == null) {
            return false;
        }
        float polarAttackDistance = this.getPolarAttackDistance();
        if (this.getStrictDistance((Entity)this.target) >= (double)polarAttackDistance) {
            return false;
        }
        if (!this.polarCooldownTimer.finished((double)(this.getPolarNightCooldown() + cooldownOffset))) {
            return false;
        }
        if (!IdealHitUtils.getInstance().canCritical()) {
            return false;
        }
        return !rayCast || this.polarAnyEntityOnRay();
    }

    @Compile
    private boolean polarAnyEntityOnRay() {
        if (this.target == null || KillAura.mc.player == null) {
            return false;
        }
        return RaytraceUtil.rayTrace((Vec3d)this.getVectorForRotation(KillAura.mc.player.getPitch(), KillAura.mc.player.getYaw()), (double)this.getPolarAttackDistance(), (Box)this.target.getBoundingBox());
    }

    @Compile
    private float getPolarAttackDistance() {
        return Math.min(((Float)this.distance.getValue()).floatValue(), 2.95f);
    }

    @Compile
    private Vec3d getVectorForRotation(float pitch, float yaw) {
        float yawRadians = -yaw * ((float)Math.PI / 180) - (float)Math.PI;
        float pitchRadians = -pitch * ((float)Math.PI / 180);
        float cosYaw = (float)Math.cos(yawRadians);
        float sinYaw = (float)Math.sin(yawRadians);
        float cosPitch = -((float)Math.cos(pitchRadians));
        float sinPitch = (float)Math.sin(pitchRadians);
        return new Vec3d((double)(sinYaw * cosPitch), (double)sinPitch, (double)(cosYaw * cosPitch));
    }

    @Compile
    private long getPolarNightCooldown() {
        if (KillAura.mc.player == null) {
            return 500L;
        }
        double attackSpeed = KillAura.mc.player.getAttributeValue(EntityAttributes.ATTACK_SPEED);
        long msCooldown = (long)(1.0 / attackSpeed * 1000.0 * 0.8);
        return msCooldown + 40L;
    }

    @Compile
    private boolean polarResetSprintTick() {
        return this.target != null && this.shouldPolarNightAttack(false, -60L) && !KillAura.mc.player.isOnGround() && !KillAura.mc.player.isSubmergedIn(FluidTags.WATER) && KillAura.mc.player.getVelocity().y <= 0.16477328182606651;
    }

    public boolean canStopSprinting() {
        if (this.target == null) {
            return false;
        }
        if (!IdealHitUtils.getInstance().cooldownIsReached(true)) {
            return false;
        }
        if (this.ticksToAttack > 1) {
            return false;
        }
        return SimulatedPlayer.simulateLocalPlayer((int)1).fallDistance != 0.0f;
    }

    private void updateTarget() {
        boolean currentTargetValid;
        Vec3d eyePos = KillAura.mc.player.getEyePos();
        ArrayList<TargetCandidate> candidates = new ArrayList<TargetCandidate>();
        for (Entity entity : KillAura.mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity)) continue;
            LivingEntity livingEntity = (LivingEntity)entity;
            if (!this.isValidEntity(entity)) continue;
            candidates.add(new TargetCandidate(livingEntity, (double)livingEntity.getHealth(), this.distanceToBox(eyePos, livingEntity.getBoundingBox())));
        }
        if (candidates.isEmpty()) {
            this.target = null;
            this.lastTargetHoldTime = 0L;
            return;
        }
        long now = System.currentTimeMillis();
        boolean bl = currentTargetValid = this.target != null && candidates.stream().anyMatch(candidate -> candidate.entity() == this.target);
        if (this.target != null && !currentTargetValid) {
            this.lastTargetHoldTime = 0L;
        }
        if (currentTargetValid && now - this.lastTargetHoldTime < ((Float)this.targetHoldTime.getValue()).longValue()) {
            return;
        }
        Comparator<TargetCandidate> comparator = switch ((String)this.priority.getValue()) {
            case "Health" -> Comparator.comparingDouble(TargetCandidate::health).thenComparingDouble(TargetCandidate::distance);
            case "Distance" -> Comparator.comparingDouble(TargetCandidate::distance).thenComparingDouble(TargetCandidate::health);
            case "All" -> this.createCombinedPriorityComparator(candidates);
            default -> Comparator.comparingDouble(TargetCandidate::distance).thenComparingDouble(TargetCandidate::health);
        };
        LivingEntity nextTarget = candidates.stream().min(comparator).map(TargetCandidate::entity).orElse(null);
        if (this.target != nextTarget) {
            this.lastTargetHoldTime = now;
        }
        this.target = nextTarget;
    }

    private Comparator<TargetCandidate> createCombinedPriorityComparator(List<TargetCandidate> candidates) {
        double minHealth = candidates.stream().mapToDouble(TargetCandidate::health).min().orElse(0.0);
        double maxHealth = candidates.stream().mapToDouble(TargetCandidate::health).max().orElse(minHealth);
        double minDistance = candidates.stream().mapToDouble(TargetCandidate::distance).min().orElse(0.0);
        double maxDistance = candidates.stream().mapToDouble(TargetCandidate::distance).max().orElse(minDistance);
        return Comparator.comparingDouble(candidate -> this.normalize(candidate.health(), minHealth, maxHealth) + this.normalize(candidate.distance(), minDistance, maxDistance)).thenComparingDouble(TargetCandidate::distance).thenComparingDouble(TargetCandidate::health);
    }

    private double normalize(double value, double min, double max) {
        double range = max - min;
        return range <= 1.0E-6 ? 0.0 : (value - min) / range;
    }

    @Compile
    private void updateVanillaRotation(LivingEntity target) {
        if (target == null) {
            return;
        }
        Vec3d targetPoint = this.resolveMultipoint(target, BestPoint.getNearestPoint((Entity)target), ((Float)this.distance.getValue()).floatValue());
        Rotation rotation = new Rotation(RotationUtil.calculate((Vec3d)targetPoint));
        RotationComponent.update((Rotation)rotation, (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
    }

    @Compile
    private void updatePolarRotation(LivingEntity target, boolean isAttack, boolean check) {
        float pitchJitter;
        float baseYaw;
        if (target == null || KillAura.mc.player == null || KillAura.mc.world == null) {
            return;
        }
        long currentTime = System.currentTimeMillis();
        if (!this.polarLookingUp && currentTime - this.polarLastLookUpTime >= this.polarNextLookUpDelay) {
            this.polarLookingUp = true;
            this.polarLookUpStartTime = currentTime;
            this.polarLookUpDuration = this.fastRandomInt(270, 390);
            this.polarLastLookUpTime = currentTime;
            this.polarNextLookUpDelay = this.fastRandomLong(10500L, 13200L);
        }
        boolean fastspeed = false;
        if (this.polarLookingUp && currentTime - this.polarLookUpStartTime >= (long)this.polarLookUpDuration) {
            this.polarLookingUp = false;
        }
        if (currentTime - this.polarLookUpStartTime >= (long)this.polarLookUpDuration + 60L) {
            fastspeed = true;
        }
        double strictDistance = this.getStrictDistance((Entity)target);
        boolean attackSnap = isAttack && strictDistance < (double)((Float)this.distance.getValue()).floatValue() && !check;
        boolean exactHitSnap = attackSnap && this.polarCooldownTimer.finished((double)this.getPolarNightCooldown());
        Vec3d aimPoint = this.getPolarAimPoint(target, currentTime);
        Vec3d directionVec = aimPoint.subtract(KillAura.mc.player.getEyePos());
        boolean playerGliding = KillAura.mc.player.isGliding();
        float targetYaw = (float)Math.toDegrees(Math.atan2(-directionVec.x, directionVec.z));
        float f = baseYaw = playerGliding ? targetYaw : FreeLookComponent.getFreeYaw();
        if (attackSnap) {
            this.polarTick = this.randomValue(6.0f, 7.0f);
        }
        float yawChangeSpeed = this.randomValue(22.0f, 29.0f);
        float randomAttackShift = 0.0f;
        float waveA = (float)Math.cos((double)currentTime / 40.0);
        float waveB = (float)Math.sin((double)currentTime / 70.0);
        if (this.polarTick > 0.0f) {
            yawChangeSpeed = this.randomValue(90.0f, 120.0f);
            baseYaw = targetYaw;
            randomAttackShift = (waveA + waveB) * this.randomLerp(1.0f, 2.0f);
            this.polarTick -= 1.0f;
        }
        float basePitch = (float)MathHelper.clamp((double)(-Math.toDegrees(Math.atan2(directionVec.y, Math.hypot(directionVec.x, directionVec.z)))), (double)-90.0, (double)90.0);
        float yawJitter = exactHitSnap ? 0.0f : waveA * this.randomLerp(11.0f, 14.0f) + randomAttackShift;
        float f2 = pitchJitter = exactHitSnap ? 0.0f : waveB * this.randomLerp(4.0f, 7.0f) + randomAttackShift;
        if (attackSnap) {
            this.polarLastAttackPitch = basePitch;
        }
        float finalPitch = !playerGliding && this.polarLookingUp ? -this.randomValue(85.0f, 90.0f) : basePitch;
        Rotation newRotation = new Rotation(baseYaw + yawJitter, finalPitch + pitchJitter);
        RotationComponent.update((Rotation)newRotation, (float)(playerGliding ? 360.0f : (attackSnap ? 120.0f : yawChangeSpeed)), (float)(playerGliding ? 360.0f : (attackSnap ? 90.0f : (this.polarLookingUp ? this.randomLerp(120.0f, 170.0f) : (fastspeed ? this.randomLerp(120.0f, 170.0f) : this.randomLerp(6.0f, 8.0f))))), (float)25.0f, (float)25.0f, (int)0, (int)15, (boolean)false);
        this.lastYaw = newRotation.getYaw();
        this.lastPitch = newRotation.getPitch();
    }

    @Compile
    private Vec3d getPolarAimPoint(LivingEntity target) {
        return this.getPolarAimPoint(target, System.currentTimeMillis());
    }

    @Compile
    private Vec3d getPolarAimPoint(LivingEntity target, long currentTime) {
        Vec3d aimPoint;
        int targetId = target.getId();
        if (this.polarCachedAimPoint != null && this.polarCachedAimTargetId == targetId && currentTime - this.polarCachedAimTime <= 45L) {
            return this.polarCachedAimPoint;
        }
        if (ElytraTargetTest.getInstance().shouldPredictIgnoringTurnaround(target)) {
            Vec3d predicted = ElytraTargetTest.getInstance().predict(target);
            double boxHeight = target.getBoundingBox().maxY - target.getBoundingBox().minY;
            aimPoint = new Vec3d(predicted.x, predicted.y + boxHeight * 0.5, predicted.z);
        } else {
            aimPoint = this.getPolarBestVectorOnEntityBox(target.getBoundingBox());
        }
        this.polarCachedAimTargetId = targetId;
        this.polarCachedAimTime = currentTime;
        this.polarCachedAimPoint = aimPoint;
        return aimPoint;
    }

    @Compile
    private double getStrictDistance(Entity entity) {
        Vec3d eyePos = KillAura.mc.player.getEyePos();
        return this.getClosestVec(eyePos, entity.getBoundingBox()).subtract(eyePos).length();
    }

    @Compile
    private Vec3d getClosestVec(Vec3d vec, Box box) {
        return new Vec3d(MathHelper.clamp((double)vec.x, (double)box.minX, (double)box.maxX), MathHelper.clamp((double)vec.y, (double)box.minY, (double)box.maxY), MathHelper.clamp((double)vec.z, (double)box.minZ, (double)box.maxZ));
    }

    @Compile
    private double calculateFovFromCamera(LivingEntity target) {
        Vec3d eyePos = KillAura.mc.player.getCameraPosVec(mc.getRenderTickCounter().getTickDelta(false));
        Vec3d vec = this.getPolarClosestTargetPoint((Entity)target).subtract(eyePos);
        float rawYaw = MathHelper.wrapDegrees((float)((float)(Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0)));
        float rawPitch = (float)(-Math.toDegrees(Math.atan2(vec.y, Math.sqrt(vec.x * vec.x + vec.z * vec.z))));
        float yawDelta = MathHelper.wrapDegrees((float)(rawYaw - KillAura.mc.player.getYaw()));
        float pitchDelta = rawPitch - KillAura.mc.player.getPitch();
        return Math.sqrt(yawDelta * yawDelta + pitchDelta * pitchDelta);
    }

    @Compile
    private Vec3d getPolarClosestTargetPoint(Entity entity) {
        float tickDelta = mc.getRenderTickCounter().getTickDelta(false);
        return this.getClosestTargetPoint(KillAura.mc.player.getCameraPosVec(tickDelta), entity, Math.min(entity.getWidth(), entity.getHeight()) / 4.0f);
    }

    @Compile
    private Vec3d getClosestTargetPoint(Vec3d vec, Entity entity, float point) {
        Box box = entity.getBoundingBox().expand((double)(-point));
        Vec3d closestPoint = this.getClosestVec(vec, box);
        return closestPoint == null ? entity.getBoundingBox().getCenter() : closestPoint;
    }

    @Compile
    private Vec3d getPolarBestVectorOnEntityBox(Box aabb) {
        if (aabb == null) {
            return KillAura.mc.player.getEyePos();
        }
        double[] whh = new double[]{aabb.maxX - aabb.minX, aabb.maxY - aabb.minY, (aabb.maxY - aabb.minY) / (double)1.1f};
        double[] xyz = new double[]{aabb.minX + whh[0] / 2.0, aabb.minY, aabb.minZ + whh[0] / 2.0};
        double[] diffs = new double[]{KillAura.mc.player.getY() - xyz[1], this.getDistanceXZ(xyz[0], xyz[2])};
        double ddtn = this.clamp(this.quartOut((diffs[1] - whh[0] / 2.0) / (5.0 + whh[0] / 2.0)), 0.1, 0.95);
        double pca = this.clamp(ddtn * ddtn, 0.0, 1.0);
        double pitchPointHeight = this.clamp(whh[2] / 2.0 * pca + whh[2] / 2.0 * this.clamp(diffs[0] + pca, 0.0, 1.0), 0.0, whh[2]);
        Vec3d defaultVec = new Vec3d(xyz[0], xyz[1] + pitchPointHeight, xyz[2]);
        if (whh[1] <= 1.0) {
            return defaultVec;
        }
        float factorDown = 1.0f - (float)Math.max(Math.min((diffs[1] - 2.0) / 3.0, 1.0), 0.0);
        Vec3d toSortVec = new Vec3d(KillAura.mc.player.getX(), KillAura.mc.player.getY() + (double)0.6f + this.lerp(pitchPointHeight, pitchPointHeight / 2.5, (double)factorDown), KillAura.mc.player.getZ());
        Vec3d visibleVec = this.getNearestPolarVisibleVec(aabb, toSortVec);
        return visibleVec != null ? visibleVec : defaultVec;
    }

    @Compile
    private Vec3d getNearestPolarVisibleVec(Box aabb, Vec3d toSortVec) {
        double offsetXYZ = 0.01f;
        aabb = aabb.offset(-offsetXYZ, -offsetXYZ, -offsetXYZ);
        double width = aabb.maxX - aabb.minX;
        double height = aabb.maxY - aabb.minY;
        double centerX = aabb.minX + width / 2.0;
        double centerY = aabb.minY;
        double centerZ = aabb.minZ + width / 2.0;
        float halfDiagonal = (float)Math.sqrt(width * width * 3.0) / 2.0f;
        Vec3d playerPos = KillAura.mc.player.getPos();
        double centerDistance = playerPos.distanceTo(new Vec3d(centerX, centerY, centerZ));
        double flatCenterDistance = playerPos.distanceTo(new Vec3d(centerX, KillAura.mc.player.getY(), centerZ));
        float factorCount = (float)((1.0 - Math.min(centerDistance / 5.0, 1.0)) * Math.min(flatCenterDistance / (double)0.6f, 1.0));
        int pointsCountXZ = this.lerp(3, 9, factorCount);
        int pointsCountY = this.lerp(4, 10, factorCount);
        Vec3d bestVec = null;
        double bestDistance = Double.MAX_VALUE;
        for (int xsI = 0; xsI < pointsCountXZ; ++xsI) {
            boolean edgeX = xsI == 0 || xsI == pointsCountXZ - 1;
            double xs = this.lerp(aabb.minX, aabb.maxX, (double)xsI / (double)(pointsCountXZ - 1));
            for (int zsI = 0; zsI < pointsCountXZ; ++zsI) {
                boolean edgeZ = zsI == 0 || zsI == pointsCountXZ - 1;
                double zs = this.lerp(aabb.minZ, aabb.maxZ, (double)zsI / (double)(pointsCountXZ - 1));
                for (int ysI = 0; ysI < pointsCountY; ++ysI) {
                    double dist;
                    boolean edgeY;
                    boolean bl = edgeY = ysI == 0 || ysI == pointsCountY - 1;
                    if (!edgeX && !edgeZ && !edgeY) continue;
                    double ys = this.lerp(aabb.minY, aabb.maxY, (double)ysI / (double)(pointsCountY - 1));
                    Vec3d vec = new Vec3d(xs, ys, zs);
                    if (KillAura.mc.player.getPos().distanceTo(vec.add(0.0, (double)(-KillAura.mc.player.getStandingEyeHeight()), 0.0)) < (double)halfDiagonal || !this.localSeen(vec, 0.0f) || !((dist = vec.squaredDistanceTo(toSortVec)) < bestDistance)) continue;
                    bestDistance = dist;
                    bestVec = vec;
                }
            }
        }
        return bestVec;
    }

    @Compile
    private List<Vec3d> entityBoxVec3dsAlternate(Box aabb) {
        ArrayList<Vec3d> vecs = new ArrayList<Vec3d>();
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
        float sqrtWHH0CubeD2 = (float)Math.sqrt(whh[0] * whh[0] + whh[0] * whh[0] + whh[0] * whh[0]) / 2.0f;
        float factorCount = (float)((1.0 - Math.min(KillAura.mc.player.getPos().distanceTo(new Vec3d(xyz[0], xyz[1], xyz[2])) / 5.0, 1.0)) * Math.min(KillAura.mc.player.getPos().distanceTo(new Vec3d(xyz[0], KillAura.mc.player.getY(), xyz[2])) / (double)0.6f, 1.0));
        int pointsCountXZ = this.lerp(minPointsCountXZ, maxPointsCountXZ, factorCount);
        int pointsCountY = this.lerp(minPointsCountY, maxPointsCountY, factorCount);
        float scaleSeenCheck = 0.0f;
        for (int xsI = 0; xsI < pointsCountXZ; ++xsI) {
            boolean edgeX = xsI == 0 || xsI == pointsCountXZ - 1;
            double xs = this.lerp(xyz1[0], xyz2[0], (double)xsI / (double)(pointsCountXZ - 1));
            for (int zsI = 0; zsI < pointsCountXZ; ++zsI) {
                boolean edgeZ = zsI == 0 || zsI == pointsCountXZ - 1;
                double zs = this.lerp(xyz1[2], xyz2[2], (double)zsI / (double)(pointsCountXZ - 1));
                for (int ysI = 0; ysI < pointsCountY; ++ysI) {
                    boolean edgeY = ysI == 0 || ysI == pointsCountY - 1;
                    double ys = this.lerp(xyz1[1], xyz2[1], (double)ysI / (double)(pointsCountY - 1));
                    Vec3d vec = new Vec3d(xs, ys, zs);
                    if (!edgeX && !edgeZ && !edgeY || KillAura.mc.player.getPos().distanceTo(vec.add(0.0, (double)(-KillAura.mc.player.getStandingEyeHeight()), 0.0)) < (double)sqrtWHH0CubeD2 || !this.localSeen(vec, scaleSeenCheck)) continue;
                    vecs.add(vec);
                }
            }
        }
        return vecs;
    }

    @Compile
    private boolean localSeen(Vec3d xyz, float scale) {
        return scale == 0.0f ? this.seenOnce(xyz.x, xyz.y, xyz.z) : this.seenOnce(xyz.x, xyz.y, xyz.z) && this.seenOnce(xyz.x, xyz.y + (double)scale, xyz.z) && this.seenOnce(xyz.x, xyz.y - (double)scale, xyz.z) && this.seenOnce(xyz.x + (double)scale, xyz.y, xyz.z) && this.seenOnce(xyz.x - (double)scale, xyz.y, xyz.z) && this.seenOnce(xyz.x, xyz.y, xyz.z + (double)scale) && this.seenOnce(xyz.x, xyz.y, xyz.z - (double)scale);
    }

    @Compile
    private boolean seenOnce(double x, double y, double z) {
        return KillAura.mc.world != null && KillAura.mc.world.raycast(new RaycastContext(KillAura.mc.player.getEyePos(), new Vec3d(x, y, z), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)KillAura.mc.player)).getType() != HitResult.Type.BLOCK;
    }

    @Compile
    private double getDistanceXZ(double x, double z) {
        double dx = KillAura.mc.player.getX() - x;
        double dz = KillAura.mc.player.getZ() - z;
        return MathHelper.sqrt((float)((float)(dx * dx + dz * dz)));
    }

    @Compile
    private double quartOut(double value) {
        value = this.clamp(value, 0.0, 1.0);
        return 1.0 - Math.pow(1.0 - value, 4.0);
    }

    @Compile
    private float randomValue(float min, float max) {
        return min + this.fastRandomFloat() * (max - min);
    }

    @Compile
    private float randomLerp(float min, float max) {
        return min + this.fastRandomFloat() * (max - min);
    }

    @Compile
    private int fastRandomBits() {
        int x = this.fastRandomSeed;
        x ^= x << 13;
        x ^= x >>> 17;
        x ^= x << 5;
        this.fastRandomSeed = x;
        return x & Integer.MAX_VALUE;
    }

    @Compile
    private float fastRandomFloat() {
        return (float)(this.fastRandomBits() & 0xFFFFFF) / 1.6777216E7f;
    }

    @Compile
    private int fastRandomInt(int min, int max) {
        int range = max - min;
        if (range <= 0) {
            return min;
        }
        return min + this.fastRandomBits() % range;
    }

    @Compile
    private long fastRandomLong(long min, long max) {
        long range = max - min;
        if (range <= 0L) {
            return min;
        }
        return min + (long)(this.fastRandomFloat() * (float)range);
    }

    @Compile
    private void resetPolarRotationState() {
        this.polarCachedAimTargetId = -1;
        this.polarCachedAimTime = 0L;
        this.polarCachedAimPoint = null;
        this.polarLookingUp = false;
        this.polarLookUpStartTime = 0L;
        this.polarTick = 0.0f;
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
        return a + (int)(f * (float)(b - a));
    }

    @Compile
    private void slReset() {
        this.slothTrackedTarget = null;
        this.slothVelocityPitch = 0.0f;
        this.slothVelocityYaw = 0.0f;
        this.slothAimPointZ = 0.0;
        this.slothAimPointY = 0.0;
        this.slothAimPointX = 0.0;
        this.slothNoiseAngle = 0.0f;
        this.slothHitTimer = 0;
        this.slothHitPhase = 0;
        this.slothFirstSeenTime = 0L;
        this.slothReactionComplete = false;
        this.slothReactionMs = 0;
        this.slothOutsidePitch = 0.0f;
        this.slothOutsideYaw = 0.0f;
        this.slothOutsideDuration = 0;
        this.slothJerkCount = 0;
        if (KillAura.mc.player != null) {
            this.slothCurrentYaw = KillAura.mc.player.getYaw();
            this.slothCurrentPitch = KillAura.mc.player.getPitch();
            this.slothLastSentYaw = this.slothCurrentYaw;
            this.slothLastSentPitch = this.slothCurrentPitch;
            this.slothSmoothYaw = this.slothCurrentYaw;
            this.slothSmoothPitch = this.slothCurrentPitch;
        } else {
            this.slothCurrentPitch = 0.0f;
            this.slothCurrentYaw = 0.0f;
            this.slothLastSentPitch = 0.0f;
            this.slothLastSentYaw = 0.0f;
            this.slothSmoothPitch = 0.0f;
            this.slothSmoothYaw = 0.0f;
        }
    }

    @Compile
    private float slCalcGcd() {
        double s = (Double)KillAura.mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
        return (float)(s * s * s * 1.2);
    }

    @Compile
    private void slPickAimPoint(LivingEntity e) {
        Box bb = e.getBoundingBox();
        double w = bb.maxX - bb.minX;
        double h = bb.maxY - bb.minY;
        double d = bb.maxZ - bb.minZ;
        this.slothAimPointX = (Math.random() - 0.5) * w * 0.12;
        this.slothAimPointY = (Math.random() - 0.5) * h * 0.11;
        this.slothAimPointZ = (Math.random() - 0.5) * d * 0.12;
    }

    @Compile
    public void slOnAttack() {
        this.slothHitPhase = 1;
        this.slothHitTimer = 0;
        this.slothPitchBeforeHit = this.slothCurrentPitch;
        this.slothOutsideDuration = ThreadLocalRandom.current().nextInt(4, 8);
        this.slothJerkCount = ThreadLocalRandom.current().nextInt(2, 5);
        if (this.target != null) {
            this.slPickOutsideRotation(this.target);
        } else {
            this.slothOutsideYaw = this.slothLastSentYaw + this.randomLerp(12.0f, 24.0f) * (ThreadLocalRandom.current().nextBoolean() ? 1.0f : -1.0f);
            this.slothOutsidePitch = MathHelper.clamp((float)(this.slothLastSentPitch + this.randomLerp(-10.0f, 10.0f)), (float)-89.0f, (float)89.0f);
        }
    }

    @Compile
    private float slMeasureAngle(LivingEntity e) {
        if (KillAura.mc.player == null) {
            return 0.0f;
        }
        Vec3d eyes = KillAura.mc.player.getEyePos();
        Vec3d mid = e.getBoundingBox().getCenter();
        Vec3d delta = mid.subtract(eyes);
        float needYaw = (float)Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0f;
        float needPitch = (float)(-Math.toDegrees(Math.atan2(delta.y, delta.horizontalLength())));
        float dYaw = Math.abs(MathHelper.wrapDegrees((float)(needYaw - KillAura.mc.player.getYaw())));
        float dPitch = Math.abs(needPitch - KillAura.mc.player.getPitch());
        return dYaw + dPitch;
    }

    @Compile
    private int slComputeReaction(float angle) {
        if (angle > 130.0f) {
            return 0 + (int)(Math.random() * 10.0);
        }
        if (angle > 70.0f) {
            return 0 + (int)(Math.random() * 10.0);
        }
        if (angle > 30.0f) {
            return 0 + (int)(Math.random() * 10.0);
        }
        return 0 + (int)(Math.random() * 5.0);
    }

    @Compile
    private boolean slIsMovingForward() {
        if (KillAura.mc.player == null) {
            return false;
        }
        return KillAura.mc.options.forwardKey.isPressed();
    }

    @Compile
    private boolean slIsOvertakingTarget(LivingEntity target) {
        if (KillAura.mc.player == null || target == null) {
            return false;
        }
        Vec3d playerPos = KillAura.mc.player.getPos();
        Vec3d targetPos = target.getPos();
        Vec3d playerVel = new Vec3d(KillAura.mc.player.getX() - KillAura.mc.player.prevX, KillAura.mc.player.getY() - KillAura.mc.player.prevY, KillAura.mc.player.getZ() - KillAura.mc.player.prevZ);
        Vec3d targetVel = new Vec3d(target.getX() - target.prevX, target.getY() - target.prevY, target.getZ() - target.prevZ);
        Vec3d toTarget = targetPos.subtract(playerPos).normalize();
        double playerSpeedToTarget = playerVel.dotProduct(toTarget);
        double targetSpeedToPlayer = targetVel.dotProduct(toTarget.multiply(-1.0));
        double relativeSpeed = playerSpeedToTarget + targetSpeedToPlayer;
        double distance = Math.sqrt(Math.pow(playerPos.x - targetPos.x, 2.0) + Math.pow(playerPos.z - targetPos.z, 2.0));
        return relativeSpeed > 0.05 && distance < 4.0;
    }

    @Compile
    private float[] slGenerateNoise(float dist) {
        this.slothNoiseAngle += 0.042f + (float)(Math.random() * (double)0.018f);
        float scale = MathHelper.clamp((float)(dist / 4.5f), (float)0.25f, (float)1.0f);
        float amp = 1.8f * scale;
        float n1 = (float)Math.sin((double)this.slothNoiseAngle * 0.87) * 0.38f;
        float n2 = (float)Math.sin((double)this.slothNoiseAngle * 1.43 + 0.75) * 0.28f;
        float n3 = (float)Math.cos((double)this.slothNoiseAngle * 1.18 + 0.35) * 0.32f;
        float n4 = (float)Math.cos((double)this.slothNoiseAngle * 1.76 + 1.42) * 0.23f;
        float yawNoise = (n1 + n2) * amp;
        float pitchNoise = (n3 + n4) * amp * 0.52f;
        return new float[]{yawNoise += ((float)Math.random() - 0.5f) * amp * 0.13f, pitchNoise += ((float)Math.random() - 0.5f) * amp * 0.09f};
    }

    @Compile
    private float slSmoothStep(float x) {
        x = MathHelper.clamp((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    @Compile
    private float slAccelCurve(float x) {
        x = MathHelper.clamp((float)x, (float)0.0f, (float)1.0f);
        return 1.0f - (1.0f - x) * (1.0f - x);
    }

    @Compile
    private float slSpringInterp(float current, float target, float vel, float stiffness, float damping) {
        float diff = target - current;
        float acc = diff * stiffness - vel * damping;
        return vel + acc;
    }

    @Compile
    private float slSmoothLerp(float from, float to, float alpha) {
        alpha = MathHelper.clamp((float)alpha, (float)0.0f, (float)1.0f);
        float delta = MathHelper.wrapDegrees((float)(to - from));
        return from + delta * alpha;
    }

    @Compile
    private Vec3d slGetTargetPosition(LivingEntity target, boolean bothGliding) {
        return ElytraTargetTest.getInstance().predict(target);
    }

    @Compile
    private Rotation slRotationTo(Vec3d point) {
        Vec3d direction = point.subtract(KillAura.mc.player.getEyePos());
        float yaw = (float)MathHelper.wrapDegrees((double)(Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0));
        float pitch = (float)(-Math.toDegrees(Math.atan2(direction.y, direction.horizontalLength())));
        return new Rotation(yaw, MathHelper.clamp((float)pitch, (float)-89.0f, (float)89.0f));
    }

    @Compile
    private Rotation slInsideRotation(LivingEntity target, Vec3d targetCenter) {
        Vec3d aimPos = targetCenter.add(this.slothAimPointX, this.slothAimPointY, this.slothAimPointZ);
        return this.slRotationTo(aimPos);
    }

    @Compile
    private void slPickOutsideRotation(LivingEntity target) {
        if (KillAura.mc.player == null || target == null) {
            return;
        }
        Vec3d center = this.slGetTargetPosition(target, KillAura.mc.player.isGliding() && target.isGliding());
        Rotation base = this.slInsideRotation(target, center);
        Box box = target.getBoundingBox().expand((double)target.getTargetingMargin());
        double range = Math.max((double)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue()), KillAura.mc.player.getEyePos().distanceTo(center) + 0.75);
        for (int i = 0; i < 12; ++i) {
            float pitch;
            float side = ThreadLocalRandom.current().nextBoolean() ? 1.0f : -1.0f;
            float yaw = base.getYaw() + side * this.randomLerp(9.5f, 24.0f) + this.randomLerp(-4.5f, 4.5f);
            if (RaytraceUtil.rayTrace((Vec3d)new Rotation(yaw, pitch = MathHelper.clamp((float)(base.getPitch() + this.randomLerp(-12.0f, 12.0f)), (float)-89.0f, (float)89.0f)).toVector(), (double)range, (Box)box)) continue;
            this.slothOutsideYaw = yaw;
            this.slothOutsidePitch = pitch;
            return;
        }
        float side = ThreadLocalRandom.current().nextBoolean() ? 1.0f : -1.0f;
        this.slothOutsideYaw = base.getYaw() + side * this.randomLerp(18.0f, 30.0f);
        this.slothOutsidePitch = MathHelper.clamp((float)(base.getPitch() + this.randomLerp(-14.0f, 14.0f)), (float)-89.0f, (float)89.0f);
    }

    @Compile
    private Rotation slWideHitboxRotation(LivingEntity target, boolean allowOutside) {
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double expandX = allowOutside && ThreadLocalRandom.current().nextInt(3) == 0 ? width * (double)this.randomLerp(0.18f, 0.42f) : 0.0;
        double expandY = allowOutside && ThreadLocalRandom.current().nextInt(4) == 0 ? height * (double)this.randomLerp(0.08f, 0.22f) : 0.0;
        double expandZ = allowOutside && ThreadLocalRandom.current().nextInt(3) == 0 ? depth * (double)this.randomLerp(0.18f, 0.42f) : 0.0;
        double x = this.randomDouble(box.minX - expandX, box.maxX + expandX);
        double y = this.randomDouble(box.minY + height * 0.12 - expandY, box.maxY - height * 0.06 + expandY);
        double z = this.randomDouble(box.minZ - expandZ, box.maxZ + expandZ);
        if (allowOutside && ThreadLocalRandom.current().nextBoolean()) {
            double d = x = ThreadLocalRandom.current().nextBoolean() ? box.minX - expandX + width * (double)this.randomLerp(0.0f, 0.18f) : box.maxX + expandX - width * (double)this.randomLerp(0.0f, 0.18f);
        }
        if (allowOutside && ThreadLocalRandom.current().nextInt(3) == 0) {
            z = ThreadLocalRandom.current().nextBoolean() ? box.minZ - expandZ + depth * (double)this.randomLerp(0.0f, 0.18f) : box.maxZ + expandZ - depth * (double)this.randomLerp(0.0f, 0.18f);
        }
        return this.slRotationTo(new Vec3d(x, y, z));
    }

    @Compile
    private double randomDouble(double min, double max) {
        return min + ThreadLocalRandom.current().nextDouble() * (max - min);
    }

    @Compile
    private float slSampleProfile(float[] profile) {
        float position = ThreadLocalRandom.current().nextFloat() * (float)(profile.length - 1);
        int index = (int)position;
        if (index >= profile.length - 1) {
            return profile[profile.length - 1];
        }
        float t = position - (float)index;
        return MathHelper.lerp((float)t, (float)profile[index], (float)profile[index + 1]);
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
        pitch = MathHelper.clamp((float)pitch, (float)-89.0f, (float)89.0f);
        if (gcd > 0.0f) {
            yaw -= (yaw - this.slothLastSentYaw) % gcd;
            pitch -= (pitch - this.slothLastSentPitch) % gcd;
        }
        this.slothLastSentYaw = yaw;
        this.slothLastSentPitch = pitch;
        RotationComponent.update((Rotation)new Rotation(yaw, pitch), (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
    }

    @Compile
    private void slApplyReplayRotation(float yaw, float pitch) {
        pitch = MathHelper.clamp((float)pitch, (float)-89.0f, (float)89.0f);
        this.slothLastSentYaw = yaw;
        this.slothLastSentPitch = pitch;
        RotationComponent.update((Rotation)new Rotation(yaw, pitch), (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
    }

    @Compile
    private boolean slIsAimingTargetBox(LivingEntity target) {
        if (KillAura.mc.player == null || target == null) {
            return false;
        }
        double range = Math.max((double)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue()), KillAura.mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter()) + 0.75);
        return RaytraceUtil.rayTrace((Vec3d)new Rotation(this.slothLastSentYaw, this.slothLastSentPitch).toVector(), (double)range, (Box)target.getBoundingBox().expand((double)target.getTargetingMargin()));
    }

    @Compile
    private void updateUpRotation(LivingEntity target) {
        boolean bothGliding;
        if (KillAura.mc.player == null || target == null) {
            return;
        }
        boolean playerFlying = KillAura.mc.player.isGliding();
        boolean targetFlying = target.isGliding();
        boolean bl = bothGliding = playerFlying && targetFlying;
        if (this.slothTrackedTarget != target) {
            this.slothTrackedTarget = target;
            this.slothCurrentYaw = KillAura.mc.player.getYaw();
            this.slothCurrentPitch = KillAura.mc.player.getPitch();
            this.slothLastSentYaw = this.slothCurrentYaw;
            this.slothLastSentPitch = this.slothCurrentPitch;
            this.slothSmoothYaw = this.slothCurrentYaw;
            this.slothSmoothPitch = this.slothCurrentPitch;
            this.slothVelocityPitch = 0.0f;
            this.slothVelocityYaw = 0.0f;
            this.slPickAimPoint(target);
            this.slothHitTimer = 0;
            this.slothHitPhase = 0;
            this.slothNoiseAngle = (float)(Math.random() * Math.PI * 2.0);
            float angleDiff = this.slMeasureAngle(target);
            this.slothReactionMs = this.slComputeReaction(angleDiff);
            this.slothFirstSeenTime = System.currentTimeMillis();
            this.slothReactionComplete = false;
        }
        Vec3d eyePos = KillAura.mc.player.getEyePos();
        Vec3d targetCenter = this.slGetTargetPosition(target, bothGliding);
        float distance = (float)eyePos.distanceTo(targetCenter);
        float gcd = this.slCalcGcd();
        if (!this.slothReactionComplete) {
            long elapsed = System.currentTimeMillis() - this.slothFirstSeenTime;
            if (elapsed < (long)this.slothReactionMs) {
                float jitterY = ((float)Math.random() - 0.5f) * 0.22f;
                float jitterP = ((float)Math.random() - 0.5f) * 0.14f;
                float outY = this.slothLastSentYaw + jitterY;
                float outP = MathHelper.clamp((float)(this.slothLastSentPitch + jitterP), (float)-89.0f, (float)89.0f);
                this.slApplyRotation(outY, outP, gcd);
                return;
            }
            this.slothReactionComplete = true;
        }
        float[] noise = this.slGenerateNoise(distance);
        if (Math.random() < 0.015) {
            this.slPickAimPoint(target);
        }
        Rotation wanted = this.slInsideRotation(target, targetCenter);
        float wantYaw = wanted.getYaw();
        float wantPitch = wanted.getPitch();
        float diffYaw = MathHelper.wrapDegrees((float)(wantYaw - this.slothCurrentYaw));
        float diffPitch = wantPitch - this.slothCurrentPitch;
        float speedMultiplier = 1.0f;
        boolean movingForward = this.slIsMovingForward();
        boolean overtaking = this.slIsOvertakingTarget(target);
        if (movingForward || overtaking) {
            speedMultiplier = 0.5f;
        }
        if (bothGliding) {
            speedMultiplier = 0.42995f;
        }
        float stiffness = (0.03686f + (float)Math.random() * 0.00873f) * speedMultiplier;
        float damping = 0.68f + 0.12f * (1.0f - speedMultiplier);
        float totalDiff = (float)Math.sqrt(diffYaw * diffYaw + diffPitch * diffPitch);
        if (totalDiff > 32.0f) {
            stiffness += 0.018f * speedMultiplier;
        } else if (totalDiff < 4.2f) {
            stiffness *= 0.48f;
        }
        this.slothVelocityYaw = this.slSpringInterp(this.slothCurrentYaw, this.slothCurrentYaw + diffYaw, this.slothVelocityYaw, stiffness += MathHelper.clamp((float)((distance - 1.6f) / 7.5f), (float)0.0f, (float)0.045f) * speedMultiplier, damping);
        this.slothVelocityPitch = this.slSpringInterp(this.slothCurrentPitch, wantPitch, this.slothVelocityPitch, stiffness * 0.87f, damping);
        float maxVelYaw = 7.1659f * speedMultiplier;
        float maxVelPitch = 5.5416f * speedMultiplier;
        this.slothVelocityYaw = MathHelper.clamp((float)this.slothVelocityYaw, (float)(-maxVelYaw), (float)maxVelYaw);
        this.slothVelocityPitch = MathHelper.clamp((float)this.slothVelocityPitch, (float)(-maxVelPitch), (float)maxVelPitch);
        this.slothCurrentYaw += this.slothVelocityYaw;
        this.slothCurrentPitch += this.slothVelocityPitch;
        this.slothCurrentPitch = MathHelper.clamp((float)this.slothCurrentPitch, (float)-89.0f, (float)89.0f);
        float smoothFactor = bothGliding ? 0.35f : 0.85f;
        this.slothSmoothYaw = this.slSmoothLerp(this.slothSmoothYaw, this.slothCurrentYaw, smoothFactor);
        this.slothSmoothPitch = this.slSmoothLerp(this.slothSmoothPitch, this.slothCurrentPitch, smoothFactor * 0.95f);
        float outY = this.slothSmoothYaw + noise[0];
        float outP = this.slothSmoothPitch + noise[1];
        this.slApplyRotation(outY, outP, gcd);
    }

    private void normalizeRemovedRotationModes() {
        if (this.rotation.is("Test") || this.rotation.is("Slop") || this.rotation.is("Sloth2") || this.rotation.is("pizdec")) {
            this.rotation.setValue("Sloth");
        }
    }

    @Compile
    private void updatePizdecRotation(LivingEntity target) {
        float speed;
        if (KillAura.mc.player == null) {
            return;
        }
        Turns currentAngle = new Turns(this.lastYaw, this.lastPitch);
        if (target == null) {
            if (this.pizdecTime.get() == 0L) {
                this.pizdecTime.set(System.currentTimeMillis());
            }
            if (System.currentTimeMillis() - this.pizdecTime.get() < 500L) {
                float pitch = (float)(0.0 * Math.cos((float)System.currentTimeMillis() / 10.0f));
                float yaw = (float)(0.0 * Math.sin((float)System.currentTimeMillis() / 10.0f));
                Turns moveAngle = new Turns(currentAngle.getYaw(), currentAngle.getPitch());
                moveAngle.setYaw(currentAngle.getYaw() + yaw);
                moveAngle.setPitch(MathHelper.clamp((float)(currentAngle.getPitch() + pitch), (float)-90.0f, (float)90.0f));
                RotationComponent.update((Rotation)new Rotation(moveAngle.getYaw(), moveAngle.getPitch()), (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
                this.lastYaw = moveAngle.getYaw();
                this.lastPitch = moveAngle.getPitch();
            }
            return;
        }
        this.pizdecTime.set(0L);
        Vec3d aimPoint = BestPoint.getPoint((Entity)target);
        if (aimPoint == null) {
            aimPoint = target.getBoundingBox().getCenter();
        }
        Turns targetAngle = MathAngle.calculateAngle((Vec3d)aimPoint);
        Turns angleDelta = MathAngle.calculateDelta((Turns)currentAngle, (Turns)targetAngle);
        float yawDelta = angleDelta.getYaw();
        float pitchDelta = angleDelta.getPitch();
        float rotationDifference = (float)Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
        boolean attack = this.pizdecCanAttack(0);
        boolean pa = target != null && MathAngle.rayTrace((float)currentAngle.getYaw(), (float)currentAngle.getPitch(), (float)((Float)this.distance.getValue()).floatValue(), (float)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue()), (Entity)target);
        float pitch = 0.0f;
        if (target != null) {
            pitch = (float)(22.0 * Math.cos((double)System.currentTimeMillis() / 25.0));
        }
        float yaw = 0.0f;
        if (target != null && !attack) {
            yaw = (float)(22.0 * Math.sin((double)System.currentTimeMillis() / 25.0));
        }
        float f = attack ? 67.0f : (speed = this.pizdecCanAttack(0) ? 1.0f : 0.7f);
        if (attack && !pa) {
            speed = 67.0f;
        }
        float lineYaw = Math.abs(yawDelta / rotationDifference) * 180.0f;
        float linePitch = Math.abs(pitchDelta) * 180.0f;
        float moveYaw = MathHelper.clamp((float)yawDelta, (float)(-lineYaw), (float)lineYaw);
        float movePitch = MathHelper.clamp((float)pitchDelta, (float)(-linePitch), (float)linePitch);
        float targetYaw = currentAngle.getYaw() + moveYaw;
        Turns moveAngle = new Turns(currentAngle.getYaw(), currentAngle.getPitch());
        moveAngle.setYaw(MathHelper.lerp((float)MathHelper.clamp((float)this.pizdecRandomLerp(speed, speed), (float)0.0f, (float)1.0f), (float)currentAngle.getYaw(), (float)targetYaw) + yaw);
        float calculatedPitch = MathHelper.lerp((float)MathHelper.clamp((float)this.pizdecRandomLerp(speed, speed), (float)0.0f, (float)1.0f), (float)currentAngle.getPitch(), (float)(currentAngle.getPitch() + movePitch)) + pitch;
        float clampedPitch = MathHelper.clamp((float)calculatedPitch, (float)-90.0f, (float)90.0f);
        moveAngle.setPitch(clampedPitch);
        RotationComponent.update((Rotation)new Rotation(moveAngle.getYaw(), moveAngle.getPitch()), (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
        this.lastYaw = moveAngle.getYaw();
        this.lastPitch = moveAngle.getPitch();
    }

    private boolean pizdecCanAttack(int ticks) {
        return this.target != null && this.canAttack();
    }

    private boolean canPizdecHitCurrentTarget() {
        if (this.target == null || KillAura.mc.player == null) {
            return false;
        }
        return MathAngle.rayTrace((float)this.lastYaw, (float)this.lastPitch, (float)((Float)this.distance.getValue()).floatValue(), (float)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue()), (Entity)this.target);
    }

    private float pizdecRandomLerp(float min, float max) {
        return MathHelper.lerp((float)new SecureRandom().nextFloat(), (float)min, (float)max);
    }

    private void resetPizdecRotationState() {
        this.pizdecTime.set(0L);
    }

    @Compile
    private Vec3d slothInnerAimPoint(LivingEntity target, Vec3d point) {
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double centerX = (box.minX + box.maxX) * 0.5;
        double centerZ = (box.minZ + box.maxZ) * 0.5;
        double halfInnerX = width * 0.18;
        double halfInnerZ = depth * 0.18;
        if (point == null) {
            return new Vec3d(centerX, box.minY + height * 0.62, centerZ);
        }
        return new Vec3d(MathHelper.clamp((double)point.x, (double)(centerX - halfInnerX), (double)(centerX + halfInnerX)), MathHelper.clamp((double)point.y, (double)(box.minY + height * 0.35), (double)(box.minY + height * 0.78)), MathHelper.clamp((double)point.z, (double)(centerZ - halfInnerZ), (double)(centerZ + halfInnerZ)));
    }

    @Compile
    private void updateSmoothRotation(LivingEntity target) {
        Vec3d targetPoint;
        if (target == null) {
            return;
        }
        if (ElytraTargetTest.getInstance().shouldPredictIgnoringTurnaround(target)) {
            Vec3d predicted = ElytraTargetTest.getInstance().predict(target);
            double boxHeight = target.getBoundingBox().maxY - target.getBoundingBox().minY;
            targetPoint = new Vec3d(predicted.x, predicted.y + boxHeight * 0.8, predicted.z);
        } else {
            targetPoint = target.getEyePos();
        }
        Rotation angle = new Rotation(RotationUtil.calculate((Vec3d)targetPoint));
        float targetYaw = angle.getYaw();
        float targetPitch = angle.getPitch();
        float deltaYaw = MathHelper.wrapDegrees((float)(targetYaw - this.lastYaw));
        float deltaPitch = targetPitch - this.lastPitch;
        float speed = 1.0f;
        float newYaw = this.lastYaw + deltaYaw * speed;
        float newPitch = this.lastPitch + deltaPitch * speed;
        float gcd = GCDFixer.getGCDValue();
        newYaw -= (newYaw - this.lastYaw) % gcd;
        newPitch -= (newPitch - this.lastPitch) % gcd;
        newPitch = MathHelper.clamp((float)newPitch, (float)-90.0f, (float)90.0f);
        Rotation smoothRot = new Rotation(newYaw, newPitch);
        RotationComponent.update((Rotation)smoothRot, (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
        this.lastYaw = smoothRot.getYaw();
        this.lastPitch = smoothRot.getPitch();
    }

    @Compile
    private void updateCraftCube2Rotation(LivingEntity target) {
        if (target == null) {
            return;
        }
        Vec3d point = this.resolveMultipoint(target, BestPoint.getPoint2((Entity)target), 6.0);
        if (ElytraTargetTest.getInstance().shouldPredict(target)) {
            point = ElytraTargetTest.getInstance().predict(target);
        }
        boolean isLooking = RaytraceUtil.rayTrace((Vec3d)KillAura.mc.player.getRotationVector(), (double)6.0, (Box)target.getBoundingBox().expand(0.0, -1.0, 0.0));
        Rotation idealRotation = new Rotation(RotationUtil.calculate((Vec3d)point));
        float targetYaw = idealRotation.getYaw();
        float targetPitch = idealRotation.getPitch();
        float randomFactor = (float)Math.random();
        float deltaYaw = MathHelper.wrapDegrees((float)(targetYaw - this.lastYaw));
        float deltaPitch = targetPitch - this.lastPitch;
        float distance = KillAura.mc.player.distanceTo((Entity)target) / 30.0f;
        if (!isLooking && KillAura.mc.player.getAttackCooldownProgress(1.0f) >= 0.7f) {
            distance += 0.02f;
            stopWatch.reset();
        }
        if (!isLooking) {
            distance += 0.005f;
            stopWatch.reset();
        } else {
            distance *= 0.15f + randomFactor * 0.2f;
        }
        float smooth = Math.min(Math.max(distance, 0.0f), 0.12f);
        float newYaw = this.lastYaw + deltaYaw * smooth;
        float newPitch = this.lastPitch + deltaPitch * 0.5f * smooth;
        float gcd = GCDFixer.getGCDValue();
        newYaw -= (newYaw - this.lastYaw) % gcd;
        newPitch -= (newPitch - this.lastPitch) % gcd;
        newPitch = MathHelper.clamp((float)newPitch, (float)-90.0f, (float)90.0f);
        Rotation legitRot = new Rotation(newYaw, newPitch);
        RotationComponent.update((Rotation)legitRot, (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
        this.lastYaw = legitRot.getYaw();
        this.lastPitch = legitRot.getPitch();
    }

    @Compile
    private void updateLonyGriefRotation(LivingEntity target) {
        Vec3d point = ElytraTargetTest.getInstance().shouldPredict(target) ? ElytraTargetTest.getInstance().predict(target) : this.resolveMultipoint(target, BestPoint.getPoint((Entity)target), 6.0);
        Rotation angle = new Rotation(RotationUtil.calculate((Vec3d)point));
        float targetYaw = angle.getYaw();
        float targetPitch = angle.getPitch();
        if (!this.back) {
            float pon = KillAura.mc.player.isGliding() ? 1.35f : 1.0f;
            this.speedAcceleration += Math.abs(MathHelper.wrapDegrees((float)(targetYaw - this.lastYaw))) > 40.0f ? 0.005f / pon : 0.0038f / pon;
            boolean isLooking = RaytraceUtil.rayTrace((Vec3d)KillAura.mc.player.getRotationVector(), (double)6.0, (Box)target.getBoundingBox().expand(-0.2, -0.3, -0.2));
            if (this.speedAcceleration >= 0.16f / pon || isLooking) {
                this.back = true;
            }
        } else {
            if (this.speedAcceleration >= -0.01f) {
                this.speedAcceleration -= Math.abs(MathHelper.wrapDegrees((float)(targetYaw - this.lastYaw))) > 60.0f ? 0.06f : 0.01f;
            }
            if (this.speedAcceleration <= -0.01f) {
                this.back = false;
            }
        }
        float deltaYaw = MathHelper.wrapDegrees((float)(targetYaw - this.lastYaw));
        float deltaPitch = targetPitch - this.lastPitch;
        float smooth = Math.max(this.speedAcceleration, 0.0f);
        float newYaw = this.lastYaw + deltaYaw * Math.min(Math.max(smooth, 0.0f), 1.0f);
        float newPitch = this.lastPitch + deltaPitch * Math.min(Math.max(smooth / 2.0f, 0.0f), 1.0f);
        float gcdValue = GCDFixer.getGCDValue();
        newYaw -= (newYaw - this.lastYaw) % gcdValue;
        newPitch -= (newPitch - this.lastPitch) % gcdValue;
        Rotation smoothRot = new Rotation(newYaw, newPitch);
        RotationComponent.update((Rotation)smoothRot, (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
        this.lastYaw = smoothRot.getYaw();
        this.lastPitch = smoothRot.getPitch();
    }

    @Compile
    private void updateMvgCraftCubeRotation(LivingEntity target) {
        Box box = target.getBoundingBox();
        Vec3d vector = this.resolveMultipoint(target, BestPoint.getMultipoint((Entity)target, (double)6.0), 6.0);
        if (ElytraTargetTest.getInstance().shouldPredict(target)) {
            vector = ElytraTargetTest.getInstance().predict(target);
        }
        Vec2f angle = RotationUtil.calculate((Vec3d)vector);
        float targetYaw = angle.x;
        float targetPitch = angle.y;
        if (!this.back) {
            float diff;
            this.speedAcceleration = this.speedAcceleration >= 1.0f ? 0.0f : (KillAura.mc.player.isGliding() ? (this.speedAcceleration += (diff = Math.abs(MathHelper.wrapDegrees((float)(angle.x - KillAura.mc.player.getYaw())))) > 40.0f ? 0.0025f : 0.005f) : (this.speedAcceleration += 0.005f));
            Vec3d offset = Vec3d.ZERO;
            if (KillAura.mc.player.isGliding() && target instanceof PlayerEntity && ElytraTargetTest.getInstance().shouldPredictIgnoringTurnaround(target)) {
                offset = ElytraTargetTest.getInstance().predict(target);
            }
            if ((double)this.speedAcceleration >= 0.18 || RaytraceUtil.rayTrace((Vec3d)KillAura.mc.player.getRotationVector(), (double)6.0, (Box)box.offset(offset).expand(-0.5, -1.0, -0.5))) {
                this.back = true;
            }
        } else {
            if (this.speedAcceleration >= -0.01f) {
                float diff = Math.abs(MathHelper.wrapDegrees((float)(targetYaw - KillAura.mc.player.getYaw())));
                this.speedAcceleration -= diff > 40.0f ? 0.04f : 0.01f;
            }
            if (this.speedAcceleration <= -0.01f) {
                this.back = false;
            }
        }
        float randomYaw = (float)ThreadLocalRandom.current().nextDouble(-this.RANDOM_STRENGTH, this.RANDOM_STRENGTH);
        float randomPitch = (float)ThreadLocalRandom.current().nextDouble(-this.RANDOM_STRENGTH, this.RANDOM_STRENGTH);
        float smoothVal = Math.min(Math.max(this.speedAcceleration, -1.0f), 1.0f);
        float changeYaw = MathHelper.wrapDegrees((float)((targetYaw += randomYaw) - KillAura.mc.player.getYaw())) * smoothVal;
        float changePitch = ((targetPitch += randomPitch) - KillAura.mc.player.getPitch()) * (smoothVal / 2.0f);
        Rotation smoothRot = new Rotation(KillAura.mc.player.getYaw() + changeYaw, MathHelper.clamp((float)(KillAura.mc.player.getPitch() + changePitch), (float)-90.0f, (float)90.0f));
        RotationComponent.update((Rotation)smoothRot, (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
        this.lastYaw = smoothRot.getYaw();
        this.lastPitch = smoothRot.getPitch();
    }

    @Compile
    private Vec3d resolveMultipoint(LivingEntity target, Vec3d point, double range) {
        if (!((Boolean)this.smartAim.getValue()).booleanValue() || target == null) {
            return point;
        }
        return BestPoint.getNearestVisiblePoint((Entity)target, (Vec3d)point, (double)range);
    }

    @Compile
    private void updateTestRotation(LivingEntity target) {
        if (KillAura.mc.player == null || target == null) {
            return;
        }
        if (this.testRotationTarget != target) {
            this.resetTestRotationState();
            this.testRotationTarget = target;
        }
        this.testSwayTime += 0.048 + Math.random() * 0.01;
        this.testPitchSwayTime += 0.035 + Math.random() * 0.01;
        Vec3d aim = this.resolveMultipoint(target, BestPoint.getPoint((Entity)target), 6.0);
        if (ElytraTargetTest.getInstance().shouldPredict(target)) {
            aim = ElytraTargetTest.getInstance().predict(target);
        }
        Vec2f raw = RotationUtil.calculate((Vec3d)KillAura.mc.player.getEyePos(), (Vec3d)aim);
        float targetYaw = raw.x;
        float targetPitch = raw.y;
        if (Float.isNaN(this.testCurYaw)) {
            this.testCurYaw = targetYaw;
            this.testCurPitch = targetPitch;
            this.testVelYaw = 0.0f;
            this.testVelPitch = 0.0f;
        }
        float deltaYaw = MathHelper.wrapDegrees((float)(targetYaw - this.testCurYaw));
        float deltaPitch = targetPitch - this.testCurPitch;
        float dist = (float)Math.hypot(deltaYaw, deltaPitch);
        float tension = 0.25f + (float)(Math.sin(this.testSwayTime * 0.1) * 0.05);
        float damp = 0.55f + (float)(Math.cos(this.testPitchSwayTime * 0.1) * 0.05);
        float adaptiveStiff = tension * MathHelper.clamp((float)(dist / 20.0f), (float)0.4f, (float)1.8f);
        this.testVelYaw = this.testVelYaw * damp + deltaYaw * adaptiveStiff;
        this.testVelPitch = this.testVelPitch * damp + deltaPitch * adaptiveStiff;
        float maxSpeed = 32.0f + (float)(Math.random() * 5.0);
        this.testVelYaw = MathHelper.clamp((float)this.testVelYaw, (float)(-maxSpeed), (float)maxSpeed);
        this.testVelPitch = MathHelper.clamp((float)this.testVelPitch, (float)(-maxSpeed), (float)maxSpeed);
        this.testCurYaw += this.testVelYaw;
        this.testCurPitch = MathHelper.clamp((float)(this.testCurPitch + this.testVelPitch), (float)-89.9f, (float)89.9f);
        float swayYaw = (float)(Math.sin(this.testSwayTime * 0.65) * 0.09) + (float)(Math.sin(this.testSwayTime * 1.85) * 0.03) + (float)((Math.random() - 0.5) * 0.04);
        float swayPitch = (float)(Math.sin(this.testPitchSwayTime * 0.7) * 0.05) + (float)((Math.random() - 0.5) * 0.03);
        float outYaw = MathHelper.wrapDegrees((float)(this.testCurYaw + swayYaw));
        float outPitch = MathHelper.clamp((float)(this.testCurPitch + swayPitch), (float)-89.9f, (float)89.9f);
        Rotation output = this.applyTestGcd(outYaw, outPitch);
        RotationComponent.update((Rotation)output, (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
        this.lastYaw = output.getYaw();
        this.lastPitch = output.getPitch();
    }

    private Rotation applyTestGcd(float yaw, float pitch) {
        double gcd = this.getTestGcd();
        if (gcd < (double)1.0E-6f) {
            this.testLastSentYaw = yaw;
            this.testLastSentPitch = pitch;
            return new Rotation(yaw, pitch);
        }
        if (!Float.isNaN(this.testLastSentYaw)) {
            float deltaYaw = MathHelper.wrapDegrees((float)(yaw - this.testLastSentYaw));
            float deltaPitch = pitch - this.testLastSentPitch;
            deltaYaw = (float)((double)Math.round((double)deltaYaw / gcd) * gcd);
            deltaPitch = (float)((double)Math.round((double)deltaPitch / gcd) * gcd);
            yaw = MathHelper.wrapDegrees((float)(this.testLastSentYaw + deltaYaw));
            pitch = MathHelper.clamp((float)(this.testLastSentPitch + deltaPitch), (float)-90.0f, (float)90.0f);
        } else {
            yaw = (float)((double)Math.round((double)yaw / gcd) * gcd);
            pitch = (float)((double)Math.round((double)pitch / gcd) * gcd);
        }
        this.testLastSentYaw = yaw;
        this.testLastSentPitch = pitch;
        return new Rotation(MathHelper.wrapDegrees((float)yaw), MathHelper.clamp((float)pitch, (float)-90.0f, (float)90.0f));
    }

    private double getTestGcd() {
        if (KillAura.mc.options == null) {
            return 0.0;
        }
        double sensitivity = (Double)KillAura.mc.options.getMouseSensitivity().getValue();
        double factor = sensitivity * 0.6 + 0.2;
        return factor * factor * factor * 1.2;
    }

    private void resetTestRotationState() {
        this.testRotationTarget = null;
        this.testCurYaw = Float.NaN;
        this.testCurPitch = Float.NaN;
        this.testVelYaw = 0.0f;
        this.testVelPitch = 0.0f;
        this.testLastSentYaw = Float.NaN;
        this.testLastSentPitch = Float.NaN;
        this.testSwayTime = Math.random() * 100.0;
        this.testPitchSwayTime = Math.random() * 100.0;
    }

    @Compile
    private void updateSlopRotation(LivingEntity target) {
        if (KillAura.mc.player == null || target == null) {
            return;
        }
        if (this.slopTarget != null && this.slopTarget != target) {
            this.resetSlopRotationState();
        }
        boolean attackReady = KillAura.mc.player.getAttackCooldownProgress(1.0f) >= 0.95f;
        Vec3d aimPoint = this.getSlopAimPoint(target);
        Vec2f angles = RotationUtil.calculate((Vec3d)KillAura.mc.player.getEyePos(), (Vec3d)aimPoint);
        this.updateSlopRotation(new Rotation(angles.x, angles.y), target.getId(), attackReady, target);
    }

    @Compile
    private void updateSlopRotation(Rotation rotation, int entityId, boolean attackReady, LivingEntity target) {
        float maxPitch;
        float maxYaw;
        float smoothYawFactor;
        boolean elytra = KillAura.mc.player.isGliding();
        float elytraSpeed = this.getSlopElytraSpeedMultiplier(elytra, target);
        float targetYaw = rotation.getYaw();
        float targetPitch = rotation.getPitch();
        float baseYaw = this.lastYaw;
        float basePitch = this.lastPitch;
        float yawDistance = Math.abs(MathHelper.wrapDegrees((float)(targetYaw - baseYaw)));
        float pitchDistance = Math.abs(targetPitch - basePitch);
        boolean crosshairInside = this.isSlopCrosshairInsideTarget(target, -0.1, -0.2, -0.1);
        float randomTiny = (float)ThreadLocalRandom.current().nextDouble(-0.004f, 0.004f);
        double time = (double)System.currentTimeMillis() / (elytra ? 52.0 : 64.0);
        float waveA = (float)Math.sin(time + (double)((float)entityId * 0.18f));
        float wavePositive = Math.max((float)Math.sin(time * 0.92 + (double)((float)entityId * 0.14f)), 0.0f);
        float waveB = (float)Math.cos(time * 1.46 + (double)((float)entityId * 0.09f));
        float waveC = (float)Math.sin(time * 2.35 + (double)((float)entityId * 0.31f));
        float yawFactor = MathHelper.clamp((float)(yawDistance / (elytra ? 54.0f : 28.0f)), (float)0.0f, (float)1.0f);
        float pitchFactor = MathHelper.clamp((float)(pitchDistance / (elytra ? 22.0f : 13.0f)), (float)0.0f, (float)1.0f);
        float yawSign = Math.signum(MathHelper.wrapDegrees((float)(targetYaw - baseYaw)));
        if (!this.slopAccelerating || this.slopTarget != target) {
            this.slopAccelerating = true;
            this.slopTarget = target;
            this.slopSmoothedYaw = baseYaw;
            this.slopSmoothedPitch = basePitch;
            this.slopYawVelocity = yawSign * MathHelper.clamp((float)(yawDistance * 0.0085f), (float)0.0f, (float)(elytra ? 0.92f : 0.46f));
            this.slopPitchVelocity = Math.signum(targetPitch - basePitch) * MathHelper.clamp((float)(pitchDistance * 0.0048f), (float)0.0f, (float)(elytra ? 0.18f : 0.085f));
            this.slopSpeedScale = 0.9f;
            this.slopLastNoiseUpdate = System.currentTimeMillis();
        }
        if (!this.slopRotating) {
            float threshold;
            float accel;
            float f = accel = crosshairInside ? 0.0034f : 0.0061f;
            accel = yawDistance > 54.0f ? (accel += 0.0154f + wavePositive * 0.0062f + randomTiny) : (yawDistance > 19.0f ? (accel += 0.0078f + Math.abs(waveB) * 0.0034f + randomTiny * 0.8f) : (accel += 0.0018f + Math.abs(waveA) * 0.0012f + randomTiny * 0.35f));
            if (attackReady) {
                accel += 0.0027f + yawFactor * 0.0038f;
            }
            if (elytra) {
                accel *= 1.27f;
            }
            this.slopAccelerationProgress += accel * (crosshairInside ? 0.92f : 1.47f) * elytraSpeed;
            float f2 = elytra ? 0.215f : (threshold = crosshairInside ? 0.112f : 0.195f);
            if (this.slopAccelerationProgress >= threshold) {
                this.slopRotating = true;
            }
        } else {
            float minProgress;
            float decel = attackReady ? 0.0106f : 0.0138f;
            this.slopAccelerationProgress -= (decel += crosshairInside ? 0.0046f : 0.0022f) * (waveA > 0.12f ? 1.08f : 0.82f);
            float f = minProgress = crosshairInside ? -0.026f : -0.042f;
            if (this.slopAccelerationProgress <= minProgress) {
                this.slopRotating = false;
            }
        }
        if (System.currentTimeMillis() - this.slopLastNoiseUpdate > this.getSlopNoiseUpdateDelay(crosshairInside, elytra, elytraSpeed)) {
            float yawVelocity = (0.008f + yawFactor * (crosshairInside ? 0.014f : (elytra ? 0.145f : 0.105f))) * (float)ThreadLocalRandom.current().nextDouble(0.52, 0.92);
            float pitchVelocity = (0.003f + pitchFactor * (crosshairInside ? 0.006f : (elytra ? 0.038f : 0.027f))) * (float)ThreadLocalRandom.current().nextDouble(0.5, 0.86);
            this.slopYawVelocity = yawSign * yawVelocity * (ThreadLocalRandom.current().nextBoolean() ? 1.0f : (elytra ? 0.72f : 0.58f));
            this.slopPitchVelocity = Math.signum(targetPitch - basePitch) * pitchVelocity * (ThreadLocalRandom.current().nextBoolean() ? 1.0f : (elytra ? 0.68f : 0.55f));
            this.slopSpeedScale = crosshairInside ? 0.88f : (float)ThreadLocalRandom.current().nextDouble(elytra ? 1.04 : 0.96, elytra ? 1.18 : 1.09);
            this.slopLastNoiseUpdate = System.currentTimeMillis();
        } else {
            this.slopYawVelocity *= crosshairInside ? 0.24f : (elytra ? 0.56f : 0.61f);
            this.slopPitchVelocity *= crosshairInside ? 0.22f : (elytra ? 0.48f : 0.52f);
            this.slopSpeedScale += (1.0f - this.slopSpeedScale) * 0.24f;
        }
        float f = crosshairInside ? 0.34f : (smoothYawFactor = elytra ? 0.72f * elytraSpeed : 0.54f);
        float smoothPitchFactor = crosshairInside ? 0.27f : (elytra ? 0.52f * elytraSpeed : 0.38f);
        this.slopSmoothedYaw += MathHelper.wrapDegrees((float)(targetYaw - this.slopSmoothedYaw)) * Math.min(smoothYawFactor, 1.0f);
        this.slopSmoothedPitch += (targetPitch - this.slopSmoothedPitch) * Math.min(smoothPitchFactor, 1.0f);
        float progress = MathHelper.clamp((float)this.slopAccelerationProgress, (float)0.0f, (float)(elytra ? Math.min(0.78f * elytraSpeed, 1.0f) : 0.58f));
        if (!crosshairInside && yawFactor > 0.52f) {
            progress = Math.min(progress + (elytra ? 0.064f * elytraSpeed : 0.046f), elytra ? Math.min(0.86f * elytraSpeed, 1.0f) : 0.66f);
        }
        if (attackReady) {
            float readyBoost;
            float f3 = readyBoost = crosshairInside ? 0.075f : 0.16f;
            if (elytra) {
                readyBoost *= elytraSpeed;
            }
            progress = Math.min(progress + readyBoost, elytra ? Math.min(0.92f * elytraSpeed, 1.0f) : 0.72f);
        }
        progress = Math.min(progress * this.slopSpeedScale, elytra ? Math.min(0.95f * elytraSpeed, 1.0f) : 0.74f);
        float yawWave = waveA * (crosshairInside ? 0.018f : (elytra ? 0.115f : 0.095f)) + waveB * (crosshairInside ? 0.012f : (elytra ? 0.078f : 0.064f)) + waveC * (crosshairInside ? 0.008f : (elytra ? 0.04f : 0.034f));
        float pitchWave = waveB * (crosshairInside ? 0.008f : (elytra ? 0.034f : 0.028f)) + waveA * (crosshairInside ? 0.006f : (elytra ? 0.026f : 0.021f)) + waveC * (crosshairInside ? 0.004f : (elytra ? 0.018f : 0.014f));
        float yawBias = yawSign * yawFactor * (crosshairInside ? 0.014f : (elytra ? 0.17f + wavePositive * 0.07f : 0.14f + wavePositive * 0.09f));
        float snapDistance = crosshairInside ? (elytra ? 2.9f : 1.65f) : (elytra ? 5.1f : 2.65f);
        float wantedYaw = this.slopSmoothedYaw + this.slopYawVelocity + yawWave + yawBias;
        float wantedPitch = this.slopSmoothedPitch + this.slopPitchVelocity + pitchWave;
        if (yawDistance < snapDistance) {
            wantedYaw = targetYaw + this.slopYawVelocity * 0.16f + yawWave * 0.31f;
            wantedPitch = targetPitch + this.slopPitchVelocity * 0.14f + pitchWave * 0.28f;
        }
        float deltaYaw = MathHelper.wrapDegrees((float)(wantedYaw - baseYaw));
        float deltaPitch = wantedPitch - basePitch;
        float f4 = elytra ? 120.0f * elytraSpeed : (maxYaw = (attackReady ? 82.0f : 58.0f) + yawFactor * 34.0f);
        float f5 = elytra ? 48.0f * elytraSpeed : (maxPitch = (attackReady ? 32.0f : 23.0f) + pitchFactor * 12.0f);
        if (crosshairInside) {
            maxYaw *= 0.9f;
            maxPitch *= 0.84f;
        }
        deltaYaw = MathHelper.clamp((float)deltaYaw, (float)(-maxYaw), (float)maxYaw);
        deltaPitch = MathHelper.clamp((float)deltaPitch, (float)(-maxPitch), (float)maxPitch);
        float yawProgress = progress * (Math.abs(deltaYaw) > (crosshairInside ? 2.0f : 8.4f) ? 1.0f : 0.72f);
        float pitchProgress = progress * (attackReady ? 0.8f : 0.66f);
        if (elytra) {
            yawProgress = Math.min(yawProgress * elytraSpeed, 1.0f);
            pitchProgress = Math.min(pitchProgress * elytraSpeed, 1.0f);
        }
        if (!crosshairInside && yawFactor > 0.68f) {
            yawProgress = Math.min(yawProgress + 0.075f, elytra ? 0.92f : 0.74f);
        }
        if (yawDistance < snapDistance) {
            yawProgress *= 0.82f;
            pitchProgress *= 0.78f;
        }
        float outYaw = baseYaw + deltaYaw * yawProgress;
        float outPitch = basePitch + deltaPitch * pitchProgress * 0.88f;
        float gcd = this.getSlopGcd();
        if (gcd > 0.0f) {
            outYaw = baseYaw + (float)Math.round((outYaw - baseYaw) / gcd) * gcd;
            outPitch = basePitch + (float)Math.round((outPitch - basePitch) / gcd) * gcd;
        }
        outPitch = MathHelper.clamp((float)outPitch, (float)-89.0f, (float)89.0f);
        Rotation output = new Rotation(outYaw, outPitch);
        RotationComponent.update((Rotation)output, (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)false);
        this.lastYaw = output.getYaw();
        this.lastPitch = output.getPitch();
    }

    private Vec3d getSlopAimPoint(LivingEntity target) {
        Vec3d point = this.createSlopWorldAimPoint((Entity)target);
        if (KillAura.mc.player != null && KillAura.mc.player.isGliding() && target.isGliding() && ElytraTargetTest.getInstance().shouldPredict(target)) {
            Vec3d predicted = ElytraTargetTest.getInstance().predict(target);
            point = point.add(predicted.subtract(target.getBoundingBox().getCenter()));
        }
        return point;
    }

    private Vec3d createSlopWorldAimPoint(Entity target) {
        Vec3d vec3d;
        LivingEntity living;
        Box box = target.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        double centerX = box.minX + width / 2.0;
        double centerZ = box.minZ + depth / 2.0;
        boolean gliding = target instanceof LivingEntity && (living = (LivingEntity)target).isGliding();
        long now = System.currentTimeMillis();
        if (this.slopLastInfinityUpdate == 0L) {
            this.slopLastInfinityUpdate = now;
        }
        if (now >= this.slopNextInfinitySpeedUpdate) {
            this.slopInfinityTargetSpeed = ThreadLocalRandom.current().nextDouble(gliding ? 0.13 : 0.075, gliding ? 0.26 : 0.18);
            this.slopNextInfinitySpeedUpdate = now + ThreadLocalRandom.current().nextLong(gliding ? 90L : 130L, gliding ? 230L : 340L);
        }
        double elapsedTicks = Math.min(4.0, (double)(now - this.slopLastInfinityUpdate) / 50.0);
        this.slopLastInfinityUpdate = now;
        this.slopInfinitySpeed += (this.slopInfinityTargetSpeed - this.slopInfinitySpeed) * 0.08;
        double speedWave = 1.0 + Math.sin(this.slopInfinityPhase * 0.7 + (double)target.getId() * 0.13) * 0.32 + Math.cos(this.slopInfinityPhase * 1.9) * 0.16;
        this.slopInfinityPhase += this.slopInfinitySpeed * MathHelper.clamp((double)speedWave, (double)0.48, (double)1.58) * elapsedTicks;
        double routeX = Math.sin(this.slopInfinityPhase) * 0.44;
        double routeY = Math.sin(this.slopInfinityPhase * 2.0) * (gliding ? 0.28 : 0.31);
        double routeZ = Math.cos(this.slopInfinityPhase) * Math.sin(this.slopInfinityPhase) * 0.26;
        double tremorX = Math.sin(this.slopInfinityPhase * 5.2 + (double)target.getId()) * (gliding ? 0.025 : 0.018);
        double tremorY = Math.cos(this.slopInfinityPhase * 4.6 + (double)target.getId() * 0.4) * (gliding ? 0.02 : 0.016);
        double tremorZ = Math.cos(this.slopInfinityPhase * 4.9 + (double)target.getId() * 0.7) * (gliding ? 0.025 : 0.018);
        this.slopAimOffsetX = MathHelper.clamp((double)(routeX + tremorX), (double)-0.46, (double)0.46);
        this.slopAimOffsetY = MathHelper.clamp((double)(routeY + tremorY), (double)(gliding ? -0.44 : -0.36), (double)(gliding ? 0.34 : 0.36));
        this.slopAimOffsetZ = MathHelper.clamp((double)(routeZ + tremorZ), (double)-0.46, (double)0.46);
        double baseHeight = gliding ? 0.62 : 0.62;
        double x = centerX + this.slopAimOffsetX * width;
        double y = box.minY + height * MathHelper.clamp((double)(baseHeight + this.slopAimOffsetY), (double)0.24, (double)0.92);
        double z = centerZ + this.slopAimOffsetZ * depth;
        Vec3d point = new Vec3d(MathHelper.clamp((double)x, (double)(box.minX + width * 0.08), (double)(box.maxX - width * 0.08)), MathHelper.clamp((double)y, (double)(box.minY + height * 0.12), (double)(box.maxY - height * 0.04)), MathHelper.clamp((double)z, (double)(box.minZ + depth * 0.08), (double)(box.maxZ - depth * 0.08)));
        if (target instanceof LivingEntity) {
            LivingEntity living2 = (LivingEntity)target;
            vec3d = this.resolveMultipoint(living2, point, KillAura.mc.player != null && KillAura.mc.player.isGliding() ? 50.0 : (double)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue()));
        } else {
            vec3d = point;
        }
        return vec3d;
    }

    private float getSlopElytraSpeedMultiplier(boolean elytra, LivingEntity target) {
        if (!(elytra && target != null && target.isGliding() && ((Boolean)this.slopElytraAcceleration.getValue()).booleanValue())) {
            return 1.0f;
        }
        return ((Float)this.slopAccelerationMultiplier.getValue()).floatValue();
    }

    private boolean isSlopCrosshairInsideTarget(LivingEntity target, double x, double y, double z) {
        if (KillAura.mc.player == null || KillAura.mc.world == null || target == null) {
            return false;
        }
        boolean elytraRotation = KillAura.mc.player.isGliding() && target.isGliding();
        double range = elytraRotation ? 50.0 : (double)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue());
        Vec3d start = KillAura.mc.player.getCameraPosVec(1.0f);
        Vec3d end = start.add(KillAura.mc.player.getRotationVec(1.0f).multiply(range));
        Box box = target.getBoundingBox().expand(x, y, z);
        if (elytraRotation && ElytraTargetTest.getInstance().shouldPredict(target)) {
            Vec3d predicted = ElytraTargetTest.getInstance().predict(target);
            box = box.offset(predicted.subtract(box.getCenter()));
        }
        return box.raycast(start, end).isPresent();
    }

    private long getSlopNoiseUpdateDelay(boolean crosshairInside, boolean elytra, float speed) {
        long delay;
        long l = crosshairInside ? 185L : (delay = elytra ? 74L : 128L);
        if (!elytra || speed <= 1.0f) {
            return delay;
        }
        return Math.max(25L, (long)((float)delay / speed));
    }

    private void resetSlopRotationState() {
        this.slopAccelerating = false;
        this.slopRotating = false;
        this.slopTarget = null;
        if (KillAura.mc.player != null) {
            if (KillAura.mc.options.getPerspective() == Perspective.THIRD_PERSON_FRONT) {
                this.slopSmoothedYaw = KillAura.mc.gameRenderer.getCamera().getYaw() - 180.0f;
                this.slopSmoothedPitch = -KillAura.mc.gameRenderer.getCamera().getPitch();
            } else {
                this.slopSmoothedYaw = KillAura.mc.gameRenderer.getCamera().getYaw();
                this.slopSmoothedPitch = KillAura.mc.gameRenderer.getCamera().getPitch();
            }
        } else {
            this.slopSmoothedYaw = this.lastYaw;
            this.slopSmoothedPitch = this.lastPitch;
        }
        this.slopYawVelocity = 0.0f;
        this.slopPitchVelocity = 0.0f;
        this.slopSpeedScale = 1.0f;
        this.slopAccelerationProgress = 0.0f;
        this.slopLastNoiseUpdate = 0L;
        this.slopAimOffsetX = 0.0;
        this.slopAimOffsetY = 0.0;
        this.slopAimOffsetZ = 0.0;
        this.slopTargetOffsetX = 0.0;
        this.slopTargetOffsetY = 0.0;
        this.slopTargetOffsetZ = 0.0;
        this.slopAimSmooth = 0.08;
        this.slopNextAimPointUpdate = 0L;
        this.slopNextAimShakeUpdate = 0L;
        this.slopAimShakeX = 0.0;
        this.slopAimShakeY = 0.0;
        this.slopAimShakeZ = 0.0;
        this.slopInfinityPhase = Math.random() * Math.PI * 2.0;
        this.slopInfinitySpeed = 0.12;
        this.slopInfinityTargetSpeed = 0.12;
        this.slopLastInfinityUpdate = 0L;
        this.slopNextInfinitySpeedUpdate = 0L;
    }

    private float getSlopGcd() {
        if (KillAura.mc.options == null) {
            return 0.0f;
        }
        float factor = (float)((Double)KillAura.mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2);
        return factor * factor * factor * 8.0f * 0.15f;
    }

    @Compile
    private float applyGCD(float deltaRotation) {
        float sensitivity = (float)((Double)KillAura.mc.options.getMouseSensitivity().getValue() * (double)0.6f + (double)0.2f);
        float multiplier = sensitivity * sensitivity * sensitivity * 8.0f * 0.15f;
        return (float)Math.round(deltaRotation / multiplier) * multiplier;
    }

    @Compile
    private void updateAssistRotation(LivingEntity target) {
        if (target == null) {
            return;
        }
        boolean elytraDuel = KillAura.mc.player.isGliding();
        if (!elytraDuel && System.currentTimeMillis() - lastPhysicalMoveTime > 100L) {
            return;
        }
        if (System.currentTimeMillis() - lastPhysicalMoveTime < 100L) {
            this.lastYaw = KillAura.mc.player.getYaw();
            this.lastPitch = KillAura.mc.player.getPitch();
        }
        Vec3d point = this.resolveMultipoint(target, BestPoint.getPoint((Entity)target), 6.0);
        if (elytraDuel && ElytraTargetTest.getInstance().shouldPredict(target)) {
            point = ElytraTargetTest.getInstance().predict(target);
        }
        Vec3d eyePos = KillAura.mc.player.getEyePos();
        double deltaX = point.x - eyePos.x;
        double deltaY = point.y - eyePos.y;
        double deltaZ = point.z - eyePos.z;
        double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        float targetYaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
        float targetPitch = (float)(-Math.toDegrees(Math.atan2(deltaY, distance)));
        float radius = ((Float)this.assistRadius.getValue()).floatValue();
        Box box = target.getBoundingBox();
        boolean isAimed = RaytraceUtil.rayTrace((Vec3d)KillAura.mc.player.getRotationVector(), (double)6.0, (Box)box.expand((double)radius, (double)radius, (double)radius));
        float speed = isAimed ? ((Float)this.assistSpeedAimed.getValue()).floatValue() * 0.25f : (KillAura.mc.player.isGliding() ? ElytraTargetTest.getInstance().getAssistElytraSpeed() * 4.0f : (KillAura.mc.player.isOnGround() ? ((Float)this.assistSpeedGround.getValue()).floatValue() * 0.25f : ((Float)this.assistSpeedAir.getValue()).floatValue() * 0.25f));
        float cooldownMultiplier = KillAura.mc.player.getAttackCooldownProgress(0.5f) > 0.85f ? 1.2f : 0.4f;
        speed *= cooldownMultiplier;
        if (!RaytraceUtil.rayTrace((Vec3d)KillAura.mc.player.getRotationVector(), (double)6.0, (Box)box.expand((double)(radius + 0.1f), (double)(radius + 0.1f), (double)(radius + 0.1f)))) {
            this.speedAcceleration += 5.0E-4f * cooldownMultiplier;
        } else if (this.speedAcceleration >= -0.01f) {
            this.speedAcceleration -= 4.0E-4f;
        }
        float smooth = Math.max(this.speedAcceleration, 0.0f);
        float yawDelta = MathHelper.wrapDegrees((float)(targetYaw - this.lastYaw));
        float pitchDelta = targetPitch - this.lastPitch;
        float clampedYawDelta = MathHelper.clamp((float)yawDelta, (float)(-(speed += smooth + (float)((Math.random() - 0.5) * 0.02))), (float)speed);
        float clampedPitchDelta = MathHelper.clamp((float)pitchDelta, (float)(-speed), (float)speed);
        float newYaw = this.lastYaw + clampedYawDelta;
        float newPitch = MathHelper.clamp((float)(this.lastPitch + clampedPitchDelta), (float)-89.9f, (float)89.9f);
        float gcd = GCDFixer.getGCDValue();
        if (gcd > 0.0f) {
            newYaw = this.lastYaw + (float)Math.round((newYaw - this.lastYaw) / gcd) * gcd;
            newPitch = this.lastPitch + (float)Math.round((newPitch - this.lastPitch) / gcd) * gcd;
        }
        Rotation smoothRot = new Rotation(newYaw, newPitch);
        RotationComponent.update((Rotation)smoothRot, (float)360.0f, (float)360.0f, (float)360.0f, (float)360.0f, (int)0, (int)1, (boolean)((Boolean)this.clientLook.getValue()));
        this.lastYaw = smoothRot.getYaw();
        this.lastPitch = smoothRot.getPitch();
    }

    public void onEvent() {
        EventListener gameLoop = GameLoopEvent.getInstance().subscribe(new Listener(this::onGameUpdate));
        EventListener sprint = SprintEvent.getInstance().subscribe(new Listener(this::onChangeSprint));
        EventListener move = MovementInputEvent.getInstance().subscribe(new Listener(this::onMoveInput));
        EventListener tick = TickEvent.getInstance().subscribe(new Listener(this::onUpdate));
        this.addEvents(new EventListener[]{gameLoop, sprint, move, tick});
    }

    public void onEnable() {
        this.target = null;
        this.lastTargetHoldTime = 0L;
        this.razvorotikTicks = 0;
        this.resetPizdecRotationState();
        this.resetPolarRotationState();
        this.resetTestRotationState();
        this.resetSlopRotationState();
        this.polarCooldownTimer.reset();
        if (KillAura.mc.player != null) {
            this.lastYaw = KillAura.mc.player.getYaw();
            this.lastPitch = KillAura.mc.player.getPitch();
        }
        super.onEnable();
    }

    public LivingEntity getTarget() {
        return this.target;
    }

    public float getAttackDistance() {
        return ((Float)this.distance.getValue()).floatValue();
    }

    public float getPreDistance() {
        return ((Float)this.preRotation.getValue()).floatValue();
    }

    public boolean isFocusedMoveCorrection() {
        return this.isEnabled() && this.target != null && this.moveFix.is("Focused");
    }

    public boolean isFreeMoveCorrection() {
        return this.isEnabled() && this.target != null && this.moveFix.is("Free");
    }

    public static KillAura getInstance() {
        return instance;
    }

    public void onDisable() {
        this.target = null;
        this.lastTargetHoldTime = 0L;
        this.ticksToAttack = 0;
        this.speedAcceleration = 0.0f;
        this.razvorotikTicks = 0;
        this.resetPizdecRotationState();
        this.resetPolarRotationState();
        this.resetTestRotationState();
        this.resetSlopRotationState();
        ElytraTargetTest.getInstance().resetState();
        super.onDisable();
    }
}
