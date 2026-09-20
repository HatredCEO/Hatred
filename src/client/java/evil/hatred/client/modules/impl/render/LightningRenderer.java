package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LightningRenderer implements QuickImports {

    private static final int MAX_BOLTS = 16;
    private static final int SPAWN_PER_TICK = 2;
    private static final long SPAWN_INTERVAL_MS = 42;
    private static final int LIGHTNING_DEPTH = 3;

    private static final int WHITE = 0xFFFFFF;
    private static final int RED = 0xFF3B30;
    private static final long HIT_FLASH_DURATION_MS = 350;

    private static final Identifier BLOOM = Identifier.of("hatred", "images/targetesps/bloom.png");

    public boolean redOnHit = true;

    private final Random random = new Random();
    private final Bolt[] bolts = new Bolt[MAX_BOLTS];
    private int boltCount = 0;
    private long lastSpawn = 0;
    private long lastHitTime = -HIT_FLASH_DURATION_MS;

    public void notifyHit() {
        lastHitTime = System.currentTimeMillis();
    }

    public void render(MatrixStack matrices, LivingEntity target, float tickDelta, float anim, Color themeColor) {
        if (target == null || anim <= 0.01f || mc.gameRenderer == null) {
            boltCount = 0;
            return;
        }

        Camera camera = mc.gameRenderer.getCamera();
        Vec3d camPos = camera.getPos();
        Vec3d basePos = lerpPos(target, tickDelta);

        long now = System.currentTimeMillis();
        if (now - lastSpawn > SPAWN_INTERVAL_MS && boltCount < MAX_BOLTS) {
            for (int s = 0; s < SPAWN_PER_TICK && boltCount < MAX_BOLTS; s++) {
                bolts[boltCount++] = spawnBolt(target, basePos);
            }
            lastSpawn = now;
        }

        float hitT = 0f;
        if (redOnHit && target.hurtTime > 0) {
            hitT = target.hurtTime / 10.0f;
        } else if (redOnHit) {
            long sinceHit = now - lastHitTime;
            if (sinceHit < HIT_FLASH_DURATION_MS) {
                hitT = 1.0f - (sinceHit / (float) HIT_FLASH_DURATION_MS);
            }
        }

        int customColor = themeColor != null ? themeColor.getRGB() : 0xFFFFFF;

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);

        // Pass 1: Draw glowing bloom blobs at all fractal joints
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM);

        BufferBuilder blobBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        boolean hasBlobs = false;

        for (int i = 0; i < boltCount; i++) {
            Bolt bolt = bolts[i];
            if (now - bolt.spawnTime > bolt.lifetimeMs) {
                bolts[i] = bolts[--boltCount];
                i--;
                continue;
            }

            float life = (now - bolt.spawnTime) / (float) bolt.lifetimeMs;
            float fade = 1.0f - life;
            float flicker = 0.65f + random.nextFloat() * 0.35f;
            float boltAlpha = anim * fade * flicker;
            if (boltAlpha <= 0.02f) continue;

            int glowRgb = lerpRgb(customColor, RED, hitT);
            int glowColor = withAlpha(glowRgb, (int) (boltAlpha * 150));

            for (Vec3d point : bolt.points) {
                float blobScale = 0.16f + random.nextFloat() * 0.10f;
                double relX = point.x - camPos.x;
                double relY = point.y - camPos.y;
                double relZ = point.z - camPos.z;

                matrices.push();
                matrices.translate(relX, relY, relZ);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
                matrices.scale(blobScale, blobScale, blobScale);

                Matrix4f matrix = matrices.peek().getPositionMatrix();
                int r = (glowColor >> 16) & 0xFF;
                int g = (glowColor >> 8) & 0xFF;
                int b = glowColor & 0xFF;
                int a = (glowColor >> 24) & 0xFF;

                blobBuffer.vertex(matrix, -0.5F, 0.5F, 0.0F).texture(0.0F, 1.0F).color(r, g, b, a);
                blobBuffer.vertex(matrix, 0.5F, 0.5F, 0.0F).texture(1.0F, 1.0F).color(r, g, b, a);
                blobBuffer.vertex(matrix, 0.5F, -0.5F, 0.0F).texture(1.0F, 0.0F).color(r, g, b, a);
                blobBuffer.vertex(matrix, -0.5F, -0.5F, 0.0F).texture(0.0F, 0.0F).color(r, g, b, a);
                matrices.pop();
                hasBlobs = true;
            }
        }

        if (hasBlobs) {
            BufferRenderer.drawWithGlobalProgram(blobBuffer.end());
        }

        // Pass 2: Draw crisp 3D lightning line paths connecting points
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);

        BufferBuilder lineBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        boolean hasLines = false;

        for (int i = 0; i < boltCount; i++) {
            Bolt bolt = bolts[i];
            float life = (now - bolt.spawnTime) / (float) bolt.lifetimeMs;
            float fade = 1.0f - life;
            float flicker = 0.65f + random.nextFloat() * 0.35f;
            float boltAlpha = anim * fade * flicker;
            if (boltAlpha <= 0.02f) continue;

            int coreRgb = lerpRgb(WHITE, RED, hitT);
            int coreColor = withAlpha(coreRgb, (int) (boltAlpha * 255));

            for (int p = 0; p < bolt.points.size() - 1; p++) {
                Vec3d p1 = bolt.points.get(p).subtract(camPos);
                Vec3d p2 = bolt.points.get(p + 1).subtract(camPos);

                Matrix4f matIdent = matrices.peek().getPositionMatrix();
                lineBuffer.vertex(matIdent, (float) p1.x, (float) p1.y, (float) p1.z).color(coreColor);
                lineBuffer.vertex(matIdent, (float) p2.x, (float) p2.y, (float) p2.z).color(coreColor);
                hasLines = true;
            }
        }

        if (hasLines) {
            BufferRenderer.drawWithGlobalProgram(lineBuffer.end());
        }

        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private Bolt spawnBolt(LivingEntity target, Vec3d basePos) {
        double width = target.getWidth();
        double height = target.getHeight();
        double surfaceRadius = width * 0.5 + 0.05;

        double angle = random.nextDouble() * Math.PI * 2;
        double h = random.nextDouble() * height;

        Vec3d start = basePos.add(Math.cos(angle) * surfaceRadius, h, Math.sin(angle) * surfaceRadius);

        double theta = random.nextDouble() * Math.PI * 2;
        double phi = Math.toRadians((random.nextDouble() - 0.5) * 140.0);
        double dx = Math.cos(phi) * Math.cos(theta);
        double dy = Math.sin(phi);
        double dz = Math.cos(phi) * Math.sin(theta);

        double spikeLength = 0.25 + random.nextDouble() * 0.35;
        Vec3d end = start.add(dx * spikeLength, dy * spikeLength, dz * spikeLength);

        List<Vec3d> points = generateLightningPath(start, end, LIGHTNING_DEPTH, spikeLength * 0.4);

        Bolt bolt = new Bolt();
        bolt.points = points;
        bolt.spawnTime = System.currentTimeMillis();
        bolt.lifetimeMs = 130 + random.nextInt(140);
        return bolt;
    }

    private List<Vec3d> generateLightningPath(Vec3d start, Vec3d end, int depth, double maxOffset) {
        if (depth <= 0) {
            List<Vec3d> result = new ArrayList<>(2);
            result.add(start);
            result.add(end);
            return result;
        }

        Vec3d dir = end.subtract(start);
        Vec3d mid = start.add(dir.multiply(0.5));
        Vec3d perp = randomPerpendicular(dir);
        double offset = (random.nextDouble() - 0.5) * 2.0 * maxOffset;
        Vec3d displacedMid = mid.add(perp.multiply(offset));

        List<Vec3d> left = generateLightningPath(start, displacedMid, depth - 1, maxOffset * 0.5);
        List<Vec3d> right = generateLightningPath(displacedMid, end, depth - 1, maxOffset * 0.5);
        left.remove(left.size() - 1);
        left.addAll(right);
        return left;
    }

    private Vec3d randomPerpendicular(Vec3d dir) {
        Vec3d normDir = dir.normalize();
        Vec3d arbitrary = Math.abs(normDir.y) < 0.9 ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0);
        Vec3d perp1 = normDir.crossProduct(arbitrary).normalize();
        Vec3d perp2 = normDir.crossProduct(perp1).normalize();
        double angle = random.nextDouble() * Math.PI * 2;
        return perp1.multiply(Math.cos(angle)).add(perp2.multiply(Math.sin(angle)));
    }

    private static Vec3d lerpPos(Entity entity, float tickDelta) {
        double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
        double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
        double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());
        return new Vec3d(x, y, z);
    }

    private static int lerpRgb(int rgbA, int rgbB, float t) {
        if (t <= 0f) return rgbA;
        if (t >= 1f) return rgbB;
        int rA = (rgbA >> 16) & 0xFF, gA = (rgbA >> 8) & 0xFF, bA = rgbA & 0xFF;
        int rB = (rgbB >> 16) & 0xFF, gB = (rgbB >> 8) & 0xFF, bB = rgbB & 0xFF;
        int r = (int) (rA + (rB - rA) * t);
        int g = (int) (gA + (gB - gA) * t);
        int b = (int) (bA + (bB - bA) * t);
        return (r << 16) | (g << 8) | b;
    }

    private static int withAlpha(int rgb, int alpha) {
        return (MathHelper.clamp(alpha, 0, 255) << 24) | (rgb & 0x00FFFFFF);
    }

    private static class Bolt {
        List<Vec3d> points;
        long spawnTime;
        long lifetimeMs;
    }
}