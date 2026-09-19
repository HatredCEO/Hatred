package evil.hatred.api.utils.rotation.rotations;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.utils.rotation.RotationUtil;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationMode;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class SmoothRotation
extends RotationMode {
    public SmoothRotation() {
        super("Smooth");
    }

    @Override
    @Compile
    public Rotation process(Rotation currentRotation, Rotation targetRotation, Vec3d vec3d, Entity entity) {
        Rotation delta = RotationUtil.calculateDelta(currentRotation, targetRotation);
        float yawDelta = delta.getYaw();
        float pitchDelta = delta.getPitch();
        float rotationDifference = (float)Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
        float straightLineYaw = Math.abs(yawDelta / rotationDifference) * 20.0f;
        float straightLinePitch = Math.abs(pitchDelta / rotationDifference) * 10.0f;
        return new Rotation(currentRotation.getYaw() + Math.min(Math.max(yawDelta, -straightLineYaw), straightLineYaw), currentRotation.getPitch() + Math.min(Math.max(pitchDelta, -straightLinePitch), straightLinePitch));
    }
}

