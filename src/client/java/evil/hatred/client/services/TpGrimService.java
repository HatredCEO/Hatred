package evil.hatred.client.services;

import evil.hatred.api.utils.other.TextUtil;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class TpGrimService {
    private static final TpGrimService INSTANCE = new TpGrimService();
    private static final double STEP_MIN = 7.0D;
    private static final double STEP_MAX = 9.5D;
    private static final int WORLD_MIN_Y = -64;
    private static final int WORLD_MAX_Y = 320;
    private static final double CLIMB_THRESHOLD = 2.0D;

    private final Map<String, Vec3d> positions = new HashMap<>();
    private Vec3d destination;
    private boolean active;
    private int waitTicks;
    private int stepCount;

    private TpGrimService() {
    }

    public void start(double x, double y, double z) {
        this.destination = new Vec3d(x, y, z);
        this.active = true;
        this.waitTicks = 0;
        this.stepCount = 0;
        this.success("TP -> %.1f %.1f %.1f".formatted(x, y, z));
    }

    public boolean startToPlayer(String name) {
        Vec3d position = this.positions.get(name.toLowerCase(Locale.ROOT));
        if (position == null) {
            this.error("Player not found: " + name);
            if (!this.positions.isEmpty()) {
                this.info("Available: " + String.join(", ", this.positions.keySet()));
            }
            return false;
        }

        this.success("TP to %s (%.1f %.1f %.1f)".formatted(name, position.x, position.y, position.z));
        this.start(position.x, position.y, position.z);
        return true;
    }

    public void stop() {
        if (!this.active) {
            this.info("TP is already stopped.");
            return;
        }

        this.active = false;
        this.destination = null;
        this.info("TP stopped.");
    }

    public void status() {
        if (!this.active || this.destination == null) {
            this.info("TP is inactive.");
            return;
        }

        MinecraftClient minecraft = MinecraftClient.getInstance();
        ClientPlayerEntity player = minecraft.player;
        double distance = player == null ? 0.0D : player.getPos().distanceTo(this.destination);
        this.info("TP active: %.1f %.1f %.1f | left %.1f | steps %d"
                .formatted(this.destination.x, this.destination.y, this.destination.z, distance, this.stepCount));
    }

    public boolean isActive() {
        return this.active;
    }

    public void vclip(double blocks) {
        MinecraftClient minecraft = MinecraftClient.getInstance();
        ClientPlayerEntity player = minecraft.player;
        if (player == null || player.networkHandler == null) {
            this.error("Player is not ready.");
            return;
        }

        Vec3d target = player.getPos().add(0.0D, blocks, 0.0D);
        this.performMove(player, target);
        this.success("VClip Grim -> %.1f blocks | Y=%.1f".formatted(blocks, target.y));
    }

    public void tick() {
        MinecraftClient minecraft = MinecraftClient.getInstance();
        this.updatePositions(minecraft);
        if (!this.active || this.destination == null) {
            return;
        }

        ClientPlayerEntity player = minecraft.player;
        ClientWorld world = minecraft.world;
        if (player == null || world == null || player.networkHandler == null) {
            return;
        }

        if (this.waitTicks > 0) {
            this.waitTicks--;
            this.sendCurrentPosition(player);
            player.setVelocity(0.0D, 0.0D, 0.0D);
            return;
        }

        Vec3d current = player.getPos();
        double distXZ = Math.hypot(this.destination.x - current.x, this.destination.z - current.z);
        if (distXZ < 1.5D) {
            this.active = false;
            this.destination = null;
            player.setVelocity(0.0D, 0.0D, 0.0D);
            player.fallDistance = 0.0F;
            this.success("Arrived! (%d steps)".formatted(this.stepCount));
            return;
        }

        Vec3d direction = this.destination.subtract(current).normalize();
        double moveDist = Math.min(distXZ, ThreadLocalRandom.current().nextDouble(STEP_MIN, STEP_MAX));
        double sideOffset = ThreadLocalRandom.current().nextDouble(-0.4D, 0.4D);
        Vec3d side = new Vec3d(-direction.z, 0.0D, direction.x).multiply(sideOffset);
        Vec3d nextXZ = current.add(direction.multiply(moveDist)).add(side);

        if (this.isHole(world, nextXZ.x, nextXZ.z, current.y)) {
            nextXZ = this.bypassHole(world, current, nextXZ);
            this.info("Hole detected, bypassing.");
        }

        double surfaceAtNext = this.getRealSurfaceY(world, nextXZ.x, nextXZ.z);
        boolean climbing = surfaceAtNext - current.y > CLIMB_THRESHOLD;
        double finalY = climbing
                ? this.findFullBuriedY(world, nextXZ.x, nextXZ.z)
                : this.findHalfBuriedY(world, nextXZ.x, nextXZ.z);

        this.performMove(player, new Vec3d(nextXZ.x, finalY, nextXZ.z));
        this.stepCount++;
        if (this.stepCount % 4 == 0) {
            this.waitTicks = ThreadLocalRandom.current().nextInt(12, 18);
            this.info("%s | Y=%.1f | pause %d | left %.0f"
                    .formatted(climbing ? "Up" : "Move", finalY, this.waitTicks, distXZ));
        } else {
            this.waitTicks = ThreadLocalRandom.current().nextInt(2, 4);
        }
    }

    private boolean isSolid(BlockState state) {
        return !state.isAir() && !state.isLiquid() && state.blocksMovement();
    }

    private double getRealSurfaceY(ClientWorld world, double x, double z) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        for (int y = WORLD_MAX_Y; y >= WORLD_MIN_Y; y--) {
            if (this.isSolid(world.getBlockState(new BlockPos(blockX, y, blockZ)))) {
                return y + 1.0D;
            }
        }
        return WORLD_MIN_Y + 1.0D;
    }

    private double findHalfBuriedY(ClientWorld world, double x, double z) {
        return this.getRealSurfaceY(world, x, z) - 0.9D;
    }

    private double findFullBuriedY(ClientWorld world, double x, double z) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        double surfaceY = this.getRealSurfaceY(world, x, z);
        int surfaceBlock = (int) Math.floor(surfaceY) - 1;
        for (int y = surfaceBlock; y >= Math.max(WORLD_MIN_Y, surfaceBlock - 5); y--) {
            BlockState lower = world.getBlockState(new BlockPos(blockX, y, blockZ));
            BlockState upper = world.getBlockState(new BlockPos(blockX, y + 1, blockZ));
            if (this.isSolid(lower) && this.isSolid(upper)) {
                return y + 0.1D;
            }
        }
        return surfaceY - 0.9D;
    }

    private boolean isHole(ClientWorld world, double x, double z, double currentY) {
        return currentY - this.getRealSurfaceY(world, x, z) > 4.0D;
    }

    private Vec3d bypassHole(ClientWorld world, Vec3d current, Vec3d nextXZ) {
        Vec3d direction = nextXZ.subtract(current).normalize();
        Vec3d perpendicular = new Vec3d(-direction.z, 0.0D, direction.x);
        double[] offsets = {2.0D, -2.0D, 4.0D, -4.0D, 6.0D, -6.0D};
        for (double offset : offsets) {
            Vec3d candidate = nextXZ.add(perpendicular.multiply(offset));
            if (!this.isHole(world, candidate.x, candidate.z, current.y)) {
                return candidate;
            }
        }
        return current.add(this.destination.subtract(current).normalize().multiply(3.0D));
    }

    private void performMove(ClientPlayerEntity player, Vec3d target) {
        player.networkHandler.sendPacket(new PlayerMoveC2SPacket.Full(
                target.x,
                target.y,
                target.z,
                player.getYaw(),
                player.getPitch(),
                true,
                player.horizontalCollision
        ));
        player.setPosition(target.x, target.y, target.z);
        player.setVelocity(0.0D, 0.0D, 0.0D);
        player.fallDistance = 0.0F;
    }

    private void sendCurrentPosition(ClientPlayerEntity player) {
        player.networkHandler.sendPacket(new PlayerMoveC2SPacket.Full(
                player.getX(),
                player.getY(),
                player.getZ(),
                player.getYaw(),
                player.getPitch(),
                true,
                player.horizontalCollision
        ));
    }

    private void updatePositions(MinecraftClient minecraft) {
        if (minecraft.world == null) {
            return;
        }

        for (PlayerEntity player : minecraft.world.getPlayers()) {
            if (player != minecraft.player) {
                this.positions.put(player.getName().getString().toLowerCase(Locale.ROOT), player.getPos());
            }
        }

    }

    private void info(String message) {
        TextUtil.sendMessage(Formatting.GRAY + message);
    }

    private void success(String message) {
        TextUtil.sendMessage(Formatting.GREEN + message);
    }

    private void error(String message) {
        TextUtil.sendMessage(Formatting.RED + message);
    }

    public static TpGrimService getInstance() {
        return INSTANCE;
    }
}
