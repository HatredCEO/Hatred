/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1268
 *  net.minecraft.class_1294
 *  net.minecraft.class_1296
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1421
 *  net.minecraft.class_1422
 *  net.minecraft.class_1531
 *  net.minecraft.class_1588
 *  net.minecraft.class_1657
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2868
 *  net.minecraft.class_3486
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_5134
 *  net.minecraft.class_5498
 *  net.minecraft.class_746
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
import evil.hatred.client.features.modules.movement.ElytraTargetTest;
import evil.hatred.client.features.modules.render.SwingAnimations;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1296;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1421;
import net.minecraft.class_1422;
import net.minecraft.class_1531;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2868;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5134;
import net.minecraft.class_5498;
import net.minecraft.class_746;
import ru.metaculture.sdk.Compile;

@ModuleRegister(name="Aura", category=Category.COMBAT)
@Environment(value=EnvType.CLIENT)
public class KillAura
extends Module {
    public final ModeSetting rotation = new ModeSetting("Rotation").value("Vanilla").values("Vanilla", "Polar", "Up", "MVG/CraftCube", "Assist", "LonyGrief", "CraftCube2", "Smooth", "Sloth");
    public final ModeSetting priority = new ModeSetting("Priority").value("Distance").values("Health", "Distance", "All");
    private final SliderSetting targetHoldTime = new SliderSetting("Target Hold").value(Float.valueOf(800.0f)).range(0.0f, 3000.0f).step(50.0f);
    private final MultiBooleanSetting targets = new MultiBooleanSetting("Targets").value(new BooleanSetting("Players").value(true), new BooleanSetting("Naked").value(true), new BooleanSetting("Monsters").value(true), new BooleanSetting("Animals").value(true));
    public final SliderSetting distance = new SliderSetting("Distance").value(Float.valueOf(3.0f)).range(2.0f, 6.0f).step(0.1f);
    private final SliderSetting preRotation = new SliderSetting("Pre Distance").value(Float.valueOf(1.5f)).range(0.0f, 3.0f).step(0.1f);
    public final BooleanSetting raycastCheck = new BooleanSetting("Raycast Check").value(true);
    public final BooleanSetting raytrace = new BooleanSetting("Raytrace").value(true);
    public final BooleanSetting smartAim = new BooleanSetting("Smart Aim").value(true);
    public final SliderSetting assistRadius = new SliderSetting("Assist Radius").value(Float.valueOf(0.0f)).range(-0.5f, 1.0f).step(0.01f).setVisible(() -> this.rotation.is("Assist"));
    public final SliderSetting assistSpeedAimed = new SliderSetting("Assist Speed Aimed").value(Float.valueOf(0.25f)).range(0.0f, 5.0f).step(0.01f).setVisible(() -> this.rotation.is("Assist"));
    public final SliderSetting assistSpeedGround = new SliderSetting("Assist Speed Ground").value(Float.valueOf(2.0f)).range(0.0f, 5.0f).step(0.01f).setVisible(() -> this.rotation.is("Assist"));
    public final SliderSetting assistSpeedAir = new SliderSetting("Assist Speed Air").value(Float.valueOf(2.0f)).range(0.0f, 5.0f).step(0.01f).setVisible(() -> this.rotation.is("Assist"));
    private final BooleanSetting slopElytraAcceleration = new BooleanSetting("Slop Elytra Accel").value(false);
    private final SliderSetting slopAccelerationMultiplier = new SliderSetting("Slop Accel Multiplier").value(Float.valueOf(1.5f)).range(1.0f, 5.0f).step(0.1f);
    public final ModeSetting moveFix = new ModeSetting("Move Fix").value("Focused").values("Focused", "Free");
    public final BooleanSetting onlyCrits = new BooleanSetting("Only Crits").value(true);
    private final BooleanSetting attackDebug = new BooleanSetting("Attack Debug").value(false);
    private final BooleanSetting shieldBreak = new BooleanSetting("Shield Break").value(true);
    private final BooleanSetting legitShieldBreak = new BooleanSetting("Legit Shield Break").value(true).setVisible(this.shieldBreak::getValue);
    public final BooleanSetting clientLook = new BooleanSetting("Client Look").value(true);
    private static final KillAura instance = new KillAura();
    private float RANDOM_STRENGTH = 0.75f;
    private static StopWatch stopWatch = new StopWatch();
    private class_1309 target;
    public static class_1309 lastTarget;
    public int ticksToAttack;
    private long lastTargetHoldTime;
    private int razvorotikTicks;
    private boolean back;
    public float speedAcceleration;
    public float obhod;
    public static long lastPhysicalMoveTime;
    public float lastYaw;
    public float lastPitch;
    private class_1309 slothTrackedTarget;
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
    private final SecureRandom pizdecRandom = new SecureRandom();
    private final AtomicLong pizdecTime = new AtomicLong(0L);
    private class_1309 testRotationTarget;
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
    private class_1309 slopTarget;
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
        this.addSettings(this.rotation, this.priority, this.targetHoldTime, this.targets, this.distance, this.preRotation, this.raycastCheck, this.raytrace, this.smartAim, this.assistRadius, this.assistSpeedAimed, this.assistSpeedGround, this.assistSpeedAir, this.moveFix, this.onlyCrits, this.attackDebug, this.shieldBreak, this.legitShieldBreak, this.clientLook);
        this.rotation.onAction(this::normalizeRemovedRotationModes);
    }

    @Compile
    private void onGameUpdate(GameLoopEvent event) {
        if (KillAura.mc.field_1724 == null) {
            return;
        }
        if (ElytraTargetTest.getInstance().updateResolverRotation((Boolean)this.clientLook.getValue())) {
            this.lastYaw = KillAura.mc.field_1724.method_36454();
            this.lastPitch = KillAura.mc.field_1724.method_36455();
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
        if (KillAura.mc.field_1724 == null) {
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
        if (KillAura.mc.field_1724.method_6128()) {
            this.setDirectionalInput(input, 1.0f, 0.0f);
            return;
        }
        float yaw = class_3532.method_15393((float)KillAura.mc.field_1724.method_36454());
        double dx = this.target.method_23317() - KillAura.mc.field_1724.method_23317();
        double dz = this.target.method_23321() - KillAura.mc.field_1724.method_23321();
        double targetAngle = class_3532.method_15338((double)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0));
        float bestForward = 0.0f;
        float bestStrafe = 0.0f;
        float smallestDiff = Float.MAX_VALUE;
        for (float f = -1.0f; f <= 1.0f; f += 1.0f) {
            for (float s = -1.0f; s <= 1.0f; s += 1.0f) {
                double predictedAngle;
                float diff;
                if (f == 0.0f && s == 0.0f || !((diff = Math.abs(class_3532.method_15393((float)((float)(targetAngle - (predictedAngle = class_3532.method_15338((double)Math.toDegrees(RotationComponent.direction(yaw, f, s))))))))) < smallestDiff)) continue;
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

    private boolean isSlothOrbitInput(DirectionalInput input, class_1309 target) {
        if (KillAura.mc.field_1724 == null || target == null) {
            return false;
        }
        if (!input.isLeft() && !input.isRight()) {
            return false;
        }
        double maxOrbitDistance = ((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue() + 0.75f;
        if ((double)KillAura.mc.field_1724.method_5739((class_1297)target) > maxOrbitDistance) {
            return false;
        }
        class_243 toTarget = new class_243(target.method_23317() - KillAura.mc.field_1724.method_23317(), 0.0, target.method_23321() - KillAura.mc.field_1724.method_23321());
        if (toTarget.method_1027() < 1.0E-4) {
            return false;
        }
        double targetAngle = class_3532.method_15338((double)(Math.toDegrees(Math.atan2(toTarget.field_1350, toTarget.field_1352)) - 90.0));
        float yawDiff = Math.abs(class_3532.method_15393((float)((float)(targetAngle - (double)KillAura.mc.field_1724.method_36454()))));
        return yawDiff > 25.0f;
    }

    private void onUpdate(TickEvent ignored) {
        if (KillAura.mc.field_1724 == null || KillAura.mc.field_1687 == null) {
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
                KillAura.mc.field_1724.method_5728(false);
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
                KillAura.mc.field_1761.method_2918((class_1657)KillAura.mc.field_1724, (class_1297)this.target);
                SwingAnimations.getInstance().markAuraHit();
                KillAura.mc.field_1724.method_6104(class_1268.field_5808);
                this.resetTargetHoldTimer();
                this.ticksToAttack = IdealHitUtils.getInstance().shouldUseTargetHurtCooldown() ? 1 : 10;
            }
        } else {
            ElytraTargetTest.getInstance().resetState();
            this.speedAcceleration = 0.0f;
            this.razvorotikTicks = 0;
            this.resetTestRotationState();
            this.resetSlopRotationState();
        }
    }

    private boolean breakShieldAndAttack() {
        class_1657 playerTarget;
        class_1309 class_13092;
        if (!(((Boolean)this.shieldBreak.getValue()).booleanValue() && (class_13092 = this.target) instanceof class_1657 && (playerTarget = (class_1657)class_13092).method_6039())) {
            return false;
        }
        if (KillAura.mc.field_1724 == null || KillAura.mc.field_1761 == null || mc.method_1562() == null) {
            return false;
        }
        if (!this.isTargetWithinAttackDistance((class_1297)this.target)) {
            return false;
        }
        int hotbarSlot = InventoryUtil.findAxeInInventory(true);
        int inventorySlot = InventoryUtil.findAxeInInventory(false);
        int previousSlot = KillAura.mc.field_1724.method_31548().field_7545;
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
            InventoryUtil.swapSlots(inventorySlot, swapSlot);
            this.swapToShieldBreakSlot(swapSlot);
            this.attackCurrentTarget();
            this.restoreShieldBreakSlot(previousSlot);
            InventoryUtil.swapSlots(inventorySlot, swapSlot);
            return true;
        }
        return false;
    }

    private void swapToShieldBreakSlot(int slot) {
        if (((Boolean)this.legitShieldBreak.getValue()).booleanValue()) {
            KillAura.mc.field_1724.method_31548().field_7545 = slot;
        } else {
            mc.method_1562().method_52787((class_2596)new class_2868(slot));
        }
    }

    private void restoreShieldBreakSlot(int previousSlot) {
        if (((Boolean)this.legitShieldBreak.getValue()).booleanValue()) {
            KillAura.mc.field_1724.method_31548().field_7545 = previousSlot;
        } else {
            mc.method_1562().method_52787((class_2596)new class_2868(previousSlot));
        }
    }

    private void attackCurrentTarget() {
        this.logAttackDebug("shield");
        KillAura.mc.field_1761.method_2918((class_1657)KillAura.mc.field_1724, (class_1297)this.target);
        SwingAnimations.getInstance().markAuraHit();
        KillAura.mc.field_1724.method_6104(class_1268.field_5808);
        this.resetTargetHoldTimer();
    }

    private void resetTargetHoldTimer() {
        this.lastTargetHoldTime = System.currentTimeMillis();
    }

    private void logAttackDebug(String source) {
        if (!((Boolean)this.attackDebug.getValue()).booleanValue() || KillAura.mc.field_1724 == null || this.target == null) {
            return;
        }
        boolean vanillaCritical = this.isVanillaCriticalLikely();
        boolean idealCritical = IdealHitUtils.getInstance().canCritical();
        float trackedFall = IdealHitUtils.getInstance().getTrackedFallDistance();
        this.print(String.format(Locale.ROOT, "Aura hit[%s] target=%s onlyCrits=%s vanillaCrit=%s idealCrit=%s critUnavailable=%s onGround=%s jumping=%s sprinting=%s fall=%.4f trackedFall=%.4f velY=%.5f hurt=%d ticks=%d cooldown=%.3f", source, this.target.method_5477().getString(), this.onlyCrits.getValue(), vanillaCritical, idealCritical, IdealHitUtils.getInstance().isCriticalUnavailableForAttack(), KillAura.mc.field_1724.method_24828(), KillAura.mc.field_1690.field_1903.method_1434(), KillAura.mc.field_1724.method_5624(), Float.valueOf(KillAura.mc.field_1724.field_6017), Float.valueOf(trackedFall), KillAura.mc.field_1724.method_18798().field_1351, this.target.field_6235, this.ticksToAttack, Float.valueOf(KillAura.mc.field_1724.method_7261(0.5f))));
    }

    private boolean isVanillaCriticalLikely() {
        return KillAura.mc.field_1724.field_6017 > 0.0f && !KillAura.mc.field_1724.method_24828() && !KillAura.mc.field_1724.method_6101() && !KillAura.mc.field_1724.method_5799() && !KillAura.mc.field_1724.method_5771() && !KillAura.mc.field_1724.method_6059(class_1294.field_5919) && !KillAura.mc.field_1724.method_5765() && !KillAura.mc.field_1724.method_5624();
    }

    private boolean isValidEntity(class_1297 entity) {
        class_1657 p;
        if (!entity.method_5805()) {
            return false;
        }
        class_746 player = KillAura.mc.field_1724;
        if (entity instanceof class_746) {
            return false;
        }
        if (entity instanceof class_1531) {
            return false;
        }
        if (entity instanceof class_1657 && (p = (class_1657)entity).method_6096() != 0 && !this.targets.isEnabled("Players")) {
            return false;
        }
        if (entity instanceof class_1657 && (p = (class_1657)entity).method_6096() == 0 && !this.targets.isEnabled("Naked")) {
            return false;
        }
        if ((entity instanceof class_1588 || entity instanceof class_1421) && !this.targets.isEnabled("Monsters")) {
            return false;
        }
        if ((entity instanceof class_1296 || entity instanceof class_1422) && !this.targets.isEnabled("Animals")) {
            return false;
        }
        if (entity instanceof class_1657 && CombatTargetUtil.isFriend((class_1297)(p = (class_1657)entity))) {
            return false;
        }
        double d = this.distanceToBox(player.method_33571(), entity.method_5829());
        float f = player.method_6128() ? 50.0f : ((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue();
        return !(d > (double)f);
    }

    public boolean canAttack() {
        boolean targetHurtCooldown;
        if (this.target == null) {
            return false;
        }
        class_746 player = KillAura.mc.field_1724;
        if (player == null || !this.isTargetWithinAttackDistance((class_1297)this.target)) {
            return false;
        }
        ElytraTargetTest elytraTarget = ElytraTargetTest.getInstance();
        elytraTarget.updateTurnaroundState(this.target);
        if (elytraTarget.shouldHitAfterOvertake(this.target)) {
            class_243 predict = elytraTarget.predict(this.target);
            double distToPredict = player.method_33571().method_1022(predict);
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
        if (this.target.method_6128()) {
            float targetYaw;
            float yawDiff;
            if (elytraTarget.isTurnaroundActive() && (yawDiff = Math.abs(class_3532.method_15393((float)(this.lastYaw - (targetYaw = new Rotation(RotationUtil.calculate(this.target.method_5829().method_1005())).getYaw()))))) > 5.0f) {
                return false;
            }
        } else {
            if (((Boolean)this.raycastCheck.getValue()).booleanValue() && !this.canReachTargetBox((class_1297)this.target, ((Float)this.distance.getValue()).floatValue())) {
                return false;
            }
            if (((Boolean)this.raytrace.getValue()).booleanValue() && !this.isCrosshairInTargetBox((class_1297)this.target, ((Float)this.distance.getValue()).floatValue())) {
                return false;
            }
        }
        return IdealHitUtils.getInstance().canCritical();
    }

    private boolean isTargetWithinAttackDistance(class_1297 entity) {
        if (KillAura.mc.field_1724 == null || entity == null) {
            return false;
        }
        double attackDistance = ((Float)this.distance.getValue()).floatValue();
        return (double)KillAura.mc.field_1724.method_5739(entity) <= attackDistance && this.distanceToBox(KillAura.mc.field_1724.method_33571(), entity.method_5829()) <= attackDistance;
    }

    private boolean canReachTargetBox(class_1297 entity, double range) {
        class_243 eyePos = KillAura.mc.field_1724.method_33571();
        class_238 box = entity.method_5829().method_1014((double)entity.method_5871());
        class_243 closestPoint = this.closestPointOnBox(eyePos, box);
        if (RaytraceUtil.rayTrace(this.getAuraRotationVector(), range, box)) {
            return true;
        }
        if (eyePos.method_1022(closestPoint) > range) {
            return false;
        }
        class_3965 blockHit = KillAura.mc.field_1687.method_17742(new class_3959(eyePos, closestPoint, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)KillAura.mc.field_1724));
        return blockHit.method_17783() == class_239.class_240.field_1333 || eyePos.method_1025(blockHit.method_17784()) >= eyePos.method_1025(closestPoint) - 1.0E-4;
    }

    private boolean isCrosshairInTargetBox(class_1297 entity, double range) {
        if (KillAura.mc.field_1724 == null || entity == null) {
            return false;
        }
        class_238 box = entity.method_5829().method_1014((double)entity.method_5871());
        return RaytraceUtil.rayTrace(this.getAuraRotationVector(), range, box);
    }

    private class_243 getAuraRotationVector() {
        float yaw = Float.isFinite(this.lastYaw) ? this.lastYaw : Rotation.cameraYaw();
        float pitch = Float.isFinite(this.lastPitch) ? this.lastPitch : Rotation.cameraPitch();
        return new Rotation(yaw, pitch).toVector();
    }

    private double distanceToBox(class_243 point, class_238 box) {
        return point.method_1022(this.closestPointOnBox(point, box));
    }

    private class_243 closestPointOnBox(class_243 point, class_238 box) {
        return new class_243(class_3532.method_15350((double)point.field_1352, (double)box.field_1323, (double)box.field_1320), class_3532.method_15350((double)point.field_1351, (double)box.field_1322, (double)box.field_1325), class_3532.method_15350((double)point.field_1350, (double)box.field_1321, (double)box.field_1324));
    }

    @Compile
    private boolean shouldPolarPreHitSnap() {
        return this.shouldPolarPrepareSnap();
    }

    @Compile
    private boolean shouldPolarPrepareSnap() {
        if (this.target == null || KillAura.mc.field_1724 == null || KillAura.mc.field_1687 == null) {
            return false;
        }
        if (this.getStrictDistance((class_1297)this.target) >= (double)this.getPolarAttackDistance()) {
            return false;
        }
        long remainingCooldown = this.getPolarNightCooldown() - this.polarCooldownTimer.getTime();
        if (remainingCooldown <= 0L) {
            return true;
        }
        int remainingTicks = (int)Math.ceil((double)remainingCooldown / 50.0);
        return remainingTicks <= this.getPolarSnapPrepareTicks(this.target);
    }

    @Compile
    private int getPolarSnapPrepareTicks(class_1309 target) {
        class_243 directionVec = this.getPolarBestVectorOnEntityBox(target.method_5829()).method_1020(KillAura.mc.field_1724.method_33571());
        float targetYaw = (float)Math.toDegrees(Math.atan2(-directionVec.field_1352, directionVec.field_1350));
        float targetPitch = (float)class_3532.method_15350((double)(-Math.toDegrees(Math.atan2(directionVec.field_1351, Math.hypot(directionVec.field_1352, directionVec.field_1350)))), (double)-90.0, (double)90.0);
        float yawDelta = Math.abs(class_3532.method_15393((float)(targetYaw - KillAura.mc.field_1724.method_36454())));
        float pitchDelta = Math.abs(targetPitch - KillAura.mc.field_1724.method_36455());
        int yawTicks = (int)Math.ceil(yawDelta / 95.0f);
        int pitchTicks = (int)Math.ceil(pitchDelta / 7.0f);
        return class_3532.method_15340((int)(Math.max(yawTicks, pitchTicks) + 2), (int)6, (int)12);
    }

    @Compile
    private void updatePolarNightAttack() {
        if (this.target == null || KillAura.mc.field_1724 == null || KillAura.mc.field_1687 == null) {
            return;
        }
        if (this.polarResetSprintTick()) {
            KillAura.mc.field_1724.method_5728(false);
            KillAura.mc.field_1690.field_1867.method_23481(false);
        }
        float polarAttackDistance = this.getPolarAttackDistance();
        double strictDistance = this.getStrictDistance((class_1297)this.target);
        if (strictDistance >= (double)polarAttackDistance) {
            return;
        }
        long remainingCooldown = this.getPolarNightCooldown() - this.polarCooldownTimer.getTime();
        if (!this.polarCooldownTimer.finished(this.getPolarNightCooldown())) {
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
        KillAura.mc.field_1724.method_5728(false);
        KillAura.mc.field_1690.field_1867.method_23481(false);
        this.logAttackDebug("polar");
        KillAura.mc.field_1761.method_2918((class_1657)KillAura.mc.field_1724, (class_1297)this.target);
        SwingAnimations.getInstance().markAuraHit();
        KillAura.mc.field_1724.method_6104(class_1268.field_5808);
        this.resetTargetHoldTimer();
        this.polarCooldownTimer.reset();
    }

    @Compile
    private boolean shouldPolarNightAttack(boolean rayCast, long cooldownOffset) {
        if (this.target == null || KillAura.mc.field_1724 == null || KillAura.mc.field_1687 == null) {
            return false;
        }
        float polarAttackDistance = this.getPolarAttackDistance();
        if (this.getStrictDistance((class_1297)this.target) >= (double)polarAttackDistance) {
            return false;
        }
        if (!this.polarCooldownTimer.finished(this.getPolarNightCooldown() + cooldownOffset)) {
            return false;
        }
        if (!IdealHitUtils.getInstance().canCritical()) {
            return false;
        }
        return !rayCast || this.polarAnyEntityOnRay();
    }

    @Compile
    private boolean polarAnyEntityOnRay() {
        if (this.target == null || KillAura.mc.field_1724 == null) {
            return false;
        }
        return RaytraceUtil.rayTrace(this.getVectorForRotation(KillAura.mc.field_1724.method_36455(), KillAura.mc.field_1724.method_36454()), this.getPolarAttackDistance(), this.target.method_5829());
    }

    @Compile
    private float getPolarAttackDistance() {
        return Math.min(((Float)this.distance.getValue()).floatValue(), 2.95f);
    }

    @Compile
    private class_243 getVectorForRotation(float pitch, float yaw) {
        float yawRadians = -yaw * ((float)Math.PI / 180) - (float)Math.PI;
        float pitchRadians = -pitch * ((float)Math.PI / 180);
        float cosYaw = (float)Math.cos(yawRadians);
        float sinYaw = (float)Math.sin(yawRadians);
        float cosPitch = -((float)Math.cos(pitchRadians));
        float sinPitch = (float)Math.sin(pitchRadians);
        return new class_243((double)(sinYaw * cosPitch), (double)sinPitch, (double)(cosYaw * cosPitch));
    }

    @Compile
    private long getPolarNightCooldown() {
        if (KillAura.mc.field_1724 == null) {
            return 500L;
        }
        double attackSpeed = KillAura.mc.field_1724.method_45325(class_5134.field_23723);
        long msCooldown = (long)(1.0 / attackSpeed * 1000.0 * 0.8);
        return msCooldown + 40L;
    }

    @Compile
    private boolean polarResetSprintTick() {
        return this.target != null && this.shouldPolarNightAttack(false, -60L) && !KillAura.mc.field_1724.method_24828() && !KillAura.mc.field_1724.method_5777(class_3486.field_15517) && KillAura.mc.field_1724.method_18798().field_1351 <= 0.16477328182606651;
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
        class_243 eyePos = KillAura.mc.field_1724.method_33571();
        ArrayList<TargetCandidate> candidates = new ArrayList<TargetCandidate>();
        for (class_1297 entity : KillAura.mc.field_1687.method_18112()) {
            if (!(entity instanceof class_1309)) continue;
            class_1309 livingEntity = (class_1309)entity;
            if (!this.isValidEntity(entity)) continue;
            candidates.add(new TargetCandidate(livingEntity, livingEntity.method_6032(), this.distanceToBox(eyePos, livingEntity.method_5829())));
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
        class_1309 nextTarget = candidates.stream().min(comparator).map(TargetCandidate::entity).orElse(null);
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
    private void updateVanillaRotation(class_1309 target) {
        if (target == null) {
            return;
        }
        class_243 targetPoint = this.resolveMultipoint(target, BestPoint.getNearestPoint((class_1297)target), ((Float)this.distance.getValue()).floatValue());
        Rotation rotation = new Rotation(RotationUtil.calculate(targetPoint));
        RotationComponent.update(rotation, 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
    }

    @Compile
    private void updatePolarRotation(class_1309 target, boolean isAttack, boolean check) {
        float pitchJitter;
        float baseYaw;
        if (target == null || KillAura.mc.field_1724 == null || KillAura.mc.field_1687 == null) {
            return;
        }
        long currentTime = System.currentTimeMillis();
        if (!this.polarLookingUp && currentTime - this.polarLastLookUpTime >= this.polarNextLookUpDelay) {
            this.polarLookingUp = true;
            this.polarLookUpStartTime = currentTime;
            this.polarLookUpDuration = ThreadLocalRandom.current().nextInt(270, 390);
            this.polarLastLookUpTime = currentTime;
            this.polarNextLookUpDelay = ThreadLocalRandom.current().nextLong(10500L, 13200L);
        }
        boolean fastspeed = false;
        if (this.polarLookingUp && currentTime - this.polarLookUpStartTime >= (long)this.polarLookUpDuration) {
            this.polarLookingUp = false;
        }
        if (currentTime - this.polarLookUpStartTime >= (long)this.polarLookUpDuration + 60L) {
            fastspeed = true;
        }
        boolean attackSnap = isAttack && this.getStrictDistance((class_1297)target) < (double)((Float)this.distance.getValue()).floatValue() && !check;
        boolean exactHitSnap = attackSnap && this.polarCooldownTimer.finished(this.getPolarNightCooldown());
        class_243 aimPoint = this.getPolarAimPoint(target);
        class_243 directionVec = aimPoint.method_1020(KillAura.mc.field_1724.method_33571());
        boolean playerGliding = KillAura.mc.field_1724.method_6128();
        float targetYaw = (float)Math.toDegrees(Math.atan2(-directionVec.field_1352, directionVec.field_1350));
        float f = baseYaw = playerGliding ? targetYaw : FreeLookComponent.getFreeYaw();
        if (attackSnap) {
            this.polarTick = this.randomValue(6.0f, 7.0f);
        }
        float fov = (float)this.calculateFovFromCamera(target);
        float baseFov = 360.0f;
        float yawChangeSpeed = this.randomValue(22.0f, 29.0f);
        float randomAttackShift = 0.0f;
        float waveA = (float)Math.cos((double)System.currentTimeMillis() / 40.0);
        float waveB = (float)Math.sin((double)System.currentTimeMillis() / 70.0);
        if (this.polarTick > 0.0f && Math.abs(fov) < baseFov) {
            yawChangeSpeed = this.randomValue(90.0f, 120.0f);
            baseYaw = targetYaw;
            randomAttackShift = (waveA + waveB) * this.randomLerp(1.0f, 2.0f);
            this.polarTick -= 1.0f;
        }
        float basePitch = (float)class_3532.method_15350((double)(-Math.toDegrees(Math.atan2(directionVec.field_1351, Math.hypot(directionVec.field_1352, directionVec.field_1350)))), (double)-90.0, (double)90.0);
        float yawJitter = exactHitSnap ? 0.0f : waveA * this.randomLerp(11.0f, 14.0f) + randomAttackShift;
        float f2 = pitchJitter = exactHitSnap ? 0.0f : waveB * this.randomLerp(4.0f, 7.0f) + randomAttackShift;
        if (attackSnap) {
            this.polarLastAttackPitch = basePitch;
        }
        float finalPitch = !playerGliding && this.polarLookingUp ? -this.randomValue(85.0f, 90.0f) : basePitch;
        Rotation newRotation = new Rotation(baseYaw + yawJitter, finalPitch + pitchJitter);
        RotationComponent.update(newRotation, playerGliding ? 360.0f : (attackSnap ? 120.0f : yawChangeSpeed), playerGliding ? 360.0f : (attackSnap ? 90.0f : (this.polarLookingUp ? this.randomLerp(120.0f, 170.0f) : (fastspeed ? this.randomLerp(120.0f, 170.0f) : this.randomLerp(6.0f, 8.0f)))), 25.0f, 25.0f, 0, 15, false);
        this.lastYaw = newRotation.getYaw();
        this.lastPitch = newRotation.getPitch();
    }

    @Compile
    private class_243 getPolarAimPoint(class_1309 target) {
        if (ElytraTargetTest.getInstance().shouldPredictIgnoringTurnaround(target)) {
            class_243 predicted = ElytraTargetTest.getInstance().predict(target);
            double boxHeight = target.method_5829().field_1325 - target.method_5829().field_1322;
            return new class_243(predicted.field_1352, predicted.field_1351 + boxHeight * 0.5, predicted.field_1350);
        }
        return this.getPolarBestVectorOnEntityBox(target.method_5829());
    }

    @Compile
    private double getStrictDistance(class_1297 entity) {
        class_243 eyePos = KillAura.mc.field_1724.method_33571();
        return this.getClosestVec(eyePos, entity.method_5829()).method_1020(eyePos).method_1033();
    }

    @Compile
    private class_243 getClosestVec(class_243 vec, class_238 box) {
        return new class_243(class_3532.method_15350((double)vec.field_1352, (double)box.field_1323, (double)box.field_1320), class_3532.method_15350((double)vec.field_1351, (double)box.field_1322, (double)box.field_1325), class_3532.method_15350((double)vec.field_1350, (double)box.field_1321, (double)box.field_1324));
    }

    @Compile
    private double calculateFovFromCamera(class_1309 target) {
        class_243 eyePos = KillAura.mc.field_1724.method_5836(mc.method_61966().method_60637(false));
        class_243 vec = this.getPolarClosestTargetPoint((class_1297)target).method_1020(eyePos);
        float rawYaw = class_3532.method_15393((float)((float)(Math.toDegrees(Math.atan2(vec.field_1350, vec.field_1352)) - 90.0)));
        float rawPitch = (float)(-Math.toDegrees(Math.atan2(vec.field_1351, Math.sqrt(vec.field_1352 * vec.field_1352 + vec.field_1350 * vec.field_1350))));
        float yawDelta = class_3532.method_15393((float)(rawYaw - KillAura.mc.field_1724.method_36454()));
        float pitchDelta = rawPitch - KillAura.mc.field_1724.method_36455();
        return Math.sqrt(yawDelta * yawDelta + pitchDelta * pitchDelta);
    }

    @Compile
    private class_243 getPolarClosestTargetPoint(class_1297 entity) {
        float tickDelta = mc.method_61966().method_60637(false);
        return this.getClosestTargetPoint(KillAura.mc.field_1724.method_5836(tickDelta), entity, Math.min(entity.method_17681(), entity.method_17682()) / 4.0f);
    }

    @Compile
    private class_243 getClosestTargetPoint(class_243 vec, class_1297 entity, float point) {
        class_238 box = entity.method_5829().method_1014((double)(-point));
        class_243 closestPoint = this.getClosestVec(vec, box);
        return closestPoint == null ? entity.method_5829().method_1005() : closestPoint;
    }

    @Compile
    private class_243 getPolarBestVectorOnEntityBox(class_238 aabb) {
        if (aabb == null) {
            return KillAura.mc.field_1724.method_33571();
        }
        double[] whh = new double[]{aabb.field_1320 - aabb.field_1323, aabb.field_1325 - aabb.field_1322, (aabb.field_1325 - aabb.field_1322) / (double)1.1f};
        double[] xyz = new double[]{aabb.field_1323 + whh[0] / 2.0, aabb.field_1322, aabb.field_1321 + whh[0] / 2.0};
        double[] diffs = new double[]{KillAura.mc.field_1724.method_23318() - xyz[1], this.getDistanceXZ(xyz[0], xyz[2])};
        double ddtn = this.clamp(this.quartOut((diffs[1] - whh[0] / 2.0) / (5.0 + whh[0] / 2.0)), 0.1, 0.95);
        double pca = this.clamp(ddtn * ddtn, 0.0, 1.0);
        double pitchPointHeight = this.clamp(whh[2] / 2.0 * pca + whh[2] / 2.0 * this.clamp(diffs[0] + pca, 0.0, 1.0), 0.0, whh[2]);
        class_243 defaultVec = new class_243(xyz[0], xyz[1] + pitchPointHeight, xyz[2]);
        if (whh[1] <= 1.0) {
            return defaultVec;
        }
        List<class_243> normalVecs = this.entityBoxVec3dsAlternate(aabb);
        float factorDown = 1.0f - (float)Math.max(Math.min((diffs[1] - 2.0) / 3.0, 1.0), 0.0);
        class_243 toSortVec = new class_243(KillAura.mc.field_1724.method_23317(), KillAura.mc.field_1724.method_23318() + (double)0.6f + this.lerp(pitchPointHeight, pitchPointHeight / 2.5, (double)factorDown), KillAura.mc.field_1724.method_23321());
        if (normalVecs != null && normalVecs.size() > 1) {
            normalVecs.sort(Comparator.comparing(vec3 -> vec3.method_1022(toSortVec)));
        }
        return normalVecs != null && !normalVecs.isEmpty() ? normalVecs.getFirst() : defaultVec;
    }

    @Compile
    private List<class_243> entityBoxVec3dsAlternate(class_238 aabb) {
        ArrayList<class_243> vecs = new ArrayList<class_243>();
        double offsetXYZ = 0.01f;
        int maxPointsCountXZ = 17;
        int minPointsCountXZ = 5;
        int maxPointsCountY = 24;
        int minPointsCountY = 6;
        aabb = aabb.method_989(-offsetXYZ, -offsetXYZ, -offsetXYZ);
        double[] whh = new double[]{aabb.field_1320 - aabb.field_1323, aabb.field_1325 - aabb.field_1322, (aabb.field_1325 - aabb.field_1322) / 1.05};
        double[] xyz = new double[]{aabb.field_1323 + whh[0] / 2.0, aabb.field_1322, aabb.field_1321 + whh[0] / 2.0};
        double[] xyz1 = new double[]{aabb.field_1323, aabb.field_1322, aabb.field_1321};
        double[] xyz2 = new double[]{aabb.field_1320, aabb.field_1325, aabb.field_1324};
        float sqrtWHH0CubeD2 = (float)Math.sqrt(whh[0] * whh[0] + whh[0] * whh[0] + whh[0] * whh[0]) / 2.0f;
        float factorCount = (float)((1.0 - Math.min(KillAura.mc.field_1724.method_19538().method_1022(new class_243(xyz[0], xyz[1], xyz[2])) / 5.0, 1.0)) * Math.min(KillAura.mc.field_1724.method_19538().method_1022(new class_243(xyz[0], KillAura.mc.field_1724.method_23318(), xyz[2])) / (double)0.6f, 1.0));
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
                    class_243 vec = new class_243(xs, ys, zs);
                    if (!edgeX && !edgeZ && !edgeY || KillAura.mc.field_1724.method_19538().method_1022(vec.method_1031(0.0, (double)(-KillAura.mc.field_1724.method_5751()), 0.0)) < (double)sqrtWHH0CubeD2 || !this.localSeen(vec, scaleSeenCheck)) continue;
                    vecs.add(vec);
                }
            }
        }
        return vecs;
    }

    @Compile
    private boolean localSeen(class_243 xyz, float scale) {
        return scale == 0.0f ? this.seenOnce(xyz.field_1352, xyz.field_1351, xyz.field_1350) : this.seenOnce(xyz.field_1352, xyz.field_1351, xyz.field_1350) && this.seenOnce(xyz.field_1352, xyz.field_1351 + (double)scale, xyz.field_1350) && this.seenOnce(xyz.field_1352, xyz.field_1351 - (double)scale, xyz.field_1350) && this.seenOnce(xyz.field_1352 + (double)scale, xyz.field_1351, xyz.field_1350) && this.seenOnce(xyz.field_1352 - (double)scale, xyz.field_1351, xyz.field_1350) && this.seenOnce(xyz.field_1352, xyz.field_1351, xyz.field_1350 + (double)scale) && this.seenOnce(xyz.field_1352, xyz.field_1351, xyz.field_1350 - (double)scale);
    }

    @Compile
    private boolean seenOnce(double x, double y, double z) {
        return KillAura.mc.field_1687 != null && KillAura.mc.field_1687.method_17742(new class_3959(KillAura.mc.field_1724.method_33571(), new class_243(x, y, z), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)KillAura.mc.field_1724)).method_17783() != class_239.class_240.field_1332;
    }

    @Compile
    private double getDistanceXZ(double x, double z) {
        double dx = KillAura.mc.field_1724.method_23317() - x;
        double dz = KillAura.mc.field_1724.method_23321() - z;
        return class_3532.method_15355((float)((float)(dx * dx + dz * dz)));
    }

    @Compile
    private double quartOut(double value) {
        value = this.clamp(value, 0.0, 1.0);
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
        if (KillAura.mc.field_1724 != null) {
            this.slothCurrentYaw = KillAura.mc.field_1724.method_36454();
            this.slothCurrentPitch = KillAura.mc.field_1724.method_36455();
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
        double s = (Double)KillAura.mc.field_1690.method_42495().method_41753() * 0.6 + 0.2;
        return (float)(s * s * s * 1.2);
    }

    @Compile
    private void slPickAimPoint(class_1309 e) {
        class_238 bb = e.method_5829();
        double w = bb.field_1320 - bb.field_1323;
        double h = bb.field_1325 - bb.field_1322;
        double d = bb.field_1324 - bb.field_1321;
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
            this.slothOutsidePitch = class_3532.method_15363((float)(this.slothLastSentPitch + this.randomLerp(-10.0f, 10.0f)), (float)-89.0f, (float)89.0f);
        }
    }

    @Compile
    private float slMeasureAngle(class_1309 e) {
        if (KillAura.mc.field_1724 == null) {
            return 0.0f;
        }
        class_243 eyes = KillAura.mc.field_1724.method_33571();
        class_243 mid = e.method_5829().method_1005();
        class_243 delta = mid.method_1020(eyes);
        float needYaw = (float)Math.toDegrees(Math.atan2(delta.field_1350, delta.field_1352)) - 90.0f;
        float needPitch = (float)(-Math.toDegrees(Math.atan2(delta.field_1351, delta.method_37267())));
        float dYaw = Math.abs(class_3532.method_15393((float)(needYaw - KillAura.mc.field_1724.method_36454())));
        float dPitch = Math.abs(needPitch - KillAura.mc.field_1724.method_36455());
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
        if (KillAura.mc.field_1724 == null) {
            return false;
        }
        return KillAura.mc.field_1690.field_1894.method_1434();
    }

    @Compile
    private boolean slIsOvertakingTarget(class_1309 target) {
        if (KillAura.mc.field_1724 == null || target == null) {
            return false;
        }
        class_243 playerPos = KillAura.mc.field_1724.method_19538();
        class_243 targetPos = target.method_19538();
        class_243 playerVel = new class_243(KillAura.mc.field_1724.method_23317() - KillAura.mc.field_1724.field_6014, KillAura.mc.field_1724.method_23318() - KillAura.mc.field_1724.field_6036, KillAura.mc.field_1724.method_23321() - KillAura.mc.field_1724.field_5969);
        class_243 targetVel = new class_243(target.method_23317() - target.field_6014, target.method_23318() - target.field_6036, target.method_23321() - target.field_5969);
        class_243 toTarget = targetPos.method_1020(playerPos).method_1029();
        double playerSpeedToTarget = playerVel.method_1026(toTarget);
        double targetSpeedToPlayer = targetVel.method_1026(toTarget.method_1021(-1.0));
        double relativeSpeed = playerSpeedToTarget + targetSpeedToPlayer;
        double distance = Math.sqrt(Math.pow(playerPos.field_1352 - targetPos.field_1352, 2.0) + Math.pow(playerPos.field_1350 - targetPos.field_1350, 2.0));
        return relativeSpeed > 0.05 && distance < 4.0;
    }

    @Compile
    private float[] slGenerateNoise(float dist) {
        this.slothNoiseAngle += 0.042f + (float)(Math.random() * (double)0.018f);
        float scale = class_3532.method_15363((float)(dist / 4.5f), (float)0.25f, (float)1.0f);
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
        x = class_3532.method_15363((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    @Compile
    private float slAccelCurve(float x) {
        x = class_3532.method_15363((float)x, (float)0.0f, (float)1.0f);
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
        alpha = class_3532.method_15363((float)alpha, (float)0.0f, (float)1.0f);
        float delta = class_3532.method_15393((float)(to - from));
        return from + delta * alpha;
    }

    @Compile
    private class_243 slGetTargetPosition(class_1309 target, boolean bothGliding) {
        return ElytraTargetTest.getInstance().predict(target);
    }

    @Compile
    private Rotation slRotationTo(class_243 point) {
        class_243 direction = point.method_1020(KillAura.mc.field_1724.method_33571());
        float yaw = (float)class_3532.method_15338((double)(Math.toDegrees(Math.atan2(direction.field_1350, direction.field_1352)) - 90.0));
        float pitch = (float)(-Math.toDegrees(Math.atan2(direction.field_1351, direction.method_37267())));
        return new Rotation(yaw, class_3532.method_15363((float)pitch, (float)-89.0f, (float)89.0f));
    }

    @Compile
    private Rotation slInsideRotation(class_1309 target, class_243 targetCenter) {
        class_243 aimPos = targetCenter.method_1031(this.slothAimPointX, this.slothAimPointY, this.slothAimPointZ);
        return this.slRotationTo(aimPos);
    }

    @Compile
    private void slPickOutsideRotation(class_1309 target) {
        if (KillAura.mc.field_1724 == null || target == null) {
            return;
        }
        class_243 center = this.slGetTargetPosition(target, KillAura.mc.field_1724.method_6128() && target.method_6128());
        Rotation base = this.slInsideRotation(target, center);
        class_238 box = target.method_5829().method_1014((double)target.method_5871());
        double range = Math.max((double)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue()), KillAura.mc.field_1724.method_33571().method_1022(center) + 0.75);
        for (int i = 0; i < 12; ++i) {
            float pitch;
            float side = ThreadLocalRandom.current().nextBoolean() ? 1.0f : -1.0f;
            float yaw = base.getYaw() + side * this.randomLerp(9.5f, 24.0f) + this.randomLerp(-4.5f, 4.5f);
            if (RaytraceUtil.rayTrace(new Rotation(yaw, pitch = class_3532.method_15363((float)(base.getPitch() + this.randomLerp(-12.0f, 12.0f)), (float)-89.0f, (float)89.0f)).toVector(), range, box)) continue;
            this.slothOutsideYaw = yaw;
            this.slothOutsidePitch = pitch;
            return;
        }
        float side = ThreadLocalRandom.current().nextBoolean() ? 1.0f : -1.0f;
        this.slothOutsideYaw = base.getYaw() + side * this.randomLerp(18.0f, 30.0f);
        this.slothOutsidePitch = class_3532.method_15363((float)(base.getPitch() + this.randomLerp(-14.0f, 14.0f)), (float)-89.0f, (float)89.0f);
    }

    @Compile
    private Rotation slWideHitboxRotation(class_1309 target, boolean allowOutside) {
        class_238 box = target.method_5829();
        double width = box.field_1320 - box.field_1323;
        double height = box.field_1325 - box.field_1322;
        double depth = box.field_1324 - box.field_1321;
        double expandX = allowOutside && ThreadLocalRandom.current().nextInt(3) == 0 ? width * (double)this.randomLerp(0.18f, 0.42f) : 0.0;
        double expandY = allowOutside && ThreadLocalRandom.current().nextInt(4) == 0 ? height * (double)this.randomLerp(0.08f, 0.22f) : 0.0;
        double expandZ = allowOutside && ThreadLocalRandom.current().nextInt(3) == 0 ? depth * (double)this.randomLerp(0.18f, 0.42f) : 0.0;
        double x = this.randomDouble(box.field_1323 - expandX, box.field_1320 + expandX);
        double y = this.randomDouble(box.field_1322 + height * 0.12 - expandY, box.field_1325 - height * 0.06 + expandY);
        double z = this.randomDouble(box.field_1321 - expandZ, box.field_1324 + expandZ);
        if (allowOutside && ThreadLocalRandom.current().nextBoolean()) {
            double d = x = ThreadLocalRandom.current().nextBoolean() ? box.field_1323 - expandX + width * (double)this.randomLerp(0.0f, 0.18f) : box.field_1320 + expandX - width * (double)this.randomLerp(0.0f, 0.18f);
        }
        if (allowOutside && ThreadLocalRandom.current().nextInt(3) == 0) {
            z = ThreadLocalRandom.current().nextBoolean() ? box.field_1321 - expandZ + depth * (double)this.randomLerp(0.0f, 0.18f) : box.field_1324 + expandZ - depth * (double)this.randomLerp(0.0f, 0.18f);
        }
        return this.slRotationTo(new class_243(x, y, z));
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
        return class_3532.method_16439((float)t, (float)profile[index], (float)profile[index + 1]);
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
        pitch = class_3532.method_15363((float)pitch, (float)-89.0f, (float)89.0f);
        if (gcd > 0.0f) {
            yaw -= (yaw - this.slothLastSentYaw) % gcd;
            pitch -= (pitch - this.slothLastSentPitch) % gcd;
        }
        this.slothLastSentYaw = yaw;
        this.slothLastSentPitch = pitch;
        RotationComponent.update(new Rotation(yaw, pitch), 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
    }

    @Compile
    private void slApplyReplayRotation(float yaw, float pitch) {
        pitch = class_3532.method_15363((float)pitch, (float)-89.0f, (float)89.0f);
        this.slothLastSentYaw = yaw;
        this.slothLastSentPitch = pitch;
        RotationComponent.update(new Rotation(yaw, pitch), 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
    }

    @Compile
    private boolean slIsAimingTargetBox(class_1309 target) {
        if (KillAura.mc.field_1724 == null || target == null) {
            return false;
        }
        double range = Math.max((double)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue()), KillAura.mc.field_1724.method_33571().method_1022(target.method_5829().method_1005()) + 0.75);
        return RaytraceUtil.rayTrace(new Rotation(this.slothLastSentYaw, this.slothLastSentPitch).toVector(), range, target.method_5829().method_1014((double)target.method_5871()));
    }

    @Compile
    private void updateUpRotation(class_1309 target) {
        boolean bothGliding;
        if (KillAura.mc.field_1724 == null || target == null) {
            return;
        }
        boolean playerFlying = KillAura.mc.field_1724.method_6128();
        boolean targetFlying = target.method_6128();
        boolean bl = bothGliding = playerFlying && targetFlying;
        if (this.slothTrackedTarget != target) {
            this.slothTrackedTarget = target;
            this.slothCurrentYaw = KillAura.mc.field_1724.method_36454();
            this.slothCurrentPitch = KillAura.mc.field_1724.method_36455();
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
        class_243 eyePos = KillAura.mc.field_1724.method_33571();
        class_243 targetCenter = this.slGetTargetPosition(target, bothGliding);
        float distance = (float)eyePos.method_1022(targetCenter);
        float gcd = this.slCalcGcd();
        if (!this.slothReactionComplete) {
            long elapsed = System.currentTimeMillis() - this.slothFirstSeenTime;
            if (elapsed < (long)this.slothReactionMs) {
                float jitterY = ((float)Math.random() - 0.5f) * 0.22f;
                float jitterP = ((float)Math.random() - 0.5f) * 0.14f;
                float outY = this.slothLastSentYaw + jitterY;
                float outP = class_3532.method_15363((float)(this.slothLastSentPitch + jitterP), (float)-89.0f, (float)89.0f);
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
        float diffYaw = class_3532.method_15393((float)(wantYaw - this.slothCurrentYaw));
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
        this.slothVelocityYaw = this.slSpringInterp(this.slothCurrentYaw, this.slothCurrentYaw + diffYaw, this.slothVelocityYaw, stiffness += class_3532.method_15363((float)((distance - 1.6f) / 7.5f), (float)0.0f, (float)0.045f) * speedMultiplier, damping);
        this.slothVelocityPitch = this.slSpringInterp(this.slothCurrentPitch, wantPitch, this.slothVelocityPitch, stiffness * 0.87f, damping);
        float maxVelYaw = 7.1659f * speedMultiplier;
        float maxVelPitch = 5.5416f * speedMultiplier;
        this.slothVelocityYaw = class_3532.method_15363((float)this.slothVelocityYaw, (float)(-maxVelYaw), (float)maxVelYaw);
        this.slothVelocityPitch = class_3532.method_15363((float)this.slothVelocityPitch, (float)(-maxVelPitch), (float)maxVelPitch);
        this.slothCurrentYaw += this.slothVelocityYaw;
        this.slothCurrentPitch += this.slothVelocityPitch;
        this.slothCurrentPitch = class_3532.method_15363((float)this.slothCurrentPitch, (float)-89.0f, (float)89.0f);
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
    private void updatePizdecRotation(class_1309 target) {
        float speed;
        if (KillAura.mc.field_1724 == null) {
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
                moveAngle.setPitch(class_3532.method_15363((float)(currentAngle.getPitch() + pitch), (float)-90.0f, (float)90.0f));
                RotationComponent.update(new Rotation(moveAngle.getYaw(), moveAngle.getPitch()), 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
                this.lastYaw = moveAngle.getYaw();
                this.lastPitch = moveAngle.getPitch();
            }
            return;
        }
        this.pizdecTime.set(0L);
        class_243 aimPoint = BestPoint.getPoint((class_1297)target);
        if (aimPoint == null) {
            aimPoint = target.method_5829().method_1005();
        }
        Turns targetAngle = MathAngle.calculateAngle(aimPoint);
        Turns angleDelta = MathAngle.calculateDelta(currentAngle, targetAngle);
        float yawDelta = angleDelta.getYaw();
        float pitchDelta = angleDelta.getPitch();
        float rotationDifference = (float)Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
        boolean attack = this.pizdecCanAttack(0);
        boolean pa = target != null && MathAngle.rayTrace(currentAngle.getYaw(), currentAngle.getPitch(), ((Float)this.distance.getValue()).floatValue(), ((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue(), (class_1297)target);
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
        float moveYaw = class_3532.method_15363((float)yawDelta, (float)(-lineYaw), (float)lineYaw);
        float movePitch = class_3532.method_15363((float)pitchDelta, (float)(-linePitch), (float)linePitch);
        float targetYaw = currentAngle.getYaw() + moveYaw;
        Turns moveAngle = new Turns(currentAngle.getYaw(), currentAngle.getPitch());
        moveAngle.setYaw(class_3532.method_16439((float)class_3532.method_15363((float)this.pizdecRandomLerp(speed, speed), (float)0.0f, (float)1.0f), (float)currentAngle.getYaw(), (float)targetYaw) + yaw);
        float calculatedPitch = class_3532.method_16439((float)class_3532.method_15363((float)this.pizdecRandomLerp(speed, speed), (float)0.0f, (float)1.0f), (float)currentAngle.getPitch(), (float)(currentAngle.getPitch() + movePitch)) + pitch;
        float clampedPitch = class_3532.method_15363((float)calculatedPitch, (float)-90.0f, (float)90.0f);
        moveAngle.setPitch(clampedPitch);
        RotationComponent.update(new Rotation(moveAngle.getYaw(), moveAngle.getPitch()), 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
        this.lastYaw = moveAngle.getYaw();
        this.lastPitch = moveAngle.getPitch();
    }

    private boolean pizdecCanAttack(int ticks) {
        return this.target != null && this.canAttack();
    }

    private boolean canPizdecHitCurrentTarget() {
        if (this.target == null || KillAura.mc.field_1724 == null) {
            return false;
        }
        return MathAngle.rayTrace(this.lastYaw, this.lastPitch, ((Float)this.distance.getValue()).floatValue(), ((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue(), (class_1297)this.target);
    }

    private float pizdecRandomLerp(float min, float max) {
        return class_3532.method_16439((float)new SecureRandom().nextFloat(), (float)min, (float)max);
    }

    private void resetPizdecRotationState() {
        this.pizdecTime.set(0L);
    }

    @Compile
    private class_243 slothInnerAimPoint(class_1309 target, class_243 point) {
        class_238 box = target.method_5829();
        double width = box.field_1320 - box.field_1323;
        double height = box.field_1325 - box.field_1322;
        double depth = box.field_1324 - box.field_1321;
        double centerX = (box.field_1323 + box.field_1320) * 0.5;
        double centerZ = (box.field_1321 + box.field_1324) * 0.5;
        double halfInnerX = width * 0.18;
        double halfInnerZ = depth * 0.18;
        if (point == null) {
            return new class_243(centerX, box.field_1322 + height * 0.62, centerZ);
        }
        return new class_243(class_3532.method_15350((double)point.field_1352, (double)(centerX - halfInnerX), (double)(centerX + halfInnerX)), class_3532.method_15350((double)point.field_1351, (double)(box.field_1322 + height * 0.35), (double)(box.field_1322 + height * 0.78)), class_3532.method_15350((double)point.field_1350, (double)(centerZ - halfInnerZ), (double)(centerZ + halfInnerZ)));
    }

    @Compile
    private void updateSmoothRotation(class_1309 target) {
        class_243 targetPoint;
        if (target == null) {
            return;
        }
        if (ElytraTargetTest.getInstance().shouldPredictIgnoringTurnaround(target)) {
            class_243 predicted = ElytraTargetTest.getInstance().predict(target);
            double boxHeight = target.method_5829().field_1325 - target.method_5829().field_1322;
            targetPoint = new class_243(predicted.field_1352, predicted.field_1351 + boxHeight * 0.8, predicted.field_1350);
        } else {
            targetPoint = target.method_33571();
        }
        Rotation angle = new Rotation(RotationUtil.calculate(targetPoint));
        float targetYaw = angle.getYaw();
        float targetPitch = angle.getPitch();
        float deltaYaw = class_3532.method_15393((float)(targetYaw - this.lastYaw));
        float deltaPitch = targetPitch - this.lastPitch;
        float speed = 1.0f;
        float newYaw = this.lastYaw + deltaYaw * speed;
        float newPitch = this.lastPitch + deltaPitch * speed;
        float gcd = GCDFixer.getGCDValue();
        newYaw -= (newYaw - this.lastYaw) % gcd;
        newPitch -= (newPitch - this.lastPitch) % gcd;
        newPitch = class_3532.method_15363((float)newPitch, (float)-90.0f, (float)90.0f);
        Rotation smoothRot = new Rotation(newYaw, newPitch);
        RotationComponent.update(smoothRot, 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
        this.lastYaw = smoothRot.getYaw();
        this.lastPitch = smoothRot.getPitch();
    }

    @Compile
    private void updateCraftCube2Rotation(class_1309 target) {
        if (target == null) {
            return;
        }
        class_243 point = this.resolveMultipoint(target, BestPoint.getPoint2((class_1297)target), 6.0);
        if (ElytraTargetTest.getInstance().shouldPredict(target)) {
            point = ElytraTargetTest.getInstance().predict(target);
        }
        boolean isLooking = RaytraceUtil.rayTrace(KillAura.mc.field_1724.method_5720(), 6.0, target.method_5829().method_1009(0.0, -1.0, 0.0));
        Rotation idealRotation = new Rotation(RotationUtil.calculate(point));
        float targetYaw = idealRotation.getYaw();
        float targetPitch = idealRotation.getPitch();
        float randomFactor = (float)Math.random();
        float deltaYaw = class_3532.method_15393((float)(targetYaw - this.lastYaw));
        float deltaPitch = targetPitch - this.lastPitch;
        float distance = KillAura.mc.field_1724.method_5739((class_1297)target) / 30.0f;
        if (!isLooking && KillAura.mc.field_1724.method_7261(1.0f) >= 0.7f) {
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
        newPitch = class_3532.method_15363((float)newPitch, (float)-90.0f, (float)90.0f);
        Rotation legitRot = new Rotation(newYaw, newPitch);
        RotationComponent.update(legitRot, 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
        this.lastYaw = legitRot.getYaw();
        this.lastPitch = legitRot.getPitch();
    }

    @Compile
    private void updateLonyGriefRotation(class_1309 target) {
        class_243 point = ElytraTargetTest.getInstance().shouldPredict(target) ? ElytraTargetTest.getInstance().predict(target) : this.resolveMultipoint(target, BestPoint.getPoint((class_1297)target), 6.0);
        Rotation angle = new Rotation(RotationUtil.calculate(point));
        float targetYaw = angle.getYaw();
        float targetPitch = angle.getPitch();
        if (!this.back) {
            float pon = KillAura.mc.field_1724.method_6128() ? 1.35f : 1.0f;
            this.speedAcceleration += Math.abs(class_3532.method_15393((float)(targetYaw - this.lastYaw))) > 40.0f ? 0.005f / pon : 0.0038f / pon;
            boolean isLooking = RaytraceUtil.rayTrace(KillAura.mc.field_1724.method_5720(), 6.0, target.method_5829().method_1009(-0.2, -0.3, -0.2));
            if (this.speedAcceleration >= 0.16f / pon || isLooking) {
                this.back = true;
            }
        } else {
            if (this.speedAcceleration >= -0.01f) {
                this.speedAcceleration -= Math.abs(class_3532.method_15393((float)(targetYaw - this.lastYaw))) > 60.0f ? 0.06f : 0.01f;
            }
            if (this.speedAcceleration <= -0.01f) {
                this.back = false;
            }
        }
        float deltaYaw = class_3532.method_15393((float)(targetYaw - this.lastYaw));
        float deltaPitch = targetPitch - this.lastPitch;
        float smooth = Math.max(this.speedAcceleration, 0.0f);
        float newYaw = this.lastYaw + deltaYaw * Math.min(Math.max(smooth, 0.0f), 1.0f);
        float newPitch = this.lastPitch + deltaPitch * Math.min(Math.max(smooth / 2.0f, 0.0f), 1.0f);
        float gcdValue = GCDFixer.getGCDValue();
        newYaw -= (newYaw - this.lastYaw) % gcdValue;
        newPitch -= (newPitch - this.lastPitch) % gcdValue;
        Rotation smoothRot = new Rotation(newYaw, newPitch);
        RotationComponent.update(smoothRot, 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
        this.lastYaw = smoothRot.getYaw();
        this.lastPitch = smoothRot.getPitch();
    }

    @Compile
    private void updateMvgCraftCubeRotation(class_1309 target) {
        class_238 box = target.method_5829();
        class_243 vector = this.resolveMultipoint(target, BestPoint.getMultipoint((class_1297)target, 6.0), 6.0);
        if (ElytraTargetTest.getInstance().shouldPredict(target)) {
            vector = ElytraTargetTest.getInstance().predict(target);
        }
        class_241 angle = RotationUtil.calculate(vector);
        float targetYaw = angle.field_1343;
        float targetPitch = angle.field_1342;
        if (!this.back) {
            float diff;
            this.speedAcceleration = this.speedAcceleration >= 1.0f ? 0.0f : (KillAura.mc.field_1724.method_6128() ? (this.speedAcceleration += (diff = Math.abs(class_3532.method_15393((float)(angle.field_1343 - KillAura.mc.field_1724.method_36454())))) > 40.0f ? 0.0025f : 0.005f) : (this.speedAcceleration += 0.005f));
            class_243 offset = class_243.field_1353;
            if (KillAura.mc.field_1724.method_6128() && target instanceof class_1657 && ElytraTargetTest.getInstance().shouldPredictIgnoringTurnaround(target)) {
                offset = ElytraTargetTest.getInstance().predict(target);
            }
            if ((double)this.speedAcceleration >= 0.18 || RaytraceUtil.rayTrace(KillAura.mc.field_1724.method_5720(), 6.0, box.method_997(offset).method_1009(-0.5, -1.0, -0.5))) {
                this.back = true;
            }
        } else {
            if (this.speedAcceleration >= -0.01f) {
                float diff = Math.abs(class_3532.method_15393((float)(targetYaw - KillAura.mc.field_1724.method_36454())));
                this.speedAcceleration -= diff > 40.0f ? 0.04f : 0.01f;
            }
            if (this.speedAcceleration <= -0.01f) {
                this.back = false;
            }
        }
        float randomYaw = (float)ThreadLocalRandom.current().nextDouble(-this.RANDOM_STRENGTH, this.RANDOM_STRENGTH);
        float randomPitch = (float)ThreadLocalRandom.current().nextDouble(-this.RANDOM_STRENGTH, this.RANDOM_STRENGTH);
        float smoothVal = Math.min(Math.max(this.speedAcceleration, -1.0f), 1.0f);
        float changeYaw = class_3532.method_15393((float)((targetYaw += randomYaw) - KillAura.mc.field_1724.method_36454())) * smoothVal;
        float changePitch = ((targetPitch += randomPitch) - KillAura.mc.field_1724.method_36455()) * (smoothVal / 2.0f);
        Rotation smoothRot = new Rotation(KillAura.mc.field_1724.method_36454() + changeYaw, class_3532.method_15363((float)(KillAura.mc.field_1724.method_36455() + changePitch), (float)-90.0f, (float)90.0f));
        RotationComponent.update(smoothRot, 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
        this.lastYaw = smoothRot.getYaw();
        this.lastPitch = smoothRot.getPitch();
    }

    @Compile
    private class_243 resolveMultipoint(class_1309 target, class_243 point, double range) {
        if (!((Boolean)this.smartAim.getValue()).booleanValue() || target == null) {
            return point;
        }
        return BestPoint.getNearestVisiblePoint((class_1297)target, point, range);
    }

    @Compile
    private void updateTestRotation(class_1309 target) {
        if (KillAura.mc.field_1724 == null || target == null) {
            return;
        }
        if (this.testRotationTarget != target) {
            this.resetTestRotationState();
            this.testRotationTarget = target;
        }
        this.testSwayTime += 0.048 + Math.random() * 0.01;
        this.testPitchSwayTime += 0.035 + Math.random() * 0.01;
        class_243 aim = this.resolveMultipoint(target, BestPoint.getPoint((class_1297)target), 6.0);
        if (ElytraTargetTest.getInstance().shouldPredict(target)) {
            aim = ElytraTargetTest.getInstance().predict(target);
        }
        class_241 raw = RotationUtil.calculate(KillAura.mc.field_1724.method_33571(), aim);
        float targetYaw = raw.field_1343;
        float targetPitch = raw.field_1342;
        if (Float.isNaN(this.testCurYaw)) {
            this.testCurYaw = targetYaw;
            this.testCurPitch = targetPitch;
            this.testVelYaw = 0.0f;
            this.testVelPitch = 0.0f;
        }
        float deltaYaw = class_3532.method_15393((float)(targetYaw - this.testCurYaw));
        float deltaPitch = targetPitch - this.testCurPitch;
        float dist = (float)Math.hypot(deltaYaw, deltaPitch);
        float tension = 0.25f + (float)(Math.sin(this.testSwayTime * 0.1) * 0.05);
        float damp = 0.55f + (float)(Math.cos(this.testPitchSwayTime * 0.1) * 0.05);
        float adaptiveStiff = tension * class_3532.method_15363((float)(dist / 20.0f), (float)0.4f, (float)1.8f);
        this.testVelYaw = this.testVelYaw * damp + deltaYaw * adaptiveStiff;
        this.testVelPitch = this.testVelPitch * damp + deltaPitch * adaptiveStiff;
        float maxSpeed = 32.0f + (float)(Math.random() * 5.0);
        this.testVelYaw = class_3532.method_15363((float)this.testVelYaw, (float)(-maxSpeed), (float)maxSpeed);
        this.testVelPitch = class_3532.method_15363((float)this.testVelPitch, (float)(-maxSpeed), (float)maxSpeed);
        this.testCurYaw += this.testVelYaw;
        this.testCurPitch = class_3532.method_15363((float)(this.testCurPitch + this.testVelPitch), (float)-89.9f, (float)89.9f);
        float swayYaw = (float)(Math.sin(this.testSwayTime * 0.65) * 0.09) + (float)(Math.sin(this.testSwayTime * 1.85) * 0.03) + (float)((Math.random() - 0.5) * 0.04);
        float swayPitch = (float)(Math.sin(this.testPitchSwayTime * 0.7) * 0.05) + (float)((Math.random() - 0.5) * 0.03);
        float outYaw = class_3532.method_15393((float)(this.testCurYaw + swayYaw));
        float outPitch = class_3532.method_15363((float)(this.testCurPitch + swayPitch), (float)-89.9f, (float)89.9f);
        Rotation output = this.applyTestGcd(outYaw, outPitch);
        RotationComponent.update(output, 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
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
            float deltaYaw = class_3532.method_15393((float)(yaw - this.testLastSentYaw));
            float deltaPitch = pitch - this.testLastSentPitch;
            deltaYaw = (float)((double)Math.round((double)deltaYaw / gcd) * gcd);
            deltaPitch = (float)((double)Math.round((double)deltaPitch / gcd) * gcd);
            yaw = class_3532.method_15393((float)(this.testLastSentYaw + deltaYaw));
            pitch = class_3532.method_15363((float)(this.testLastSentPitch + deltaPitch), (float)-90.0f, (float)90.0f);
        } else {
            yaw = (float)((double)Math.round((double)yaw / gcd) * gcd);
            pitch = (float)((double)Math.round((double)pitch / gcd) * gcd);
        }
        this.testLastSentYaw = yaw;
        this.testLastSentPitch = pitch;
        return new Rotation(class_3532.method_15393((float)yaw), class_3532.method_15363((float)pitch, (float)-90.0f, (float)90.0f));
    }

    private double getTestGcd() {
        if (KillAura.mc.field_1690 == null) {
            return 0.0;
        }
        double sensitivity = (Double)KillAura.mc.field_1690.method_42495().method_41753();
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
    private void updateSlopRotation(class_1309 target) {
        if (KillAura.mc.field_1724 == null || target == null) {
            return;
        }
        if (this.slopTarget != null && this.slopTarget != target) {
            this.resetSlopRotationState();
        }
        boolean attackReady = KillAura.mc.field_1724.method_7261(1.0f) >= 0.95f;
        class_243 aimPoint = this.getSlopAimPoint(target);
        class_241 angles = RotationUtil.calculate(KillAura.mc.field_1724.method_33571(), aimPoint);
        this.updateSlopRotation(new Rotation(angles.field_1343, angles.field_1342), target.method_5628(), attackReady, target);
    }

    private void updateSlopRotation(Rotation rotation, int entityId, boolean attackReady, class_1309 target) {
        float maxPitch;
        float maxYaw;
        float smoothYawFactor;
        boolean elytra = KillAura.mc.field_1724.method_6128();
        float elytraSpeed = this.getSlopElytraSpeedMultiplier(elytra, target);
        float targetYaw = rotation.getYaw();
        float targetPitch = rotation.getPitch();
        float baseYaw = this.lastYaw;
        float basePitch = this.lastPitch;
        float yawDistance = Math.abs(class_3532.method_15393((float)(targetYaw - baseYaw)));
        float pitchDistance = Math.abs(targetPitch - basePitch);
        boolean crosshairInside = this.isSlopCrosshairInsideTarget(target, -0.1, -0.2, -0.1);
        float randomTiny = (float)ThreadLocalRandom.current().nextDouble(-0.004f, 0.004f);
        double time = (double)System.currentTimeMillis() / (elytra ? 52.0 : 64.0);
        float waveA = (float)Math.sin(time + (double)((float)entityId * 0.18f));
        float wavePositive = Math.max((float)Math.sin(time * 0.92 + (double)((float)entityId * 0.14f)), 0.0f);
        float waveB = (float)Math.cos(time * 1.46 + (double)((float)entityId * 0.09f));
        float waveC = (float)Math.sin(time * 2.35 + (double)((float)entityId * 0.31f));
        float yawFactor = class_3532.method_15363((float)(yawDistance / (elytra ? 54.0f : 28.0f)), (float)0.0f, (float)1.0f);
        float pitchFactor = class_3532.method_15363((float)(pitchDistance / (elytra ? 22.0f : 13.0f)), (float)0.0f, (float)1.0f);
        float yawSign = Math.signum(class_3532.method_15393((float)(targetYaw - baseYaw)));
        if (!this.slopAccelerating || this.slopTarget != target) {
            this.slopAccelerating = true;
            this.slopTarget = target;
            this.slopSmoothedYaw = baseYaw;
            this.slopSmoothedPitch = basePitch;
            this.slopYawVelocity = yawSign * class_3532.method_15363((float)(yawDistance * 0.0085f), (float)0.0f, (float)(elytra ? 0.92f : 0.46f));
            this.slopPitchVelocity = Math.signum(targetPitch - basePitch) * class_3532.method_15363((float)(pitchDistance * 0.0048f), (float)0.0f, (float)(elytra ? 0.18f : 0.085f));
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
        this.slopSmoothedYaw += class_3532.method_15393((float)(targetYaw - this.slopSmoothedYaw)) * Math.min(smoothYawFactor, 1.0f);
        this.slopSmoothedPitch += (targetPitch - this.slopSmoothedPitch) * Math.min(smoothPitchFactor, 1.0f);
        float progress = class_3532.method_15363((float)this.slopAccelerationProgress, (float)0.0f, (float)(elytra ? Math.min(0.78f * elytraSpeed, 1.0f) : 0.58f));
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
        float deltaYaw = class_3532.method_15393((float)(wantedYaw - baseYaw));
        float deltaPitch = wantedPitch - basePitch;
        float f4 = elytra ? 120.0f * elytraSpeed : (maxYaw = (attackReady ? 82.0f : 58.0f) + yawFactor * 34.0f);
        float f5 = elytra ? 48.0f * elytraSpeed : (maxPitch = (attackReady ? 32.0f : 23.0f) + pitchFactor * 12.0f);
        if (crosshairInside) {
            maxYaw *= 0.9f;
            maxPitch *= 0.84f;
        }
        deltaYaw = class_3532.method_15363((float)deltaYaw, (float)(-maxYaw), (float)maxYaw);
        deltaPitch = class_3532.method_15363((float)deltaPitch, (float)(-maxPitch), (float)maxPitch);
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
        outPitch = class_3532.method_15363((float)outPitch, (float)-89.0f, (float)89.0f);
        Rotation output = new Rotation(outYaw, outPitch);
        RotationComponent.update(output, 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, false);
        this.lastYaw = output.getYaw();
        this.lastPitch = output.getPitch();
    }

    private class_243 getSlopAimPoint(class_1309 target) {
        class_243 point = this.createSlopWorldAimPoint((class_1297)target);
        if (KillAura.mc.field_1724 != null && KillAura.mc.field_1724.method_6128() && target.method_6128() && ElytraTargetTest.getInstance().shouldPredict(target)) {
            class_243 predicted = ElytraTargetTest.getInstance().predict(target);
            point = point.method_1019(predicted.method_1020(target.method_5829().method_1005()));
        }
        return point;
    }

    private class_243 createSlopWorldAimPoint(class_1297 target) {
        class_243 class_2432;
        class_1309 living;
        class_238 box = target.method_5829();
        double width = box.field_1320 - box.field_1323;
        double height = box.field_1325 - box.field_1322;
        double depth = box.field_1324 - box.field_1321;
        double centerX = box.field_1323 + width / 2.0;
        double centerZ = box.field_1321 + depth / 2.0;
        boolean gliding = target instanceof class_1309 && (living = (class_1309)target).method_6128();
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
        double speedWave = 1.0 + Math.sin(this.slopInfinityPhase * 0.7 + (double)target.method_5628() * 0.13) * 0.32 + Math.cos(this.slopInfinityPhase * 1.9) * 0.16;
        this.slopInfinityPhase += this.slopInfinitySpeed * class_3532.method_15350((double)speedWave, (double)0.48, (double)1.58) * elapsedTicks;
        double routeX = Math.sin(this.slopInfinityPhase) * 0.44;
        double routeY = Math.sin(this.slopInfinityPhase * 2.0) * (gliding ? 0.28 : 0.31);
        double routeZ = Math.cos(this.slopInfinityPhase) * Math.sin(this.slopInfinityPhase) * 0.26;
        double tremorX = Math.sin(this.slopInfinityPhase * 5.2 + (double)target.method_5628()) * (gliding ? 0.025 : 0.018);
        double tremorY = Math.cos(this.slopInfinityPhase * 4.6 + (double)target.method_5628() * 0.4) * (gliding ? 0.02 : 0.016);
        double tremorZ = Math.cos(this.slopInfinityPhase * 4.9 + (double)target.method_5628() * 0.7) * (gliding ? 0.025 : 0.018);
        this.slopAimOffsetX = class_3532.method_15350((double)(routeX + tremorX), (double)-0.46, (double)0.46);
        this.slopAimOffsetY = class_3532.method_15350((double)(routeY + tremorY), (double)(gliding ? -0.44 : -0.36), (double)(gliding ? 0.34 : 0.36));
        this.slopAimOffsetZ = class_3532.method_15350((double)(routeZ + tremorZ), (double)-0.46, (double)0.46);
        double baseHeight = gliding ? 0.62 : 0.62;
        double x = centerX + this.slopAimOffsetX * width;
        double y = box.field_1322 + height * class_3532.method_15350((double)(baseHeight + this.slopAimOffsetY), (double)0.24, (double)0.92);
        double z = centerZ + this.slopAimOffsetZ * depth;
        class_243 point = new class_243(class_3532.method_15350((double)x, (double)(box.field_1323 + width * 0.08), (double)(box.field_1320 - width * 0.08)), class_3532.method_15350((double)y, (double)(box.field_1322 + height * 0.12), (double)(box.field_1325 - height * 0.04)), class_3532.method_15350((double)z, (double)(box.field_1321 + depth * 0.08), (double)(box.field_1324 - depth * 0.08)));
        if (target instanceof class_1309) {
            class_1309 living2 = (class_1309)target;
            class_2432 = this.resolveMultipoint(living2, point, KillAura.mc.field_1724 != null && KillAura.mc.field_1724.method_6128() ? 50.0 : (double)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue()));
        } else {
            class_2432 = point;
        }
        return class_2432;
    }

    private float getSlopElytraSpeedMultiplier(boolean elytra, class_1309 target) {
        if (!(elytra && target != null && target.method_6128() && ((Boolean)this.slopElytraAcceleration.getValue()).booleanValue())) {
            return 1.0f;
        }
        return ((Float)this.slopAccelerationMultiplier.getValue()).floatValue();
    }

    private boolean isSlopCrosshairInsideTarget(class_1309 target, double x, double y, double z) {
        if (KillAura.mc.field_1724 == null || KillAura.mc.field_1687 == null || target == null) {
            return false;
        }
        boolean elytraRotation = KillAura.mc.field_1724.method_6128() && target.method_6128();
        double range = elytraRotation ? 50.0 : (double)(((Float)this.distance.getValue()).floatValue() + ((Float)this.preRotation.getValue()).floatValue());
        class_243 start = KillAura.mc.field_1724.method_5836(1.0f);
        class_243 end = start.method_1019(KillAura.mc.field_1724.method_5828(1.0f).method_1021(range));
        class_238 box = target.method_5829().method_1009(x, y, z);
        if (elytraRotation && ElytraTargetTest.getInstance().shouldPredict(target)) {
            class_243 predicted = ElytraTargetTest.getInstance().predict(target);
            box = box.method_997(predicted.method_1020(box.method_1005()));
        }
        return box.method_992(start, end).isPresent();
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
        if (KillAura.mc.field_1724 != null) {
            if (KillAura.mc.field_1690.method_31044() == class_5498.field_26666) {
                this.slopSmoothedYaw = KillAura.mc.field_1773.method_19418().method_19330() - 180.0f;
                this.slopSmoothedPitch = -KillAura.mc.field_1773.method_19418().method_19329();
            } else {
                this.slopSmoothedYaw = KillAura.mc.field_1773.method_19418().method_19330();
                this.slopSmoothedPitch = KillAura.mc.field_1773.method_19418().method_19329();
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
        if (KillAura.mc.field_1690 == null) {
            return 0.0f;
        }
        float factor = (float)((Double)KillAura.mc.field_1690.method_42495().method_41753() * 0.6 + 0.2);
        return factor * factor * factor * 8.0f * 0.15f;
    }

    @Compile
    private float applyGCD(float deltaRotation) {
        float sensitivity = (float)((Double)KillAura.mc.field_1690.method_42495().method_41753() * (double)0.6f + (double)0.2f);
        float multiplier = sensitivity * sensitivity * sensitivity * 8.0f * 0.15f;
        return (float)Math.round(deltaRotation / multiplier) * multiplier;
    }

    @Compile
    private void updateAssistRotation(class_1309 target) {
        if (target == null) {
            return;
        }
        boolean elytraDuel = KillAura.mc.field_1724.method_6128();
        if (!elytraDuel && System.currentTimeMillis() - lastPhysicalMoveTime > 100L) {
            return;
        }
        if (System.currentTimeMillis() - lastPhysicalMoveTime < 100L) {
            this.lastYaw = KillAura.mc.field_1724.method_36454();
            this.lastPitch = KillAura.mc.field_1724.method_36455();
        }
        class_243 point = this.resolveMultipoint(target, BestPoint.getPoint((class_1297)target), 6.0);
        if (elytraDuel && ElytraTargetTest.getInstance().shouldPredict(target)) {
            point = ElytraTargetTest.getInstance().predict(target);
        }
        class_243 eyePos = KillAura.mc.field_1724.method_33571();
        double deltaX = point.field_1352 - eyePos.field_1352;
        double deltaY = point.field_1351 - eyePos.field_1351;
        double deltaZ = point.field_1350 - eyePos.field_1350;
        double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        float targetYaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
        float targetPitch = (float)(-Math.toDegrees(Math.atan2(deltaY, distance)));
        float radius = ((Float)this.assistRadius.getValue()).floatValue();
        class_238 box = target.method_5829();
        boolean isAimed = RaytraceUtil.rayTrace(KillAura.mc.field_1724.method_5720(), 6.0, box.method_1009((double)radius, (double)radius, (double)radius));
        float speed = isAimed ? ((Float)this.assistSpeedAimed.getValue()).floatValue() * 0.25f : (KillAura.mc.field_1724.method_6128() ? ElytraTargetTest.getInstance().getAssistElytraSpeed() * 4.0f : (KillAura.mc.field_1724.method_24828() ? ((Float)this.assistSpeedGround.getValue()).floatValue() * 0.25f : ((Float)this.assistSpeedAir.getValue()).floatValue() * 0.25f));
        float cooldownMultiplier = KillAura.mc.field_1724.method_7261(0.5f) > 0.85f ? 1.2f : 0.4f;
        speed *= cooldownMultiplier;
        if (!RaytraceUtil.rayTrace(KillAura.mc.field_1724.method_5720(), 6.0, box.method_1009((double)(radius + 0.1f), (double)(radius + 0.1f), (double)(radius + 0.1f)))) {
            this.speedAcceleration += 5.0E-4f * cooldownMultiplier;
        } else if (this.speedAcceleration >= -0.01f) {
            this.speedAcceleration -= 4.0E-4f;
        }
        float smooth = Math.max(this.speedAcceleration, 0.0f);
        float yawDelta = class_3532.method_15393((float)(targetYaw - this.lastYaw));
        float pitchDelta = targetPitch - this.lastPitch;
        float clampedYawDelta = class_3532.method_15363((float)yawDelta, (float)(-(speed += smooth + (float)((Math.random() - 0.5) * 0.02))), (float)speed);
        float clampedPitchDelta = class_3532.method_15363((float)pitchDelta, (float)(-speed), (float)speed);
        float newYaw = this.lastYaw + clampedYawDelta;
        float newPitch = class_3532.method_15363((float)(this.lastPitch + clampedPitchDelta), (float)-89.9f, (float)89.9f);
        float gcd = GCDFixer.getGCDValue();
        if (gcd > 0.0f) {
            newYaw = this.lastYaw + (float)Math.round((newYaw - this.lastYaw) / gcd) * gcd;
            newPitch = this.lastPitch + (float)Math.round((newPitch - this.lastPitch) / gcd) * gcd;
        }
        Rotation smoothRot = new Rotation(newYaw, newPitch);
        RotationComponent.update(smoothRot, 360.0f, 360.0f, 360.0f, 360.0f, 0, 1, (Boolean)this.clientLook.getValue());
        this.lastYaw = smoothRot.getYaw();
        this.lastPitch = smoothRot.getPitch();
    }

    @Override
    public void onEvent() {
        EventListener gameLoop = GameLoopEvent.getInstance().subscribe(new Listener<GameLoopEvent>(this::onGameUpdate));
        EventListener sprint = SprintEvent.getInstance().subscribe(new Listener<SprintEvent.SprintEventData>(this::onChangeSprint));
        EventListener move = MovementInputEvent.getInstance().subscribe(new Listener<MovementInputEvent.MovementInputEventData>(this::onMoveInput));
        EventListener tick = TickEvent.getInstance().subscribe(new Listener<TickEvent>(this::onUpdate));
        this.addEvents(gameLoop, sprint, move, tick);
    }

    @Override
    public void onEnable() {
        this.target = null;
        this.lastTargetHoldTime = 0L;
        this.razvorotikTicks = 0;
        this.resetPizdecRotationState();
        this.resetTestRotationState();
        this.resetSlopRotationState();
        this.polarCooldownTimer.reset();
        if (KillAura.mc.field_1724 != null) {
            this.lastYaw = KillAura.mc.field_1724.method_36454();
            this.lastPitch = KillAura.mc.field_1724.method_36455();
        }
        super.onEnable();
    }

    public class_1309 getTarget() {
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

    @Override
    public void onDisable() {
        this.target = null;
        this.lastTargetHoldTime = 0L;
        this.ticksToAttack = 0;
        this.speedAcceleration = 0.0f;
        this.razvorotikTicks = 0;
        this.resetPizdecRotationState();
        this.resetTestRotationState();
        this.resetSlopRotationState();
        ElytraTargetTest.getInstance().resetState();
        super.onDisable();
    }

    @Environment(value=EnvType.CLIENT)
    private record TargetCandidate(class_1309 entity, double health, double distance) {
    }
}
