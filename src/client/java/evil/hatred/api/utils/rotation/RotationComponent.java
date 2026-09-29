package evil.hatred.api.utils.rotation;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.player.DirectionalInput;
import evil.hatred.api.utils.rotation.GCDFixer;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.math.MathHelper;

public class RotationComponent implements QuickImports {
    private static final RotationComponent INSTANCE = new RotationComponent();

    private RotationTask currentTask = RotationTask.IDLE;
    private float currentYawSpeed;
    private float currentPitchSpeed;
    private float currentYawReturnSpeed;
    private float currentPitchReturnSpeed;
    private int currentPriority;
    private int currentTimeout;
    private int idleTicks;
    private Rotation targetRotation = Rotation.DEFAULT;

    @Compile
    public static RotationComponent getInstance() {
        return INSTANCE;
    }

    @Compile
    public void load() {
        MovementInputEvent.getInstance().subscribe(new Listener<>(event -> {
            if (isRotating()) {
                fixMovement(event.getDirectionalInput(), MathHelper.wrapDegrees(mc.gameRenderer.getCamera().getYaw()));
            }
        }));

        TickEvent.getInstance().subscribe(new Listener<>(event -> {
            if (this.currentTask == RotationTask.AIM && this.idleTicks > this.currentTimeout) {
                this.currentTask = RotationTask.RESET;
            }

            if (this.currentTask == RotationTask.RESET) {
                resetRotation();
            }

            this.idleTicks++;
        }));
    }

    public static double direction(float rotationYaw, float moveForward, float moveStrafing) {
        if (moveForward < 0.0f) {
            rotationYaw += 180.0f;
        }

        float forward = 1.0f;
        if (moveForward < 0.0f) {
            forward = -0.5f;
        }
        if (moveForward > 0.0f) {
            forward = 0.5f;
        }
        if (moveStrafing > 0.0f) {
            rotationYaw -= 90.0f * forward;
        }
        if (moveStrafing < 0.0f) {
            rotationYaw += 90.0f * forward;
        }
        return Math.toRadians(rotationYaw);
    }

    public static void fixMovement(DirectionalInput input, float yaw) {
        if (input == null) {
            return;
        }

        float forward = KeyboardInput.getMovementMultiplier(input.isForwards(), input.isBackwards());
        float strafe = KeyboardInput.getMovementMultiplier(input.isLeft(), input.isRight());
        if (forward == 0.0f && strafe == 0.0f) {
            return;
        }

        float targetAngle = MathHelper.wrapDegrees((float) Math.toDegrees(direction(yaw, forward, strafe)));
        float bestForward = 0.0f;
        float bestStrafe = 0.0f;
        float smallestDifference = Float.MAX_VALUE;

        for (float testForward = -1.0f; testForward <= 1.0f; testForward++) {
            for (float testStrafe = -1.0f; testStrafe <= 1.0f; testStrafe++) {
                if (testForward == 0.0f && testStrafe == 0.0f) {
                    continue;
                }

                float testAngle = MathHelper.wrapDegrees((float) Math.toDegrees(direction(mc.player != null ? mc.player.getYaw() : yaw, testForward, testStrafe)));
                float difference = Math.abs(MathHelper.wrapDegrees(targetAngle - testAngle));
                if (difference < smallestDifference) {
                    smallestDifference = difference;
                    bestForward = testForward;
                    bestStrafe = testStrafe;
                }
            }
        }

        input.setForwards(bestForward > 0.0f);
        input.setBackwards(bestForward < 0.0f);
        input.setLeft(bestStrafe > 0.0f);
        input.setRight(bestStrafe < 0.0f);
    }

    private void resetRotation() {
        Rotation resetTarget = new Rotation(FreeLookComponent.getFreeYaw(), FreeLookComponent.getFreePitch());
        if (updateRotation(resetTarget, this.currentYawReturnSpeed, this.currentPitchReturnSpeed)) {
            stopRotation();
        }
    }

    public static void update(Rotation target, float yawSpeed, float pitchSpeed, float yawReturnSpeed, float pitchReturnSpeed, int timeout, int priority, boolean clientRotation) {
        RotationComponent instance = getInstance();
        if (instance.currentPriority > priority) {
            return;
        }

        if (clientRotation) {
            FreeLookComponent.setActive(false);
        } else if (!FreeLookComponent.isActive()) {
            FreeLookComponent.syncToPlayer(Rotation.cameraYaw(), Rotation.cameraPitch());
            FreeLookComponent.setActive(true);
        }

        instance.currentYawSpeed = yawSpeed;
        instance.currentPitchSpeed = pitchSpeed;
        instance.currentYawReturnSpeed = yawReturnSpeed;
        instance.currentPitchReturnSpeed = pitchReturnSpeed;
        instance.currentTimeout = timeout;
        instance.currentPriority = priority;
        instance.currentTask = RotationTask.AIM;
        instance.targetRotation = target;
        instance.updateRotation(target, yawSpeed, pitchSpeed);
    }

    public static void update(Rotation targetRotation, float turnSpeed, float returnSpeed, int timeout, int priority) {
        update(targetRotation, turnSpeed, turnSpeed, returnSpeed, returnSpeed, timeout, priority, false);
    }

    public static void update(Rotation targetRotation, float yawSpeed, float pitchSpeed, float returnSpeed, int timeout, int priority) {
        update(targetRotation, yawSpeed, pitchSpeed, returnSpeed, returnSpeed, timeout, priority, false);
    }

    @Compile
    private boolean updateRotation(Rotation targetRotation, float yawSpeed, float pitchSpeed) {
        if (mc.player == null) {
            return false;
        }

        Rotation currentRotation = new Rotation(mc.player);
        float yawDelta = MathHelper.wrapDegrees(targetRotation.getYaw() - currentRotation.getYaw());
        float pitchDelta = targetRotation.getPitch() - currentRotation.getPitch();
        float clampedYaw = Math.min(Math.abs(yawDelta), yawSpeed);
        float clampedPitch = Math.min(Math.abs(pitchDelta), pitchSpeed);

        float yaw = mc.player.getYaw();
        yaw += GCDFixer.getFixRotate(MathHelper.clamp(yawDelta, -clampedYaw, clampedYaw));
        mc.player.setYaw(yaw);
        mc.player.setPitch(MathHelper.clamp(
                mc.player.getPitch() + GCDFixer.getFixRotate(MathHelper.clamp(pitchDelta, -clampedPitch, clampedPitch)),
                -90.0f,
                90.0f
        ));
        this.idleTicks = 0;
        return new Rotation(mc.player).getDelta(targetRotation) < 1.0f;
    }

    public void stopRotation() {
        this.currentTask = RotationTask.IDLE;
        this.currentPriority = 0;
        this.idleTicks = 0;
        this.targetRotation = Rotation.DEFAULT;
        FreeLookComponent.setActive(false);
    }

    public boolean isRotating() {
        return this.currentTask != RotationTask.IDLE;
    }

    public RotationTask currentTask() {
        return this.currentTask;
    }

    public float currentYawSpeed() {
        return this.currentYawSpeed;
    }

    public float currentPitchSpeed() {
        return this.currentPitchSpeed;
    }

    public float currentYawReturnSpeed() {
        return this.currentYawReturnSpeed;
    }

    public float currentPitchReturnSpeed() {
        return this.currentPitchReturnSpeed;
    }

    public int currentPriority() {
        return this.currentPriority;
    }

    public int currentTimeout() {
        return this.currentTimeout;
    }

    public int idleTicks() {
        return this.idleTicks;
    }

    public Rotation targetRotation() {
        return this.targetRotation;
    }

    public enum RotationTask {
        AIM,
        RESET,
        IDLE
    }
}
