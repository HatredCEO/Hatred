package evil.hatred.api.utils.clickgui.render.renderers;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.utils.clickgui.render.providers.ResourceProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.Window;
import org.joml.Matrix4f;

/**
 * Renders an unblurred framebuffer snapshot through a rounded refraction shader.
 * The shader and its parameters are adapted from Rockstar's Liquid Glass pass.
 */
public final class LiquidGlassRenderer {
    private static final ShaderProgramKey SHADER_KEY = new ShaderProgramKey(
            ResourceProvider.getShaderIdentifier("liquid_glass"),
            VertexFormats.POSITION_TEXTURE_COLOR,
            Defines.EMPTY
    );
    private static final Supplier<SimpleFramebuffer> BACKGROUND_SUPPLIER =
            Suppliers.memoize(() -> new SimpleFramebuffer(1920, 1080, false));

    private LiquidGlassRenderer() {
    }

    public static void captureBackground() {
        MinecraftClient client = MinecraftClient.getInstance();
        Framebuffer main = client.getFramebuffer();
        SimpleFramebuffer background = BACKGROUND_SUPPLIER.get();

        if (background.textureWidth != main.textureWidth || background.textureHeight != main.textureHeight) {
            background.resize(main.textureWidth, main.textureHeight);
        }

        background.beginWrite(false);
        main.draw(background.textureWidth, background.textureHeight);
        main.beginWrite(false);

        Window window = client.getWindow();
        RenderSystem.viewport(0, 0, window.getFramebufferWidth(), window.getFramebufferHeight());
    }

    public static void draw(
            Matrix4f matrix,
            float x,
            float y,
            float width,
            float height,
            float radius,
            float alpha
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        Window window = client.getWindow();
        SimpleFramebuffer background = BACKGROUND_SUPPLIER.get();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShaderTexture(0, background.getColorAttachment());

        ShaderProgram shader = RenderSystem.setShader(SHADER_KEY);
        shader.getUniform("GlobalAlpha").set(alpha);
        shader.getUniform("Size").set(width, height);
        shader.getUniform("Radius").set(radius, radius, radius, radius);
        shader.getUniform("Smoothness").set(0.5f);
        shader.getUniform("CornerSmoothness").set(2.0f);
        shader.getUniform("FresnelPower").set(50.0f);
        shader.getUniform("FresnelColor").set(1.0f, 1.0f, 1.0f);
        shader.getUniform("FresnelAlpha").set(1.0f);
        shader.getUniform("BaseAlpha").set(1.0f);
        shader.getUniform("FresnelInvert").set(1);
        shader.getUniform("FresnelMix").set(0.0f);
        shader.getUniform("DistortStrength").set(0.08f);

        float screenWidth = window.getScaledWidth();
        float screenHeight = window.getScaledHeight();
        float u = x / screenWidth;
        float v = (screenHeight - y - height) / screenHeight;
        float textureWidth = width / screenWidth;
        float textureHeight = height / screenHeight;

        BufferBuilder builder = Tessellator.getInstance()
                .begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        builder.vertex(matrix, x, y, 0.0f).texture(u, v + textureHeight).color(-1);
        builder.vertex(matrix, x, y + height, 0.0f).texture(u, v).color(-1);
        builder.vertex(matrix, x + width, y + height, 0.0f)
                .texture(u + textureWidth, v).color(-1);
        builder.vertex(matrix, x + width, y, 0.0f)
                .texture(u + textureWidth, v + textureHeight).color(-1);
        BufferRenderer.drawWithGlobalProgram(builder.end());

        RenderSystem.setShaderTexture(0, 0);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
