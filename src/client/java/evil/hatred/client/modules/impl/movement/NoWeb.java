package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.player.MoveUtil;
import evil.hatred.api.utils.player.PlayerUtil;
import net.minecraft.block.CobwebBlock;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@ModuleRegister(name = "No Web", category = Category.MOVEMENT, description = "Убирает замедление в паутине")
public class NoWeb extends Module {
    private static final NoWeb INSTANCE = new NoWeb();

    private final ModeSetting mode = new ModeSetting("Mode")
            .values("Default", "GrimNew", "Custom", "Ignore")
            .value("Default");

    private final SliderSetting strength = new SliderSetting("Strength")
            .value(0.8f)
            .range(0.3f, 1.05f)
            .step(0.05f)
            .setVisible(() -> mode.is("GrimNew"));

    private final SliderSetting customHorizontalSpeed = new SliderSetting("Horizontal Speed")
            .value(0.19175f)
            .range(0.01f, 1.5f)
            .step(0.001f)
            .setVisible(() -> mode.is("Custom"));

    private final SliderSetting customVerticalSpeed = new SliderSetting("Vertical Speed")
            .value(0.995f)
            .range(0.01f, 1.5f)
            .step(0.001f)
            .setVisible(() -> mode.is("Custom"));

    private final BooleanSetting grim = new BooleanSetting("Grim")
            .value(false)
            .setVisible(() -> mode.is("Ignore"));

    private final BooleanSetting jumpBypass = new BooleanSetting("Jump Bypass")
            .value(false)
            .setVisible(() -> mode.is("Ignore"));

    private final BlockPos.Mutable mutablePos = new BlockPos.Mutable();
    private boolean sprintBlocked;

    private NoWeb() {
        addSettings(mode, strength, customHorizontalSpeed, customVerticalSpeed, grim, jumpBypass);
    }

    public static NoWeb getInstance() {
        return INSTANCE;
    }

    public static boolean isIgnoreActive() {
        return INSTANCE.isEnabled() && INSTANCE.mode.is("Ignore");
    }

    public static void onEntityCollideCobweb(BlockPos pos) {
        if (!INSTANCE.isEnabled() || !INSTANCE.mode.is("Ignore")) {
            return;
        }
        if (INSTANCE.grim.getValue() && mc.player != null && mc.world != null) {
            if (mc.interactionManager != null) {
                mc.interactionManager.sendSequencedPacket(mc.world, sequence -> new PlayerActionC2SPacket(
                        PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, Direction.UP, sequence));
            } else if (mc.player.networkHandler != null) {
                PendingUpdateManager pending = mc.world.pendingUpdateManager;
                try (PendingUpdateManager updates = pending.incrementSequence()) {
                    mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                            PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, Direction.UP, updates.getSequence()));
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.sprintBlocked = false;
    }

    @Override
    public void onEvent() {
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> {
            if (mc.player == null || mc.world == null) {
                return;
            }

            if (mode.is("Ignore")) {
                if (jumpBypass.getValue()) {
                    if (isNearCobweb(2.0)) {
                        if (mc.options.jumpKey.isPressed()) {
                            if (mc.player.isSprinting()) {
                                mc.player.setSprinting(false);
                                sprintBlocked = true;
                            }
                        } else if (mc.player.isOnGround() && sprintBlocked) {
                            mc.player.setSprinting(true);
                            sprintBlocked = false;
                        }
                    } else if (sprintBlocked && mc.player.isOnGround()) {
                        sprintBlocked = false;
                    }
                }
                return;
            }

            if (!PlayerUtil.isInWeb()) {
                return;
            }

            if (mode.is("Default")) {
                handleDefaultMode();
                return;
            }

            if (mode.is("GrimNew")) {
                handleGrimNewMode();
                return;
            }

            if (mode.is("Custom")) {
                handleCustomMode();
            }
        }));
        this.addEvents(updateEvent);
    }

    private void handleDefaultMode() {
        mc.player.setVelocity(0.0, 0.0, 0.0);
        double verticalSpeed = 0.995;
        double horizontalSpeed = 0.19175;

        if (mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, verticalSpeed, mc.player.getVelocity().z);
        } else if (mc.options.sneakKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, -verticalSpeed, mc.player.getVelocity().z);
        }

        MoveUtil.setSpeed(horizontalSpeed);
    }

    private void handleGrimNewMode() {
        if (mc.player.isSpectator() || mc.player.getAbilities().flying) {
            return;
        }

        float forward = mc.player.input.movementForward;
        float strafe = mc.player.input.movementSideways;
        if (forward == 0.0f && strafe == 0.0f) {
            return;
        }

        Vec3d direction = inputDirection(forward, strafe);
        double inject = strength.getValue() * 0.15 / 0.25;

        Vec3d velocity = mc.player.getVelocity();
        mc.player.setVelocity(
                velocity.x + direction.x * inject,
                velocity.y,
                velocity.z + direction.z * inject
        );
    }

    private void handleCustomMode() {
        mc.player.setVelocity(0.0, 0.0, 0.0);
        double verticalSpeed = customVerticalSpeed.getValue();
        double horizontalSpeed = customHorizontalSpeed.getValue();

        double targetY = 0.0;
        if (mc.options.jumpKey.isPressed()) {
            targetY = verticalSpeed;
        } else if (mc.options.sneakKey.isPressed()) {
            targetY = -verticalSpeed;
        }

        mc.player.setVelocity(0.0, targetY, 0.0);
        MoveUtil.setSpeed(horizontalSpeed);
    }

    private boolean isNearCobweb(double maxDistance) {
        if (mc.player == null || mc.world == null) {
            return false;
        }

        double playerX = mc.player.getX();
        double playerY = mc.player.getY();
        double playerZ = mc.player.getZ();
        int blockX = mc.player.getBlockX();
        int blockY = mc.player.getBlockY();
        int blockZ = mc.player.getBlockZ();
        double maxDistanceSq = maxDistance * maxDistance;

        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    int cx = blockX + x;
                    int cy = blockY + y;
                    int cz = blockZ + z;
                    this.mutablePos.set(cx, cy, cz);
                    if (mc.world.getBlockState(this.mutablePos).getBlock() instanceof CobwebBlock) {
                        double dx = playerX - (cx + 0.5);
                        double dy = playerY - (cy + 0.5);
                        double dz = playerZ - (cz + 0.5);
                        if (dx * dx + dy * dy + dz * dz <= maxDistanceSq) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private Vec3d inputDirection(float forward, float strafe) {
        float clampedForward = MathHelper.clamp(forward, -1.0f, 1.0f);
        float clampedStrafe = MathHelper.clamp(strafe, -1.0f, 1.0f);
        double radians = Math.toRadians(mc.player.getYaw());
        double sin = Math.sin(radians);
        double cos = Math.cos(radians);
        double x = clampedStrafe * cos - clampedForward * sin;
        double z = clampedStrafe * sin + clampedForward * cos;
        double length = Math.sqrt(x * x + z * z);

        if (length < 1.0E-6) {
            return Vec3d.ZERO;
        }

        return new Vec3d(x / length, 0.0, z / length);
    }
}
