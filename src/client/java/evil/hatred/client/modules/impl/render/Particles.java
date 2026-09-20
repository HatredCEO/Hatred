package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@ModuleRegister(name = "Particles", category = Category.RENDER, description = "Levitating world particles")
public final class Particles extends Module {
    private static final String[] TEXTURES = {"Spark", "Star", "Heart", "Dollar", "Snowflake", "Glow", "Ball"};
    private static final Particles INSTANCE = new Particles();

    private final ModeSetting texture = new ModeSetting("Texture").value("Spark").values(TEXTURES)
            .onAction(this::refreshParticleTextures);
    private final SliderSetting count = new SliderSetting("Count").value(25.0f).range(1.0f, 100.0f).step(1.0f);
    private final SliderSetting size = new SliderSetting("Size").value(0.2f).range(0.05f, 0.6f).step(0.05f);
    private final SliderSetting lifeTime = new SliderSetting("Life Time").value(40.0f).range(10.0f, 200.0f).step(1.0f);
    private final SliderSetting spawnDuration = new SliderSetting("Spawn Duration").value(8.0f).range(0.0f, 40.0f).step(1.0f);
    private final SliderSetting dyingDuration = new SliderSetting("Dying Duration").value(15.0f).range(0.0f, 40.0f).step(1.0f);
    private final BooleanSetting rotate = new BooleanSetting("Rotate").value(true);
    private final BooleanSetting trail = new BooleanSetting("Trail").value(false);
    private final SliderSetting trailLength = new SliderSetting("Trail Length").value(5.0f).range(1.0f, 20.0f).step(1.0f)
            .setVisible(trail::getValue);
    private final SliderSetting distance = new SliderSetting("Distance").value(15.0f).range(5.0f, 50.0f).step(1.0f);
    private final SliderSetting height = new SliderSetting("Height").value(8.0f).range(2.0f, 15.0f).step(1.0f);
    private final SliderSetting gravity = new SliderSetting("Float Speed").value(0.3f).range(0.1f, 1.0f).step(0.1f);

    private final List<Particle> worldParticles = new ArrayList<>();
    private int colorIndex;

    private Particles() {
        addSettings(texture, count, size, lifeTime, spawnDuration, dyingDuration,
                rotate, trail, trailLength, distance, height, gravity);
    }

    @Override
    public void onEvent() {
        addEvents(
                UpdateEvent.INSTANCE.subscribe(new Listener<>(event -> updateParticles())),
                Render3DEvent.INSTANCE.subscribe(new Listener<>(this::renderParticles))
        );
    }

    @Override
    public void onDisable() {
        worldParticles.clear();
    }

    private void updateParticles() {
        if (mc.player == null || mc.world == null) {
            worldParticles.clear();
            return;
        }

        worldParticles.removeIf(Particle::tick);

        int targetCount = Math.round(count.getValue());
        ThreadLocalRandom random = ThreadLocalRandom.current();
        while (worldParticles.size() < targetCount) {
            double range = distance.getValue();
            double x = mc.player.getX() + random.nextDouble(-range, range);
            double y = mc.player.getY() + random.nextDouble(0.35, Math.max(0.36, height.getValue()));
            double z = mc.player.getZ() + random.nextDouble(-range, range);
            double drift = gravity.getValue() * 0.018;
            worldParticles.add(createParticle(x, y, z,
                    random.nextDouble(-drift, drift), 0.0, random.nextDouble(-drift, drift)));
        }
        while (worldParticles.size() > targetCount) {
            worldParticles.removeLast();
        }
    }

    private Particle createParticle(double x, double y, double z, double motionX, double motionY, double motionZ) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int maxLife = Math.max(1, Math.round(lifeTime.getValue()));
        int minLife = Math.max(1, maxLife / 2);
        int actualLife = random.nextInt(minLife, maxLife + 1);
        return new Particle(new Vec3d(x, y, z), new Vec3d(motionX, motionY, motionZ), actualLife,
                textureIdentifier(), colorIndex++);
    }

    private Identifier textureIdentifier() {
        String name = texture.getValue().toLowerCase();
        if (texture.is("Spark")) {
            name = "spark_" + ThreadLocalRandom.current().nextInt(1, 5);
        }
        return Identifier.of("hatred", "textures/particles/" + name + ".png");
    }

    private void refreshParticleTextures() {
        worldParticles.forEach(particle -> particle.identifier = textureIdentifier());
    }

    private void renderParticles(Render3DEvent.Data event) {
        if (mc.player == null || mc.world == null) {
            return;
        }
        renderBatched(event.matrixStack(), event.partialTicks());
    }

    private void renderBatched(MatrixStack matrices, float tickDelta) {
        if (worldParticles.isEmpty()) return;

        if (trail.getValue()) renderTrailsBatched(matrices);

        Map<Identifier, List<Particle>> batches = new LinkedHashMap<>();
        for (Particle particle : worldParticles) {
            if (particle.alpha() > 0.001f) {
                batches.computeIfAbsent(particle.identifier, ignored -> new ArrayList<>()).add(particle);
            }
        }

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);

        for (Map.Entry<Identifier, List<Particle>> batch : batches.entrySet()) {
            RenderSystem.setShaderTexture(0, batch.getKey());
            BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (Particle particle : batch.getValue()) {
                particle.appendQuad(buffer, matrices, tickDelta);
            }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private void renderTrailsBatched(MatrixStack matrices) {
        Vec3d camera = mc.gameRenderer.getCamera().getPos();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        for (Particle particle : worldParticles) particle.appendTrail(buffer, matrix, camera);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private Color particleColor(int index, int alpha) {
        Color first = Themes.getAccentColor(255);
        Color second = Themes.getModuleEnabledColor(255);
        float phase = (float) ((Math.sin(System.currentTimeMillis() / 650.0 + index * 0.45) + 1.0) * 0.5);
        int red = Math.round(MathHelper.lerp(phase, first.getRed(), second.getRed()));
        int green = Math.round(MathHelper.lerp(phase, first.getGreen(), second.getGreen()));
        int blue = Math.round(MathHelper.lerp(phase, first.getBlue(), second.getBlue()));
        return new Color(red, green, blue, MathHelper.clamp(alpha, 0, 255));
    }

    private final class Particle {
        private Vec3d previous;
        private Vec3d position;
        private Vec3d velocity;
        private final int maxLife;
        private Identifier identifier;
        private final int index;
        private final float initialRotation = ThreadLocalRandom.current().nextFloat(-180.0f, 180.0f);
        private final Deque<Vec3d> trailPoints = new ArrayDeque<>();
        private int age;

        private Particle(Vec3d position, Vec3d velocity, int maxLife, Identifier identifier, int index) {
            this.previous = position;
            this.position = position;
            this.velocity = velocity;
            this.maxLife = maxLife;
            this.identifier = identifier;
            this.index = index;
        }

        private boolean tick() {
            previous = position;
            double bob = Math.sin((age + index * 7.0) * 0.09) * (0.003 + gravity.getValue() * 0.004);
            position = position.add(velocity.x, bob, velocity.z);
            if (trail.getValue()) {
                trailPoints.addFirst(position);
                while (trailPoints.size() > Math.round(trailLength.getValue())) {
                    trailPoints.removeLast();
                }
            }
            age++;
            return age > maxLife + Math.round(dyingDuration.getValue())
                    || mc.player.getPos().squaredDistanceTo(position) > 6400.0;
        }

        private void appendQuad(BufferBuilder buffer, MatrixStack matrices, float tickDelta) {
            float alpha = alpha();
            if (alpha <= 0.001f) return;

            Camera camera = mc.gameRenderer.getCamera();
            Vec3d pos = previous.lerp(position, tickDelta).subtract(camera.getPos());
            float half = size.getValue() * easeOut(alpha);
            int color = particleColor(index, Math.round(alpha * 255.0f)).getRGB();

            matrices.push();
            matrices.translate(pos.x, pos.y, pos.z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
            if (rotate.getValue()) {
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(initialRotation + age * 6.0f));
            }
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            buffer.vertex(matrix, -half, half, 0.0f).texture(0.0f, 1.0f).color(color);
            buffer.vertex(matrix, half, half, 0.0f).texture(1.0f, 1.0f).color(color);
            buffer.vertex(matrix, half, -half, 0.0f).texture(1.0f, 0.0f).color(color);
            buffer.vertex(matrix, -half, -half, 0.0f).texture(0.0f, 0.0f).color(color);
            matrices.pop();
        }

        private void appendTrail(BufferBuilder buffer, Matrix4f matrix, Vec3d camera) {
            if (!trail.getValue() || trailPoints.size() < 2) return;
            Color base = particleColor(index, Math.round(alpha() * 180.0f));
            int i = 0;
            int total = trailPoints.size();
            Vec3d previousPoint = null;
            for (Vec3d point : trailPoints) {
                if (previousPoint != null) {
                    float fade = 1.0f - i / (float) total;
                    int alpha = Math.round(base.getAlpha() * fade);
                    buffer.vertex(matrix, (float) (previousPoint.x - camera.x), (float) (previousPoint.y - camera.y), (float) (previousPoint.z - camera.z))
                            .color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
                    buffer.vertex(matrix, (float) (point.x - camera.x), (float) (point.y - camera.y), (float) (point.z - camera.z))
                            .color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
                }
                previousPoint = point;
                i++;
            }
        }

        private float alpha() {
            int fadeIn = Math.round(spawnDuration.getValue());
            int fadeOut = Math.round(dyingDuration.getValue());
            float in = fadeIn <= 0 ? 1.0f : MathHelper.clamp(age / (float) fadeIn, 0.0f, 1.0f);
            float out = fadeOut <= 0 ? (age <= maxLife ? 1.0f : 0.0f)
                    : MathHelper.clamp((maxLife + fadeOut - age) / (float) fadeOut, 0.0f, 1.0f);
            return Math.min(in, out);
        }

    }

    private static float easeOut(float value) {
        float inverse = 1.0f - value;
        return 1.0f - inverse * inverse * inverse;
    }

    public static Particles getInstance() {
        return INSTANCE;
    }
}
