package evil.hatred.client.services;

import com.google.gson.Gson;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.GameLoopEvent;
import evil.hatred.api.event.events.player.world.AttackEvent;
import evil.hatred.api.system.backend.ClientInfo;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.client.input.Input;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AimRecordService implements QuickImports {
    private static final AimRecordService INSTANCE = new AimRecordService();
    private static final Gson GSON = new Gson();
    private static final double RECORD_RANGE = 5.0;
    private static final float MAX_RECORD_ANGLE = 95.0F;
    private static final long OTND_MAGIC = 0x4F4E455441504E44L;
    private static final int OTND_VERSION = 3;
    private static final int OTND_HEADER_SIZE = 40;
    private static final int OTND_RECORD_SIZE = 168;
    private static final int OTND_FLAG_CONTINUOUS = 1;
    private static final int OTND_FLAG_SELF_ON_GROUND = 1 << 1;
    private static final int OTND_FLAG_SELF_FALL_FLYING = 1 << 2;
    private static final int OTND_FLAG_TARGET_ON_GROUND = 1 << 3;
    private static final int OTND_FLAG_TARGET_FALL_FLYING = 1 << 4;
    private static final int OTND_FLAG_IN_ATTACK_RANGE = 1 << 5;
    private static final int OTND_FLAG_RAY_HIT = 1 << 6;
    private static final int OTND_FLAG_ATTACK_PERFORMED = 1 << 7;
    private static final int OTND_FLAG_TARGET_VISIBLE = 1 << 8;
    private static final int OTND_FLAG_SELF_SPRINTING = 1 << 9;
    private static final int OTND_FLAG_SELF_USING_ITEM = 1 << 10;
    private static final int OTND_FLAG_SMOOTH_CAMERA = 1 << 11;
    private static final int OTND_FLAG_SCOPING = 1 << 12;
    private static final int OTND_FLAG_INVERT_Y = 1 << 14;
    private static final int OTND_FLAG_TARGET_SWITCH = 1 << 15;

    private final Path dataDir = Path.of(ClientInfo.CONFIG_PATH_AI_MODELS);
    private final Path samplesFile = dataDir.resolve("record_default.jsonl");
    private final Path otndSamplesFile = dataDir.resolve("record_default.otnd");
    private final List<AimSample> pendingSamples = new ArrayList<>();
    private final List<OtndSample> pendingOtndSamples = new ArrayList<>();

    private boolean recording;
    private boolean loaded;
    private LivingEntity focusedTarget;
    private long focusedUntil;
    private long lastAttackEventTime;
    private boolean attackThisTick;
    private int sessionSamples;
    private int sessionAttacks;
    private int totalSamplesOnDisk;
    private float previousYaw;
    private float previousPitch;
    private float previousTargetYaw;
    private float previousTargetPitch;
    private float previousTurnX;
    private float previousTurnY;
    private float previousPreviousTurnX;
    private float previousPreviousTurnY;
    private long previousFrameNanos;
    private int targetAgeTicks;
    private int previousTargetId = Integer.MIN_VALUE;
    private int previousRecordTick = Integer.MIN_VALUE;
    private long previousRecordElapsedNanos;
    private float previousRecordSensitivity;
    private boolean hasPreviousRotation;
    private long otndRecordStartedAtMs;
    private long otndRecordStartedAtNanos;
    private int otndRecordSequence = 1;
    private boolean otndRecordBreakPending = true;
    private double pendingMouseTurnX;
    private double pendingMouseTurnY;
    private int pendingMouseTurnSamples;

    private AimRecordService() {
    }

    public static AimRecordService getInstance() {
        return INSTANCE;
    }

    public void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            Files.createDirectories(dataDir);
        } catch (IOException exception) {
            System.err.println("Failed to create aim record directory: " + exception.getMessage());
        }
        totalSamplesOnDisk = countSamplesOnDisk();
        GameLoopEvent.getInstance().subscribe(new Listener<GameLoopEvent>(event -> onFrame()));
        AttackEvent.getInstance().subscribe(new Listener<AttackEvent.AttackEventData>(this::onAttack));
    }

    public void start() {
        recording = true;
        pendingSamples.clear();
        pendingOtndSamples.clear();
        sessionSamples = 0;
        sessionAttacks = 0;
        focusedTarget = null;
        focusedUntil = 0L;
        attackThisTick = false;
        hasPreviousRotation = false;
        previousTargetId = Integer.MIN_VALUE;
        previousRecordTick = Integer.MIN_VALUE;
        previousRecordElapsedNanos = 0L;
        previousRecordSensitivity = currentSensitivity();
        otndRecordStartedAtMs = System.currentTimeMillis();
        otndRecordStartedAtNanos = System.nanoTime();
        otndRecordSequence = 1;
        otndRecordBreakPending = true;
        clearPendingMouseTurns();
    }

    public int stop() {
        recording = false;
        flushSamples(samplesFile);
        flushOtndSamples(otndSamplesFile);
        resetRuntimeState();
        return sessionSamples;
    }

    public void pause() {
        recording = false;
        resetRuntimeState();
    }

    public void resume() {
        recording = true;
        resetRuntimeState();
        otndRecordStartedAtNanos = System.nanoTime();
    }

    public void recordMouseTurn(double yawTurn, double pitchTurn) {
        if (!recording) {
            return;
        }
        pendingMouseTurnX += yawTurn;
        pendingMouseTurnY += pitchTurn;
        pendingMouseTurnSamples++;
    }

    public SaveResult save(String name) {
        recording = false;
        String safeName = sanitizeName(name);
        Path targetFile = samplesPath(safeName);
        Path otndTargetFile = otndSamplesPath(safeName);
        flushSamples(targetFile);
        flushOtndSamples(otndTargetFile);
        resetRuntimeState();
        totalSamplesOnDisk = countSamplesOnDisk(targetFile);
        return new SaveResult(safeName, sessionSamples, targetFile, otndTargetFile);
    }

    public void clear() {
        recording = false;
        pendingSamples.clear();
        pendingOtndSamples.clear();
        sessionSamples = 0;
        sessionAttacks = 0;
        totalSamplesOnDisk = 0;
        resetRuntimeState();
        try {
            Files.deleteIfExists(samplesFile);
            Files.deleteIfExists(otndSamplesFile);
        } catch (IOException exception) {
            System.err.println("Failed to clear aim record data: " + exception.getMessage());
        }
    }

    public Rotation nextRotation(Rotation currentRotation, LivingEntity target) {
        return null;
    }

    public Rotation nextRotation(Rotation currentRotation, LivingEntity target, boolean canAttack) {
        return null;
    }

    public boolean isRecording() {
        return recording;
    }

    public boolean hasProfile() {
        return false;
    }

    public int getSessionSamples() {
        return sessionSamples;
    }

    public int getSessionAttacks() {
        return sessionAttacks;
    }

    public int getTotalSamplesOnDisk() {
        return totalSamplesOnDisk + pendingSamples.size();
    }

    public boolean hasPendingSamples() {
        return !pendingSamples.isEmpty() || !pendingOtndSamples.isEmpty();
    }

    public Path samplesPath(String name) {
        return dataDir.resolve("record_" + sanitizeName(name) + ".jsonl");
    }

    public Path otndSamplesPath(String name) {
        return dataDir.resolve("record_" + sanitizeName(name) + ".otnd");
    }

    public List<String> getRecordNames() {
        if (!Files.exists(dataDir)) {
            return List.of();
        }
        try (var files = Files.list(dataDir)) {
            return files
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.startsWith("record_") && name.endsWith(".jsonl"))
                    .map(name -> name.substring("record_".length(), name.length() - ".jsonl".length()))
                    .sorted(String::compareToIgnoreCase)
                    .toList();
        } catch (IOException exception) {
            return List.of();
        }
    }

    private void onAttack(AttackEvent.AttackEventData event) {
        if (!recording || !(event.entity() instanceof LivingEntity living)) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastAttackEventTime < 25L) {
            return;
        }

        lastAttackEventTime = now;
        focusedTarget = living;
        focusedUntil = now + 2500L;
        attackThisTick = true;
        sessionAttacks++;
    }

    private void onFrame() {
        if (!recording || mc.player == null || mc.world == null) {
            return;
        }

        if (mc.currentScreen != null) {
            resetRuntimeState();
            return;
        }

        LivingEntity target = resolveRecordTarget();
        if (target == null) {
            resetRuntimeState();
            return;
        }

        float yaw = mc.player.getYaw();
        float pitch = mc.player.getPitch();
        int tick = mc.player.age;
        if (previousRecordTick == tick) {
            return;
        }

        long nowNanos = System.nanoTime();
        long elapsedNanos = Math.max(0L, nowNanos - otndRecordStartedAtNanos);
        float sensitivity = currentSensitivity();
        Rotation targetRotation = rotationTo(target.getBoundingBox().getCenter());

        boolean continuous = hasPreviousRotation
                && previousTargetId == target.getId()
                && previousRecordTick != Integer.MIN_VALUE
                && tick == previousRecordTick + 1
                && elapsedNanos - previousRecordElapsedNanos >= 25_000_000L
                && elapsedNanos - previousRecordElapsedNanos <= 100_000_000L
                && Math.abs(sensitivity - previousRecordSensitivity) <= 1.0E-6F;
        if (!continuous && sessionSamples > 0) {
            otndRecordSequence++;
        }

        float dt = previousFrameNanos == 0L ? 0.05F : (nowNanos - previousFrameNanos) / 1_000_000_000.0F;
        dt = MathHelper.clamp(dt, 0.025F, 0.1F);
        float moveYaw = continuous ? MathHelper.wrapDegrees(yaw - previousYaw) : 0.0F;
        float movePitch = continuous ? pitch - previousPitch : 0.0F;
        float turnX = continuous ? currentTurnX(moveYaw) : 0.0F;
        float turnY = continuous ? currentTurnY(movePitch) : 0.0F;
        float errorYaw = MathHelper.wrapDegrees(targetRotation.getYaw() - previousYaw);
        float errorPitch = targetRotation.getPitch() - previousPitch;
        float errorAngle = (float) Math.hypot(errorYaw, errorPitch);
        AimPointSample aimPoint = captureAimPoint(target, new Rotation(yaw, pitch));

        if (errorAngle <= MAX_RECORD_ANGLE && Math.abs(moveYaw) <= 80.0F && Math.abs(movePitch) <= 80.0F) {
            pendingSamples.add(new AimSample(
                    errorYaw,
                    errorPitch,
                    moveYaw,
                    movePitch,
                    (float) mc.player.getEyePos().distanceTo(target.getBoundingBox().getCenter()),
                    mc.player.getAttackCooldownProgress(0.5F),
                    attackThisTick,
                    mc.player.isOnGround(),
                    mc.player.isSprinting(),
                    aimPoint.valid,
                    aimPoint.x,
                    aimPoint.y,
                    aimPoint.z
            ));
        }

        OtndSample otndSample = captureOtndSample(
                target,
                yaw,
                pitch,
                targetRotation,
                moveYaw,
                movePitch,
                turnX,
                turnY,
                tick,
                continuous ? pendingMouseTurnSamples : 0,
                continuous,
                !continuous || otndRecordBreakPending,
                elapsedNanos,
                sensitivity
        );
        if (otndSample != null) {
            pendingOtndSamples.add(otndSample);
            sessionSamples++;
        }

        clearPendingMouseTurns();
        previousPreviousTurnX = previousTurnX;
        previousPreviousTurnY = previousTurnY;
        previousTurnX = moveYaw;
        previousTurnY = movePitch;
        previousTargetYaw = targetRotation.getYaw();
        previousTargetPitch = targetRotation.getPitch();
        previousFrameNanos = nowNanos;
        targetAgeTicks++;
        previousYaw = yaw;
        previousPitch = pitch;
        previousTargetId = target.getId();
        previousRecordTick = tick;
        previousRecordElapsedNanos = elapsedNanos;
        previousRecordSensitivity = sensitivity;
        otndRecordBreakPending = false;
        hasPreviousRotation = true;
        attackThisTick = false;
    }

    private OtndSample captureOtndSample(
            LivingEntity target,
            float currentYaw,
            float currentPitch,
            Rotation targetRotation,
            float deltaYaw,
            float deltaPitch,
            float turnX,
            float turnY,
            int tick,
            int turnSamples,
            boolean continuous,
            boolean targetSwitch,
            long elapsedNanos,
            float sensitivity
    ) {
        if (mc.player == null || target == null || targetRotation == null) {
            return null;
        }

        Box box = target.getBoundingBox();
        Vec3d eye = mc.player.getEyePos();
        Vec3d aim = box.getCenter();
        Vec3d selfVelocity = mc.player.getVelocity();
        Vec3d targetVelocity = target.getVelocity();
        int flags = otndRecordFlags(target, new Rotation(currentYaw, currentPitch), continuous, targetSwitch);
        if (!allFinite(new float[]{
                currentYaw, currentPitch, deltaYaw, deltaPitch, turnX, turnY,
                targetRotation.getYaw(), targetRotation.getPitch(),
                (float) (aim.x - eye.x), (float) (aim.y - eye.y), (float) (aim.z - eye.z),
                (float) (box.minX - eye.x), (float) (box.minY - eye.y), (float) (box.minZ - eye.z),
                (float) (box.maxX - eye.x), (float) (box.maxY - eye.y), (float) (box.maxZ - eye.z),
                (float) selfVelocity.x, (float) selfVelocity.y, (float) selfVelocity.z,
                (float) targetVelocity.x, (float) targetVelocity.y, (float) targetVelocity.z,
                sensitivity
        })) {
            return null;
        }

        return new OtndSample(
                otndRecordSequence,
                tick,
                turnSamples,
                flags,
                elapsedNanos,
                target.getUuid().getMostSignificantBits(),
                target.getUuid().getLeastSignificantBits(),
                currentYaw,
                currentPitch,
                deltaYaw,
                deltaPitch,
                turnX,
                turnY,
                targetRotation.getYaw(),
                targetRotation.getPitch(),
                (float) (aim.x - eye.x),
                (float) (aim.y - eye.y),
                (float) (aim.z - eye.z),
                (float) (box.minX - eye.x),
                (float) (box.minY - eye.y),
                (float) (box.minZ - eye.z),
                (float) (box.maxX - eye.x),
                (float) (box.maxY - eye.y),
                (float) (box.maxZ - eye.z),
                (float) selfVelocity.x,
                (float) selfVelocity.y,
                (float) selfVelocity.z,
                (float) targetVelocity.x,
                (float) targetVelocity.y,
                (float) targetVelocity.z,
                sensitivity,
                mc.player.getAttackCooldownProgress(0.5F),
                mc.player.fallDistance,
                attackReadiness(),
                inputForward(),
                inputBackward(),
                inputLeft(),
                inputRight(),
                inputJump()
        );
    }

    private LivingEntity resolveRecordTarget() {
        long now = System.currentTimeMillis();
        if (focusedTarget != null && focusedTarget.isAlive() && now <= focusedUntil) {
            return focusedTarget;
        }
        focusedTarget = null;
        if (mc.player == null || mc.world == null) {
            return null;
        }

        Vec3d eye = mc.player.getEyePos();
        Rotation current = new Rotation(mc.player.getYaw(), mc.player.getPitch());
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || living == mc.player || !living.isAlive()) {
                continue;
            }
            if (living instanceof PlayerEntity player && player.isSpectator()) {
                continue;
            }
            double distance = eye.distanceTo(living.getBoundingBox().getCenter());
            if (distance > RECORD_RANGE) {
                continue;
            }
            Rotation targetRotation = rotationTo(living.getBoundingBox().getCenter());
            float yawDiff = Math.abs(MathHelper.wrapDegrees(targetRotation.getYaw() - current.getYaw()));
            float pitchDiff = Math.abs(targetRotation.getPitch() - current.getPitch());
            double score = yawDiff + pitchDiff + distance * 2.0;
            if (score < bestScore) {
                bestScore = score;
                best = living;
            }
        }
        return best;
    }

    private AimPointSample captureAimPoint(LivingEntity target, Rotation rotation) {
        if (mc.player == null || target == null || rotation == null) {
            return new AimPointSample(false, 0.5F, 0.55F, 0.5F);
        }

        Box box = target.getBoundingBox();
        Vec3d start = mc.player.getEyePos();
        double range = Math.max(RECORD_RANGE, start.distanceTo(box.getCenter()) + 1.0);
        Vec3d end = start.add(rotation.toVector().multiply(range));
        var hit = box.raycast(start, end);
        if (hit.isEmpty()) {
            return new AimPointSample(false, 0.5F, 0.55F, 0.5F);
        }

        Vec3d point = hit.get();
        double width = Math.max(1.0E-6, box.maxX - box.minX);
        double height = Math.max(1.0E-6, box.maxY - box.minY);
        double depth = Math.max(1.0E-6, box.maxZ - box.minZ);
        return new AimPointSample(
                true,
                (float) MathHelper.clamp((point.x - box.minX) / width, 0.0, 1.0),
                (float) MathHelper.clamp((point.y - box.minY) / height, 0.0, 1.0),
                (float) MathHelper.clamp((point.z - box.minZ) / depth, 0.0, 1.0)
        );
    }

    private int otndRecordFlags(LivingEntity target, Rotation rotation, boolean continuous, boolean targetSwitch) {
        int flags = 0;
        if (continuous) flags |= OTND_FLAG_CONTINUOUS;
        if (mc.player.isOnGround()) flags |= OTND_FLAG_SELF_ON_GROUND;
        if (mc.player.isGliding()) flags |= OTND_FLAG_SELF_FALL_FLYING;
        if (target.isOnGround()) flags |= OTND_FLAG_TARGET_ON_GROUND;
        if (target.isGliding()) flags |= OTND_FLAG_TARGET_FALL_FLYING;
        if (mc.player.distanceTo(target) <= RECORD_RANGE) flags |= OTND_FLAG_IN_ATTACK_RANGE;
        if (rotationHitsTargetBox(target, rotation)) flags |= OTND_FLAG_RAY_HIT;
        if (attackThisTick) flags |= OTND_FLAG_ATTACK_PERFORMED;
        if (!target.isInvisibleTo(mc.player)) flags |= OTND_FLAG_TARGET_VISIBLE;
        if (mc.player.isSprinting()) flags |= OTND_FLAG_SELF_SPRINTING;
        if (mc.player.isUsingItem()) flags |= OTND_FLAG_SELF_USING_ITEM;
        if (mc.options.smoothCameraEnabled) flags |= OTND_FLAG_SMOOTH_CAMERA;
        if (mc.options.getPerspective().isFirstPerson() && mc.player.isUsingSpyglass()) flags |= OTND_FLAG_SCOPING;
        if (mc.options.getInvertYMouse().getValue()) flags |= OTND_FLAG_INVERT_Y;
        if (targetSwitch) flags |= OTND_FLAG_TARGET_SWITCH;
        return flags;
    }

    private boolean rotationHitsTargetBox(LivingEntity target, Rotation rotation) {
        if (mc.player == null || target == null || rotation == null) {
            return false;
        }
        Box box = target.getBoundingBox().expand(target.getTargetingMargin());
        Vec3d start = mc.player.getEyePos();
        double range = Math.max(RECORD_RANGE, start.distanceTo(box.getCenter()) + 1.0);
        Vec3d end = start.add(rotation.toVector().multiply(range));
        return box.raycast(start, end).isPresent();
    }

    private Rotation rotationTo(Vec3d point) {
        Vec3d eye = mc.player.getEyePos();
        double dx = point.x - eye.x;
        double dy = point.y - eye.y;
        double dz = point.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) MathHelper.clamp(-Math.toDegrees(Math.atan2(dy, horizontal)), -90.0, 90.0);
        return new Rotation(yaw, pitch);
    }

    private float currentSensitivity() {
        return mc == null || mc.options == null ? 0.5F : mc.options.getMouseSensitivity().getValue().floatValue();
    }

    private float currentTurnX(float fallbackDeltaYaw) {
        return pendingMouseTurnSamples > 0 ? (float) pendingMouseTurnX : fallbackDeltaYaw / 0.15F;
    }

    private float currentTurnY(float fallbackDeltaPitch) {
        return pendingMouseTurnSamples > 0 ? (float) pendingMouseTurnY : fallbackDeltaPitch / 0.15F;
    }

    private float attackReadiness() {
        return mc.player == null ? 0.0F : mc.player.getAttackCooldownProgress(0.5F);
    }

    private float inputForward() {
        Input input = mc.player == null ? null : mc.player.input;
        return input != null && input.playerInput.forward() ? 1.0F : 0.0F;
    }

    private float inputBackward() {
        Input input = mc.player == null ? null : mc.player.input;
        return input != null && input.playerInput.backward() ? 1.0F : 0.0F;
    }

    private float inputLeft() {
        Input input = mc.player == null ? null : mc.player.input;
        return input != null && input.playerInput.left() ? 1.0F : 0.0F;
    }

    private float inputRight() {
        Input input = mc.player == null ? null : mc.player.input;
        return input != null && input.playerInput.right() ? 1.0F : 0.0F;
    }

    private float inputJump() {
        Input input = mc.player == null ? null : mc.player.input;
        return input != null && input.playerInput.jump() ? 1.0F : 0.0F;
    }

    private boolean allFinite(float[] values) {
        for (float value : values) {
            if (!Float.isFinite(value)) {
                return false;
            }
        }
        return true;
    }

    private int countSamplesOnDisk() {
        return countSamplesOnDisk(samplesFile);
    }

    private int countSamplesOnDisk(Path file) {
        if (!Files.exists(file)) {
            return 0;
        }
        try (var lines = Files.lines(file)) {
            return (int) lines.count();
        } catch (IOException exception) {
            return 0;
        }
    }

    private void flushSamples(Path file) {
        if (pendingSamples.isEmpty()) {
            return;
        }
        try {
            Files.createDirectories(file.getParent());
            List<String> lines = pendingSamples.stream().map(GSON::toJson).toList();
            Files.write(file, lines, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            pendingSamples.clear();
            totalSamplesOnDisk = countSamplesOnDisk(file);
        } catch (IOException exception) {
            System.err.println("Failed to save aim samples: " + exception.getMessage());
        }
    }

    private void flushOtndSamples(Path file) {
        if (pendingOtndSamples.isEmpty()) {
            return;
        }
        try {
            Files.createDirectories(file.getParent());
            boolean writeHeader = !Files.exists(file) || Files.size(file) == 0L;
            ByteBuffer buffer = ByteBuffer.allocate((writeHeader ? OTND_HEADER_SIZE : 0) + pendingOtndSamples.size() * OTND_RECORD_SIZE)
                    .order(ByteOrder.BIG_ENDIAN);
            if (writeHeader) {
                buffer.putLong(OTND_MAGIC);
                buffer.putInt(OTND_VERSION);
                buffer.putInt(OTND_HEADER_SIZE);
                buffer.putInt(OTND_RECORD_SIZE);
                buffer.putLong(otndRecordStartedAtMs == 0L ? System.currentTimeMillis() : otndRecordStartedAtMs);
                buffer.putFloat(currentSensitivity());
                buffer.putFloat(0.05F);
                buffer.putInt(0);
            }
            for (OtndSample sample : pendingOtndSamples) {
                sample.write(buffer);
            }
            Files.write(file, buffer.array(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            pendingOtndSamples.clear();
        } catch (IOException exception) {
            System.err.println("Failed to save OTND aim samples: " + exception.getMessage());
        }
    }

    private void resetRuntimeState() {
        focusedTarget = null;
        focusedUntil = 0L;
        attackThisTick = false;
        previousTargetId = Integer.MIN_VALUE;
        previousRecordTick = Integer.MIN_VALUE;
        previousRecordElapsedNanos = 0L;
        otndRecordBreakPending = true;
        hasPreviousRotation = false;
        clearPendingMouseTurns();
    }

    private void clearPendingMouseTurns() {
        pendingMouseTurnX = 0.0;
        pendingMouseTurnY = 0.0;
        pendingMouseTurnSamples = 0;
    }

    private String sanitizeName(String name) {
        if (name == null || name.isBlank()) {
            return "default";
        }
        String cleaned = name.trim().replaceAll("[^A-Za-z0-9_-]", "_");
        if (cleaned.isBlank()) {
            return "default";
        }
        return cleaned.length() > 48 ? cleaned.substring(0, 48) : cleaned;
    }

    public record SaveResult(String name, int samples, Path file, Path otndFile) {
    }

    private record AimSample(
            float errorYaw,
            float errorPitch,
            float moveYaw,
            float movePitch,
            float distance,
            float cooldown,
            boolean attack,
            boolean onGround,
            boolean sprinting,
            boolean hasAimPoint,
            float aimX,
            float aimY,
            float aimZ
    ) {
    }

    private record AimPointSample(boolean valid, float x, float y, float z) {
    }

    private record OtndSample(
            int sequence,
            int tick,
            int turnSamples,
            int flags,
            long elapsedNanos,
            long targetMost,
            long targetLeast,
            float currentYaw,
            float currentPitch,
            float deltaYaw,
            float deltaPitch,
            float turnX,
            float turnY,
            float targetYaw,
            float targetPitch,
            float aimDx,
            float aimDy,
            float aimDz,
            float boxMinDx,
            float boxMinDy,
            float boxMinDz,
            float boxMaxDx,
            float boxMaxDy,
            float boxMaxDz,
            float selfVx,
            float selfVy,
            float selfVz,
            float targetVx,
            float targetVy,
            float targetVz,
            float sensitivity,
            float attackStrength,
            float fallDistance,
            float attackReadiness,
            float inputForward,
            float inputBackward,
            float inputLeft,
            float inputRight,
            float inputJump
    ) {
        void write(ByteBuffer buffer) {
            buffer.putInt(sequence);
            buffer.putInt(tick);
            buffer.putInt(turnSamples);
            buffer.putInt(flags);
            buffer.putLong(elapsedNanos);
            buffer.putLong(targetMost);
            buffer.putLong(targetLeast);
            buffer.putFloat(currentYaw);
            buffer.putFloat(currentPitch);
            buffer.putFloat(deltaYaw);
            buffer.putFloat(deltaPitch);
            buffer.putFloat(turnX);
            buffer.putFloat(turnY);
            buffer.putFloat(targetYaw);
            buffer.putFloat(targetPitch);
            buffer.putFloat(aimDx);
            buffer.putFloat(aimDy);
            buffer.putFloat(aimDz);
            buffer.putFloat(boxMinDx);
            buffer.putFloat(boxMinDy);
            buffer.putFloat(boxMinDz);
            buffer.putFloat(boxMaxDx);
            buffer.putFloat(boxMaxDy);
            buffer.putFloat(boxMaxDz);
            buffer.putFloat(selfVx);
            buffer.putFloat(selfVy);
            buffer.putFloat(selfVz);
            buffer.putFloat(targetVx);
            buffer.putFloat(targetVy);
            buffer.putFloat(targetVz);
            buffer.putFloat(sensitivity);
            buffer.putFloat(attackStrength);
            buffer.putFloat(fallDistance);
            buffer.putFloat(attackReadiness);
            buffer.putFloat(inputForward);
            buffer.putFloat(inputBackward);
            buffer.putFloat(inputLeft);
            buffer.putFloat(inputRight);
            buffer.putFloat(inputJump);
        }
    }
}
