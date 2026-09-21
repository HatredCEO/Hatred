package evil.hatred.api.utils.rotation.manager;

import evil.hatred.api.utils.rotation.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class Rotation {
    public static final Rotation DEFAULT = new Rotation(0.0f, 0.0f);

    private float yaw;
    private float pitch;

    public Rotation(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public Rotation(Entity entity) {
        this.yaw = entity.getYaw();
        this.pitch = entity.getPitch();
    }

    public Rotation(Vec2f vec) {
        this.yaw = vec.x;
        this.pitch = vec.y;
    }

    public Rotation(Vec3d vec) {
        Vec2f calculated = RotationUtil.calculate(vec);
        this.yaw = calculated.x;
        this.pitch = calculated.y;
    }

    public Vec3d getVector() {
        float pitchRadians = this.pitch * ((float) Math.PI / 180.0f);
        float yawRadians = -this.yaw * ((float) Math.PI / 180.0f);
        float cosYaw = MathHelper.cos(yawRadians);
        float sinYaw = MathHelper.sin(yawRadians);
        float cosPitch = MathHelper.cos(pitchRadians);
        float sinPitch = MathHelper.sin(pitchRadians);
        return new Vec3d(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
    }

    public float getDelta(Rotation target) {
        float yawDelta = MathHelper.wrapDegrees(target.getYaw() - this.yaw);
        float pitchDelta = target.getPitch() - this.pitch;
        return (float) Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
    }

    public double getDeltaDouble(Rotation target) {
        double yawDelta = MathHelper.wrapDegrees(target.getYaw() - this.yaw);
        double pitchDelta = MathHelper.wrapDegrees(target.getPitch() - this.pitch);
        return Math.hypot(yawDelta, pitchDelta);
    }

    public static Vector2f camera() {
        return new Vector2f(cameraYaw(), cameraPitch());
    }

    public static float cameraYaw() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null) return 0.0f;
        var camera = mc.gameRenderer.getCamera();
        return camera.isReady() ? camera.getYaw() : mc.player.getYaw();
    }

    public static float cameraPitch() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null) return 0.0f;
        var camera = mc.gameRenderer.getCamera();
        return camera.isReady() ? camera.getPitch() : mc.player.getPitch();
    }

    public static Rotation from(PlayerEntity player, Entity target) {
        Vec3d playerPos = player.getCameraPosVec(0.0f);
        Vec3d targetPos = target.getPos().add(0.0, target.getHeight() * 0.5, 0.0);
        double dx = targetPos.x - playerPos.x;
        double dy = targetPos.y - playerPos.y;
        double dz = targetPos.z - playerPos.z;
        double distanceXZ = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, distanceXZ));
        return new Rotation(yaw, pitch);
    }

    public final Vec3d toVector() {
        return this.getVector();
    }

    public Rotation adjustSensitivity() {
        return this;
    }

    public Rotation rotationDeltaTo(Rotation targetRotation) {
        return RotationUtil.calculateDelta(this, targetRotation);
    }

    public boolean isValid() {
        return Float.isFinite(this.yaw) && Float.isFinite(this.pitch);
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    @Override
    public String toString() {
        return "Rotation(yaw=" + this.yaw + ", pitch=" + this.pitch + ")";
    }

    public record VecRotation(Rotation rotation, Vec3d vec) {
    }
}
