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
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.blaze3d.vertex.VertexFormat$Mode
 *  lombok.Generated
 *  net.minecraft.client.renderer.CompiledShaderProgram
 *  net.minecraft.client.renderer.ShaderDefines
 *  net.minecraft.client.renderer.ShaderProgram
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.network.chat.Component
 *  org.joml.Matrix4f
 */
package evil.hatred.api.utils.render.fonts;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.system.backend.Pair;
import evil.hatred.api.system.files.FileUtil;
import evil.hatred.api.utils.animation.Easing;
import evil.hatred.api.utils.color.ColorUtil;
import evil.hatred.api.utils.other.ReplaceUtil;
import evil.hatred.api.utils.other.TextUtil;
import evil.hatred.api.utils.render.ScissorUtil;
import evil.hatred.api.utils.render.fonts.FontBuilder;
import evil.hatred.api.utils.render.fonts.FontData;
import evil.hatred.api.utils.render.fonts.MsdfGlyph;
import evil.hatred.client.services.RenderService;
import java.awt.Color;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

public final class Font {
    private static final ShaderProgramKey shaderKey = new ShaderProgramKey(FileUtil.getShader("text"), VertexFormats.POSITION_TEXTURE_COLOR, Defines.EMPTY);
    private final String name;
    private final AbstractTexture texture;
    private final FontData.AtlasData atlas;
    private final FontData.MetricsData metrics;
    private final Map<Integer, MsdfGlyph> glyphs;
    private final Map<Integer, Map<Integer, Float>> kernings;

    public Font(String name, AbstractTexture texture, FontData.AtlasData atlas, FontData.MetricsData metrics, Map<Integer, MsdfGlyph> glyphs, Map<Integer, Map<Integer, Float>> kernings) {
        this.name = name;
        this.texture = texture;
        this.atlas = atlas;
        this.metrics = metrics;
        this.glyphs = glyphs;
        this.kernings = kernings;
    }

    private Pair<Float, Float> offset(float x, float y) {
        float scale = RenderService.getInstance().getScale();
        float x1 = x;
        float y1 = y;
        boolean isPS = this.name.contains("product_sans");
        boolean isSF = this.name.contains("sf_pro");
        if (isSF || isPS) {
            y1 -= scale;
            if (isPS) {
                x1 -= scale / 2.0f;
            }
        }
        return new Pair<Float, Float>(Float.valueOf(x1), Float.valueOf(y1));
    }

    public void drawText(MatrixStack matrixStack, Text text, float x, float y, float size, float thickness, float smoothness, float spacing, int outlineColor, float outlineThickness) {
        if (text == null) {
            return;
        }
        try {
            Matrix4f matrix = matrixStack.peek().getPositionMatrix();
            this.start(outlineThickness, thickness, smoothness, outlineColor);
            BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            this.applyGlyphs(matrix, (VertexConsumer)builder, TextUtil.parseTextToColoredGlyphs(ReplaceUtil.replaceSymbols(text)), size, (thickness + outlineThickness * 0.5f) * 0.5f * size, spacing, x, y + this.getMetrics().baselineHeight() * size, 0.0f);
            this.end(builder);
        }
        catch (Exception exception) {
            // Ignore invalid draw calls when text cannot be emitted this frame.
        }
    }

    public void drawText(MatrixStack matrixStack, String text, float x, float y, float size, float thickness, int color, int colorSecond, float offset, float smoothness, float spacing, int outlineColor, float outlineThickness) {
        if (text == null || text.isEmpty()) {
            return;
        }
        try {
            Matrix4f matrix = matrixStack.peek().getPositionMatrix();
            String finalText = ReplaceUtil.protectedString(text);
            if (finalText == null || finalText.isEmpty()) {
                return;
            }
            this.start(outlineThickness, thickness, smoothness, outlineColor);
            BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            this.applyGlyphs(matrix, (VertexConsumer)builder, finalText, size, (thickness + outlineThickness * 0.5f) * 0.5f * size, spacing, x, y + this.getMetrics().baselineHeight() * size, 0.0f, color, colorSecond, offset);
            this.end(builder);
        }
        catch (Exception exception) {
            // Ignore invalid draw calls when text cannot be emitted this frame.
        }
    }

    private void end(BufferBuilder builder) {
        BufferRenderer.drawWithGlobalProgram((BuiltBuffer)builder.end());
        RenderSystem.setShaderTexture((int)0, (int)0);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private void start(float outlineThickness, float thickness, float smoothness, int outlineColor) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShaderTexture((int)0, (int)this.texture.getGlId());
        boolean outlineEnabled = outlineThickness > 0.0f;
        ShaderProgram shader = RenderSystem.setShader((ShaderProgramKey)shaderKey);
        shader.getUniform("uRange").set(this.getAtlas().range());
        shader.getUniform("uThickness").set(thickness);
        shader.getUniform("uSmoothness").set(smoothness);
        shader.getUniform("uOutline").set(outlineEnabled ? 1 : 0);
        if (outlineEnabled) {
            shader.getUniform("uOutlineThickness").set(outlineThickness);
            float[] outlineComponents = ColorUtil.normalize(outlineColor);
            shader.getUniform("uOutlineColor").set(outlineComponents[0], outlineComponents[1], outlineComponents[2], outlineComponents[3]);
        }
    }

    public void drawText(MatrixStack matrixStack, Text text, float x, float y, float size, float thickness) {
        Pair<Float, Float> coordinates = this.offset(x, y);
        this.drawText(matrixStack, text, coordinates.left().floatValue(), coordinates.right().floatValue(), size, thickness, 0.5f, 0.0f, -1, thickness);
    }

    public void drawText(MatrixStack matrixStack, String text, float x, float y, float size, Color color, float thickness) {
        Pair<Float, Float> coordinates = this.offset(x, y);
        this.drawText(matrixStack, text, coordinates.left().floatValue(), coordinates.right().floatValue(), size, thickness, color.getRGB(), -1, -1.0f, 0.5f, 0.0f, -1, thickness);
    }

    public void drawGradientText(MatrixStack matrixStack, String text, float x, float y, float size, Color colorFirst, Color colorSecond, float offset, float thickness) {
        Pair<Float, Float> coordinates = this.offset(x, y);
        this.drawText(matrixStack, text, coordinates.left().floatValue(), coordinates.right().floatValue(), size, thickness, colorFirst.getRGB(), colorSecond.getRGB(), offset, 0.5f, 0.0f, -1, thickness);
    }

    public void drawGradientText(MatrixStack matrixStack, String text, float x, float y, float size, Color color, Color colorSecond, float offset) {
        this.drawGradientText(matrixStack, text, x, y, size, color, colorSecond, offset, 0.0f);
    }

    public void drawText(MatrixStack matrixStack, Text text, float x, float y, float size) {
        this.drawText(matrixStack, text, x, y, size, 0.0f);
    }

    public void drawText(MatrixStack matrixStack, String text, float x, float y, float size, Color color) {
        this.drawText(matrixStack, text, x, y, size, color, 0.0f);
    }

    public void drawCenteredText(MatrixStack matrixStack, String text, float x, float y, float size, Color color, float thickness) {
        this.drawText(matrixStack, text, x - this.getWidth(text, size, thickness) / 2.0f, y, size, color, thickness);
    }

    public void drawCenteredText(MatrixStack matrixStack, String text, float x, float y, float size, Color color) {
        this.drawCenteredText(matrixStack, text, x, y, size, color, 0.0f);
    }

    public void drawCenteredGradientText(MatrixStack matrixStack, String text, float x, float y, float size, Color color, Color colorSecond, float offset, float thickness) {
        this.drawGradientText(matrixStack, text, x - this.getWidth(text, size, thickness) / 2.0f, y, size, color, colorSecond, offset, thickness);
    }

    public void drawCenteredGradientText(MatrixStack matrixStack, String text, float x, float y, float size, Color color, Color colorSecond, float offset) {
        this.drawCenteredGradientText(matrixStack, text, x, y, size, color, colorSecond, offset, 0.0f);
    }

    public void drawWrap(MatrixStack matrixStack, String text, float x, float y, float width, float size, Color color, float offset, Duration cycleDuration, Duration pauseDuration) {
        if (color.getAlpha() <= 0) {
            return;
        }
        float textWidth = this.getWidth(text, size);
        if (textWidth <= width) {
            this.drawText(matrixStack, text, x, y, size, color);
        } else {
            ScissorUtil.start(matrixStack, x, y - size / 4.0f, width, size * 1.5f);
            long cycleMillis = cycleDuration.toMillis();
            long pauseMillis = pauseDuration.toMillis();
            long totalCycleTime = cycleMillis + pauseMillis;
            long elapsed = System.currentTimeMillis() % totalCycleTime;
            float progress = elapsed < cycleMillis ? (float)elapsed / (float)cycleMillis : 1.0f;
            float value = Easing.SINE_BOTH.apply(progress) * (textWidth + offset);
            this.drawText(matrixStack, text, x - value, y, size, color);
            this.drawText(matrixStack, text, x - value + (textWidth + offset), y, size, color);
            ScissorUtil.stop(matrixStack);
        }
    }

    public void applyGlyphs(Matrix4f matrix, VertexConsumer consumer, String text, float size, float thickness, float spacing, float x, float y, float z, int color, int colorSecond, float offset) {
        int prevChar = -1;
        float startX = x;
        float totalWidth = this.getWidth(text, size);
        float time = (float)(System.currentTimeMillis() % 3000L) / 3000.0f;
        for (int i = 0; i < text.length(); ++i) {
            char _char = text.charAt(i);
            MsdfGlyph glyph = this.glyphs.get((int)_char);
            if (glyph == null) continue;
            Map<Integer, Float> kerning = this.kernings.get(prevChar);
            if (kerning != null) {
                x += kerning.getOrDefault(_char, Float.valueOf(0.0f)).floatValue() * size;
            }
            int currentColor = color;
            if (offset > 1.0f) {
                currentColor = ColorUtil.gradient(color, colorSecond, x - startX, totalWidth, time, offset);
            }
            x += glyph.apply(matrix, consumer, size, x, y, z, currentColor) + thickness + spacing;
            prevChar = _char;
        }
    }

    public void applyGlyphs(Matrix4f matrix, VertexConsumer consumer, List<MsdfGlyph.ColoredGlyph> glyphs, float size, float thickness, float spacing, float x, float y, float z) {
        int prevChar = -1;
        for (int i = 0; i < glyphs.size(); ++i) {
            MsdfGlyph.ColoredGlyph glyphData = glyphs.get(i);
            char _char = glyphData.c();
            int color = glyphData.color();
            MsdfGlyph glyph = this.glyphs.get((int)_char);
            if (glyph == null) continue;
            Map<Integer, Float> kerning = this.kernings.get(prevChar);
            if (kerning != null) {
                x += kerning.getOrDefault(_char, Float.valueOf(0.0f)).floatValue() * size;
            }
            x += glyph.apply(matrix, consumer, size, x, y, z, color) + thickness + spacing;
            prevChar = _char;
        }
    }

    public float getHeight(float size) {
        return size;
    }

    public float getWidth(Text text, float size) {
        return this.getWidth(text, size, 0.0f);
    }

    public float getWidth(Text text, float size, float thickness) {
        if (text == null) {
            return 0.0f;
        }
        List<MsdfGlyph.ColoredGlyph> glyphs = TextUtil.parseTextToColoredGlyphs(text);
        int prevChar = -1;
        float width = 0.0f;
        for (int i = 0; i < glyphs.size(); ++i) {
            char _char = glyphs.get(i).c();
            MsdfGlyph glyph = this.glyphs.get((int)_char);
            if (glyph == null) continue;
            Map<Integer, Float> kerning = this.kernings.get(prevChar);
            if (kerning != null) {
                width += kerning.getOrDefault(_char, Float.valueOf(0.0f)).floatValue() * size * (1.0f + thickness);
            }
            width += glyph.getWidth(size);
            prevChar = _char;
        }
        return width;
    }

    public float getWidth(String text, float size) {
        return this.getWidth(text, size, 0.0f);
    }

    public float getWidth(String text, float size, float thickness) {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }
        int prevChar = -1;
        float width = 0.0f;
        String finalText = ReplaceUtil.protectedString(text);
        if (finalText == null || finalText.isEmpty()) {
            return 0.0f;
        }
        for (int i = 0; i < finalText.length(); ++i) {
            char _char = finalText.charAt(i);
            MsdfGlyph glyph = this.glyphs.get((int)_char);
            if (glyph == null) continue;
            Map<Integer, Float> kerning = this.kernings.get(prevChar);
            if (kerning != null) {
                width += kerning.getOrDefault(_char, Float.valueOf(0.0f)).floatValue() * size * (1.0f + thickness);
            }
            width += glyph.getWidth(size) * (1.0f + thickness);
            prevChar = _char;
        }
        return width;
    }

    public float getVisualTopOffset(String text, float size) {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }

        float top = 0.0f;
        String finalText = ReplaceUtil.protectedString(text);
        if (finalText == null || finalText.isEmpty()) {
            return 0.0f;
        }

        for (int i = 0; i < finalText.length(); ++i) {
            char _char = finalText.charAt(i);
            MsdfGlyph glyph = this.glyphs.get((int)_char);
            if (glyph != null) {
                top = Math.max(top, glyph.getTopPosition() * size);
            }
        }

        return top;
    }

    public float getVisualHeight(String text, float size) {
        if (text == null || text.isEmpty()) {
            return size;
        }

        float top = 0.0f;
        float bottom = 0.0f;
        String finalText = ReplaceUtil.protectedString(text);
        if (finalText == null || finalText.isEmpty()) {
            return size;
        }

        for (int i = 0; i < finalText.length(); ++i) {
            char _char = finalText.charAt(i);
            MsdfGlyph glyph = this.glyphs.get((int)_char);
            if (glyph == null) {
                continue;
            }

            float glyphTop = glyph.getTopPosition() * size;
            top = Math.max(top, glyphTop);
            bottom = Math.max(bottom, (glyph.getHeight() * size) - glyphTop);
        }

        return top + bottom;
    }

    public static FontBuilder builder() {
        return new FontBuilder();
    }
    public FontData.AtlasData getAtlas() {
        return this.atlas;
    }
    public FontData.MetricsData getMetrics() {
        return this.metrics;
    }
}

