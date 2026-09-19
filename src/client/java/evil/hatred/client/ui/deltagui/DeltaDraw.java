package evil.hatred.client.ui.deltagui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector4f;

final class DeltaDraw {
    private static final ShaderProgramKey RECT = new ShaderProgramKey(
            Identifier.of("mre", "core/delta_rect"),
            VertexFormats.POSITION_COLOR,
            Defines.EMPTY
    );

    private DeltaDraw() {
    }

    static void round(MatrixStack matrices, float x, float y, float width, float height, float radius, int color) {
        rect(matrices, x, y, width, height, new Vector4f(radius, radius, radius, radius), 0.0f, color);
    }

    static void round(MatrixStack matrices, float x, float y, float width, float height, float radius, float outlineWidth, int color) {
        outline(matrices, x, y, width, height, radius, outlineWidth, color);
    }

    static void outline(MatrixStack matrices, float x, float y, float width, float height, float radius, float outlineWidth, int color) {
        rect(matrices, x, y, width, height, new Vector4f(radius, radius, radius, radius), outlineWidth, color);
    }

    private static void rect(MatrixStack matrices, float x, float y, float width, float height, Vector4f radius, float outlineWidth, int color) {
        float smoothness = 0.8f;
        float padding = 1.2f;
        float halfOutline = outlineWidth * 0.5f;
        float drawX = x - halfOutline - padding / 2.0f;
        float drawY = y - halfOutline - padding / 2.0f;
        float drawWidth = width + outlineWidth + padding;
        float drawHeight = height + outlineWidth + padding;
        float shaderWidth = width + outlineWidth;
        float shaderHeight = height + outlineWidth;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        ShaderProgram shader = RenderSystem.setShader(RECT);
        shader.getUniform("uSize").set(shaderWidth, shaderHeight);
        shader.getUniform("uRadius").set(
                radius.x + halfOutline,
                radius.y + halfOutline,
                radius.z + halfOutline,
                radius.w + halfOutline
        );
        shader.getUniform("uSmoothness").set(smoothness);
        shader.getUniform("uOutlineWidth").set(outlineWidth);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, drawX, drawY, 0.0f).color(color);
        buffer.vertex(matrix, drawX, drawY + drawHeight, 0.0f).color(color);
        buffer.vertex(matrix, drawX + drawWidth, drawY + drawHeight, 0.0f).color(color);
        buffer.vertex(matrix, drawX + drawWidth, drawY, 0.0f).color(color);
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
