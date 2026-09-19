package evil.hatred.api.utils.rotation.manager;

import evil.hatred.api.module.Module;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationMode;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class RotationPlan
implements QuickImports {
    private final Rotation rotation;
    private final Vec3d vec3d;
    private final Entity entity;
    private final RotationMode rotationMode;
    private final int ticksUntilReset;
    private final float resetThreshold;
    private final boolean moveCorrection;
    private boolean freeMoveCorrection;
    private boolean clientLook;
    private final Module provider;

    public RotationPlan(Rotation rotation, Vec3d vec3d, Entity entity, RotationMode rotationMode, int ticksUntilReset, float resetThreshold, boolean moveCorrection, boolean freeMoveCorrection, Module provider) {
        this.rotation = rotation;
        this.vec3d = vec3d;
        this.entity = entity;
        this.rotationMode = rotationMode;
        this.ticksUntilReset = ticksUntilReset;
        this.resetThreshold = resetThreshold;
        this.moveCorrection = moveCorrection;
        this.freeMoveCorrection = freeMoveCorrection;
        this.provider = provider;
    }

    public Rotation nextRotation(Rotation fromRotation, boolean isResetting) {
        if (isResetting) {
            return this.rotationMode.process(fromRotation, RotationUtil.fromVec2f(RotationPlan.mc.player.getRotationClient()));
        }
        return this.rotationMode.process(fromRotation, this.rotation, this.vec3d, this.entity);
    }

    @Generated
    public Rotation rotation() {
        return this.rotation;
    }

    @Generated
    public Vec3d vec3d() {
        return this.vec3d;
    }

    @Generated
    public Entity entity() {
        return this.entity;
    }

    @Generated
    public RotationMode rotationMode() {
        return this.rotationMode;
    }

    @Generated
    public int ticksUntilReset() {
        return this.ticksUntilReset;
    }

    @Generated
    public float resetThreshold() {
        return this.resetThreshold;
    }

    @Generated
    public boolean moveCorrection() {
        return this.moveCorrection;
    }

    @Generated
    public boolean freeMoveCorrection() {
        return this.freeMoveCorrection;
    }

    @Generated
    public boolean clientLook() {
        return this.clientLook;
    }

    @Generated
    public Module provider() {
        return this.provider;
    }

    @Generated
    public RotationPlan freeMoveCorrection(boolean freeMoveCorrection) {
        this.freeMoveCorrection = freeMoveCorrection;
        return this;
    }

    @Generated
    public RotationPlan clientLook(boolean clientLook) {
        this.clientLook = clientLook;
        return this;
    }
}

