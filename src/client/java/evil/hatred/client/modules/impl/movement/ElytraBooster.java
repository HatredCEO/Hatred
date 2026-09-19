package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@ModuleRegister(name = "ElytraBooster", category = Category.MOVEMENT)
public final class ElytraBooster extends Module {
    private static final ElytraBooster INSTANCE = new ElytraBooster();
    private static final float[] BRAVO_GRIEF_HORIZONTAL = {
            1.67f, 1.68f, 1.69f, 1.72f, 1.72f, 1.73f, 1.74f, 1.75f, 1.76f
    };
    private static final float[] BRAVO_GRIEF_VERTICAL = {
            1.72f, 1.72f, 1.72f, 1.72f, 1.72f, 1.73f, 1.74f, 1.76f, 1.80f
    };
    private static final float[] REALLY_WORLD_HORIZONTAL = {
            1.60f, 1.63f, 1.66f, 1.71f, 1.73f, 1.81f, 1.81f, 1.81f, 1.81f
    };
    private static final float[] REALLY_WORLD_VERTICAL = {
            1.60f, 1.62f, 1.60f, 1.62f, 1.64f, 1.68f, 1.75f, 1.90f, 2.16f
    };

    private final ModeSetting mode = new ModeSetting("Mode")
            .value("ReallyWorld")
            .values("ReallyWorld", "Bravo", "BravoGrief", "Custom");
    private final SliderSetting[] customHorizontal = createCustomSettings("Horizontal", new float[]{
            1.52f, 1.53f, 1.54f, 1.55f, 1.56f, 1.57f, 1.58f, 1.59f, 1.60f
    });
    private final SliderSetting[] customVertical = createCustomSettings("Vertical", new float[]{
            1.51f, 1.52f, 1.53f, 1.54f, 1.55f, 1.56f, 1.57f, 1.58f, 1.59f
    });

    private ElytraBooster() {
        addSettings(mode);
        addSettings(customHorizontal);
        addSettings(customVertical);
    }

    @Override
    public void onEvent() {
    }

    public Tuning tune(float yaw, float pitch) {
        yaw = MathHelper.wrapDegrees(yaw);

        if (mode.is("Custom")) {
            float horizontal = customValue(customHorizontal, yaw);
            float vertical = customValue(customVertical, pitch);
            return new Tuning(Math.max(horizontal, vertical), vertical);
        }
        if (mode.is("Bravo")) {
            return new Tuning(bravoHorizontal(pitch, yaw), bravoVertical(pitch));
        }
        if (mode.is("BravoGrief")) {
            return new Tuning(
                    tableValue(BRAVO_GRIEF_HORIZONTAL, foldAngleTo45(yaw)),
                    tableValue(BRAVO_GRIEF_VERTICAL, foldAngleTo45(pitch))
            );
        }

        float horizontal = tableValue(REALLY_WORLD_HORIZONTAL, foldAngleTo45(yaw));
        float vertical = tableValue(REALLY_WORLD_VERTICAL, foldAngleTo45(pitch));
        return new Tuning(Math.max(horizontal, vertical), vertical);
    }

    public Vec3d applyBoost(LivingEntity entity) {
        Vec3d velocity = entity.getVelocity();
        Vec3d lookDirection = entity.getRotationVector();
        Tuning tuning = tune(entity.getYaw(), entity.getPitch());
        double deltaX = lookDirection.x * 0.1
                + (lookDirection.x * tuning.horizontalMultiplier - velocity.x) * 0.5;
        double deltaY = lookDirection.y * 0.1
                + (lookDirection.y * tuning.verticalMultiplier - velocity.y) * 0.5;
        double deltaZ = lookDirection.z * 0.1
                + (lookDirection.z * tuning.horizontalMultiplier - velocity.z) * 0.5;
        return velocity.add(deltaX, deltaY, deltaZ);
    }

    private SliderSetting[] createCustomSettings(String axis, float[] defaults) {
        SliderSetting[] settings = new SliderSetting[defaults.length];
        for (int i = 0; i < settings.length; i++) {
            int min = i * 5;
            settings[i] = new SliderSetting(axis + " " + min + "-" + (min + 5))
                    .value(defaults[i])
                    .range(0.1f, 3.0f)
                    .step(0.01f)
                    .setVisible(() -> mode.is("Custom"));
        }
        return settings;
    }

    private static float customValue(SliderSetting[] table, float angle) {
        int index = tableIndex(foldAngleTo45(angle), table.length);
        return table[index].getValue();
    }

    private static float tableValue(float[] table, float foldedAngle) {
        return table[tableIndex(foldedAngle, table.length)];
    }

    private static int tableIndex(float foldedAngle, int length) {
        int index = (int) (foldedAngle / 5.0f);
        return Math.max(0, Math.min(index, length - 1));
    }

    private static float foldAngleTo45(float angle) {
        float result = Math.abs(angle);
        if (result > 90.0f) {
            result = 180.0f - result;
        }
        if (result > 45.0f) {
            result = 90.0f - result;
        }
        return result;
    }

    private static float bravoHorizontal(float pitch, float yaw) {
        float absolutePitch = Math.abs(pitch);
        float absoluteYawSector = Math.abs(MathHelper.wrapDegrees(yaw) % 90.0f);
        float speed;

        if (absolutePitch >= 38.0f && absolutePitch <= 52.0f) {
            speed = 2.0f;
        } else if (absolutePitch >= 32.0f && absolutePitch <= 58.0f) {
            speed = 1.96f;
        } else if (absolutePitch >= 28.0f && absolutePitch <= 62.0f) {
            speed = 1.95f;
        } else if (inside(absoluteYawSector, 29.0f, 61.0f) || inside(absolutePitch, 29.0f, 61.0f)) {
            speed = 1.963f;
        } else if (inside(absoluteYawSector, 28.0f, 60.0f) || inside(absolutePitch, 28.0f, 60.0f)) {
            speed = 1.954f;
        } else if (inside(absoluteYawSector, 26.0f, 64.0f) || inside(absolutePitch, 26.0f, 64.0f)) {
            speed = 1.874f;
        } else if (inside(absoluteYawSector, 24.0f, 66.0f) || inside(absolutePitch, 24.0f, 66.0f)) {
            speed = 1.75f;
        } else if (inside(absoluteYawSector, 15.0f, 75.0f) || inside(absolutePitch, 15.0f, 75.0f)) {
            speed = 1.75f;
        } else if (inside(absoluteYawSector, 13.0f, 77.0f) || inside(absolutePitch, 13.0f, 77.0f)) {
            speed = 1.75f;
        } else if (inside(absoluteYawSector, 12.0f, 78.0f) || inside(absolutePitch, 12.0f, 78.0f)) {
            speed = 1.75f;
        } else if (inside(absoluteYawSector, 8.0f, 82.0f) || inside(absolutePitch, 11.0f, 79.0f)) {
            speed = 1.75f;
        } else if (inside(absoluteYawSector, 5.0f, 85.0f) || inside(absolutePitch, 8.0f, 82.0f)) {
            speed = 1.67f;
        } else {
            speed = absoluteYawSector <= 90.0f || absolutePitch <= 90.0f ? 1.67f : 1.66f;
        }

        return pitch > 15.0f ? speed - 0.068f : speed;
    }

    private static float bravoVertical(float pitch) {
        float value = Math.abs(pitch);
        if (inside(value, 37.0f, 38.0f)) return 2.03f;
        if (inside(value, 25.0f, 30.0f)) return 2.00f;
        if (inside(value, 35.0f, 45.0f)) return 1.99f;
        if (inside(value, 40.0f, 50.0f)) return 1.97f;
        if (inside(value, 50.0f, 60.0f)) return 1.96f;
        if (inside(value, 51.0f, 61.0f)) return 1.85f;
        if (inside(value, 52.0f, 65.0f)) return 1.80f;
        return 1.59f;
    }

    private static boolean inside(float value, float min, float max) {
        return value >= min && value <= max;
    }

    public static ElytraBooster getInstance() {
        return INSTANCE;
    }

    public record Tuning(float horizontalMultiplier, float verticalMultiplier) {
    }
}
