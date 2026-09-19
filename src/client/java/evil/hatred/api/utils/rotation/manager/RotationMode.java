package evil.hatred.api.utils.rotation.manager;

import ru.metaculture.sdk.Compile;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.rotation.manager.Rotation;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public abstract class RotationMode
implements QuickImports,
ModeSetting.NamedChoice {
    private final String name;

    public RotationMode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Compile
    public Rotation process(Rotation currentRotation, Rotation targetRotation) {
        return this.process(currentRotation, targetRotation, null, null);
    }

    @Compile
    public Rotation process(Rotation currentRotation, Rotation targetRotation, Vec3d vec3d) {
        return this.process(currentRotation, targetRotation, vec3d, null);
    }

    @Compile
    public abstract Rotation process(Rotation var1, Rotation var2, Vec3d var3, Entity var4);
}

