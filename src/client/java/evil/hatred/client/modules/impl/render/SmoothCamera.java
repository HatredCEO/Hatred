package evil.hatred.client.modules.impl.render;

import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.CameraEvent;
import evil.hatred.api.event.events.render.CameraPositionEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@ModuleRegister(
        name = "Smooth Camera",
        category = Category.RENDER,
        description = "Smoothly follows camera rotation and position"
)
public final class SmoothCamera extends Module {
    private static final SmoothCamera INSTANCE = new SmoothCamera();
    private static final int LOWEST_PRIORITY = Integer.MIN_VALUE;

    private final SliderSetting speed = new SliderSetting("Smooth")
            .range(0.01f, 0.3f)
            .step(0.01f)
            .value(0.08f);
    private final BooleanSetting enableFirstPerson = new BooleanSetting("First Person")
            .value(false);

    private float smoothYaw;
    private float smoothPitch;
    private Vec3d smoothPos;
    private Perspective lastPerspective;
    private boolean initialized;

    private SmoothCamera() {
        addSettings(speed, enableFirstPerson);
    }

    @Override
    public void onEnable() {
        reset();
        if (mc.options != null) {
            lastPerspective = mc.options.getPerspective();
        }
    }

    @Override
    public void onDisable() {
        reset();
    }

    @Override
    public void onEvent() {
        addEvents(
                CameraEvent.INSTANCE.subscribe(new Listener<>(LOWEST_PRIORITY, this::onCamera)),
                CameraPositionEvent.INSTANCE.subscribe(new Listener<>(LOWEST_PRIORITY, this::onCameraPosition))
        );
    }

    private void onCamera(CameraEvent.Data event) {
        if (!initialized) {
            smoothYaw = event.getYaw();
            smoothPitch = event.getPitch();
            initialized = true;
            return;
        }

        float factor = speed.getValue();
        float yawDelta = MathHelper.wrapDegrees(event.getYaw() - smoothYaw);

        smoothYaw += yawDelta * factor;
        smoothPitch += (event.getPitch() - smoothPitch) * factor;

        event.setYaw(smoothYaw);
        event.setPitch(smoothPitch);
    }

    private void onCameraPosition(CameraPositionEvent.Data event) {
        if (mc.options == null) return;
        Vec3d pos = event.getPos();
        Perspective perspective = mc.options.getPerspective();

        if (lastPerspective == null || lastPerspective != perspective) {
            smoothPos = pos;
            lastPerspective = perspective;
            return;
        }

        if (!enableFirstPerson.getValue() && perspective.isFirstPerson()) {
            smoothPos = pos;
            return;
        }

        if (smoothPos == null) {
            smoothPos = pos;
            return;
        }

        float factor = speed.getValue();
        smoothPos = new Vec3d(
                MathHelper.lerp(factor, smoothPos.x, pos.x),
                MathHelper.lerp(factor, smoothPos.y, pos.y),
                MathHelper.lerp(factor, smoothPos.z, pos.z)
        );
        event.setPos(smoothPos);
    }

    private void reset() {
        initialized = false;
        smoothPos = null;
        lastPerspective = null;
    }

    public static SmoothCamera getInstance() {
        return INSTANCE;
    }
}
