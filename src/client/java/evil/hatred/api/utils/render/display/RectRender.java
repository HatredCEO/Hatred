/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  com.mojang.blaze3d.vertex.BufferUploader
 *  com.mojang.blaze3d.vertex.DefaultVertexFormat
 *  com.mojang.blaze3d.vertex.MeshData
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.Tesselator
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  net.minecraft.client.renderer.CompiledShaderProgram
 *  net.minecraft.client.renderer.ShaderDefines
 *  net.minecraft.client.renderer.ShaderProgram
 *  org.joml.Matrix4f
 *  org.joml.Vector4f
 */
package evil.hatred.api.utils.render.display;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.system.files.FileUtil;
import java.awt.Color;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class RectRender {
    private static final ShaderProgramKey shaderKey = new ShaderProgramKey(FileUtil.getShader("rect/rect"), VertexFormats.POSITION_COLOR, Defines.EMPTY);

    public void draw(MatrixStack matrixStack, float x, float y, float width, float height, float radius, Color color) {
        this.draw(matrixStack, x, y, width, height, new Vector4f(radius, radius, radius, radius), color);
    }

    public void draw(MatrixStack matrixStack, float x, float y, float width, float height, Vector4f radius, Color color) {
        Matrix4f matrix4f = matrixStack.peek().getPositionMatrix();
        float smoothness = 0.8f;
        float horizontalPadding = -smoothness / 2.0f + smoothness * 2.0f;
        float verticalPadding = smoothness / 2.0f + smoothness;
        float adjustedX = x - horizontalPadding / 2.0f;
        float adjustedY = y - verticalPadding / 2.0f;
        float adjustedWidth = width + horizontalPadding;
        float adjustedHeight = height + verticalPadding;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        ShaderProgram shader = RenderSystem.setShader((ShaderProgramKey)shaderKey);
        if (shader == null) {
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            return;
        }
        shader.getUniform("uSize").set(width, height);
        shader.getUniform("uRadius").set(radius.x, radius.z, radius.w, radius.y);
        shader.getUniform("uSmoothness").set(smoothness);
        float z = 0.0f;
        int colorInt = color.getRGB();
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        builder.vertex(matrix4f, adjustedX, adjustedY, z).color(colorInt);
        builder.vertex(matrix4f, adjustedX, adjustedY + adjustedHeight, z).color(colorInt);
        builder.vertex(matrix4f, adjustedX + adjustedWidth, adjustedY + adjustedHeight, z).color(colorInt);
        builder.vertex(matrix4f, adjustedX + adjustedWidth, adjustedY, z).color(colorInt);
        BufferRenderer.drawWithGlobalProgram((BuiltBuffer)builder.end());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}

