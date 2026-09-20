package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.event.EventListener;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.client.modules.impl.combat.KillAura;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;

@ModuleRegister(name = "TargetESP", category = Category.RENDER)
public final class TargetESP extends Module {
    private static final TargetESP INSTANCE = new TargetESP();

    private static final String MARKER = "Marker";
    private static final String FIRE = "Fire";
    private static final String LIGHTNING = "Lightning";
    private static final String CIRCLE = "Circle";
    private static final String PRIZRAKI = "Prizraki";
    private static final String CUBES = "Cubes";
    private static final String CRYSTALS = "Crystals";
    private static final String CRYSTALS2 = "Crystals2";
    private static final String GARLANDS = "Garlands";
    private static final String ORBITS = "Orbits";
    private static final String DNA = "DNA";
    private static final String RUNES = "Runes";
    private static final String CHAIN = "Chain";
    private static final String SWORDS = "Swords";
    private static final String CROWN = "Crown";
    private static final String TYPE_3 = "Type 3";
    private static final String TYPE_4 = "Type 4";
    private static final Identifier FIRE_TEXTURE = Identifier.of("hatred", "images/targetesps/fire.png");
    private static final Identifier BLOOM_TEXTURE = Identifier.of("hatred", "images/targetesps/bloom.png");
    private static final Identifier CHAIN_TEXTURE = Identifier.of("hatred", "images/targetesps/chain.png");
    private static final Identifier SWORD_TEXTURE = Identifier.of("hatred", "images/targetesps/sword.png");
    private static final Identifier CROWN_TEXTURE = Identifier.of("hatred", "images/targetesps/crown.png");
    private static final Identifier CIRCLE_TEXTURE = Identifier.of("hatred", "images/targetesps/circle.png");
    private static final int CUBES_PARTICLES_PER_SPAWN = 1;
    private static final float CUBES_SPAWN_INTERVAL = 0.017F;
    private static final float PRIZRAKI_SPEED = 1.0F;
    private static final float PRIZRAKI_SIZE = 0.4F;
    private static final int GARLAND_LIGHTS = 30;
    private static final int GARLAND_SPIRALS = 3;

    private static float rotationAngle;
    private static float rotationSpeed;
    private static boolean reversing;
    private static long lastUpdateTime = System.currentTimeMillis();
    private static long lastPrizrakTime = System.currentTimeMillis();

    private final LightningRenderer lightningRenderer = new LightningRenderer();
    private final ModeSetting espMode = new ModeSetting("TargetEsp").value(MARKER)
<<<<<<< HEAD
            .values(MARKER, FIRE, LIGHTNING, CIRCLE, PRIZRAKI, CUBES, CRYSTALS, CRYSTALS2, GARLANDS);
=======
            .values(MARKER, FIRE, CIRCLE, PRIZRAKI, CUBES, CRYSTALS, CRYSTALS2, GARLANDS, ORBITS, DNA, RUNES, CHAIN, SWORDS, CROWN);
>>>>>>> 7f3cdf780f279600e2c2deb24473ab1de9e1e8cc
    private final ModeSetting markerMode = new ModeSetting("MarketMode").value(TYPE_3).values(TYPE_3, TYPE_4)
            .setVisible(() -> this.espMode.is(MARKER));
    private final ArrayList<Particle> particles = new ArrayList<>();
    private float spawnAccumulator;
    private long lastCubeTime;
    private Entity cubeParticleTarget;

    private TargetESP() {
        this.addSettings(this.espMode, this.markerMode);
    }

    @Override
    public void onEvent() {
        EventListener renderEvent = Render3DEvent.getInstance().subscribe(new Listener<Render3DEvent.Data>(this::onRender3D));
        this.addEvents(renderEvent);
    }

    private void onRender3D(Render3DEvent.Data event) {
        Entity target = this.getTarget();
        if (target == null || target == mc.player || target instanceof ArmorStandEntity) {
            this.resetPolyakState();
            return;
        }

        if (this.espMode.is(FIRE)) {
            this.renderFire(target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(LIGHTNING)) {
            this.lightningRenderer.render(event.matrixStack(), (LivingEntity) target, event.partialTicks(), 1.0F, this.themeColor());
        } else if (this.espMode.is(CIRCLE)) {
            this.renderCircle(target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(PRIZRAKI)) {
            this.renderPrizraki((LivingEntity) target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(CUBES)) {
            this.renderCubes((LivingEntity) target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(CRYSTALS)) {
            this.renderCrystals((LivingEntity) target, event.matrixStack(), event.partialTicks(), false);
        } else if (this.espMode.is(CRYSTALS2)) {
            this.renderCrystals((LivingEntity) target, event.matrixStack(), event.partialTicks(), true);
        } else if (this.espMode.is(GARLANDS)) {
            this.renderGarlands((LivingEntity) target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(ORBITS)) {
            this.renderOrbits((LivingEntity) target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(DNA)) {
            this.renderDNA((LivingEntity) target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(RUNES)) {
            this.renderRunes((LivingEntity) target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(CHAIN)) {
            this.renderChain((LivingEntity) target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(SWORDS)) {
            this.renderSwords((LivingEntity) target, event.matrixStack(), event.partialTicks());
        } else if (this.espMode.is(CROWN)) {
            this.renderCrown((LivingEntity) target, event.matrixStack(), event.partialTicks());
        } else {
            this.renderMarker(target, event.matrixStack(), event.partialTicks());
        }
    }

    private Entity getTarget() {
        KillAura aura = KillAura.getInstance();
        LivingEntity target = aura.getTarget();
        if (!aura.isEnabled() || target == null || !target.isAlive() || target.isRemoved()) {
            return null;
        }
        return target;
    }

    private void renderMarker(Entity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Box hitBox = target.getBoundingBox();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        double x = targetPos.x;
        double y = targetPos.y + (hitBox.maxY - hitBox.minY) / 2.0;
        double z = targetPos.z;

        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(camera.getRotation());
        matrices.scale(0.6F, 0.6F, 0.6F);
        tickRotation();
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotationAngle));

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.setShaderTexture(0, this.markerTexture());
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        matrices.translate(-0.75F, -0.75F, -0.01F);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        int color = this.themeColor().getRGB();
        buffer.vertex(matrix, 0.0F, 1.5F, 0.0F).texture(0.0F, 1.0F).color(color);
        buffer.vertex(matrix, 1.5F, 1.5F, 0.0F).texture(1.0F, 1.0F).color(color);
        buffer.vertex(matrix, 1.5F, 0.0F, 0.0F).texture(1.0F, 0.0F).color(color);
        buffer.vertex(matrix, 0.0F, 0.0F, 0.0F).texture(0.0F, 0.0F).color(color);
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        matrices.pop();
    }

    private void renderCircle(Entity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        float height = target.getHeight() + 0.1F;
        double duration = 2500.0;
        double elapsed = System.currentTimeMillis() % duration;
        boolean side = elapsed > duration / 2.0;
        double progress = elapsed / (duration / 2.0);
        if (side) {
            progress -= 1.0;
        } else {
            progress = 1.0 - progress;
        }

        progress = progress < 0.5
                ? 2.0 * progress * progress
                : 1.0 - Math.pow(-2.0 * progress + 2.0, 2.0) / 2.0;
        double eased = height / 1.5F * (progress > 0.5 ? 1.0 - progress : progress) * (side ? -1.0 : 1.0);

        matrices.push();
        matrices.translate(targetPos.x, targetPos.y, targetPos.z);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();

        boolean visible = mc.player != null && mc.player.canSee(target);
        if (visible) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }

        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        Color themeColor = this.themeColor();
        int bloomColor = themeColor.getRGB();
        int coreColor = new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 1).getRGB();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        for (int i = 0; i <= 360; i++) {
            double angle = Math.toRadians(i);
            float x = (float) (Math.cos(angle) * target.getWidth());
            float z = (float) (Math.sin(angle) * target.getWidth());
            buffer.vertex(matrix, x, (float) (height * progress + eased), z).color(coreColor);
            buffer.vertex(matrix, x, (float) (height * progress), z).color(bloomColor);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i <= 360; i++) {
            double angle = Math.toRadians(i);
            float x = (float) (Math.cos(angle) * target.getWidth());
            float z = (float) (Math.sin(angle) * target.getWidth());
            buffer.vertex(matrix, x, (float) (height * progress), z).color(bloomColor);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        RenderSystem.enableCull();
        if (visible) {
            RenderSystem.depthMask(true);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        matrices.pop();
    }

    private void renderFire(Entity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        float age = target.age + tickDelta;

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.setShaderTexture(0, FIRE_TEXTURE);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        Color themeColor = this.themeColor();

        boolean visible = mc.player != null && mc.player.canSee(target);
        if (visible) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float ageMultiplier = age * 2.5F;

        for (int j = 0; j < 3; j++) {
            float jOffset = j * 120.0F;
            float jMultiplier = j + 1.0F;
            for (int i = 0; i <= 14; i++) {
                float iFloat = i;
                double radians = Math.toRadians(((iFloat / 1.5F + age) * 8.0F + jOffset) % 2880.0F);
                double sinQuad = Math.sin(Math.toRadians(ageMultiplier + i * jMultiplier) * 3.0) / 1.8;
                float offset = iFloat / 14.0F;
                float scale = 0.3F;
                int color = this.applyOpacity(themeColor.getRGB(), offset);
                double ghostX = targetPos.x + Math.cos(radians) * target.getWidth();
                double ghostY = targetPos.y + 1.0 + sinQuad;
                double ghostZ = targetPos.z + Math.sin(radians) * target.getWidth();

                matrices.push();
                matrices.translate(ghostX, ghostY, ghostZ);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                buffer.vertex(matrix, -scale, scale, 0.0F).texture(0.0F, 1.0F).color(color);
                buffer.vertex(matrix, scale, scale, 0.0F).texture(1.0F, 1.0F).color(color);
                buffer.vertex(matrix, scale, -scale, 0.0F).texture(1.0F, 0.0F).color(color);
                buffer.vertex(matrix, -scale, -scale, 0.0F).texture(0.0F, 0.0F).color(color);
                matrices.pop();
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        if (visible) {
            RenderSystem.depthMask(true);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }



    private static void setUniform(ShaderProgram shader, String name, float value) {
        GlUniform uniform = shader.getUniform(name);
        if (uniform != null) {
            uniform.set(value);
        }
    }

    private static void setUniform3(ShaderProgram shader, String name, float x, float y, float z) {
        GlUniform uniform = shader.getUniform(name);
        if (uniform != null) {
            uniform.set(x, y, z);
        }
    }

    private void renderGarlands(LivingEntity target, MatrixStack matrices, float tickDelta) {
        float animation = 1.0F;
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        float height = target.getHeight();
        float radius = target.getWidth() * 1.2F;
        float offset = (System.currentTimeMillis() % 4000L) / 4000.0F * 360.0F;

        matrices.push();
        matrices.translate(targetPos.x, targetPos.y, targetPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);

        BufferBuilder bulbBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float size = 0.15F * easeOutCubic(animation);
        for (int i = 0; i <= GARLAND_LIGHTS; i++) {
            float progress = i / (float) GARLAND_LIGHTS;
            float angle = (float) Math.toRadians(offset + progress * 360.0F * GARLAND_SPIRALS);
            float currentRadius = radius * (1.0F - progress * 0.6F);
            float x = (float) Math.cos(angle) * currentRadius;
            float z = (float) Math.sin(angle) * currentRadius;
            float y = progress * height;
            float twinkle = (float) Math.sin(System.currentTimeMillis() / 100.0 + i) * 0.2F + 0.8F;
            int color = this.applyOpacity(this.getFestiveColor(i), animation * twinkle);

            this.drawBillboard(bulbBuffer, matrices, x, y, z, size, camera.getYaw(), camera.getPitch(), color);
        }
        BufferRenderer.drawWithGlobalProgram(bulbBuffer.end());

        matrices.pop();
        this.restoreBloomState();
    }

    private void renderOrbits(LivingEntity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        float centerY = target.getHeight() * 0.5F;
        float radius = Math.max(0.68F, target.getWidth() * 1.38F);
        long now = System.currentTimeMillis();
        float baseTime = (now % 3600000L) / 1000.0F;

        Color theme = this.themeColor();
        int baseColor = theme.getRGB();
        float redF = theme.getRed() / 255.0F;
        float greenF = theme.getGreen() / 255.0F;
        float blueF = theme.getBlue() / 255.0F;
        int coreColor = this.applyOpacity(baseColor, 0.95F);
        int glowColor = this.applyOpacity(baseColor, 0.35F);

        boolean visible = mc.player != null && mc.player.canSee(target);

        matrices.push();
        matrices.translate(targetPos.x, targetPos.y + centerY, targetPos.z);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        if (visible) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }

        // 1. Central Core Torso Energy Glow
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        BufferBuilder coreBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float coreSize = radius * 0.95F;
        float coreAlpha = 0.28F + 0.08F * (float) Math.sin(baseTime * 4.0F);
        this.putBloomQuad(coreBuffer, matrices, 0.0, 0.0, 0.0, coreSize, redF, greenF, blueF, coreAlpha, camera);
        BufferRenderer.drawWithGlobalProgram(coreBuffer.end());

        // 2. Orbital 3D Track Rings
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);

        float[][] ringConfigs = new float[][]{
                {52.0F, 0.0F, baseTime * 42.0F, 1.0F},
                {0.0F, 48.0F, -baseTime * 36.0F, 1.06F},
                {-38.0F, 32.0F, baseTime * 48.0F + 120.0F, 0.96F}
        };

        for (float[] cfg : ringConfigs) {
            float rotX = cfg[0];
            float rotZ = cfg[1];
            float rotY = cfg[2];
            float r = radius * cfg[3];

            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rotX));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotZ));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotY));

            Matrix4f matrix = matrices.peek().getPositionMatrix();

            // Outer glow ribbon
            RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
            BufferBuilder ribbon = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            float halfWidth = 0.042F;
            for (int i = 0; i <= 60; i++) {
                double angle = Math.toRadians((i / 60.0) * 360.0);
                float cos = (float) Math.cos(angle);
                float sin = (float) Math.sin(angle);
                ribbon.vertex(matrix, cos * (r - halfWidth), 0.0F, sin * (r - halfWidth)).color(glowColor);
                ribbon.vertex(matrix, cos * (r + halfWidth), 0.0F, sin * (r + halfWidth)).color(glowColor);
            }
            BufferRenderer.drawWithGlobalProgram(ribbon.end());

            // Core bright line
            BufferBuilder line = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
            for (int i = 0; i <= 60; i++) {
                double angle = Math.toRadians((i / 60.0) * 360.0);
                float cos = (float) Math.cos(angle);
                float sin = (float) Math.sin(angle);
                line.vertex(matrix, cos * r, 0.0F, sin * r).color(coreColor);
            }
            BufferRenderer.drawWithGlobalProgram(line.end());

            matrices.pop();
        }
        GL11.glDisable(GL11.GL_LINE_SMOOTH);

        // 3. Orbiting Satellites with Comet Tails
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        BufferBuilder satBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        for (int k = 0; k < ringConfigs.length; k++) {
            float[] cfg = ringConfigs[k];
            float rotX = cfg[0];
            float rotZ = cfg[1];
            float rotY = cfg[2];
            float r = radius * cfg[3];

            for (int s = 0; s < 2; s++) {
                float speedSign = (s == 0 ? 1.0F : -0.85F);
                double satAngleBase = (baseTime * 95.0F * speedSign + s * 180.0F + k * 60.0F) % 360.0F;

                // Comet tail segments trailing behind the satellite
                for (int t = 4; t >= 0; t--) {
                    double satAngle = Math.toRadians(satAngleBase - t * 4.0 * speedSign);
                    double lx = Math.cos(satAngle) * r;
                    double lz = Math.sin(satAngle) * r;

                    double ryRad = Math.toRadians(rotY);
                    double yx = lx * Math.cos(ryRad) + lz * Math.sin(ryRad);
                    double yz = -lx * Math.sin(ryRad) + lz * Math.cos(ryRad);

                    double rzRad = Math.toRadians(rotZ);
                    double zx = yx * Math.cos(rzRad);
                    double zy = yx * Math.sin(rzRad);
                    double zz = yz;

                    double rxRad = Math.toRadians(rotX);
                    double xx = zx;
                    double xy = zy * Math.cos(rxRad) - zz * Math.sin(rxRad);
                    double xz = zy * Math.sin(rxRad) + zz * Math.cos(rxRad);

                    if (t == 0) {
                        // Satellite head: outer colored halo + white core
                        this.putBloomQuad(satBuffer, matrices, xx, xy, xz, 0.55F, redF, greenF, blueF, 0.45F, camera);
                        this.putBloomQuad(satBuffer, matrices, xx, xy, xz, 0.20F, 1.0F, 1.0F, 1.0F, 0.95F, camera);
                    } else {
                        // Trailing tail particles fading out
                        float tailAlpha = (1.0F - t / 5.0F) * 0.35F;
                        float tailScale = 0.35F * (1.0F - t / 6.0F);
                        this.putBloomQuad(satBuffer, matrices, xx, xy, xz, tailScale, redF, greenF, blueF, tailAlpha, camera);
                    }
                }
            }
        }
        BufferRenderer.drawWithGlobalProgram(satBuffer.end());

        matrices.pop();
        if (visible) {
            RenderSystem.depthMask(true);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderDNA(LivingEntity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        float height = target.getHeight() + 0.2F;
        float radius = Math.max(0.48F, target.getWidth() * 0.98F);
        long now = System.currentTimeMillis();
        float baseTime = (now % 3600000L) / 1000.0F;
        float anim = (baseTime * 72.0F) % 360.0F;

        Color theme = this.themeColor();
        int baseColor = theme.getRGB();
        float redF = theme.getRed() / 255.0F;
        float greenF = theme.getGreen() / 255.0F;
        float blueF = theme.getBlue() / 255.0F;

        boolean visible = mc.player != null && mc.player.canSee(target);

        matrices.push();
        matrices.translate(targetPos.x, targetPos.y, targetPos.z);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        if (visible) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }

        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        int steps = 64;
        float turns = 2.2F;

        // Traveling energy pulse wave ascending the strands
        BufferBuilder lineBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        for (int i = 0; i < steps; i++) {
            float p0 = (float) i / steps;
            float p1 = (float) (i + 1) / steps;
            float y0 = p0 * height;
            float y1 = p1 * height;

            double a0 = Math.toRadians(anim + p0 * 360.0F * turns);
            double a1 = Math.toRadians(anim + p1 * 360.0F * turns);

            float x0A = (float) Math.cos(a0) * radius;
            float z0A = (float) Math.sin(a0) * radius;
            float x1A = (float) Math.cos(a1) * radius;
            float z1A = (float) Math.sin(a1) * radius;

            // Traveling electric wave pulse
            float wave0 = (float) Math.sin(p0 * 10.0F - baseTime * 7.0F) * 0.5F + 0.5F;
            float wave1 = (float) Math.sin(p1 * 10.0F - baseTime * 7.0F) * 0.5F + 0.5F;
            float baseFade0 = (float) Math.sin(p0 * Math.PI);
            float baseFade1 = (float) Math.sin(p1 * Math.PI);

            float alpha0 = baseFade0 * (0.60F + 0.40F * wave0);
            float alpha1 = baseFade1 * (0.60F + 0.40F * wave1);
            int c0 = this.applyOpacity(baseColor, alpha0);
            int c1 = this.applyOpacity(baseColor, alpha1);

            // Strand A
            lineBuffer.vertex(matrix, x0A, y0, z0A).color(c0);
            lineBuffer.vertex(matrix, x1A, y1, z1A).color(c1);

            // Strand B
            lineBuffer.vertex(matrix, -x0A, y0, -z0A).color(c0);
            lineBuffer.vertex(matrix, -x1A, y1, -z1A).color(c1);

            // Connecting rungs (base pairs)
            if (i % 4 == 0) {
                int rungCol = this.applyOpacity(baseColor, baseFade0 * 0.75F);
                lineBuffer.vertex(matrix, x0A, y0, z0A).color(rungCol);
                lineBuffer.vertex(matrix, -x0A, y0, -z0A).color(rungCol);
            }
        }
        BufferRenderer.drawWithGlobalProgram(lineBuffer.end());
        GL11.glDisable(GL11.GL_LINE_SMOOTH);

        // Bloom nodes and center rungs
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        BufferBuilder bloomBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        for (int i = 0; i <= steps; i += 4) {
            float p = (float) i / steps;
            float y = p * height;
            double a = Math.toRadians(anim + p * 360.0F * turns);
            float x = (float) Math.cos(a) * radius;
            float z = (float) Math.sin(a) * radius;
            float wave = (float) Math.sin(p * 10.0F - baseTime * 7.0F) * 0.5F + 0.5F;
            float alpha = (float) Math.sin(p * Math.PI) * (0.6F + 0.4F * wave);

            if (alpha > 0.05F) {
                this.putBloomQuad(bloomBuffer, matrices, x, y, z, 0.32F, redF, greenF, blueF, alpha * 0.55F, camera);
                this.putBloomQuad(bloomBuffer, matrices, -x, y, -z, 0.32F, redF, greenF, blueF, alpha * 0.55F, camera);
                // Traveling energy packet in center of rung
                float packetOffset = (float) Math.sin(baseTime * 8.0F + i) * 0.6F;
                this.putBloomQuad(bloomBuffer, matrices, x * packetOffset, y, z * packetOffset, 0.22F, 1.0F, 1.0F, 1.0F, alpha * 0.7F, camera);
            }
        }
        BufferRenderer.drawWithGlobalProgram(bloomBuffer.end());

        matrices.pop();
        if (visible) {
            RenderSystem.depthMask(true);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderRunes(LivingEntity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        float radius = Math.max(0.75F, target.getWidth() * 1.55F);
        long now = System.currentTimeMillis();
        float baseTime = (now % 3600000L) / 1000.0F;

        float rotCW = (baseTime * 35.0F) % 360.0F;
        float rotCCW = (-baseTime * 25.0F) % 360.0F;
        float pulse = (float) Math.sin(baseTime * 3.0F) * 0.04F + 1.0F;
        float r = radius * pulse;

        Color theme = this.themeColor();
        int baseColor = theme.getRGB();
        float redF = theme.getRed() / 255.0F;
        float greenF = theme.getGreen() / 255.0F;
        float blueF = theme.getBlue() / 255.0F;

        boolean visible = mc.player != null && mc.player.canSee(target);

        matrices.push();
        matrices.translate(targetPos.x, targetPos.y + 0.02, targetPos.z);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        if (visible) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }

        Matrix4f matrix = matrices.peek().getPositionMatrix();

        // 1. Radiant Ground Portal / Floor Bloom Flare (Soft shader glow disc on terrain)
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        BufferBuilder floorBloom = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float floorGlowSize = r * 2.8F;
        float floorAlpha = (0.28F + 0.07F * (float) Math.sin(baseTime * 4.0F));
        int floorGlowColor = this.applyOpacity(baseColor, floorAlpha);
        floorBloom.vertex(matrix, -floorGlowSize, 0.0F, -floorGlowSize).texture(0.0F, 0.0F).color(floorGlowColor);
        floorBloom.vertex(matrix, floorGlowSize, 0.0F, -floorGlowSize).texture(1.0F, 0.0F).color(floorGlowColor);
        floorBloom.vertex(matrix, floorGlowSize, 0.0F, floorGlowSize).texture(1.0F, 1.0F).color(floorGlowColor);
        floorBloom.vertex(matrix, -floorGlowSize, 0.0F, floorGlowSize).texture(0.0F, 1.0F).color(floorGlowColor);
        BufferRenderer.drawWithGlobalProgram(floorBloom.end());

        // 2. Concentric Textured Glowing Rings (using CIRCLE_TEXTURE)
        RenderSystem.setShaderTexture(0, CIRCLE_TEXTURE);
        BufferBuilder circleBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        // Outer Ring quad with rotation
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotCW * 0.5F));
        Matrix4f mRot1 = matrices.peek().getPositionMatrix();
        int ring1Color = this.applyOpacity(baseColor, 0.9F);
        circleBuffer.vertex(mRot1, -r, 0.0F, -r).texture(0.0F, 0.0F).color(ring1Color);
        circleBuffer.vertex(mRot1, r, 0.0F, -r).texture(1.0F, 0.0F).color(ring1Color);
        circleBuffer.vertex(mRot1, r, 0.0F, r).texture(1.0F, 1.0F).color(ring1Color);
        circleBuffer.vertex(mRot1, -r, 0.0F, r).texture(0.0F, 1.0F).color(ring1Color);
        matrices.pop();

        // Inner Counter-Rotating Ring
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotCCW * 0.7F));
        Matrix4f mRot2 = matrices.peek().getPositionMatrix();
        float innerRingR = r * 0.68F;
        int ring2Color = this.applyOpacity(baseColor, 0.75F);
        circleBuffer.vertex(mRot2, -innerRingR, 0.0F, -innerRingR).texture(0.0F, 0.0F).color(ring2Color);
        circleBuffer.vertex(mRot2, innerRingR, 0.0F, -innerRingR).texture(1.0F, 0.0F).color(ring2Color);
        circleBuffer.vertex(mRot2, innerRingR, 0.0F, innerRingR).texture(1.0F, 1.0F).color(ring2Color);
        circleBuffer.vertex(mRot2, -innerRingR, 0.0F, innerRingR).texture(0.0F, 1.0F).color(ring2Color);
        matrices.pop();

        BufferRenderer.drawWithGlobalProgram(circleBuffer.end());

        // 3. Sacred Hexagram & Octagram Geometry (thick glowing lines)
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        float hexR = r * 0.68F;
        int hexGlow = this.applyOpacity(baseColor, 0.85F);
        BufferBuilder hexLines = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        // Hexagram (Two rotating intersecting triangles)
        for (int t = 0; t < 2; t++) {
            float angleOffset = rotCW + t * 60.0F;
            for (int i = 0; i < 3; i++) {
                double a1 = Math.toRadians(angleOffset + i * 120.0F);
                double a2 = Math.toRadians(angleOffset + (i + 1) * 120.0F);
                float x1 = (float) Math.cos(a1) * hexR;
                float z1 = (float) Math.sin(a1) * hexR;
                float x2 = (float) Math.cos(a2) * hexR;
                float z2 = (float) Math.sin(a2) * hexR;

                hexLines.vertex(matrix, x1, 0.0F, z1).color(hexGlow);
                hexLines.vertex(matrix, x2, 0.0F, z2).color(hexGlow);
            }
        }

        // Inner 8-pointed star
        float octR = r * 0.38F;
        int octGlow = this.applyOpacity(baseColor, 0.65F);
        for (int t = 0; t < 2; t++) {
            float angleOffset = rotCCW + t * 45.0F;
            for (int i = 0; i < 4; i++) {
                double a1 = Math.toRadians(angleOffset + i * 90.0F);
                double a2 = Math.toRadians(angleOffset + (i + 1) * 90.0F);
                float x1 = (float) Math.cos(a1) * octR;
                float z1 = (float) Math.sin(a1) * octR;
                float x2 = (float) Math.cos(a2) * octR;
                float z2 = (float) Math.sin(a2) * octR;

                hexLines.vertex(matrix, x1, 0.0F, z1).color(octGlow);
                hexLines.vertex(matrix, x2, 0.0F, z2).color(octGlow);
            }
        }

        // 4. Ascending Light Pillars from the 6 hexagram vertices
        float pillarHeight = 1.7F;
        int pillarBase = this.applyOpacity(baseColor, 0.85F);
        int pillarTop = this.applyOpacity(baseColor, 0.0F);

        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(rotCW + i * 60.0F);
            float vx = (float) Math.cos(a) * hexR;
            float vz = (float) Math.sin(a) * hexR;
            hexLines.vertex(matrix, vx, 0.0F, vz).color(pillarBase);
            hexLines.vertex(matrix, vx, pillarHeight, vz).color(pillarTop);
        }
        BufferRenderer.drawWithGlobalProgram(hexLines.end());
        GL11.glDisable(GL11.GL_LINE_SMOOTH);

        // 5. Volumetric Light Ribbons rising from vertices (Camera-facing quads with vertical fade)
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder beamQuads = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float beamHalfW = 0.045F;
        float camYaw = camera.getYaw();
        double camRad = Math.toRadians(camYaw + 90.0);
        float nx = (float) Math.cos(camRad) * beamHalfW;
        float nz = (float) Math.sin(camRad) * beamHalfW;

        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(rotCW + i * 60.0F);
            float vx = (float) Math.cos(a) * hexR;
            float vz = (float) Math.sin(a) * hexR;
            int bColor = this.applyOpacity(baseColor, 0.45F);
            int tColor = this.applyOpacity(baseColor, 0.0F);

            beamQuads.vertex(matrix, vx - nx, 0.0F, vz - nz).color(bColor);
            beamQuads.vertex(matrix, vx + nx, 0.0F, vz + nz).color(bColor);
            beamQuads.vertex(matrix, vx + nx, pillarHeight, vz + nz).color(tColor);
            beamQuads.vertex(matrix, vx - nx, pillarHeight, vz - nz).color(tColor);
        }
        BufferRenderer.drawWithGlobalProgram(beamQuads.end());

        // 6. Arcane Floating Stars and Spark Motes orbiting and rising
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        BufferBuilder moteBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        // Vertex Runes (6 bright glowing runes at hexagram vertices)
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(rotCW + i * 60.0F);
            float vx = (float) Math.cos(a) * hexR;
            float vz = (float) Math.sin(a) * hexR;
            float vPulse = (float) Math.sin(baseTime * 5.0F + i) * 0.06F + 0.22F;
            this.putBloomQuad(moteBuffer, matrices, vx, 0.02, vz, vPulse, 1.0F, 1.0F, 1.0F, 0.95F, camera);
            this.putBloomQuad(moteBuffer, matrices, vx, 0.02, vz, vPulse * 2.2F, redF, greenF, blueF, 0.55F, camera);
        }

        // Spiral Rising Arcane Wisps
        for (int i = 0; i < 12; i++) {
            double progress = ((baseTime * 0.45 + i * (1.0 / 12.0)) % 1.0);
            float wy = (float) (progress * pillarHeight);
            float wAlpha = (float) Math.sin(progress * Math.PI);
            double wa = Math.toRadians(rotCW * 1.5 + i * 30.0 + progress * 180.0);
            float wr = hexR * (0.5F + 0.5F * (float) (1.0 - progress * 0.4));
            float wx = (float) Math.cos(wa) * wr;
            float wz = (float) Math.sin(wa) * wr;

            this.putBloomQuad(moteBuffer, matrices, wx, wy, wz, 0.28F, redF, greenF, blueF, wAlpha * 0.65F, camera);
            this.putBloomQuad(moteBuffer, matrices, wx, wy, wz, 0.12F, 1.0F, 1.0F, 1.0F, wAlpha * 0.9F, camera);
        }
        BufferRenderer.drawWithGlobalProgram(moteBuffer.end());

        matrices.pop();
        if (visible) {
            RenderSystem.depthMask(true);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderChain(LivingEntity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        float centerY = target.getHeight() * 0.52F;
        float baseRadius = target.getWidth() * 1.35F;
        float bandHeight = Math.max(0.85F, target.getHeight() * 0.52F);
        long now = System.currentTimeMillis();
        float time = (now % 3600000L) / 1000.0F * 45.0F;

        // Damage impact response: compress radius and flash brighter
        float impact = target.hurtTime > 0 ? (target.hurtTime / 10.0F) : 0.0F;
        float radius = baseRadius * (1.0F - impact * 0.22F);

        Color theme = this.themeColor();
        int baseColor = theme.getRGB();
        if (impact > 0.0F) {
            baseColor = lerpColor(impact * 0.6F, baseColor, 0xFFFFFFFF);
        }

        boolean visible = mc.player != null && mc.player.canSee(target);

        matrices.push();
        matrices.translate(targetPos.x, targetPos.y + centerY, targetPos.z);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        if (visible) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }

        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, CHAIN_TEXTURE);

        float roll = (float) Math.sin(time * 0.04) * 16.0F;
        float pitch = (float) Math.cos(time * 0.035) * 16.0F;

        // Band 1: primary chain band
        renderChainCylinder(matrices, radius, bandHeight, roll, pitch, time * 2.5F, baseColor, 0.0F);
        // Band 2: secondary counter-rotating chain band
        renderChainCylinder(matrices, radius * 1.08F, bandHeight * 0.85F, -roll, -pitch, -time * 2.2F, baseColor, 0.35F);

        matrices.pop();
        if (visible) {
            RenderSystem.depthMask(true);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderChainCylinder(MatrixStack matrices, float radius, float bandHeight,
                                     float roll, float pitch, float spin, int color, float uvOffset) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(roll));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        int segments = 48;
        float uvRepeats = 4.0F;
        float bottomY = -bandHeight * 0.5F;
        float topY = bandHeight * 0.5F;

        for (int i = 0; i < segments; i++) {
            float p0 = (float) i / segments;
            float p1 = (float) (i + 1) / segments;
            float a0 = (p0 * 360.0F) + spin;
            float a1 = (p1 * 360.0F) + spin;
            double r0 = Math.toRadians(a0);
            double r1 = Math.toRadians(a1);

            float x0 = (float) Math.cos(r0) * radius;
            float z0 = (float) Math.sin(r0) * radius;
            float x1 = (float) Math.cos(r1) * radius;
            float z1 = (float) Math.sin(r1) * radius;

            float wobble0 = (float) Math.sin(p0 * Math.PI * 4.0 + spin * 0.05) * 0.06F;
            float wobble1 = (float) Math.sin(p1 * Math.PI * 4.0 + spin * 0.05) * 0.06F;

            float u0 = (p0 * uvRepeats) + uvOffset;
            float u1 = (p1 * uvRepeats) + uvOffset;

            buffer.vertex(matrix, x0, bottomY + wobble0, z0).texture(u0, 0.0F).color(color);
            buffer.vertex(matrix, x1, bottomY + wobble1, z1).texture(u1, 0.0F).color(color);
            buffer.vertex(matrix, x1, topY + wobble1, z1).texture(u1, 1.0F).color(color);
            buffer.vertex(matrix, x0, topY + wobble0, z0).texture(u0, 1.0F).color(color);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        matrices.pop();
    }

    private void renderSwords(LivingEntity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        float centerY = target.getHeight() * 0.55F;
        float radius = Math.max(0.7F, target.getWidth() * 1.5F);
        long now = System.currentTimeMillis();
        float baseTime = (now % 3600000L) / 1000.0F;

        Color theme = this.themeColor();
        int baseColor = theme.getRGB();
        float redF = theme.getRed() / 255.0F;
        float greenF = theme.getGreen() / 255.0F;
        float blueF = theme.getBlue() / 255.0F;

        boolean visible = mc.player != null && mc.player.canSee(target);

        matrices.push();
        matrices.translate(targetPos.x, targetPos.y + centerY, targetPos.z);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        if (visible) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }

        int swordCount = 6;
        float rotSpeed = 50.0F;
        float orbitAngle = (baseTime * rotSpeed) % 360.0F;

        // 1. Render Swords (using SWORD_TEXTURE)
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, SWORD_TEXTURE);
        BufferBuilder swordBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        float swordWidth = 0.28F;
        float swordHeight = 0.56F;

        for (int i = 0; i < swordCount; i++) {
            float angleDeg = orbitAngle + i * (360.0F / swordCount);
            double angleRad = Math.toRadians(angleDeg);

            float hover = (float) Math.sin(baseTime * 3.5F + i * 1.05F) * 0.10F;
            float sx = (float) Math.cos(angleRad) * radius;
            float sz = (float) Math.sin(angleRad) * radius;
            float sy = hover;

            matrices.push();
            matrices.translate(sx, sy, sz);

            // Rotate sword to point inwards towards target and tilt downwards at 40 degrees!
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-angleDeg - 90.0F));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(40.0F));

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            int col = this.applyOpacity(baseColor, 0.95F);
            swordBuffer.vertex(matrix, -swordWidth, swordHeight, 0.0F).texture(0.0F, 0.0F).color(col);
            swordBuffer.vertex(matrix, swordWidth, swordHeight, 0.0F).texture(1.0F, 0.0F).color(col);
            swordBuffer.vertex(matrix, swordWidth, -swordHeight, 0.0F).texture(1.0F, 1.0F).color(col);
            swordBuffer.vertex(matrix, -swordWidth, -swordHeight, 0.0F).texture(0.0F, 1.0F).color(col);

            matrices.pop();
        }
        BufferRenderer.drawWithGlobalProgram(swordBuffer.end());

        // 2. Trailing sword bloom gleams & orbit ring flare
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        BufferBuilder bloomBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        for (int i = 0; i < swordCount; i++) {
            float angleDeg = orbitAngle + i * (360.0F / swordCount);
            double angleRad = Math.toRadians(angleDeg);
            float hover = (float) Math.sin(baseTime * 3.5F + i * 1.05F) * 0.10F;
            float sx = (float) Math.cos(angleRad) * radius;
            float sz = (float) Math.sin(angleRad) * radius;

            // Hilt gleam
            this.putBloomQuad(bloomBuffer, matrices, sx, hover + 0.15, sz, 0.45F, redF, greenF, blueF, 0.65F, camera);
            this.putBloomQuad(bloomBuffer, matrices, sx, hover + 0.15, sz, 0.18F, 1.0F, 1.0F, 1.0F, 0.95F, camera);

            // Trailing ghost behind sword
            double trailRad = Math.toRadians(angleDeg - 12.0F);
            float tx = (float) Math.cos(trailRad) * radius;
            float tz = (float) Math.sin(trailRad) * radius;
            this.putBloomQuad(bloomBuffer, matrices, tx, hover, tz, 0.35F, redF, greenF, blueF, 0.30F, camera);
        }
        BufferRenderer.drawWithGlobalProgram(bloomBuffer.end());

        matrices.pop();
        if (visible) {
            RenderSystem.depthMask(true);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderCrown(LivingEntity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d targetPos = this.lerpedPos(target, tickDelta).subtract(camera.getPos());
        float headY = target.getHeight() + 0.32F;
        long now = System.currentTimeMillis();
        float baseTime = (now % 3600000L) / 1000.0F;
        float hover = (float) Math.sin(baseTime * 2.8F) * 0.06F;

        Color theme = this.themeColor();
        int baseColor = theme.getRGB();
        float redF = theme.getRed() / 255.0F;
        float greenF = theme.getGreen() / 255.0F;
        float blueF = theme.getBlue() / 255.0F;

        boolean visible = mc.player != null && mc.player.canSee(target);

        matrices.push();
        matrices.translate(targetPos.x, targetPos.y + headY + hover, targetPos.z);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        if (visible) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }

        // 1. Halo Ring on the bottom of the crown
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, CIRCLE_TEXTURE);
        BufferBuilder haloBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float haloR = 0.42F;
        int haloCol = this.applyOpacity(baseColor, 0.85F);
        Matrix4f mHalo = matrices.peek().getPositionMatrix();
        haloBuffer.vertex(mHalo, -haloR, 0.0F, -haloR).texture(0.0F, 0.0F).color(haloCol);
        haloBuffer.vertex(mHalo, haloR, 0.0F, -haloR).texture(1.0F, 0.0F).color(haloCol);
        haloBuffer.vertex(mHalo, haloR, 0.0F, haloR).texture(1.0F, 1.0F).color(haloCol);
        haloBuffer.vertex(mHalo, -haloR, 0.0F, haloR).texture(0.0F, 1.0F).color(haloCol);
        BufferRenderer.drawWithGlobalProgram(haloBuffer.end());

        // 2. Crown Billboard facing camera
        RenderSystem.setShaderTexture(0, CROWN_TEXTURE);
        BufferBuilder crownBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        float crownScale = 0.38F;
        Matrix4f mCrown = matrices.peek().getPositionMatrix();
        int crownCol = this.applyOpacity(baseColor, 0.95F);
        crownBuffer.vertex(mCrown, -crownScale, crownScale * 1.6F, 0.0F).texture(0.0F, 0.0F).color(crownCol);
        crownBuffer.vertex(mCrown, crownScale, crownScale * 1.6F, 0.0F).texture(1.0F, 0.0F).color(crownCol);
        crownBuffer.vertex(mCrown, crownScale, 0.0F, 0.0F).texture(1.0F, 1.0F).color(crownCol);
        crownBuffer.vertex(mCrown, -crownScale, 0.0F, 0.0F).texture(0.0F, 1.0F).color(crownCol);
        BufferRenderer.drawWithGlobalProgram(crownBuffer.end());
        matrices.pop();

        // 3. Orbiting Celestial Gems / Sparkle Bloom Motes around the crown
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        BufferBuilder gemsBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        // Core crown glow
        this.putBloomQuad(gemsBuffer, matrices, 0.0, crownScale * 0.8, 0.0, 0.85F, redF, greenF, blueF, 0.45F, camera);

        // 3 orbiting halo gems
        for (int i = 0; i < 3; i++) {
            double a = Math.toRadians((baseTime * 80.0F + i * 120.0F) % 360.0F);
            float gx = (float) Math.cos(a) * 0.52F;
            float gz = (float) Math.sin(a) * 0.52F;
            float gy = crownScale * 0.7F + (float) Math.sin(baseTime * 4.0F + i) * 0.06F;

            this.putBloomQuad(gemsBuffer, matrices, gx, gy, gz, 0.32F, redF, greenF, blueF, 0.75F, camera);
            this.putBloomQuad(gemsBuffer, matrices, gx, gy, gz, 0.14F, 1.0F, 1.0F, 1.0F, 0.95F, camera);
        }
        BufferRenderer.drawWithGlobalProgram(gemsBuffer.end());

        matrices.pop();
        if (visible) {
            RenderSystem.depthMask(true);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static int lerpColor(float t, int c1, int c2) {
        t = MathHelper.clamp(t, 0.0F, 1.0F);
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private void renderPrizraki(LivingEntity target, MatrixStack matrices, float tickDelta) {
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d camPos = camera.getPos();
        Vec3d targetPos = this.lerpedPos(target, tickDelta);
        double rx = targetPos.x - camPos.x + 0.2;
        double ry = targetPos.y - camPos.y + 0.38 + target.getHeight() / 2.0;
        double rz = targetPos.z - camPos.z;
        double radius = 0.4 + target.getWidth() / 2.0;
        float speed = 30.0F / PRIZRAKI_SPEED;
        double distance = 6.0;
        int length = 34;
        long now = System.currentTimeMillis();
        Color color = this.themeColor();
        float r = color.getRed() / 255.0F;
        float g = color.getGreen() / 255.0F;
        float b = color.getBlue() / 255.0F;

        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int trail = 0; trail < 3; trail++) {
            for (int i = 0; i < length; i++) {
                double angle = 0.05F * (now - lastPrizrakTime - i * distance) / speed;
                double s = Math.sin(angle * Math.PI) * radius;
                double c = Math.cos(angle * Math.PI) * radius;
                double o = trail == 0 ? Math.cos(angle * Math.PI) * radius : Math.sin(angle * Math.PI) * radius;
                float t = i / (float) (length - 1);
                float currentSize = PRIZRAKI_SIZE * (1.0F - t * 0.5F);
                float alpha = 1.0F - t * 0.9F;
                double px = rx + (trail == 1 ? -s : s);
                double py = ry + o;
                double pz = rz + (trail == 2 ? c : -c);
                float cr = Math.min(1.0F, r * 1.5F);
                float cg = Math.min(1.0F, g * 1.5F);
                float cb = Math.min(1.0F, b * 1.5F);

                this.putBloomQuad(buffer, matrices, px, py, pz, currentSize * 0.6F, r, g, b, alpha * 0.15F, camera);
                this.putBloomQuad(buffer, matrices, px, py, pz, currentSize * 0.35F, r, g, b, alpha * 0.35F, camera);
                this.putBloomQuad(buffer, matrices, px, py, pz, currentSize * 0.15F, cr, cg, cb, alpha, camera);
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        this.restoreBloomState();
    }

    private void renderCrystals(LivingEntity target, MatrixStack matrices, float tickDelta, boolean sharp) {
        if (mc.player == null) {
            return;
        }

        Camera camera = mc.gameRenderer.getCamera();
        Vec3d camPos = camera.getPos();
        Vec3d targetPos = this.lerpedPos(target, tickDelta);
        float time = (mc.player.age + tickDelta) * 6.0F;
        float entityHeight = target.getHeight();
        float halfWidth = target.getWidth() * 0.5F;
        Color color = this.themeColor();
        float r = Math.min(1.0F, color.getRed() / 255.0F * 1.3F);
        float g = Math.min(1.0F, color.getGreen() / 255.0F * 1.3F);
        float b = Math.min(1.0F, color.getBlue() / 255.0F * 1.3F);

        matrices.push();
        matrices.translate(targetPos.x - camPos.x, targetPos.y - camPos.y, targetPos.z - camPos.z);

        int crystalCount = 18;
        float pelvisY = entityHeight * 0.35F;
        float torsoY = entityHeight * 0.55F;
        float neckY = entityHeight * 0.74F;

        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);

        BufferBuilder crystalBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        for (int i = 0; i < crystalCount; i++) {
            float s1 = (float) Math.sin(i * 1.7F + 0.3F) * 0.5F + 0.5F;
            float s2 = (float) Math.cos(i * 2.3F + 0.7F) * 0.5F + 0.5F;
            float s3 = (float) Math.sin(i * 3.1F + 1.1F) * 0.5F + 0.5F;
            float angle = time + i * (360.0F / crystalCount) + s1 * 12.0F;
            float radius = halfWidth + 0.25F + s3 * 0.15F;
            float cx = radius * (float) Math.cos(Math.toRadians(angle));
            float cz = radius * (float) Math.sin(Math.toRadians(angle));
            float cy = s2 * entityHeight;
            float lookY = this.getCrystalLookY(cy, entityHeight, pelvisY, torsoY, neckY);
            float dx = -cx;
            float dy = lookY - cy;
            float dz = -cz;
            float yaw = (float) Math.toDegrees(Math.atan2(dz, dx));
            float pitch = (float) Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

            this.drawCrystalShape(crystalBuffer, matrices, cx, cy, cz, 0.18F, yaw, pitch,
                    (int) (r * 255.0F), (int) (g * 255.0F), (int) (b * 255.0F), 200, sharp);
        }
        BufferRenderer.drawWithGlobalProgram(crystalBuffer.end());

        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);

        BufferBuilder glowBuffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int i = 0; i < crystalCount; i++) {
            float s1 = (float) Math.sin(i * 1.7F + 0.3F) * 0.5F + 0.5F;
            float s2 = (float) Math.cos(i * 2.3F + 0.7F) * 0.5F + 0.5F;
            float s3 = (float) Math.sin(i * 3.1F + 1.1F) * 0.5F + 0.5F;
            float angle = time + i * (360.0F / crystalCount) + s1 * 12.0F;
            float radius = halfWidth + 0.25F + s3 * 0.15F;
            float cx = radius * (float) Math.cos(Math.toRadians(angle));
            float cz = radius * (float) Math.sin(Math.toRadians(angle));
            float cy = s2 * entityHeight;

            this.putBloomQuad(glowBuffer, matrices, cx, cy, cz, 0.99F, r, g, b, 0.15F, camera);
            this.putBloomQuad(glowBuffer, matrices, cx, cy, cz, 0.63F, r, g, b, 0.25F, camera);
        }
        BufferRenderer.drawWithGlobalProgram(glowBuffer.end());
        matrices.pop();
        this.restoreBloomState();
    }

    private void renderCubes(LivingEntity target, MatrixStack matrices, float tickDelta) {
        if (this.cubeParticleTarget != target) {
            this.particles.clear();
            this.spawnAccumulator = 0.0F;
            this.lastCubeTime = 0L;
            this.cubeParticleTarget = target;
        }

        Camera camera = mc.gameRenderer.getCamera();
        long now = System.currentTimeMillis();
        if (this.lastCubeTime == 0L) {
            this.lastCubeTime = now;
        }
        float dt = Math.min((now - this.lastCubeTime) / 1000.0F, 0.1F);
        this.lastCubeTime = now;

        this.spawnAccumulator += dt;
        while (this.spawnAccumulator >= CUBES_SPAWN_INTERVAL) {
            this.spawnAccumulator -= CUBES_SPAWN_INTERVAL;
            for (int i = 0; i < CUBES_PARTICLES_PER_SPAWN; i++) {
                double angle = Math.random() * 360.0;
                double px = Math.cos(Math.toRadians(angle)) * 0.7;
                double py = random(0.04, 0.2);
                double pz = Math.sin(Math.toRadians(angle)) * 0.7;
                this.particles.add(new Particle(target, px, py, pz));
            }
        }

        Iterator<Particle> iterator = this.particles.iterator();
        ArrayList<Particle> toRender = new ArrayList<>();
        while (iterator.hasNext()) {
            Particle particle = iterator.next();
            particle.update(dt);
            if (now - particle.time > 1000L) {
                iterator.remove();
            } else {
                toRender.add(particle);
            }
        }

        int color = this.themeColor().getRGB();
        for (Particle particle : toRender) {
            particle.renderCube(matrices, camera, color, tickDelta);
        }

        if (toRender.isEmpty()) {
            return;
        }

        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, BLOOM_TEXTURE);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        boolean hasBloom = false;
        for (Particle particle : toRender) {
            if (particle.renderBloom(buffer, matrices, camera, color, tickDelta)) {
                hasBloom = true;
            }
        }

        if (!hasBloom) {
            this.restoreBloomState();
            return;
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        this.restoreBloomState();
    }

    private Identifier markerTexture() {
        return Identifier.of("hatred", "images/targetesps/" + this.markerFileName());
    }

    private String markerFileName() {
        return switch (this.markerMode.getValue()) {
            case TYPE_4 -> "targetesp4.png";
            default -> "targetesp3.png";
        };
    }

    private Vec3d lerpedPos(Entity entity, float tickDelta) {
        double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
        double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
        double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());
        return new Vec3d(x, y, z);
    }

    private Color themeColor() {
        return Themes.getAccentColor(255);
    }

    private int applyOpacity(int color, float opacity) {
        opacity = MathHelper.clamp(opacity, 0.0F, 1.0F);
        Color base = new Color(color, true);
        return new Color(base.getRed(), base.getGreen(), base.getBlue(), (int) (base.getAlpha() * opacity)).getRGB();
    }

    private void drawBillboard(BufferBuilder buffer, MatrixStack matrices, float x, float y, float z,
                               float scale, float yaw, float pitch, int color) {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        buffer.vertex(matrix, -scale, -scale, 0.0F).texture(0.0F, 0.0F).color(color);
        buffer.vertex(matrix, -scale, scale, 0.0F).texture(0.0F, 1.0F).color(color);
        buffer.vertex(matrix, scale, scale, 0.0F).texture(1.0F, 1.0F).color(color);
        buffer.vertex(matrix, scale, -scale, 0.0F).texture(1.0F, 0.0F).color(color);
        matrices.pop();
    }

    private int getFestiveColor(int index) {
        return (index & 1) == 0
                ? Themes.getAccentColor(255).getRGB()
                : Themes.getModuleEnabledColor(255).getRGB();
    }

    private void putBloomQuad(BufferBuilder buffer, MatrixStack matrices, double x, double y, double z,
                              float scale, float r, float g, float b, float alpha, Camera camera) {
        if (alpha <= 0.001F || scale <= 0.0001F) {
            return;
        }

        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        matrices.scale(scale, scale, scale);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        int red = (int) (MathHelper.clamp(r, 0.0F, 1.0F) * 255.0F);
        int green = (int) (MathHelper.clamp(g, 0.0F, 1.0F) * 255.0F);
        int blue = (int) (MathHelper.clamp(b, 0.0F, 1.0F) * 255.0F);
        int a = (int) (MathHelper.clamp(alpha, 0.0F, 1.0F) * 255.0F);

        buffer.vertex(matrix, -0.5F, 0.5F, 0.0F).texture(0.0F, 1.0F).color(red, green, blue, a);
        buffer.vertex(matrix, 0.5F, 0.5F, 0.0F).texture(1.0F, 1.0F).color(red, green, blue, a);
        buffer.vertex(matrix, 0.5F, -0.5F, 0.0F).texture(1.0F, 0.0F).color(red, green, blue, a);
        buffer.vertex(matrix, -0.5F, -0.5F, 0.0F).texture(0.0F, 0.0F).color(red, green, blue, a);
        matrices.pop();
    }

    private void drawCrystalShape(BufferBuilder buffer, MatrixStack matrices, float x, float y, float z,
                                  float scale, float yaw, float pitch, int r, int g, int b, int a, boolean sharp) {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(pitch));
        matrices.scale(scale, scale, scale);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float width = sharp ? 0.35F : 0.7F;
        float height = sharp ? 1.2F : 1.0F;

        this.triangle(buffer, matrix, height, 0.0F, 0.0F, 0.0F, width, 0.0F, 0.0F, 0.0F, width, r, g, b, a);
        this.triangle(buffer, matrix, height, 0.0F, 0.0F, 0.0F, 0.0F, width, 0.0F, -width, 0.0F, r, g, b, a);
        this.triangle(buffer, matrix, height, 0.0F, 0.0F, 0.0F, -width, 0.0F, 0.0F, 0.0F, -width, r, g, b, a);
        this.triangle(buffer, matrix, height, 0.0F, 0.0F, 0.0F, 0.0F, -width, 0.0F, width, 0.0F, r, g, b, a);
        this.triangle(buffer, matrix, -height, 0.0F, 0.0F, 0.0F, width, 0.0F, 0.0F, 0.0F, width, r, g, b, a);
        this.triangle(buffer, matrix, -height, 0.0F, 0.0F, 0.0F, 0.0F, width, 0.0F, -width, 0.0F, r, g, b, a);
        this.triangle(buffer, matrix, -height, 0.0F, 0.0F, 0.0F, -width, 0.0F, 0.0F, 0.0F, -width, r, g, b, a);
        this.triangle(buffer, matrix, -height, 0.0F, 0.0F, 0.0F, 0.0F, -width, 0.0F, width, 0.0F, r, g, b, a);
        matrices.pop();
    }

    private void triangle(BufferBuilder buffer, Matrix4f matrix,
                          float x1, float y1, float z1,
                          float x2, float y2, float z2,
                          float x3, float y3, float z3,
                          int r, int g, int b, int a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
        buffer.vertex(matrix, x3, y3, z3).color(r, g, b, a);
    }

    private float getCrystalLookY(float crystalY, float height, float pelvis, float torso, float neck) {
        float normalized = crystalY / height;
        if (normalized < 0.33F) {
            return pelvis;
        }
        return normalized < 0.6F ? torso : neck;
    }

    private void resetPolyakState() {
        this.lastCubeTime = 0L;
        this.spawnAccumulator = 0.0F;
        this.cubeParticleTarget = null;
        this.particles.clear();
    }

    private void restoreBloomState() {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static double random(double min, double max) {
        return min + Math.random() * (max - min);
    }

    private static float easeOutCubic(float t) {
        float value = MathHelper.clamp(t, 0.0F, 1.0F);
        float inverted = 1.0F - value;
        return 1.0F - inverted * inverted * inverted;
    }

    private static int withAlpha(int color, int alpha) {
        Color base = new Color(color, true);
        return new Color(base.getRed(), base.getGreen(), base.getBlue(), MathHelper.clamp(alpha, 0, 255)).getRGB();
    }

    private static float red(int color) {
        return new Color(color, true).getRed() / 255.0F;
    }

    private static float green(int color) {
        return new Color(color, true).getGreen() / 255.0F;
    }

    private static float blue(int color) {
        return new Color(color, true).getBlue() / 255.0F;
    }

    private static float alpha(int color) {
        return new Color(color, true).getAlpha() / 255.0F;
    }

    private static void tickRotation() {
        long currentTime = System.currentTimeMillis();
        long deltaTime = currentTime - lastUpdateTime;
        float deltaSeconds = deltaTime * 0.2F;
        if (!reversing) {
            rotationSpeed += 0.02F * deltaSeconds;
            if (rotationSpeed > 3.0F) {
                rotationSpeed = 3.0F;
                reversing = true;
            }
        } else {
            rotationSpeed -= 0.02F * deltaSeconds;
            if (rotationSpeed < -3.0F) {
                rotationSpeed = -3.0F;
                reversing = false;
            }
        }

        rotationAngle += rotationSpeed * deltaSeconds;
        rotationAngle = (rotationAngle + 360.0F) % 360.0F;
        lastUpdateTime = currentTime;
    }

    public static TargetESP getInstance() {
        return INSTANCE;
    }

    private static final class Particle {
        private final LivingEntity entity;
        private final long time;
        private double x;
        private double y;
        private double z;

        private Particle(LivingEntity entity, double x, double y, double z) {
            this.entity = entity;
            this.x = x;
            this.y = y;
            this.z = z;
            this.time = System.currentTimeMillis();
        }

        private void update(float dt) {
            this.y += random(0.01, 0.04) * dt * 60.0;
        }

        private void renderCube(MatrixStack matrices, Camera camera, int color, float tickDelta) {
            double alive = System.currentTimeMillis() - this.time;
            float life = Math.min(1.0F, (float) alive / 1000.0F);
            float alpha = life > 0.8F ? 1.0F - (life - 0.8F) * 5.0F : (alive < 200.0 ? (float) alive / 200.0F : 1.0F);
            if (alpha <= 0.001F) {
                return;
            }

            Vec3d cam = camera.getPos();
            double ex = MathHelper.lerp(tickDelta, this.entity.lastRenderX, this.entity.getX());
            double ey = MathHelper.lerp(tickDelta, this.entity.lastRenderY, this.entity.getY());
            double ez = MathHelper.lerp(tickDelta, this.entity.lastRenderZ, this.entity.getZ());

            matrices.push();
            matrices.translate(ex - cam.x + this.x, ey - cam.y + this.y, ez - cam.z + this.z);
            double rotation = alive / 10.0;
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) rotation));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) rotation));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) rotation));
            matrices.scale(0.12F, 0.12F, 0.12F);

            RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
            this.drawBox(matrices, withAlpha(color, (int) (alpha * 255.0F)));

            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            matrices.pop();
        }

        private boolean renderBloom(BufferBuilder buffer, MatrixStack matrices, Camera camera, int color, float tickDelta) {
            double alive = System.currentTimeMillis() - this.time;
            float life = Math.min(1.0F, (float) alive / 1000.0F);
            float currentAlpha = life > 0.8F ? 1.0F - (life - 0.8F) * 5.0F : (alive < 200.0 ? (float) alive / 200.0F : 1.0F);
            if (currentAlpha <= 0.001F) {
                return false;
            }

            Vec3d cam = camera.getPos();
            double ex = MathHelper.lerp(tickDelta, this.entity.lastRenderX, this.entity.getX());
            double ey = MathHelper.lerp(tickDelta, this.entity.lastRenderY, this.entity.getY());
            double ez = MathHelper.lerp(tickDelta, this.entity.lastRenderZ, this.entity.getZ());

            matrices.push();
            matrices.translate(ex - cam.x + this.x, ey - cam.y + this.y, ez - cam.z + this.z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
            matrices.scale(0.9F, 0.9F, 0.9F);

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            int red = (int) (red(color) * 255.0F);
            int green = (int) (green(color) * 255.0F);
            int blue = (int) (blue(color) * 255.0F);
            int a = (int) (currentAlpha * 0.12F * 255.0F);
            buffer.vertex(matrix, -0.5F, 0.5F, 0.0F).texture(0.0F, 1.0F).color(red, green, blue, a);
            buffer.vertex(matrix, 0.5F, 0.5F, 0.0F).texture(1.0F, 1.0F).color(red, green, blue, a);
            buffer.vertex(matrix, 0.5F, -0.5F, 0.0F).texture(1.0F, 0.0F).color(red, green, blue, a);
            buffer.vertex(matrix, -0.5F, -0.5F, 0.0F).texture(0.0F, 0.0F).color(red, green, blue, a);
            matrices.pop();
            return true;
        }

        private void drawBox(MatrixStack matrices, int color) {
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            float min = -0.5F;
            float max = 0.5F;
            int lineColor = withAlpha(color, (int) (alpha(color) * 255.0F / 4.0F));
            int fillColor = withAlpha(color, (int) (alpha(color) * 255.0F / 12.0F));

            BufferBuilder lines = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            this.line(lines, matrix, min, min, min, max, min, min, lineColor);
            this.line(lines, matrix, max, min, min, max, max, min, lineColor);
            this.line(lines, matrix, max, max, min, min, max, min, lineColor);
            this.line(lines, matrix, min, max, min, min, min, min, lineColor);
            this.line(lines, matrix, min, min, max, max, min, max, lineColor);
            this.line(lines, matrix, max, min, max, max, max, max, lineColor);
            this.line(lines, matrix, max, max, max, min, max, max, lineColor);
            this.line(lines, matrix, min, max, max, min, min, max, lineColor);
            this.line(lines, matrix, min, min, min, min, min, max, lineColor);
            this.line(lines, matrix, max, min, min, max, min, max, lineColor);
            this.line(lines, matrix, max, max, min, max, max, max, lineColor);
            this.line(lines, matrix, min, max, min, min, max, max, lineColor);
            BufferRenderer.drawWithGlobalProgram(lines.end());

            BufferBuilder faces = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            this.face(faces, matrix, min, min, min, max, min, max, fillColor);
            this.face(faces, matrix, min, max, min, max, max, max, fillColor);
            this.face(faces, matrix, min, min, min, max, max, min, fillColor);
            this.face(faces, matrix, min, min, max, max, max, max, fillColor);
            this.face(faces, matrix, min, min, min, min, max, max, fillColor);
            this.face(faces, matrix, max, min, min, max, max, max, fillColor);
            BufferRenderer.drawWithGlobalProgram(faces.end());
        }

        private void line(BufferBuilder buffer, Matrix4f matrix,
                          float x1, float y1, float z1, float x2, float y2, float z2, int color) {
            buffer.vertex(matrix, x1, y1, z1).color(color);
            buffer.vertex(matrix, x2, y2, z2).color(color);
        }

        private void face(BufferBuilder buffer, Matrix4f matrix,
                          float x1, float y1, float z1, float x2, float y2, float z2, int color) {
            buffer.vertex(matrix, x1, y1, z1).color(color);
            buffer.vertex(matrix, x2, y1, z1).color(color);
            buffer.vertex(matrix, x2, y1, z2).color(color);
            buffer.vertex(matrix, x1, y1, z2).color(color);

            buffer.vertex(matrix, x1, y2, z1).color(color);
            buffer.vertex(matrix, x1, y2, z2).color(color);
            buffer.vertex(matrix, x2, y2, z2).color(color);
            buffer.vertex(matrix, x2, y2, z1).color(color);
        }
    }
}
