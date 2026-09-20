package evil.hatred.client.modules.impl.render;

import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.client.modules.impl.combat.KillAura;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

@ModuleRegister(name = "Companion", category = Category.RENDER, description = "Renders a physical South Park pet companion that follows you")
public final class Companion extends Module {
    private static final Companion INSTANCE = new Companion();

    public static final String CARTMAN = "Cartman";
    public static final String KYLE = "Kyle";
    public static final String KENNY = "Kenny";
    public static final String STAN = "Stan";

    private static final String ORBIT = "Orbit";
    private static final String FOLLOW = "Follow";
    private static final String SHOULDER = "Shoulder";
    private static final String LEAD = "Lead";

    private static final double TELEPORT_DISTANCE = 10.0D;
    private static final double GRAVITY = 0.08D;
    private static final double JUMP_VELOCITY = 0.42D;
    private static final double BODY_RADIUS = 0.31D;
    private static final double BODY_HEIGHT = 0.86D;

    private final ModeSetting character = new ModeSetting("Character").value(CARTMAN).values(CARTMAN, KYLE, KENNY, STAN);
    private final ModeSetting mode = new ModeSetting("Mode").value(FOLLOW).values(FOLLOW, ORBIT, SHOULDER, LEAD);
    private final SliderSetting radius = new SliderSetting("Distance").value(2.0F).range(1.0F, 5.0F).step(0.1F);
    private final SliderSetting speed = new SliderSetting("Speed").value(1.0F).range(0.2F, 3.0F).step(0.1F);
    private final SliderSetting scale = new SliderSetting("Scale").value(1.0F).range(0.4F, 2.5F).step(0.05F);
    private final BooleanSetting waddle = new BooleanSetting("Walk Animation").value(true);
    private final BooleanSetting lookAtPlayer = new BooleanSetting("Look At Player").value(true);
    private final BooleanSetting shadow = new BooleanSetting("Shadow").value(true);

    private Vec3d position;
    private Vec3d previousPosition;
    private Vec3d velocity = Vec3d.ZERO;
    private float bodyYaw;
    private float previousBodyYaw;
    private float orbitAngle;
    private float walkPhase;
    private float previousWalkPhase;
    private float walkAmount;
    private float previousWalkAmount;
    private float idlePhase;
    private int stuckTicks;
    private boolean onGround;

    private long nextBlinkTime = System.currentTimeMillis() + 3000L;
    private boolean blinking;
    private long blinkEndTime;

    private Companion() {
        addSettings(character, mode, radius, speed, scale, waddle, lookAtPlayer, shadow);
    }

    public static Companion getInstance() {
        return INSTANCE;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        resetState();
    }

    @Override
    public void onDisable() {
        resetState();
        super.onDisable();
    }

    @Override
    public void onEvent() {
        EventListener tick = TickEvent.getInstance().subscribe(new Listener<>(event -> updatePet()));
        EventListener render3D = Render3DEvent.getInstance().subscribe(new Listener<Render3DEvent.Data>(this::onRender3D));
        addEvents(tick, render3D);
    }

    private void resetState() {
        position = null;
        previousPosition = null;
        velocity = Vec3d.ZERO;
        bodyYaw = 0.0F;
        previousBodyYaw = 0.0F;
        walkPhase = 0.0F;
        previousWalkPhase = 0.0F;
        walkAmount = 0.0F;
        previousWalkAmount = 0.0F;
        stuckTicks = 0;
        onGround = false;
    }

    private void updatePet() {
        if (mc.player == null || mc.world == null) {
            resetState();
            return;
        }

        PlayerEntity player = mc.player;
        previousWalkPhase = walkPhase;
        previousWalkAmount = walkAmount;
        previousBodyYaw = bodyYaw;

        LivingEntity combatTarget = combatTarget();
        boolean chasingTarget = combatTarget != null && mode.is(FOLLOW);
        Vec3d desired = chasingTarget ? combatTarget.getPos() : desiredPosition(player);
        if (position == null || previousPosition == null
                || position.distanceTo(player.getPos()) > TELEPORT_DISTANCE
                || Math.abs(position.y - player.getY()) > 6.0D) {
            teleportTo(desired, player);
            return;
        }

        previousPosition = position;
        if (mode.is(SHOULDER)) {
            position = desired;
            previousPosition = desired;
            velocity = Vec3d.ZERO;
            onGround = false;
            walkAmount += (0.0F - walkAmount) * 0.45F;
            bodyYaw = approachYaw(bodyYaw, player.getYaw(), 0.35F);
            return;
        }

        float movementSpeed = speed.getValue();
        Vec3d toTarget = desired.subtract(position);
        double horizontalDistance = Math.hypot(toTarget.x, toTarget.z);
        double stopDistance = chasingTarget ? 0.58D : mode.is(FOLLOW) ? radius.getValue() : 0.28D;

        if (horizontalDistance > stopDistance) {
            Vec3d direction = new Vec3d(toTarget.x, 0.0D, toTarget.z).normalize();
            double acceleration = (chasingTarget ? 0.052D : 0.027D) * movementSpeed;
            velocity = velocity.add(direction.x * acceleration, 0.0D, direction.z * acceleration);
        } else {
            velocity = new Vec3d(velocity.x * 0.68D, velocity.y, velocity.z * 0.68D);
        }

        double maxSpeed = 0.115D * movementSpeed;
        double horizontalSpeed = Math.hypot(velocity.x, velocity.z);
        if (horizontalSpeed > maxSpeed) {
            double factor = maxSpeed / horizontalSpeed;
            velocity = new Vec3d(velocity.x * factor, velocity.y, velocity.z * factor);
        }

        onGround = hasCollision(position.x, position.y - 0.08D, position.z);
        if (onGround && velocity.y < 0.0D) {
            velocity = new Vec3d(velocity.x, 0.0D, velocity.z);
        } else if (!onGround) {
            velocity = velocity.add(0.0D, -GRAVITY, 0.0D);
        }

        boolean movingHorizontally = Math.hypot(velocity.x, velocity.z) > 0.015D;
        double nextX = position.x + velocity.x;
        double nextZ = position.z + velocity.z;
        boolean obstacle = movingHorizontally && bodyBlocked(nextX, position.y, nextZ);
        if (onGround && (obstacle || stuckTicks > 7)) {
            velocity = new Vec3d(velocity.x, JUMP_VELOCITY, velocity.z);
            onGround = false;
            stuckTicks = 0;
        }

        Vec3d next = position.add(velocity);
        if (bodyBlocked(next.x, next.y, next.z)) {
            if (!bodyBlocked(position.x, next.y, position.z)) {
                next = new Vec3d(position.x, next.y, position.z);
            } else {
                next = position;
                velocity = new Vec3d(-velocity.x * 0.25D, 0.0D, -velocity.z * 0.25D);
            }
        }

        if (velocity.y <= 0.0D) {
            double groundY = findGroundY(next.x, next.y + 0.55D, next.z);
            if (groundY <= next.y + 0.16D && groundY >= next.y - 0.65D) {
                next = new Vec3d(next.x, groundY, next.z);
                velocity = new Vec3d(velocity.x, 0.0D, velocity.z);
                onGround = true;
            }
        }

        Box petBox = new Box(
                next.x - BODY_RADIUS, next.y, next.z - BODY_RADIUS,
                next.x + BODY_RADIUS, next.y + BODY_HEIGHT, next.z + BODY_RADIUS
        );
        if (petBox.intersects(player.getBoundingBox().expand(-0.08D, 0.0D, -0.08D))) {
            Vec3d away = next.subtract(player.getPos()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSquared() < 1.0E-4D) {
                away = new Vec3d(1.0D, 0.0D, 0.0D);
            }
            away = away.normalize().multiply(0.12D);
            velocity = new Vec3d(away.x, Math.max(velocity.y, 0.16D), away.z);
            next = next.add(away);
        }
        if (chasingTarget && petBox.intersects(combatTarget.getBoundingBox().expand(0.06D))) {
            Vec3d away = next.subtract(combatTarget.getPos()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSquared() < 1.0E-4D) {
                away = new Vec3d(1.0D, 0.0D, 0.0D);
            }
            away = away.normalize().multiply(0.16D);
            velocity = new Vec3d(away.x, Math.max(velocity.y, 0.28D), away.z);
            next = next.add(away);
        }

        double moved = Math.hypot(next.x - position.x, next.z - position.z);
        stuckTicks = horizontalDistance > stopDistance && moved < 0.006D ? stuckTicks + 1 : 0;
        position = next;
        velocity = new Vec3d(velocity.x * 0.88D, velocity.y, velocity.z * 0.88D);

        float targetWalk = MathHelper.clamp((float) (moved / Math.max(0.035D, maxSpeed)), 0.0F, 1.0F);
        walkAmount += (targetWalk - walkAmount) * 0.42F;
        walkPhase += Math.max(0.12F, (float) moved * 8.5F) * walkAmount;

        float targetYaw;
        if (lookAtPlayer.getValue() && walkAmount < 0.18F) {
            targetYaw = yawTo(position, chasingTarget ? combatTarget.getPos() : player.getPos());
        } else if (Math.hypot(velocity.x, velocity.z) > 0.006D) {
            targetYaw = (float) Math.toDegrees(Math.atan2(-velocity.x, velocity.z));
        } else {
            targetYaw = bodyYaw;
        }
        bodyYaw = approachYaw(bodyYaw, targetYaw, 0.3F);
    }

    private LivingEntity combatTarget() {
        KillAura aura = KillAura.getInstance();
        LivingEntity target = aura.getTarget();
        return aura.isEnabled() && target != null && target.isAlive() && !target.isRemoved() ? target : null;
    }

    private Vec3d desiredPosition(PlayerEntity player) {
        float yaw = player.getYaw();
        double distance = radius.getValue();
        if (mode.is(SHOULDER)) {
            double angle = Math.toRadians(yaw + 90.0F);
            return new Vec3d(
                    player.getX() + Math.sin(angle) * 0.42D,
                    player.getY() + player.getStandingEyeHeight() * 0.60D,
                    player.getZ() - Math.cos(angle) * 0.42D
            );
        }
        if (mode.is(LEAD)) {
            double angle = Math.toRadians(yaw);
            double x = player.getX() + Math.sin(angle) * distance;
            double z = player.getZ() - Math.cos(angle) * distance;
            return new Vec3d(x, findGroundY(x, player.getY(), z), z);
        }
        if (mode.is(ORBIT)) {
            orbitAngle = (orbitAngle + speed.getValue() * 3.25F) % 360.0F;
            double angle = Math.toRadians(orbitAngle);
            double x = player.getX() + Math.cos(angle) * distance;
            double z = player.getZ() + Math.sin(angle) * distance;
            return new Vec3d(x, findGroundY(x, player.getY(), z), z);
        }
        return player.getPos();
    }

    private void teleportTo(Vec3d desired, PlayerEntity player) {
        Vec3d spawn = desired;
        if (mode.is(FOLLOW)) {
            double angle = Math.toRadians(player.getYaw() + 155.0F);
            double distance = Math.max(1.0D, radius.getValue());
            double x = player.getX() + Math.sin(angle) * distance;
            double z = player.getZ() - Math.cos(angle) * distance;
            spawn = new Vec3d(x, findGroundY(x, player.getY(), z), z);
        }
        position = spawn;
        previousPosition = spawn;
        velocity = Vec3d.ZERO;
        bodyYaw = yawTo(spawn, player.getPos());
        previousBodyYaw = bodyYaw;
        walkAmount = 0.0F;
        previousWalkAmount = 0.0F;
    }

    private void onRender3D(Render3DEvent.Data event) {
        if (mc.player == null || mc.world == null || position == null || previousPosition == null) {
            return;
        }

        long now = System.currentTimeMillis();
        updateBlink(now);
        float tickDelta = event.partialTicks();
        Vec3d renderPos = previousPosition.lerp(position, tickDelta);
        float renderYaw = MathHelper.lerpAngleDegrees(tickDelta, previousBodyYaw, bodyYaw);
        float movement = MathHelper.lerp(tickDelta, previousWalkAmount, walkAmount);
        float phase = MathHelper.lerp(tickDelta, previousWalkPhase, walkPhase);
        idlePhase += 0.025F;

        float roll = 0.0F;
        float bounce = (float) Math.sin(idlePhase) * 0.008F;
        float pitch = 0.0F;
        float lateral = 0.0F;
        float stretch = 0.0F;
        if (waddle.getValue()) {
            float step = (float) Math.sin(phase);
            float doubleStep = (float) Math.sin(phase * 2.0F);
            roll = step * 4.8F * movement;
            bounce += Math.abs(step) * 0.055F * movement;
            pitch = (2.0F + doubleStep * 1.5F) * movement;
            lateral = step * 0.022F * movement;
            stretch = doubleStep * 0.022F * movement;
        }

        Camera camera = mc.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getPos();
        MatrixStack matrices = event.matrixStack();
        matrices.push();
        matrices.translate(renderPos.x - cameraPos.x, renderPos.y + bounce + 0.02D - cameraPos.y, renderPos.z - cameraPos.z);

        if (shadow.getValue() && !mode.is(SHOULDER)) {
            renderShadow(matrices, movement);
        }

        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-renderYaw));
        matrices.translate(lateral, 0.0F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(roll));

        float baseScale = 0.018F * scale.getValue();
        matrices.scale(baseScale * (1.0F - stretch * 0.45F), baseScale * (1.0F + stretch), baseScale * (1.0F - stretch * 0.45F));

        String charName = character.getValue();
        Identifier eyes = getEyesTexture(charName);
        Identifier mouth = getMouthTexture(charName);

        CompanionModel.render(charName, matrices.peek().getPositionMatrix(), eyes,
                mouth, phase, waddle.getValue() ? movement : 0.0F);
        matrices.pop();
    }

    private Identifier getEyesTexture(String charName) {
        return switch (charName) {
            case KYLE -> blinking ? CompanionModel.KYLE_EYES_CLOSED : CompanionModel.KYLE_EYES_OPEN;
            case KENNY -> blinking ? CompanionModel.KENNY_EYES_CLOSED : CompanionModel.KENNY_EYES_OPEN;
            case STAN -> blinking ? CompanionModel.STAN_EYES_CLOSED : CompanionModel.STAN_EYES_OPEN;
            default -> blinking ? CompanionModel.CARTMAN_EYES_CLOSED : CompanionModel.CARTMAN_EYES_OPEN;
        };
    }

    private Identifier getMouthTexture(String charName) {
        return switch (charName) {
            case KYLE -> CompanionModel.KYLE_MOUTH_DEFAULT;
            case KENNY -> null;
            case STAN -> CompanionModel.STAN_MOUTH_DEFAULT;
            default -> CompanionModel.CARTMAN_MOUTH_DEFAULT;
        };
    }

    private void updateBlink(long now) {
        if (!blinking && now >= nextBlinkTime) {
            blinking = true;
            blinkEndTime = now + 140L;
        } else if (blinking && now >= blinkEndTime) {
            blinking = false;
            nextBlinkTime = now + 2500L + (long) (Math.random() * 3000L);
        }
    }

    private boolean bodyBlocked(double x, double y, double z) {
        return hasCollision(x - BODY_RADIUS, y + 0.08D, z - BODY_RADIUS)
                || hasCollision(x + BODY_RADIUS, y + 0.08D, z - BODY_RADIUS)
                || hasCollision(x - BODY_RADIUS, y + 0.08D, z + BODY_RADIUS)
                || hasCollision(x + BODY_RADIUS, y + 0.08D, z + BODY_RADIUS)
                || hasCollision(x, y + BODY_HEIGHT, z);
    }

    private boolean hasCollision(double x, double y, double z) {
        if (mc.world == null) {
            return false;
        }
        BlockPos pos = BlockPos.ofFloored(x, y, z);
        BlockState state = mc.world.getBlockState(pos);
        return !state.isAir() && !state.getCollisionShape(mc.world, pos).isEmpty();
    }

    private double findGroundY(double x, double referenceY, double z) {
        if (mc.world == null) {
            return referenceY;
        }
        int startY = MathHelper.floor(referenceY + 2.0D);
        BlockPos.Mutable pos = new BlockPos.Mutable(MathHelper.floor(x), startY, MathHelper.floor(z));
        for (int y = startY; y >= startY - 9; y--) {
            pos.setY(y);
            BlockState state = mc.world.getBlockState(pos);
            if (!state.isAir() && !state.getCollisionShape(mc.world, pos).isEmpty()) {
                return y + state.getCollisionShape(mc.world, pos).getMax(net.minecraft.util.math.Direction.Axis.Y);
            }
        }
        return referenceY;
    }

    private static float yawTo(Vec3d from, Vec3d to) {
        return (float) Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
    }

    private static float approachYaw(float current, float target, float factor) {
        return current + MathHelper.wrapDegrees(target - current) * factor;
    }

    private void renderShadow(MatrixStack matrices, float movement) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int alpha = Math.round(105.0F - movement * 15.0F);
        int segments = 16;
        float radiusX = 0.42F;
        float radiusZ = 0.36F;
        for (int i = 0; i < segments; i++) {
            float first = (float) (i * Math.PI * 2.0D / segments);
            float second = (float) ((i + 1) * Math.PI * 2.0D / segments);
            float x1 = MathHelper.cos(first) * radiusX;
            float z1 = MathHelper.sin(first) * radiusZ;
            float x2 = MathHelper.cos(second) * radiusX;
            float z2 = MathHelper.sin(second) * radiusZ;
            buffer.vertex(matrix, 0.0F, 0.01F, 0.0F).color(0, 0, 0, alpha);
            buffer.vertex(matrix, x1, 0.01F, z1).color(0, 0, 0, 0);
            buffer.vertex(matrix, x2, 0.01F, z2).color(0, 0, 0, 0);
            buffer.vertex(matrix, 0.0F, 0.01F, 0.0F).color(0, 0, 0, alpha);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }
}
