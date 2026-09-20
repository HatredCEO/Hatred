package evil.hatred.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.client.modules.impl.render.Chams;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

public final class ChamsRenderLayers {
    private static final ShaderProgramKey STATIC_SHADER = new ShaderProgramKey(
            Identifier.of("hatred", "core/entity_chams"),
            VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, Defines.EMPTY);
    private static final ShaderProgramKey DYNAMIC_SHADER = new ShaderProgramKey(
            Identifier.of("hatred", "core/entity_chams_dynamic"),
            VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, Defines.EMPTY);

    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> THROUGH_WALLS = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> ARMOR_THROUGH_WALLS = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> PLAYER = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<LivingEntity> ENTITY = new ThreadLocal<>();

    private ChamsRenderLayers() {}

    public static void begin(LivingEntity entity) {
        Chams chams = Chams.getInstance();
        boolean enabled = chams.shouldRender(entity);
        ACTIVE.set(enabled);
        ENTITY.set(entity);
        PLAYER.set(entity instanceof net.minecraft.entity.player.PlayerEntity);
        boolean through = enabled && (ChamsDepthCapture.available() || chams.isBehindWall(entity));
        THROUGH_WALLS.set(through);
        ARMOR_THROUGH_WALLS.set(through && chams.armorThroughWalls());
    }

    public static void end() {
        ACTIVE.remove();
        THROUGH_WALLS.remove();
        ARMOR_THROUGH_WALLS.remove();
        PLAYER.remove();
        ENTITY.remove();
    }

    public static boolean active() { return ACTIVE.get(); }
    public static boolean armorActive() { return active() && (!THROUGH_WALLS.get() || ARMOR_THROUGH_WALLS.get()); }
    public static boolean layerActive() { return active() && !PLAYER.get(); }

    public static RenderLayer entity(Identifier texture) {
        return create(texture, THROUGH_WALLS.get());
    }

    public static RenderLayer armor(Identifier texture) {
        return create(texture, ARMOR_THROUGH_WALLS.get());
    }

    public static RenderLayer layer(Identifier texture) {
        return create(texture, THROUGH_WALLS.get());
    }

    public static RenderLayer glow(Identifier texture) {
        return create(texture, THROUGH_WALLS.get(), true);
    }

    private static RenderLayer create(Identifier texture, boolean throughWalls) {
        return create(texture, throughWalls, false);
    }

    private static RenderLayer create(Identifier texture, boolean throughWalls, boolean glow) {
        boolean dynamic = throughWalls && ChamsDepthCapture.available();
        return new RenderLayer(
                "hatred_chams_" + (dynamic ? "dynamic" : throughWalls ? "hidden" : "visible") + (glow ? "_glow" : ""),
                VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL,
                VertexFormat.DrawMode.QUADS, 1536, true, true,
                () -> { if (glow) ChamsGlowRenderer.bindMask(); beginLayer(texture, dynamic, throughWalls, glow); },
                () -> { endLayer(dynamic, throughWalls); if (glow) ChamsGlowRenderer.unbindMask(); }) {};
    }

    private static void beginLayer(Identifier texture, boolean dynamic, boolean hidden, boolean glow) {
        RenderSystem.setShaderTexture(0, texture);
        if (dynamic) RenderSystem.setShaderTexture(3, ChamsDepthCapture.textureId());
        ShaderProgram shader = RenderSystem.setShader(dynamic ? DYNAMIC_SHADER : STATIC_SHADER);
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.disableCull();
        if (hidden) GL11.glDepthRange(0.0D, 0.01D);
        if (shader == null) return;

        Chams chams = Chams.getInstance();
        set(shader, "FullBright", chams.fullBright() ? 1.0F : 0.0F);
        if (dynamic) {
            setColor(shader, "VisibleChamsColor", chams.visibleColor());
            setColor(shader, "HiddenChamsColor", chams.hiddenColor());
            set(shader, "VisibleOverlayStrength", glow ? 1.0F : chams.visibleIntensity());
            set(shader, "HiddenOverlayStrength", glow ? 1.0F : chams.hiddenIntensity());
        } else {
            setColor(shader, "ChamsColor", hidden ? chams.hiddenColor() : chams.visibleColor());
            set(shader, "OverlayStrength", glow ? 1.0F : hidden ? chams.hiddenIntensity() : chams.visibleIntensity());
        }
    }

    private static void endLayer(boolean dynamic, boolean hidden) {
        if (hidden) GL11.glDepthRange(0.0D, 1.0D);
        if (dynamic) RenderSystem.setShaderTexture(3, 0);
        RenderSystem.enableCull();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
    }

    private static void set(ShaderProgram shader, String name, float value) {
        if (shader.getUniform(name) != null) shader.getUniform(name).set(value);
    }

    private static void setColor(ShaderProgram shader, String name, int color) {
        if (shader.getUniform(name) != null) shader.getUniform(name).set(
                ((color >>> 16) & 255) / 255.0F,
                ((color >>> 8) & 255) / 255.0F,
                (color & 255) / 255.0F, 1.0F);
    }
}
