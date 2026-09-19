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
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.client.renderer.CompiledShaderProgram
 *  net.minecraft.client.renderer.ShaderDefines
 *  net.minecraft.client.renderer.ShaderProgram
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.player.Player
 *  org.joml.Matrix4f
 *  org.joml.Vector4f
 */
package evil.hatred.api.utils.render.display;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.system.files.FileUtil;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.render.RenderUtil;
import java.awt.Color;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class TextureRectRender
implements QuickImports {
    private static final ShaderProgramKey shaderKey = new ShaderProgramKey(FileUtil.getShader("rect/texture_rect"), VertexFormats.POSITION_TEXTURE_COLOR, Defines.EMPTY);

    public void drawHead(MatrixStack matrixStack, PlayerEntity player, float x, float y, float width, float height, float gap, float radius, Color color) {
        Identifier skin = ((AbstractClientPlayerEntity)player).getSkinTextures().texture();
        float u = 0.125f;
        float u2 = 0.625f;
        float superGap = gap * 2.0f;
        int texture = mc.getTextureManager().getTexture(skin).getGlId();
        RenderUtil.TEXTURE_RECT.draw(matrixStack, x + gap, y + gap, width - superGap, height - superGap, radius, color, u, u, u, u, texture);
        RenderUtil.TEXTURE_RECT.draw(matrixStack, x, y, width, height, radius, color, u2, u, u, u, texture);
    }

    public void draw(MatrixStack matrixStack, float x, float y, float width, float height, float radius, Color color, float u, float v, float texWidth, float texHeight, int texture) {
        this.draw(matrixStack, x, y, width, height, new Vector4f(radius, radius, radius, radius), color, u, v, texWidth, texHeight, texture);
    }

    public void draw(MatrixStack matrixStack, float x, float y, float width, float height, Vector4f radius, Color color, float u, float v, float texWidth, float texHeight, int texture) {
        Matrix4f matrix4f = matrixStack.peek().getPositionMatrix();
        float z = 0.0f;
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
        RenderSystem.setShaderTexture((int)0, (int)texture);
        ShaderProgram shader = RenderSystem.setShader((ShaderProgramKey)shaderKey);
        if (shader == null) {
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            return;
        }
        shader.getUniform("uSize").set(width, height);
        shader.getUniform("uRadius").set(radius.x, radius.z, radius.w, radius.y);
        shader.getUniform("uSmoothness").set(smoothness);
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        builder.vertex(matrix4f, adjustedX, adjustedY, z).texture(u, v).color(color.getRGB());
        builder.vertex(matrix4f, adjustedX, adjustedY + adjustedHeight, z).texture(u, v + texHeight).color(color.getRGB());
        builder.vertex(matrix4f, adjustedX + adjustedWidth, adjustedY + adjustedHeight, z).texture(u + texWidth, v + texHeight).color(color.getRGB());
        builder.vertex(matrix4f, adjustedX + adjustedWidth, adjustedY, z).texture(u + texWidth, v).color(color.getRGB());
        BufferRenderer.drawWithGlobalProgram((BuiltBuffer)builder.end());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}

