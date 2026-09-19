package evil.hatred.api.utils.rotation.manager;

import evil.hatred.api.module.Module;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationMode;
import evil.hatred.api.utils.rotation.manager.RotationPlan;
import evil.hatred.api.utils.rotation.rotations.InstantRotation;
import evil.hatred.api.utils.rotation.rotations.SmoothRotation;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class RotationStrategy {
    private final RotationMode rotationMode;
    private final boolean moveCorrection;
    private final boolean freeCorrection;
    private final float resetThreshold = 2.0f;
    private int ticksUntilReset = 5;
    private boolean clientLook;
    public static final RotationStrategy SMOOTH_FREE = new RotationStrategy(new SmoothRotation(), true, true);
    public static final RotationStrategy SMOOTH_FOCUS = new RotationStrategy(new SmoothRotation(), true);
    public static final RotationStrategy TARGET = new RotationStrategy(new InstantRotation(), true);

    public RotationStrategy(RotationMode rotationMode, boolean moveCorrection) {
        this.rotationMode = rotationMode;
        this.moveCorrection = moveCorrection;
        this.freeCorrection = false;
    }

    public RotationStrategy(RotationMode rotationMode, boolean moveCorrection, boolean freeCorrection) {
        this.rotationMode = rotationMode;
        this.moveCorrection = moveCorrection;
        this.freeCorrection = freeCorrection;
    }

    public RotationStrategy(boolean moveCorrection) {
        this(new SmoothRotation(), moveCorrection);
    }

    public RotationStrategy() {
        this(new SmoothRotation(), true, true);
    }

    public RotationPlan createRotationPlan(Rotation rotation, Vec3d vec, Entity entity, Module provider) {
        return new RotationPlan(rotation, vec, entity, this.rotationMode, this.ticksUntilReset, 2.0f, this.moveCorrection, this.freeCorrection, provider).clientLook(this.clientLook);
    }

    public RotationPlan createRotationPlan(Rotation rotation, Module provider) {
        return new RotationPlan(rotation, null, null, this.rotationMode, this.ticksUntilReset, 2.0f, this.moveCorrection, this.freeCorrection, provider).clientLook(this.clientLook);
    }

    public RotationPlan createRotationPlan(Rotation rotation, Vec3d vec, Entity entity, boolean moveCorrection, boolean freeCorrection, Module provider) {
        return new RotationPlan(rotation, vec, entity, this.rotationMode, this.ticksUntilReset, 2.0f, moveCorrection, freeCorrection, provider).clientLook(this.clientLook);
    }

    @Generated
    public RotationStrategy ticksUntilReset(int ticksUntilReset) {
        this.ticksUntilReset = ticksUntilReset;
        return this;
    }

    @Generated
    public RotationStrategy clientLook(boolean clientLook) {
        this.clientLook = clientLook;
        return this;
    }
}

