package evil.hatred.client.modules.impl.render;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.color.ColorUtil;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

import java.awt.Color;

@ModuleRegister(name = "Hands Shader", category = Category.RENDER, description = "Накладывает шейдер на руку от первого лица")
public final class HandsShader extends Module {
    private static final HandsShader INSTANCE = new HandsShader();
    private static final ShaderProgramKey NOISE_SHADER_KEY = new ShaderProgramKey(
            Identifier.of("hatred", "core/noise/noise_shader"),
            VertexFormats.POSITION_COLOR,
            Defines.EMPTY
    );
    private static final Matrix4f PROJECTION_MATRIX = new Matrix4f();

    private final SliderSetting opacity = new SliderSetting("Opacity")
            .value(0.6f)
            .range(0.0f, 1.0f)
            .step(0.05f);

    private SimpleFramebuffer depthFramebuffer;

    private HandsShader() {
        addSettings(opacity);
    }

    @Override
    public void onEvent() {
    }

    public void beforeHandRender() {
        if (!canRender()) {
            return;
        }

        ensureDepthFramebuffer();
        if (depthFramebuffer != null) {
            depthFramebuffer.copyDepthFrom(mc.getFramebuffer());
        }
    }

    public void afterHandRender() {
        if (!canRender()) {
            return;
        }

        ensureDepthFramebuffer();
        if (depthFramebuffer == null) {
            return;
        }

        Color accent = Themes.getAccentColor(255);
        float[] color = ColorUtil.normalize(accent);
        color[3] = opacity.getValue();
        renderNoise(color);
    }

    private boolean canRender() {
        return isEnabled()
                && mc.player != null
                && mc.world != null
                && mc.options.getPerspective() == Perspective.FIRST_PERSON;
    }

    private void ensureDepthFramebuffer() {
        Framebuffer main = mc.getFramebuffer();
        if (main == null) {
            return;
        }

        if (depthFramebuffer == null) {
            depthFramebuffer = new SimpleFramebuffer(main.textureWidth, main.textureHeight, true);
            return;
        }

        if (depthFramebuffer.textureWidth != main.textureWidth || depthFramebuffer.textureHeight != main.textureHeight) {
            depthFramebuffer.resize(main.textureWidth, main.textureHeight);
        }
    }

    private void renderNoise(float[] color) {
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(PROJECTION_MATRIX, ProjectionType.PERSPECTIVE);

        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix().identity();

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        RenderSystem.setShaderTexture(0, mc.getFramebuffer().getColorAttachment());
        RenderSystem.setShaderTexture(1, mc.getFramebuffer().getDepthAttachment());
        RenderSystem.setShaderTexture(2, depthFramebuffer.getDepthAttachment());

        ShaderProgram shader = RenderSystem.setShader(NOISE_SHADER_KEY);
        shader.getUniform("TintColor").set(color[0], color[1], color[2], color[3]);
        shader.getUniform("Time").set((System.currentTimeMillis() % 100000L) / 1000.0f);

        int white = new Color(255, 255, 255, 255).getRGB();
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        builder.vertex(-1.0f, -1.0f, 0.0f).color(white);
        builder.vertex(-1.0f, 1.0f, 0.0f).color(white);
        builder.vertex(1.0f, 1.0f, 0.0f).color(white);
        builder.vertex(1.0f, -1.0f, 0.0f).color(white);
        BufferRenderer.drawWithGlobalProgram(builder.end());

        RenderSystem.setShaderTexture(0, 0);
        RenderSystem.setShaderTexture(1, 0);
        RenderSystem.setShaderTexture(2, 0);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();

        modelView.popMatrix();
        RenderSystem.restoreProjectionMatrix();
    }

    public static HandsShader getInstance() {
        return INSTANCE;
    }
}
