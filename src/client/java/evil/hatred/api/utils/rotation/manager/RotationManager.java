package evil.hatred.api.utils.rotation.manager;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.GameLoopEvent;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.other.RotationEvent;
import evil.hatred.api.event.events.other.RotationUpdateEvent;
import evil.hatred.api.event.events.player.move.VelocityEvent;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.event.events.player.other.PostRotationMovementInputEvent;
import evil.hatred.api.module.Module;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import evil.hatred.api.utils.rotation.manager.RotationStrategy;
import evil.hatred.api.utils.task.TaskPriority;
import evil.hatred.api.utils.task.TaskProcessor;
import evil.hatred.api.utils.player.MoveUtil;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RotationManager implements QuickImports {
    private static final RotationManager instance = new RotationManager();
    private RotationPlan lastRotationPlan;
    private final TaskProcessor<RotationPlan> rotationPlanRequestProcessor = new TaskProcessor();
    private Rotation currentRotation;
    private Rotation previousRotation;
    private Rotation serverRotation = Rotation.DEFAULT;
    private boolean processedThisTick = false;

    @Compile
    public void load() {
        VelocityEvent.getInstance().subscribe(new Listener<VelocityEvent.VelocityEventData>(event -> {
            if (this.getCurrentRotationPlan() != null && this.getCurrentRotationPlan().moveCorrection()) {
                event.setVelocity(MoveUtil.movementInputToVelocity(
                        (Vec3d) event.getMovementInput(),
                        (float) event.getSpeed(),
                        (float) this.getRotation().getYaw()
                ));
            }
        }));

        PacketEvent.getInstance().subscribe(new Listener<PacketEvent.PacketEventData>(event -> {
            Rotation rotation;
            if (!event.isSend()) return;
            Packet<?> patt0$temp = event.packet();
            if (patt0$temp instanceof PlayerMoveC2SPacket) {
                PlayerMoveC2SPacket packet = (PlayerMoveC2SPacket) patt0$temp;
                if (!packet.changesLook()) return;
                rotation = new Rotation(packet.getYaw(1.0f), packet.getPitch(1.0f));
            } else {
                Packet<?> patt1$temp = event.packet();
                if (!(patt1$temp instanceof PlayerPositionLookS2CPacket)) return;
                PlayerPositionLookS2CPacket packet = (PlayerPositionLookS2CPacket) patt1$temp;
                rotation = new Rotation(packet.change().yaw(), packet.change().pitch());
            }
            if (PacketEvent.getInstance().isCancel()) return;
            this.serverRotation = rotation;
        }));

        MovementInputEvent.getInstance().subscribe(new Listener<MovementInputEvent.MovementInputEventData>(
                event -> PostRotationMovementInputEvent.getInstance().call()
        ));

        GameLoopEvent.getInstance().subscribe(new Listener<GameLoopEvent>(event -> {
            if (RotationManager.mc.player == null) {
                return;
            }
            if (!this.processedThisTick) {
                this.update();
            }
            this.processedThisTick = false;
            RotationUpdateEvent.getInstance().call();
            Rotation currentRotation = this.getRotation();
            RotationEvent.getInstance().call(currentRotation.getYaw(), currentRotation.getPitch(), 1.0f);
        }));
    }

    public void processImmediately() {
        if (this.processedThisTick || RotationManager.mc.player == null) {
            return;
        }
        this.processedThisTick = true;
        this.update();
    }

    private void setRotation(Rotation value) {
        this.previousRotation = value == null
                ? (this.currentRotation != null ? this.currentRotation
                : (RotationManager.mc.player != null
                ? new Rotation(RotationManager.mc.player.getYaw(), RotationManager.mc.player.getPitch())
                : Rotation.DEFAULT))
                : this.currentRotation;
        if (value != null && !value.isValid()) {
            value = RotationManager.mc.player != null
                    ? new Rotation(RotationManager.mc.player.getYaw(), RotationManager.mc.player.getPitch())
                    : Rotation.DEFAULT;
        }
        this.currentRotation = value;
    }

    public Rotation getRotation() {
        if (RotationManager.mc.player == null) {
            return Rotation.DEFAULT;
        }
        return this.currentRotation != null
                ? this.currentRotation
                : RotationUtil.fromVec2f(RotationManager.mc.player.getRotationClient());
    }

    public Rotation getPreviousRotation() {
        if (RotationManager.mc.player == null) {
            return Rotation.DEFAULT;
        }
        return this.previousRotation != null
                ? this.previousRotation
                : RotationUtil.fromVec2f(RotationManager.mc.player.getRotationClient());
    }

    public RotationPlan getCurrentRotationPlan() {
        return this.rotationPlanRequestProcessor.fetchActiveTaskValue() != null
                ? this.rotationPlanRequestProcessor.fetchActiveTaskValue()
                : this.lastRotationPlan;
    }

    public void addRotation(Rotation.VecRotation vecRotation, LivingEntity entity, RotationStrategy configurable, TaskPriority requestPriority, Module provider) {
        this.addRotation(
                configurable.createRotationPlan(vecRotation.rotation(), vecRotation.vec(), (Entity) entity, provider),
                requestPriority,
                provider
        );
    }

    public void addRotation(Rotation rotation, RotationStrategy configurable, TaskPriority requestPriority, Module provider) {
        this.addRotation(configurable.createRotationPlan(rotation, provider), requestPriority, provider);
    }

    public void clearProvider(Module provider) {
        this.rotationPlanRequestProcessor.clearTasksForProvider(provider);
        RotationPlan activePlan = this.getCurrentRotationPlan();
        if (activePlan != null && activePlan.provider() == provider) {
            this.lastRotationPlan = null;
        } else if (this.lastRotationPlan != null && this.lastRotationPlan.provider() == provider) {
            this.lastRotationPlan = null;
        }
        this.currentRotation = null;
        this.previousRotation = null;
    }

    private void addRotation(RotationPlan plan, TaskPriority requestPriority, Module provider) {
        this.rotationPlanRequestProcessor.addTask(
                new TaskProcessor.Task<RotationPlan>(plan.ticksUntilReset(), requestPriority.getPriority(), provider, plan)
        );
    }

    private Rotation addAngleNoise(Rotation rotation) {
        return rotation;
    }

    private void update() {
        double differenceFromCurrentToPlayer;
        RotationPlan activePlan = this.getCurrentRotationPlan();
        if (activePlan == null) {
            return;
        }
        Rotation playerRotation = RotationUtil.fromVec2f(RotationManager.mc.player.getRotationClient());
        if (this.rotationPlanRequestProcessor.fetchActiveTaskValue() == null
                && (differenceFromCurrentToPlayer = this.computeRotationDifference(this.serverRotation, playerRotation)) < (double) activePlan.resetThreshold()) {
            if (this.currentRotation != null) {
                RotationManager.mc.player.setYaw(
                        this.currentRotation.getYaw() + this.computeAngleDifference(RotationManager.mc.player.getYaw(), this.currentRotation.getYaw())
                );
                RotationManager.mc.player.setPitch(
                        this.currentRotation.getPitch() + this.computeAngleDifference(RotationManager.mc.player.getPitch(), this.currentRotation.getPitch())
                );
            }
            this.setRotation(null);
            this.lastRotationPlan = null;
            return;
        }
        Rotation newRotation = this.addAngleNoise(activePlan.nextRotation(
                this.currentRotation != null ? this.currentRotation : playerRotation,
                this.rotationPlanRequestProcessor.fetchActiveTaskValue() == null
        ));
        if (newRotation == null || !newRotation.isValid()) {
            newRotation = playerRotation;
        }
        newRotation.setYaw(this.unwrapYaw(
                this.currentRotation != null ? this.currentRotation.getYaw() : this.serverRotation.getYaw(),
                newRotation.getYaw()
        ));
        this.setRotation(newRotation);
        if (activePlan.clientLook()) {
            RotationManager.mc.player.setYaw(newRotation.getYaw());
            RotationManager.mc.player.setPitch(newRotation.getPitch());
        }
        this.lastRotationPlan = activePlan;
        this.rotationPlanRequestProcessor.tick(1);
    }

    private double computeRotationDifference(Rotation a, Rotation b) {
        float yawDiff = MathHelper.abs(this.computeAngleDifference(a.getYaw(), b.getYaw()));
        float pitchDiff = MathHelper.abs(this.computeAngleDifference(a.getPitch(), b.getPitch()));
        return Math.hypot(yawDiff, pitchDiff);
    }

    private float computeAngleDifference(float a, float b) {
        return MathHelper.wrapDegrees(a - b);
    }

    private float unwrapYaw(float referenceYaw, float yaw) {
        return referenceYaw + MathHelper.wrapDegrees(yaw - referenceYaw);
    }

    @Generated
    public RotationPlan getLastRotationPlan() {
        return this.lastRotationPlan;
    }

    @Generated
    public TaskProcessor<RotationPlan> getRotationPlanRequestProcessor() {
        return this.rotationPlanRequestProcessor;
    }

    @Generated
    public Rotation getCurrentRotation() {
        return this.currentRotation;
    }

    @Generated
    public Rotation getServerRotation() {
        return this.serverRotation;
    }

    @Generated
    public boolean isProcessedThisTick() {
        return this.processedThisTick;
    }

    @Generated
    public void setLastRotationPlan(RotationPlan lastRotationPlan) {
        this.lastRotationPlan = lastRotationPlan;
    }

    @Generated
    public void setCurrentRotation(Rotation currentRotation) {
        this.currentRotation = currentRotation;
    }

    @Generated
    public void setPreviousRotation(Rotation previousRotation) {
        this.previousRotation = previousRotation;
    }

    @Generated
    public void setServerRotation(Rotation serverRotation) {
        this.serverRotation = serverRotation;
    }

    @Generated
    public void setProcessedThisTick(boolean processedThisTick) {
        this.processedThisTick = processedThisTick;
    }

    @Generated
    @Compile
    public static RotationManager getInstance() {
        return instance;
    }
}
