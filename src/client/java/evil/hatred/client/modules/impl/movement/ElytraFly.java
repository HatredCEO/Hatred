package evil.hatred.client.modules.impl.movement;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.MovementInputEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.math.MouseUtil;
import evil.hatred.api.utils.math.TimerUtil;
import evil.hatred.api.utils.other.NetworkUtil;
import evil.hatred.api.utils.player.DirectionalInput;
import evil.hatred.api.utils.player.ElytraUtil;
import evil.hatred.api.utils.rotation.FreeLookComponent;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;

@ModuleRegister(name = "ElytraFly", category = Category.MOVEMENT)
public class ElytraFly extends Module {
    private static final ElytraFly INSTANCE = new ElytraFly();

    private final SliderSetting fireworkDelay = new SliderSetting("Firework delay").value(750.0f).range(100.0f, 2000.0f).step(50.0f);

    private final TimerUtil stopWatch = new TimerUtil();
    private Vec2f rotation = new Vec2f(0.0f, 0.0f);
    private float rotationYawOffset = Float.MIN_VALUE;
    private float rotationPitchOffset = Float.MIN_VALUE;
    private boolean hasInput = false;

    private ElytraFly() {
        addSettings(fireworkDelay);
    }

    @Override
    public void onEnable() {
        stopWatch.reset();
        rotation = new Vec2f(
                mc.player != null ? mc.player.getYaw() : 0.0f,
                mc.player != null ? mc.player.getPitch() : 0.0f
        );
        rotationYawOffset = Float.MIN_VALUE;
        rotationPitchOffset = Float.MIN_VALUE;
        hasInput = false;
        if (mc.player != null) {
            FreeLookComponent.syncToPlayer(mc.player.getYaw(), mc.player.getPitch());
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null && FreeLookComponent.isActive()) {
            mc.player.setYaw(FreeLookComponent.getFreeYaw());
            mc.player.setPitch(FreeLookComponent.getFreePitch());
            mc.player.headYaw = mc.player.getYaw();
            mc.player.bodyYaw = mc.player.getYaw();
        }
        FreeLookComponent.setActive(false);
        rotationYawOffset = Float.MIN_VALUE;
        rotationPitchOffset = Float.MIN_VALUE;
        hasInput = false;
    }

    @Override
    public void onEvent() {
        EventListener movementInputEvent = MovementInputEvent.getInstance().subscribe(new Listener<MovementInputEvent.MovementInputEventData>(this::onStrafe));
        EventListener updateEvent = UpdateEvent.getInstance().subscribe(new Listener<>(event -> onUpdate()));
        addEvents(movementInputEvent, updateEvent);
    }

    private void onStrafe(MovementInputEvent.MovementInputEventData event) {
        if (mc.player == null || !mc.player.isGliding()) {
            return;
        }
        if (!hasInput) {
            return;
        }
        if (rotationYawOffset == Float.MIN_VALUE || rotationPitchOffset == Float.MIN_VALUE) {
            return;
        }

        fixMovement(event.getDirectionalInput(), rotationYawOffset);
    }

    private void onUpdate() {
        if (mc.player == null) {
            return;
        }

        if (!mc.player.isGliding()) {
            if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                } else {
                    NetworkUtil.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
                    mc.player.startGliding();
                    ElytraUtil.swapAndUseHvH(Items.FIREWORK_ROCKET);
                    stopWatch.reset();
                }
                return;
            }
        }

        if (!mc.player.isGliding()) {
            if (FreeLookComponent.isActive()) {
                FreeLookComponent.setActive(false);
            }
            return;
        }

        if (stopWatch.finished(fireworkDelay.getValue().longValue())) {
            ElytraUtil.swapAndUseHvH(Items.FIREWORK_ROCKET);
            stopWatch.reset();
        }

        boolean forward = mc.options.forwardKey.isPressed();
        boolean back = mc.options.backKey.isPressed();
        boolean left = mc.options.leftKey.isPressed();
        boolean right = mc.options.rightKey.isPressed();
        boolean jump = mc.options.jumpKey.isPressed();
        boolean sneak = mc.options.sneakKey.isPressed();
        boolean moving = forward || back || left || right;

        float cameraYaw = mc.gameRenderer.getCamera().getYaw();
        float yaw;
        float pitch = 0.0f;

        if (moving) {
            float yawOffset = 0.0f;
            if (forward) {
                if (left) {
                    yawOffset = -45.0f;
                } else if (right) {
                    yawOffset = 45.0f;
                }
            } else if (back) {
                yawOffset = 180.0f;
                if (left) {
                    yawOffset = -135.0f;
                } else if (right) {
                    yawOffset = 135.0f;
                }
            } else {
                if (left) {
                    yawOffset = -90.0f;
                } else if (right) {
                    yawOffset = 90.0f;
                }
            }
            yaw = cameraYaw + yawOffset;
        } else {
            yaw = cameraYaw;
        }

        if (jump) {
            pitch = moving ? -25.0f : -90.0f;
        } else if (sneak) {
            pitch = moving ? 25.0f : 90.0f;
        }

        boolean anyInput = moving || jump || sneak;
        hasInput = anyInput;

        if (moving) {
            float motion = (pitch == -25.0f || pitch == 25.0f) ? 0.5f : (pitch == 90.0f || pitch == -90.0f) ? 0.25f : 1.0f;
            double radians = Math.toRadians(yaw + 90.0f);
            double motionX = Math.cos(radians) * motion;
            double motionZ = Math.sin(radians) * motion;
            double motionY = 0.0;

            if (pitch == -25.0f) {
                motionY = 0.5;
            } else if (pitch == -90.0f) {
                motionY = 1.0;
            } else if (pitch == 25.0f) {
                motionY = -0.5;
            } else if (pitch == 90.0f) {
                motionY = -1.0;
            }

            mc.player.setVelocity(motionX, motionY, motionZ);
        } else if (!moving && (jump || sneak)) {
            mc.player.setVelocity(0.0, jump ? 1.0 : -1.0, 0.0);
        } else if (!anyInput) {
            mc.player.setVelocity(0.0, 0.0, 0.0);
        }

        if (anyInput) {
            if (!FreeLookComponent.isActive()) {
                FreeLookComponent.syncToPlayer(mc.gameRenderer.getCamera().getYaw(), mc.gameRenderer.getCamera().getPitch());
                FreeLookComponent.setActive(true);
            }

            float gcd = MouseUtil.getGCD();
            if (gcd > 0.0f) {
                yaw -= (yaw - rotation.x) % gcd;
                pitch -= (pitch - rotation.y) % gcd;
            }

            rotation = new Vec2f(yaw, MathHelper.clamp(pitch, -90.0f, 90.0f));
            rotationYawOffset = rotation.x;
            rotationPitchOffset = rotation.y;
            mc.player.setYaw(rotation.x);
            mc.player.setPitch(rotation.y);
            mc.player.headYaw = rotation.x;
            mc.player.bodyYaw = rotation.x;
        } else if (FreeLookComponent.isActive()) {
            mc.player.setYaw(FreeLookComponent.getFreeYaw());
            mc.player.setPitch(MathHelper.clamp(FreeLookComponent.getFreePitch(), -90.0f, 90.0f));
            mc.player.headYaw = mc.player.getYaw();
            mc.player.bodyYaw = mc.player.getYaw();
            rotation = new Vec2f(mc.player.getYaw(), mc.player.getPitch());
            rotationYawOffset = Float.MIN_VALUE;
            rotationPitchOffset = Float.MIN_VALUE;
            FreeLookComponent.setActive(false);
        }
    }

    private void fixMovement(DirectionalInput input, float yaw) {
        if (input == null || mc.player == null) {
            return;
        }

        float forward = KeyboardInput.getMovementMultiplier(input.isForwards(), input.isBackwards());
        float sideways = KeyboardInput.getMovementMultiplier(input.isLeft(), input.isRight());
        if (forward == 0.0f && sideways == 0.0f) {
            return;
        }

        float targetAngle = MathHelper.wrapDegrees((float) Math.toDegrees(direction(yaw, forward, sideways)));
        float bestForward = 0.0f;
        float bestStrafe = 0.0f;
        float smallestDifference = Float.MAX_VALUE;

        for (float testForward = -1.0f; testForward <= 1.0f; testForward++) {
            for (float testStrafe = -1.0f; testStrafe <= 1.0f; testStrafe++) {
                if (testForward == 0.0f && testStrafe == 0.0f) {
                    continue;
                }

                float testAngle = MathHelper.wrapDegrees((float) Math.toDegrees(direction(yaw, testForward, testStrafe)));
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

    private double direction(float rotationYaw, float moveForward, float moveStrafing) {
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

    public static ElytraFly getInstance() {
        return INSTANCE;
    }
}
