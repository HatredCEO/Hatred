package evil.hatred.api.utils.clickgui.render.renderers.impl;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.*;
import net.minecraft.client.util.Window;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadColorState;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadRadiusState;
import evil.hatred.api.utils.clickgui.render.builders.states.SizeState;
import evil.hatred.api.utils.clickgui.render.providers.ResourceProvider;
import evil.hatred.api.utils.clickgui.render.renderers.IRenderer;

import java.nio.IntBuffer;

public record BuiltBlur(
        SizeState size,
        QuadRadiusState radius,
        QuadColorState color,
        float smoothness,
        float blurRadius
    ) implements IRenderer {

    private static final ShaderProgramKey BLUR_SHADER_KEY = new ShaderProgramKey(ResourceProvider.getShaderIdentifier("blur"),
		VertexFormats.POSITION_COLOR, Defines.EMPTY);
    private static final Supplier<SimpleFramebuffer> TEMP_FBO_SUPPLIER = Suppliers
        .memoize(() -> new SimpleFramebuffer(1920, 1024, false));
    private static int frameToken;
    private static int capturedFrameToken = -1;
    private static boolean frameCacheEnabled;

    public static void beginFrame() {
        frameToken++;
        capturedFrameToken = -1;
        frameCacheEnabled = true;
    }

    public static void endFrame() {
        frameCacheEnabled = false;
        capturedFrameToken = -1;
    }

    @Override
    public void render(Matrix4f matrix, float x, float y, float z) {
        MinecraftClient client = MinecraftClient.getInstance();
        Window window = client.getWindow();
        Framebuffer main = client.getFramebuffer();
        SimpleFramebuffer fbo = TEMP_FBO_SUPPLIER.get();
        float width = size.width();
        float height = size.height();

        if (width <= 0.0f || height <= 0.0f) {
            return;
        }

        ScissorState previousScissor = ScissorState.capture();
        try {
            RenderSystem.disableScissor();

            if (fbo.textureWidth != main.textureWidth || fbo.textureHeight != main.textureHeight) {
                fbo.resize(main.textureWidth, main.textureHeight);
                capturedFrameToken = -1;
            }

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();

            if (!frameCacheEnabled || capturedFrameToken != frameToken) {
                fbo.beginWrite(false);
                main.draw(fbo.textureWidth, fbo.textureHeight);
                capturedFrameToken = frameToken;
            }

            main.beginWrite(false);
            RenderSystem.viewport(0, 0, window.getFramebufferWidth(), window.getFramebufferHeight());

            RenderSystem.setShaderTexture(0, fbo.getColorAttachment());

            ShaderProgram shader = RenderSystem.setShader(BLUR_SHADER_KEY);
            shader.getUniform("Size").set(width, height);
            shader.getUniform("Radius").set(radius.radius1(), radius.radius2(),
                    radius.radius3(), radius.radius4());
            shader.getUniform("Smoothness").set(smoothness);
            shader.getUniform("BlurRadius").set(blurRadius);

            ScissorState blurScissor = ScissorState.fromScaledBounds(window, x, y, width, height)
                    .intersect(previousScissor);
            blurScissor.apply();

            BufferBuilder builder = Tessellator.getInstance()
                    .begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);

            builder.vertex(matrix, x, y, z).color(color.color1());
            builder.vertex(matrix, x, y + height, z).color(color.color2());
            builder.vertex(matrix, x + width, y + height, z).color(color.color3());
            builder.vertex(matrix, x + width, y, z).color(color.color4());

            BufferRenderer.drawWithGlobalProgram(builder.end());
        } finally {
            previousScissor.apply();
            RenderSystem.setShaderTexture(0, 0);
            main.beginWrite(false);
            RenderSystem.viewport(0, 0, window.getFramebufferWidth(), window.getFramebufferHeight());
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RenderSystem.disableBlend();
        }
    }

    private record ScissorState(boolean enabled, int x, int y, int width, int height) {
        private static ScissorState capture() {
            boolean enabled = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
            if (!enabled) {
                return new ScissorState(false, 0, 0, 0, 0);
            }

            IntBuffer buffer = BufferUtils.createIntBuffer(4);
            GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, buffer);
            return new ScissorState(true, buffer.get(0), buffer.get(1), buffer.get(2), buffer.get(3));
        }

        private static ScissorState fromScaledBounds(Window window, float x, float y, float width, float height) {
            double scale = window.getScaleFactor();
            int sx = (int) Math.floor(x * scale);
            int sy = (int) Math.floor((window.getScaledHeight() - y - height) * scale);
            int sw = (int) Math.ceil(width * scale);
            int sh = (int) Math.ceil(height * scale);

            int minX = Math.max(0, sx);
            int minY = Math.max(0, sy);
            int maxX = Math.min(window.getFramebufferWidth(), sx + sw);
            int maxY = Math.min(window.getFramebufferHeight(), sy + sh);

            return new ScissorState(true, minX, minY, Math.max(0, maxX - minX), Math.max(0, maxY - minY));
        }

        private ScissorState intersect(ScissorState other) {
            if (!other.enabled) {
                return this;
            }

            int minX = Math.max(this.x, other.x);
            int minY = Math.max(this.y, other.y);
            int maxX = Math.min(this.x + this.width, other.x + other.width);
            int maxY = Math.min(this.y + this.height, other.y + other.height);
            return new ScissorState(true, minX, minY, Math.max(0, maxX - minX), Math.max(0, maxY - minY));
        }

        private void apply() {
            if (enabled) {
                RenderSystem.enableScissor(x, y, width, height);
            } else {
                RenderSystem.disableScissor();
            }
        }
    }
}
