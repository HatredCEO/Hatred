package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.event.Listener;
import evil.hatred.api.event.events.client.PacketEvent;
import evil.hatred.api.event.events.client.TickEvent;
import evil.hatred.api.event.events.player.other.UpdateEvent;
import evil.hatred.api.event.events.player.world.AttackEvent;
import evil.hatred.api.event.events.render.Render3DEvent;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.color.ColorUtil;
import evil.hatred.api.utils.color.UIColors;
import net.minecraft.block.BlockState;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@ModuleRegister(name = "Particles", category = Category.RENDER, description = "Кастомные частицы вокруг игрока")
public final class Particles extends Module {
    private static final Particles INSTANCE = new Particles();

    public final BooleanSetting onAttack = new BooleanSetting("On Attack").value(true);
    public final SliderSetting onAtSizs = new SliderSetting("Attack Count").value(20.0f).range(5.0f, 50.0f).step(1.0f)
            .setVisible(onAttack::getValue);

    public final BooleanSetting totem = new BooleanSetting("On Totem").value(true);
    public final SliderSetting onTtSizs = new SliderSetting("Totem Count").value(75.0f).range(20.0f, 150.0f).step(1.0f)
            .setVisible(totem::getValue);

    public final BooleanSetting perka = new BooleanSetting("On Throw").value(true);
    public final SliderSetting onPerkSizs = new SliderSetting("Throw Count").value(3.0f).range(1.0f, 8.0f).step(1.0f)
            .setVisible(perka::getValue);

    public final BooleanSetting worlds = new BooleanSetting("In World").value(true);
    public final SliderSetting onworldsSizs = new SliderSetting("World Count").value(10.0f).range(2.0f, 60.0f).step(1.0f)
            .setVisible(worlds::getValue);

    public final BooleanSetting move = new BooleanSetting("On Move").value(true);
    private final ModeSetting particleMode = new ModeSetting("Particle Mode")
            .value("Client")
            .values("Client", "Circle", "Bloom", "Star", "Heart", "Snow", "Dollar", "Pumpkin", "Sparkle");
    private final SliderSetting size = new SliderSetting("Size").value(0.5f).range(0.0f, 1.0f).step(0.1f);
    public final BooleanSetting glows = new BooleanSetting("Glow").value(true);
    private final SliderSetting glowsiz = new SliderSetting("Glow Power").value(0.5f).range(0.0f, 1.0f).step(0.1f)
            .setVisible(glows::getValue);
    public final BooleanSetting rotations = new BooleanSetting("Rotation").value(true);

    public final List<Particle> targetParticles = new ArrayList<>(128);
    public final List<Particle> totemParticles = new ArrayList<>(256);
    public final List<Particle> frameParticles = new ArrayList<>(128);
    public final List<Particle> worldParticles = new ArrayList<>(128);

    private long totemSpawnStartTime = 0;
    private Entity totemTargetEntity = null;
    private int totemParticlesLeftToSpawn = 0;
    private int totalTotemParticlesToSpawn = 0;
    private long lastUpdateTime = System.nanoTime();

    private double prevPlayerX;
    private double prevPlayerY;
    private double prevPlayerZ;

    private static final BlockPos.Mutable MUTABLE_POS = new BlockPos.Mutable();
    private static final Vector3f CAM_RIGHT = new Vector3f();
    private static final Vector3f CAM_UP = new Vector3f();
    private static final Vector3f TEMP_VEC = new Vector3f();

    private Particles() {
        addSettings(onAttack, onAtSizs, totem, onTtSizs, perka, onPerkSizs,
                worlds, onworldsSizs, move, particleMode, size, glows, glowsiz, rotations);
    }

    public static Particles getInstance() {
        return INSTANCE;
    }

    @Override
    public void onEnable() {
        clear();
    }

    @Override
    public void onDisable() {
        clear();
    }

    @Override
    public void onEvent() {
        addEvents(
                AttackEvent.getInstance().subscribe(new Listener<>(this::onAttackEvent)),
                PacketEvent.getInstance().subscribe(new Listener<>(this::onPacketEvent)),
                TickEvent.getInstance().subscribe(new Listener<>(this::onTickEvent)),
                UpdateEvent.INSTANCE.subscribe(new Listener<>(this::onUpdateEvent)),
                Render3DEvent.INSTANCE.subscribe(new Listener<>(this::onRender3D))
        );
    }

    private void onAttackEvent(AttackEvent.AttackEventData event) {
        if (!onAttack.getValue() || event.entity() == null) return;
        spawnAttackBurst(event.entity());
    }

    private void onPacketEvent(PacketEvent.PacketEventData event) {
        if (!totem.getValue() || !event.isReceive() || mc.world == null) return;
        if (event.packet() instanceof EntityStatusS2CPacket packet) {
            if (packet.getStatus() == 35) {
                Entity entity = packet.getEntity(mc.world);
                if (entity != null) {
                    this.totemTargetEntity = entity;
                    this.totalTotemParticlesToSpawn = Math.round(this.onTtSizs.getValue());
                    this.totemParticlesLeftToSpawn = this.totalTotemParticlesToSpawn;
                    this.totemSpawnStartTime = System.currentTimeMillis();
                }
            }
        }
    }

    private void onTickEvent(TickEvent event) {
        if (mc.player == null || mc.world == null || !perka.getValue()) return;
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EnderPearlEntity || entity instanceof TridentEntity || entity instanceof ProjectileEntity) {
                boolean isMoving = entity.prevX != entity.getX() || entity.prevY != entity.getY() || entity.prevZ != entity.getZ();
                if (isMoving) {
                    double px = entity.getX();
                    double py = entity.getY();
                    double pz = entity.getZ();
                    int count = Math.round(onPerkSizs.getValue());
                    for (int i = 0; i < count; i++) {
                        spawnParticle(frameParticles,
                                px + randomRange(-0.1, 0.1),
                                py + randomRange(-0.1, 0.1),
                                pz + randomRange(-0.1, 0.1),
                                randomRange(-0.15, 0.15),
                                randomRange(-0.15, 0.15),
                                randomRange(-0.15, 0.15),
                                true);
                    }
                }
            }
        }
    }

    private void onUpdateEvent(UpdateEvent event) {
        if (mc.player == null || mc.world == null) return;

        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();

        boolean moved = px != prevPlayerX || py != prevPlayerY || pz != prevPlayerZ;
        prevPlayerX = px;
        prevPlayerY = py;
        prevPlayerZ = pz;

        if (move.getValue() && moved) {
            spawnParticle(frameParticles,
                    px + randomRange(-0.1, 0.1),
                    py + randomRange(0.0, mc.player.getHeight()),
                    pz + randomRange(-0.1, 0.1),
                    randomRange(-0.3, 0.3),
                    randomRange(-0.03, 0.3),
                    randomRange(-0.3, 0.3),
                    true);
        }

        if (worlds.getValue()) {
            int count = Math.round(onworldsSizs.getValue());
            for (int i = 0; i < count; i++) {
                double cx = px + randomRange(-24.0, 24.0);
                double cz = pz + randomRange(-24.0, 24.0);
                int worldTop = mc.world.getTopY(Heightmap.Type.WORLD_SURFACE, (int) cx, (int) cz);
                double spawnX = cx + randomRange(-3.0, 3.0);
                double spawnZ = cz + randomRange(-3.0, 3.0);
                double spawnY = Math.max(worldTop + 0.5, py + randomRange(mc.player.getHeight(), 24.0));

                Vec3d playerVel = mc.player.getVelocity();
                spawnParticle(worldParticles,
                        spawnX, spawnY, spawnZ,
                        playerVel.x + randomRange(-0.6, 0.6),
                        randomRange(-0.01, 0.44),
                        playerVel.z + randomRange(-0.6, 0.6),
                        true);
            }
        }

        if (totemParticlesLeftToSpawn > 0 && totemTargetEntity != null) {
            if (totemTargetEntity.isAlive() || mc.world.getEntityById(totemTargetEntity.getId()) != null) {
                long elapsed = System.currentTimeMillis() - totemSpawnStartTime;
                if (elapsed < 1500) {
                    int expectedSpawnedSoFar = (int) ((elapsed / 1500.0) * totalTotemParticlesToSpawn);
                    int currentSpawned = totalTotemParticlesToSpawn - totemParticlesLeftToSpawn;
                    int toSpawnThisTick = Math.min(expectedSpawnedSoFar - currentSpawned, totemParticlesLeftToSpawn);
                    for (int i = 0; i < toSpawnThisTick; i++) {
                        spawnSingleTotemParticle();
                        totemParticlesLeftToSpawn--;
                    }
                } else {
                    for (int i = 0; i < totemParticlesLeftToSpawn; i++) {
                        spawnSingleTotemParticle();
                    }
                    totemParticlesLeftToSpawn = 0;
                    totemTargetEntity = null;
                }
            } else {
                totemParticlesLeftToSpawn = 0;
                totemTargetEntity = null;
            }
        }
    }

    private void spawnSingleTotemParticle() {
        if (totemTargetEntity == null) return;
        double angle = randomRange(0.0, Math.PI * 2.0);
        double speedXZ = randomRange(2.5, 4.0) * 0.1;
        double motionX = Math.cos(angle) * speedXZ;
        double motionZ = Math.sin(angle) * speedXZ;
        double motionY = randomRange(0.0, totemTargetEntity.getHeight() / 4.0f);
        spawnParticleTotem(totemParticles,
                totemTargetEntity.getX() + randomRange(-0.2, 0.2),
                totemTargetEntity.getY() + randomRange(0.1, totemTargetEntity.getHeight()),
                totemTargetEntity.getZ() + randomRange(-0.2, 0.2),
                motionX, motionY, motionZ);
    }

    public void spawnAttackBurst(Entity target) {
        if (target == null) return;
        int count = Math.round(onAtSizs.getValue());
        double tx = target.getX();
        double ty = target.getY();
        double tz = target.getZ();
        float th = target.getHeight();
        for (int i = 0; i < count; i++) {
            spawnParticle(targetParticles,
                    tx + randomRange(-0.035, 0.035),
                    ty + randomRange(0.1, th),
                    tz + randomRange(-0.035, 0.035),
                    randomRange(-0.9, 0.9),
                    randomRange(-1.1, 0.55),
                    randomRange(-0.9, 0.9),
                    false);
        }
    }

    private void spawnParticle(List<Particle> particles, double x, double y, double z,
                               double vx, double vy, double vz, boolean isWorld) {
        ParticleType type = getSelectedParticleType();
        float pSize = 0.05f + (this.size.getValue() * 0.2f);
        int color = getFadeColor(particles.size() * 100);
        particles.add(new Particle(type, x, y + pSize, z, vx, vy, vz, particles.size(),
                (float) (Math.floor(randomRange(0.0, 360.0) / 15.0) * 15.0), color, pSize, 1.1, isWorld, false));
    }

    public void spawnParticleTotem(List<Particle> particles, double x, double y, double z,
                                   double vx, double vy, double vz) {
        ParticleType type = getSelectedParticleType();
        float pSize = 0.05f + (this.size.getValue() * 0.2f);
        int[] colors = {0xFFDDDA7F, 0xFF7FDD90, 0xFFFF7800, 0xFF32CD32};
        int col = colors[ThreadLocalRandom.current().nextInt(colors.length)];
        particles.add(new Particle(type, x, y + pSize, z, vx, vy, vz, particles.size(),
                (float) (Math.floor(randomRange(0.0, 360.0) / 15.0) * 15.0), col, pSize, 1.1, false, true));
    }

    private ParticleType getSelectedParticleType() {
        return switch (particleMode.getValue()) {
            case "Heart" -> ParticleType.HEART;
            case "Star" -> ParticleType.STAR;
            case "Snow" -> ParticleType.SNOOW;
            case "Bloom" -> ParticleType.BLOOM;
            case "Circle" -> ParticleType.CIRCLE;
            case "Client" -> ParticleType.STAR_NEW;
            case "Dollar" -> ParticleType.DOLLAR;
            case "Pumpkin" -> ParticleType.PUMPKIN;
            case "Sparkle" -> ParticleType.SPARKLE;
            default -> ParticleType.BLOOM;
        };
    }

    private int getFadeColor(int offset) {
        Color primary = UIColors.primary();
        Color secondary = UIColors.secondary();
        int angle = (int) (((System.currentTimeMillis() / 10L) + offset) % 360);
        float progress = (angle >= 180 ? 360 - angle : angle) / 180.0f;
        Color interpolated = ColorUtil.interpolate(primary, secondary, progress);
        return interpolated.getRGB();
    }

    private void onRender3D(Render3DEvent.Data event) {
        if (mc.world == null || mc.player == null) return;

        long now = System.nanoTime();
        double deltaTime = Math.min((now - this.lastUpdateTime) / 1.0E9, 0.05);
        this.lastUpdateTime = now;

        Camera camera = mc.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getPos();
        double cx = cameraPos.x;
        double cy = cameraPos.y;
        double cz = cameraPos.z;

        // Compute camera billboarding basis vectors
        Quaternionf camRot = camera.getRotation();
        CAM_RIGHT.set(1.0f, 0.0f, 0.0f).rotate(camRot);
        CAM_UP.set(0.0f, 1.0f, 0.0f).rotate(camRot);

        Matrix4f matrix = event.matrixStack().peek().getPositionMatrix();

        // Update physics & cleanup expired particles
        updateParticleGroup(targetParticles, deltaTime, 6000L);
        updateParticleGroup(totemParticles, deltaTime, 3500L);
        updateParticleGroup(worldParticles, deltaTime, 3500L);
        updateParticleGroup(frameParticles, deltaTime, 3000L);

        boolean renderGlow = glows.getValue();
        float glowIntensity = glowsiz.getValue();
        boolean doRotate = rotations.getValue();

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);

        Tessellator tessellator = Tessellator.getInstance();

        // 1. SINGLE PASS: Batch render ALL glow quads across all particle lists
        if (renderGlow && glowIntensity > 0.01f) {
            RenderSystem.setShaderTexture(0, ParticleType.BLOOM.texture);
            BufferBuilder glowBuffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            int glowCount = 0;

            glowCount += appendGlowQuads(glowBuffer, matrix, targetParticles, cx, cy, cz, 2000L, 2500L, glowIntensity, doRotate);
            glowCount += appendGlowQuads(glowBuffer, matrix, totemParticles, cx, cy, cz, 1000L, 1500L, glowIntensity, doRotate);
            glowCount += appendGlowQuads(glowBuffer, matrix, worldParticles, cx, cy, cz, 1000L, 1500L, glowIntensity, doRotate);
            glowCount += appendGlowQuads(glowBuffer, matrix, frameParticles, cx, cy, cz, 750L, 1000L, glowIntensity, doRotate);

            if (glowCount > 0) {
                BufferRenderer.drawWithGlobalProgram(glowBuffer.end());
            }
        }

        // 2. SINGLE PASS: Batch render ALL regular particle quads
        ParticleType selectedType = getSelectedParticleType();
        RenderSystem.setShaderTexture(0, selectedType.texture);
        BufferBuilder quadBuffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        int quadCount = 0;

        quadCount += appendRegularQuads(quadBuffer, matrix, targetParticles, cx, cy, cz, 2000L, 2500L, doRotate, renderGlow);
        quadCount += appendRegularQuads(quadBuffer, matrix, totemParticles, cx, cy, cz, 1000L, 1500L, doRotate, renderGlow);
        quadCount += appendRegularQuads(quadBuffer, matrix, worldParticles, cx, cy, cz, 1000L, 1500L, doRotate, renderGlow);
        quadCount += appendRegularQuads(quadBuffer, matrix, frameParticles, cx, cy, cz, 750L, 1000L, doRotate, renderGlow);

        if (quadCount > 0) {
            BufferRenderer.drawWithGlobalProgram(quadBuffer.end());
        }

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private void updateParticleGroup(List<Particle> list, double deltaTime, long lifespan) {
        if (list.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (int i = list.size() - 1; i >= 0; i--) {
            Particle p = list.get(i);
            if (now - p.spawnTime >= lifespan) {
                list.remove(i);
            } else {
                p.update(deltaTime);
            }
        }
    }

    private int appendGlowQuads(BufferBuilder buffer, Matrix4f mat, List<Particle> particles,
                                double cx, double cy, double cz,
                                long fadeInTime, long fadeOutTime, float glowPower, boolean doRotate) {
        if (particles.isEmpty()) return 0;
        int count = 0;
        for (int i = 0; i < particles.size(); i++) {
            Particle p = particles.get(i);
            float anim = p.getAlphaProgress(fadeInTime, fadeOutTime);
            int alpha = (int) (anim * 255.0f * glowPower);
            if (alpha <= 1) continue;

            double dx = p.x - cx;
            double dy = p.y - cy;
            double dz = p.z - cz;
            if (dx * dx + dy * dy + dz * dz > 4096.0) continue; // 64 block distance cull

            float halfSize = p.size * anim * 3.0f;
            int col = replaceAlpha(p.color, alpha);
            emitQuad(buffer, mat, (float) dx, (float) dy, (float) dz, halfSize, col, doRotate ? p.rotate : 0.0f);
            count++;
        }
        return count;
    }

    private int appendRegularQuads(BufferBuilder buffer, Matrix4f mat, List<Particle> particles,
                                   double cx, double cy, double cz,
                                   long fadeInTime, long fadeOutTime, boolean doRotate, boolean renderGlow) {
        if (particles.isEmpty()) return 0;
        int count = 0;
        for (int i = 0; i < particles.size(); i++) {
            Particle p = particles.get(i);
            float anim = p.getAlphaProgress(fadeInTime, fadeOutTime);
            int alpha = (int) (anim * 255.0f);
            if (alpha <= 1) continue;

            double dx = p.x - cx;
            double dy = p.y - cy;
            double dz = p.z - cz;
            if (dx * dx + dy * dy + dz * dz > 4096.0) continue; // 64 block distance cull

            float halfSize = p.size * anim;
            int col = replaceAlpha(p.color, alpha);
            float rot = doRotate ? p.rotate : 0.0f;

            emitQuad(buffer, mat, (float) dx, (float) dy, (float) dz, halfSize, col, rot);
            count++;

            if (p.type == ParticleType.BLOOM && renderGlow) {
                emitQuad(buffer, mat, (float) dx, (float) dy, (float) dz, halfSize * 0.5f, col, rot);
                count++;
            }
        }
        return count;
    }

    private static void emitQuad(BufferBuilder buffer, Matrix4f mat, float px, float py, float pz,
                                 float halfSize, int color, float rotationDeg) {
        int a = (color >> 24) & 0xFF;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        float rx = CAM_RIGHT.x;
        float ry = CAM_RIGHT.y;
        float rz = CAM_RIGHT.z;
        float ux = CAM_UP.x;
        float uy = CAM_UP.y;
        float uz = CAM_UP.z;

        if (rotationDeg != 0.0f) {
            float rad = (float) Math.toRadians(rotationDeg);
            float cos = MathHelper.cos(rad);
            float sin = MathHelper.sin(rad);

            float nrx = rx * cos - ux * sin;
            float nry = ry * cos - uy * sin;
            float nrz = rz * cos - uz * sin;

            float nux = rx * sin + ux * cos;
            float nuy = ry * sin + uy * cos;
            float nuz = rz * sin + uz * cos;

            rx = nrx; ry = nry; rz = nrz;
            ux = nux; uy = nuy; uz = nuz;
        }

        float rH_x = rx * halfSize;
        float rH_y = ry * halfSize;
        float rH_z = rz * halfSize;

        float uH_x = ux * halfSize;
        float uH_y = uy * halfSize;
        float uH_z = uz * halfSize;

        // V0: -right, -up
        buffer.vertex(mat, px - rH_x - uH_x, py - rH_y - uH_y, pz - rH_z - uH_z).texture(0.0f, 1.0f).color(r, g, b, a);
        // V1: +right, -up
        buffer.vertex(mat, px + rH_x - uH_x, py + rH_y - uH_y, pz + rH_z - uH_z).texture(1.0f, 1.0f).color(r, g, b, a);
        // V2: +right, +up
        buffer.vertex(mat, px + rH_x + uH_x, py + rH_y + uH_y, pz + rH_z + uH_z).texture(1.0f, 0.0f).color(r, g, b, a);
        // V3: -right, +up
        buffer.vertex(mat, px - rH_x + uH_x, py - rH_y + uH_y, pz - rH_z + uH_z).texture(0.0f, 0.0f).color(r, g, b, a);
    }

    private static int replaceAlpha(int color, int alpha) {
        return (MathHelper.clamp(alpha, 0, 255) << 24) | (color & 0x00FFFFFF);
    }

    private static double randomRange(double min, double max) {
        return min + ThreadLocalRandom.current().nextDouble() * (max - min);
    }

    public static boolean isBlockSolid(double x, double y, double z) {
        if (mc.world == null) return false;
        MUTABLE_POS.set(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z));
        BlockState state = mc.world.getBlockState(MUTABLE_POS);
        return state.isSolidBlock(mc.world, MUTABLE_POS);
    }

    public void clear() {
        targetParticles.clear();
        frameParticles.clear();
        totemParticles.clear();
        worldParticles.clear();
        totemParticlesLeftToSpawn = 0;
        totalTotemParticlesToSpawn = 0;
        totemTargetEntity = null;
        totemSpawnStartTime = 0L;
    }

    public enum ParticleType {
        HEART("heart", true),
        STAR("star", true),
        BLOOM("glow", true),
        CIRCLE("circle", true),
        STAR_NEW("client", true),
        SNOOW("snowflake", true),
        DOLLAR("dollar", true),
        PUMPKIN("pumpkin", true),
        SPARKLE("sparkle", true);

        public final Identifier texture;
        public final boolean rotatable;

        ParticleType(String name, boolean rotatable) {
            this.texture = Identifier.of("hatred", "textures/particles/" + name + ".png");
            this.rotatable = rotatable;
        }
    }

    public static class Particle {
        public final ParticleType type;
        public double x, y, z;
        public double vx, vy, vz;
        public final int index;
        public final int color;
        public final float size;
        public final double speedMultiplier;
        public final boolean isWorldParticle;
        public final boolean isTotem;
        public final long spawnTime;
        public float rotate;

        public Particle(ParticleType type, double x, double y, double z,
                        double vx, double vy, double vz, int index,
                        float rotate, int color, float size, double speedMultiplier,
                        boolean isWorldParticle, boolean isTotem) {
            this.type = type;
            this.x = x;
            this.y = y;
            this.z = z;
            double mult = isTotem ? 0.08 : 0.05;
            this.vx = vx * mult;
            this.vy = vy * mult;
            this.vz = vz * mult;
            this.index = index;
            this.color = color;
            this.rotate = rotate;
            this.size = size;
            this.speedMultiplier = speedMultiplier;
            this.isWorldParticle = isWorldParticle;
            this.isTotem = isTotem;
            this.spawnTime = System.currentTimeMillis();
        }

        public float getAlphaProgress(long fadeInTime, long fadeOutTime) {
            long elapsed = System.currentTimeMillis() - spawnTime;
            if (elapsed < fadeInTime) {
                return MathHelper.clamp((float) elapsed / (float) fadeInTime, 0.0f, 1.0f);
            }
            if (elapsed > fadeOutTime) {
                float progress = 1.0f - ((float) (elapsed - fadeOutTime) / 1000.0f);
                return MathHelper.clamp(progress, 0.0f, 1.0f);
            }
            return 1.0f;
        }

        public void update(double deltaTime) {
            double ticks = deltaTime * 120.0;
            if (ticks <= 0.0) return;

            double gravity = this.isWorldParticle ? 1.0E-4 : 5.0E-4;
            double nextX = this.x + (this.vx * ticks);
            double nextY = this.y + (this.vy * ticks);
            double nextZ = this.z + (this.vz * ticks);

            if (isBlockSolid(nextX, this.y, this.z)) {
                this.vx = (-this.vx) * 0.85;
            } else {
                this.x = nextX;
            }

            if (isBlockSolid(this.x, nextY, this.z)) {
                this.vy = (-this.vy) * 0.85;
            } else {
                this.y = nextY;
            }

            if (isBlockSolid(this.x, this.y, nextZ)) {
                this.vz = (-this.vz) * 0.85;
            } else {
                this.z = nextZ;
            }

            this.vy -= gravity * ticks;
            this.rotate += (float) (2.0 * ticks);
        }
    }
}

