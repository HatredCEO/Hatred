package evil.hatred.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.client.modules.impl.render.Chams;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

public final class ChamsGlowRenderer {
    // A half-resolution mask produces very visible stair-stepping around small
    // entities. Keep the mask at native framebuffer resolution and let the
    // separable blur create the soft edge instead of upscaling blocky pixels.
    private static final int DOWNSAMPLE = 1;
    private static final int RADIUS = 8;
    private static final ShaderProgramKey BLUR_SHADER = new ShaderProgramKey(
            Identifier.of("hatred", "core/chams_glow_blur"), VertexFormats.POSITION_TEXTURE, Defines.EMPTY);
    private static final ShaderProgramKey OUTLINE_SHADER = new ShaderProgramKey(
            Identifier.of("hatred", "core/chams_outline_glow"), VertexFormats.POSITION_TEXTURE, Defines.EMPTY);
    private static int maskTexture = -1, maskDepth = -1, maskFbo = -1;
    private static int blurTexture = -1, blurFbo = -1;
    private static int width = -1, height = -1, outputWidth = -1, outputHeight = -1;
    private static boolean active;

    private ChamsGlowRenderer() {}

    public static void beginFrame() {
        MinecraftClient mc = MinecraftClient.getInstance();
        outputWidth = mc.getFramebuffer().textureWidth;
        outputHeight = mc.getFramebuffer().textureHeight;
        Chams chams = Chams.getInstance();
        active = chams.isEnabled() && (chams.glowEnabled() || chams.outlineEnabled())
                && !chams.noColor() && mc.world != null && mc.player != null
                && ensureTargets(Math.max(1, outputWidth / DOWNSAMPLE), Math.max(1, outputHeight / DOWNSAMPLE));
        if (!active) return;
        int previous = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, maskFbo);
        RenderSystem.viewport(0, 0, width, height);
        GL11.glClearColor(0, 0, 0, 0);
        GL11.glClearDepth(1.0D);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previous);
        RenderSystem.viewport(0, 0, outputWidth, outputHeight);
    }

    public static boolean active() { return active; }

    public static void bindMask() {
        if (!active) return;
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, maskFbo);
        RenderSystem.viewport(0, 0, width, height);
    }

    public static void unbindMask() {
        MinecraftClient mc = MinecraftClient.getInstance();
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, mc.getFramebuffer().fbo);
        RenderSystem.viewport(0, 0, outputWidth, outputHeight);
    }

    public static void flush(VertexConsumerProvider provider, RenderLayer layer) {
        if (active && provider instanceof VertexConsumerProvider.Immediate immediate) {
            immediate.draw(layer);
        }
    }

    public static void render(WorldRenderContext context) {
        if (!active) return;
        active = false;
        MinecraftClient mc = MinecraftClient.getInstance();
        Chams chams = Chams.getInstance();

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        if (chams.glowEnabled()) {
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, blurFbo);
            RenderSystem.viewport(0, 0, width, height);
            GL11.glClearColor(0, 0, 0, 0);
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
            RenderSystem.disableBlend();
            drawBlur(maskTexture, maskTexture, 1, 0);

            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, mc.getFramebuffer().fbo);
            RenderSystem.viewport(0, 0, outputWidth, outputHeight);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            drawBlur(blurTexture, maskTexture, 0, 1);
        }

        if (chams.outlineEnabled()) {
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, mc.getFramebuffer().fbo);
            RenderSystem.viewport(0, 0, outputWidth, outputHeight);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(
                    com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA,
                    com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE
            );
            drawOutline(maskTexture);
        }

        RenderSystem.setShaderTexture(0, 0);
        RenderSystem.setShaderTexture(1, 0);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void drawOutline(int mask) {
        ShaderProgram shader = RenderSystem.setShader(OUTLINE_SHADER);
        if (shader == null) return;
        if (shader.getUniform("Resolution") != null) {
            shader.getUniform("Resolution").set((float) width, (float) height);
        }
        if (shader.getUniform("GlowData") != null) {
            Chams chams = Chams.getInstance();
            shader.getUniform("GlowData").set(
                    chams.outlineWidth(),
                    chams.outlineRadius(),
                    chams.outlineStrength(),
                    1.0F
            );
        }
        RenderSystem.setShaderTexture(0, mask);
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        builder.vertex(-1, -1, 0).texture(0, 0);
        builder.vertex(1, -1, 0).texture(1, 0);
        builder.vertex(1, 1, 0).texture(1, 1);
        builder.vertex(-1, 1, 0).texture(0, 1);
        BufferRenderer.drawWithGlobalProgram(builder.end());
    }

    private static void drawBlur(int source, int mask, float x, float y) {
        ShaderProgram shader = RenderSystem.setShader(BLUR_SHADER);
        if (shader == null) return;
        if (shader.getUniform("TexelSize") != null) shader.getUniform("TexelSize").set(1.0F / width, 1.0F / height);
        if (shader.getUniform("Direction") != null) shader.getUniform("Direction").set(x, y);
        if (shader.getUniform("Radius") != null) shader.getUniform("Radius").set((float) RADIUS);
        RenderSystem.setShaderTexture(0, source);
        RenderSystem.setShaderTexture(1, mask);
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        builder.vertex(-1, -1, 0).texture(0, 0);
        builder.vertex(1, -1, 0).texture(1, 0);
        builder.vertex(1, 1, 0).texture(1, 1);
        builder.vertex(-1, 1, 0).texture(0, 1);
        BufferRenderer.drawWithGlobalProgram(builder.end());
    }

    private static boolean ensureTargets(int w, int h) {
        if (maskFbo != -1 && blurFbo != -1 && width == w && height == h) return true;
        destroy();
        width = w; height = h;
        maskTexture = texture(w, h);
        blurTexture = texture(w, h);
        maskDepth = GL30.glGenRenderbuffers();
        GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, maskDepth);
        GL30.glRenderbufferStorage(GL30.GL_RENDERBUFFER, GL14.GL_DEPTH_COMPONENT24, w, h);
        GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, 0);
        maskFbo = GL30.glGenFramebuffers();
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, maskFbo);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, maskTexture, 0);
        GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL30.GL_RENDERBUFFER, maskDepth);
        boolean maskComplete = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER) == GL30.GL_FRAMEBUFFER_COMPLETE;
        blurFbo = GL30.glGenFramebuffers();
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, blurFbo);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, blurTexture, 0);
        boolean blurComplete = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER) == GL30.GL_FRAMEBUFFER_COMPLETE;
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, MinecraftClient.getInstance().getFramebuffer().fbo);
        if (!maskComplete || !blurComplete) { destroy(); return false; }
        return true;
    }

    private static int texture(int w, int h) {
        int texture = GL11.glGenTextures();
        GlStateManager._bindTexture(texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, 0L);
        return texture;
    }

    private static void destroy() {
        if (maskFbo != -1) GL30.glDeleteFramebuffers(maskFbo);
        if (blurFbo != -1) GL30.glDeleteFramebuffers(blurFbo);
        if (maskDepth != -1) GL30.glDeleteRenderbuffers(maskDepth);
        if (maskTexture != -1) GL11.glDeleteTextures(maskTexture);
        if (blurTexture != -1) GL11.glDeleteTextures(blurTexture);
        maskTexture = maskDepth = maskFbo = blurTexture = blurFbo = -1;
        width = height = -1;
    }
}
