package evil.hatred.api.utils.rotation.rotations;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.utils.rotation.manager.Rotation;
import evil.hatred.api.utils.rotation.manager.RotationMode;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class InstantRotation
extends RotationMode {
    public InstantRotation() {
        super("Instant");
    }

    @Override
    @Compile
    public Rotation process(Rotation currentRotation, Rotation targetRotation, Vec3d vec3d, Entity entity) {
        return targetRotation;
    }
}

