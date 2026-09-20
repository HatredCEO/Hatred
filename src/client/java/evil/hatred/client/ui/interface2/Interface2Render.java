package evil.hatred.client.ui.interface2;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import evil.hatred.api.utils.clickgui.render.builders.Builder;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadColorState;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadRadiusState;
import evil.hatred.api.utils.clickgui.render.builders.states.SizeState;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public final class Interface2Render {
    private static final ShaderProgramKey ROUNDED_RECT_SHADER = new ShaderProgramKey(
            Identifier.of("modid", "core/rect/rounded_rect"),
            VertexFormats.POSITION_COLOR,
            Defines.EMPTY
    );
    private static final ShaderProgramKey RECT_OUTLINE_SHADER = new ShaderProgramKey(
            Identifier.of("modid", "core/rect/outline"),
            VertexFormats.POSITION_COLOR,
            Defines.EMPTY
    );
    private static final ShaderProgramKey SOFT_SHADOW_SHADER = new ShaderProgramKey(
            Identifier.of("modid", "core/rect/soft_shadow"),
            VertexFormats.POSITION_COLOR,
            Defines.EMPTY
    );
    private static final ShaderProgramKey SOFT_SHADOW_BATCH_SHADER = new ShaderProgramKey(
            Identifier.of("modid", "core/rect/soft_shadow_batch"),
            VertexFormats.POSITION_TEXTURE_COLOR,
            Defines.EMPTY
    );
    private static final ShaderProgramKey INVERTED_FILLET_SHADER = new ShaderProgramKey(
            Identifier.of("modid", "core/rect/inverted_fillet"),
            VertexFormats.POSITION_COLOR,
            Defines.EMPTY
    );
    private static final ShaderProgramKey EDGE_DISSOLVE_SHADER = new ShaderProgramKey(
            Identifier.of("modid", "core/rect/edge_dissolve"),
            VertexFormats.POSITION_COLOR,
            Defines.EMPTY
    );

    private static float hudAlpha = 1.0F;
    private static boolean bloomEnabled = true;
    private static float backgroundOpacity = 1.0F;
    private static boolean backgroundBlurEnabled;
    private static final float BACKGROUND_BLUR_RADIUS = 12.0F;

    private static float customRounding = 5.5F;
    private static boolean hasCustomRounding = false;

    private Interface2Render() {
    }

    public static void setRounding(float rounding) {
        customRounding = Math.max(0.0F, rounding);
        hasCustomRounding = true;
    }

    public static float getRounding(float defaultRadius) {
        return hasCustomRounding ? customRounding : defaultRadius;
    }

    public static float getRounding() {
        return customRounding;
    }

    public static void setHudAlpha(float alpha) {
        hudAlpha = Math.max(0.0F, Math.min(1.0F, alpha));
    }

    public static void configure(boolean bloom, float opacity, boolean blur) {
        bloomEnabled = bloom;
        backgroundOpacity = Math.max(0.0F, Math.min(1.0F, opacity));
        backgroundBlurEnabled = blur;
    }

    public static int backgroundColor(int color) {
        int alpha = Math.round(((color >>> 24) & 0xFF) * backgroundOpacity);
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    public static void background(DrawContext context, float x, float y, float width, float height,
                                  float radius, int color) {
        float alphaMul = ((color >>> 24) & 0xFF) / 255.0F;
        accentGlow(context, x, y, width, height, radius, alphaMul);
        if (backgroundBlurEnabled && alphaMul > 0.01F) {
            Interface2Font.flushPending();
            int blurAlpha = Math.round(255.0F * alphaMul);
            DrawUtil.drawRoundBlur(context.getMatrices(), x, y, width, height, radius,
                    ColorProvider.rgba(255, 255, 255, blurAlpha), BACKGROUND_BLUR_RADIUS);
        }
        roundedRect(context, x, y, width, height, radius, backgroundColor(color));
    }

    private static void accentGlow(DrawContext context, float x, float y, float width, float height, float radius, float alphaMul) {
        if (!bloomEnabled || width <= 0.0F || height <= 0.0F || alphaMul <= 0.01F) {
            return;
        }
        Interface2Font.flushPending();
        int alpha = Math.round(110.0F * hudAlpha * alphaMul);
        // The HUD glow is deliberately spatial and static.  Theme transitions may
        // still fade between palettes, but the light no longer orbits every frame.
        int first = ColorProvider.setAlpha(ColorProvider.getThemeColor(), alpha);
        int second = ColorProvider.setAlpha(ColorProvider.getThemeColorTwo(), alpha);
        float glow = 7.0F;
        Builder.glow()
                .size(new SizeState(width + glow * 2.0F - 6.0F, height + glow * 2.0F - 6.0F))
                .radius(new QuadRadiusState(radius))
                .color(new QuadColorState(first, first, second, second))
                .glowRadius(glow)
                .softness(0.0F)
                .intensity(2.0F)
                .additive(true)
                .build()
                .render(context.getMatrices().peek().getPositionMatrix(),
                        x - glow + 3.0F, y - glow + 3.0F, 0);
    }

    public static int adjustColor(int color) {
        if (hudAlpha >= 0.999F) {
            return color;
        }
        int a = Math.round(((color >>> 24) & 0xFF) * hudAlpha);
        return (a << 24) | (color & 0x00FFFFFF);
    }

    public static void rect(DrawContext context, float x, float y, float width, float height, int color) {
        int c = adjustColor(color);
        Interface2Font.flushPending();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        bufferBuilder.vertex(matrix, x, y, 0.0F).color(c);
        bufferBuilder.vertex(matrix, x, y + height, 0.0F).color(c);
        bufferBuilder.vertex(matrix, x + width, y + height, 0.0F).color(c);
        bufferBuilder.vertex(matrix, x + width, y, 0.0F).color(c);
        BuiltBuffer built = bufferBuilder.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }

        RenderSystem.disableBlend();
    }

    public static RectBatch beginRectBatch(DrawContext context) {
        Interface2Font.flushPending();
        return new RectBatch(context);
    }

    public static SoftShadowBatch beginSoftShadowBatch(DrawContext context, float radius, float spread) {
        Interface2Font.flushPending();
        return new SoftShadowBatch(context, radius, spread);
    }

    public static void roundedRect(DrawContext context, float x, float y, float width, float height, float radius, int color) {
        roundedRect(context, x, y, width, height, radius, radius, radius, radius, color);
    }

    /**
     * Renders a rounded rectangle whose border band dissolves into grainy noise pixels instead of
     * having a clean crisp edge — giving a soft "dissolve fadeout" effect.
     *
     * @param fadeWidth  width of the dissolve band in pixels (e.g. 4.0–8.0)
     */
    public static void edgeDissolve(DrawContext context, float x, float y, float width, float height,
                                    float radius, float fadeWidth, int color) {
        if (width <= 0.0F || height <= 0.0F) return;

        int c = adjustColor(color);
        Interface2Font.flushPending();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        ShaderProgram shader = RenderSystem.setShader(EDGE_DISSOLVE_SHADER);
        if (shader == null) {
            roundedRect(context, x, y, width, height, radius, c);
            RenderSystem.disableBlend();
            return;
        }

        float smoothness = 1.0F;
        GlUniform sizeU = shader.getUniform("Size");
        GlUniform radU  = shader.getUniform("Radius");
        GlUniform smU   = shader.getUniform("Smoothness");
        GlUniform fwU   = shader.getUniform("FadeWidth");

        if (sizeU != null) sizeU.set(width, height);
        if (radU  != null) radU.set(radius, radius, radius, radius);
        if (smU   != null) smU.set(smoothness);
        if (fwU   != null) fwU.set(fadeWidth);

        // small padding so shader has room to render the dissolve band
        float pad = fadeWidth + smoothness;
        float left = x - pad;
        float top  = y - pad;
        float pw   = width  + pad * 2.0F;
        float ph   = height + pad * 2.0F;

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder bb = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        bb.vertex(matrix, left,      top,       0.0F).color(c);
        bb.vertex(matrix, left,      top + ph,  0.0F).color(c);
        bb.vertex(matrix, left + pw, top + ph,  0.0F).color(c);
        bb.vertex(matrix, left + pw, top,       0.0F).color(c);
        BuiltBuffer built = bb.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);

        RenderSystem.disableBlend();
    }

    public static void softShadow(DrawContext context, float x, float y, float width, float height, float radius, float spread, int color) {
        if (!bloomEnabled || width <= 0.0F || height <= 0.0F || spread <= 0.0F) {
            return;
        }

        int c = adjustColor(color);
        Interface2Font.flushPending();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        ShaderProgram shader = RenderSystem.setShader(SOFT_SHADOW_SHADER);
        if (shader == null) {
            roundedRect(context, x - spread, y - spread, width + spread * 2.0F, height + spread * 2.0F, radius + spread, c);
            RenderSystem.disableBlend();
            return;
        }

        float padding = spread + 1.0F;
        GlUniform sizeUniform = shader.getUniform("Size");
        GlUniform radiusUniform = shader.getUniform("Radius");
        GlUniform spreadUniform = shader.getUniform("Spread");
        GlUniform paddingUniform = shader.getUniform("Padding");
        if (sizeUniform != null) sizeUniform.set(width, height);
        if (radiusUniform != null) radiusUniform.set(radius);
        if (spreadUniform != null) spreadUniform.set(spread);
        if (paddingUniform != null) paddingUniform.set(padding);

        float left = x - padding;
        float top = y - padding;
        float paddedWidth = width + padding * 2.0F;
        float paddedHeight = height + padding * 2.0F;
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        bufferBuilder.vertex(matrix, left, top, 0.0F).color(c);
        bufferBuilder.vertex(matrix, left, top + paddedHeight, 0.0F).color(c);
        bufferBuilder.vertex(matrix, left + paddedWidth, top + paddedHeight, 0.0F).color(c);
        bufferBuilder.vertex(matrix, left + paddedWidth, top, 0.0F).color(c);
        BuiltBuffer built = bufferBuilder.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }
        RenderSystem.disableBlend();
    }

    public static void roundedRect(DrawContext context, float x, float y, float width, float height,
                                  float topLeft, float topRight, float bottomRight, float bottomLeft, int color) {
        int c = adjustColor(color);
        Interface2Font.flushPending();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        ShaderProgram shader = RenderSystem.setShader(ROUNDED_RECT_SHADER);
        if (shader == null) {
            rect(context, Math.round(x), Math.round(y), Math.round(width), Math.round(height), c);
            RenderSystem.disableBlend();
            return;
        }

        GlUniform sizeUniform = shader.getUniform("Size");
        GlUniform radiusUniform = shader.getUniform("Radius");
        GlUniform smoothnessUniform = shader.getUniform("Smoothness");

        float smoothness = 1.0F;
        if (sizeUniform != null) {
            sizeUniform.set(width, height);
        }
        if (radiusUniform != null) {
            radiusUniform.set(topLeft, bottomLeft, topRight, bottomRight);
        }
        if (smoothnessUniform != null) {
            smoothnessUniform.set(smoothness);
        }

        float horizontalPadding = -smoothness / 2.0F + smoothness * 2.0F;
        float verticalPadding = smoothness / 2.0F + smoothness;
        float left = x - horizontalPadding / 2.0F;
        float top = y - verticalPadding / 2.0F;
        float paddedWidth = width + horizontalPadding;
        float paddedHeight = height + verticalPadding;

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        bufferBuilder.vertex(matrix, left, top, 0.0F).color(c);
        bufferBuilder.vertex(matrix, left, top + paddedHeight, 0.0F).color(c);
        bufferBuilder.vertex(matrix, left + paddedWidth, top + paddedHeight, 0.0F).color(c);
        bufferBuilder.vertex(matrix, left + paddedWidth, top, 0.0F).color(c);
        BuiltBuffer built = bufferBuilder.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }

        RenderSystem.disableBlend();
    }

    public static void smoothOutline(DrawContext context, float x, float y, float width, float height, float thickness, int color) {
        if (width <= 0.0F || height <= 0.0F || thickness <= 0.0F) {
            return;
        }

        int c = adjustColor(color);
        Interface2Font.flushPending();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        ShaderProgram shader = RenderSystem.setShader(RECT_OUTLINE_SHADER);
        if (shader == null) {
            outline(context, Math.round(x), Math.round(y), Math.round(width), Math.round(height), 1, c);
            RenderSystem.disableBlend();
            return;
        }

        float smoothness = 1.0F;
        float padding = thickness * 0.5F + smoothness;
        GlUniform sizeUniform = shader.getUniform("Size");
        GlUniform paddingUniform = shader.getUniform("Padding");
        GlUniform thicknessUniform = shader.getUniform("Thickness");
        GlUniform smoothnessUniform = shader.getUniform("Smoothness");
        if (sizeUniform != null) sizeUniform.set(width, height);
        if (paddingUniform != null) paddingUniform.set(padding);
        if (thicknessUniform != null) thicknessUniform.set(thickness);
        if (smoothnessUniform != null) smoothnessUniform.set(smoothness);

        float left = x - padding;
        float top = y - padding;
        float paddedWidth = width + padding * 2.0F;
        float paddedHeight = height + padding * 2.0F;
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        bufferBuilder.vertex(matrix, left, top, 0.0F).color(c);
        bufferBuilder.vertex(matrix, left, top + paddedHeight, 0.0F).color(c);
        bufferBuilder.vertex(matrix, left + paddedWidth, top + paddedHeight, 0.0F).color(c);
        bufferBuilder.vertex(matrix, left + paddedWidth, top, 0.0F).color(c);
        BuiltBuffer built = bufferBuilder.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }
        RenderSystem.disableBlend();
    }

    public static void sprite(DrawContext context, net.minecraft.client.texture.Sprite sprite, float x, float y, float width, float height, int color) {
        if (sprite == null) {
            return;
        }
        try {
            net.minecraft.client.texture.AbstractTexture tex = MinecraftClient.getInstance().getTextureManager().getTexture(sprite.getAtlasId());
            if (tex != null) {
                tex.setFilter(true, false);
            }
        } catch (Exception ignored) {
        }
        texturedQuad(context, sprite.getAtlasId(), x, y, width, height, sprite.getMinU(), sprite.getMinV(), sprite.getMaxU(), sprite.getMaxV(), color);
    }

    public static void texturedQuad(DrawContext context, Identifier texture, float x, float y, float width, float height,
                                    float minU, float minV, float maxU, float maxV, int color) {
        int c = adjustColor(color);
        Interface2Font.flushPending();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, texture);

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        bufferBuilder.vertex(matrix, x, y + height, 0.0F).texture(minU, maxV).color(c);
        bufferBuilder.vertex(matrix, x + width, y + height, 0.0F).texture(maxU, maxV).color(c);
        bufferBuilder.vertex(matrix, x + width, y, 0.0F).texture(maxU, minV).color(c);
        bufferBuilder.vertex(matrix, x, y, 0.0F).texture(minU, minV).color(c);
        BuiltBuffer built = bufferBuilder.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }

        RenderSystem.setShaderTexture(0, 0);
        RenderSystem.disableBlend();
    }

    public static void outline(DrawContext context, int x, int y, int width, int height, int thickness, int color) {
        rect(context, x, y, width, thickness, color);
        rect(context, x, y + height - thickness, width, thickness, color);
        rect(context, x, y, thickness, height, color);
        rect(context, x + width - thickness, y, thickness, height, color);
    }

    public static void invertedFillet(DrawContext context, float x, float y, float width, float height, float side, int color) {
        if (width <= 0.0F || height <= 0.0F) return;
        Interface2Font.flushPending();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        ShaderProgram shader = RenderSystem.setShader(INVERTED_FILLET_SHADER);
        if (shader != null) {
            GlUniform sizeUniform = shader.getUniform("Size");
            GlUniform sideUniform = shader.getUniform("Side");
            if (sizeUniform != null) sizeUniform.set(width, height);
            if (sideUniform != null) sideUniform.set(side);

            Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
            BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            int adj = adjustColor(color);
            bufferBuilder.vertex(matrix, x, y, 0.0F).color(adj);
            bufferBuilder.vertex(matrix, x, y + height, 0.0F).color(adj);
            bufferBuilder.vertex(matrix, x + width, y + height, 0.0F).color(adj);
            bufferBuilder.vertex(matrix, x + width, y, 0.0F).color(adj);
            BuiltBuffer built = bufferBuilder.endNullable();
            if (built != null) {
                BufferRenderer.drawWithGlobalProgram(built);
            }
        }
        RenderSystem.disableBlend();
    }

    public static void attachedTabBody(DrawContext context, float x, float y, float width, float height, float cornerRadius, float filletRadius, int bgColor) {
        roundedRect(context, x, y, width, height, 0.0F, 0.0F, cornerRadius, cornerRadius, bgColor);
        invertedFillet(context, x - filletRadius, y, filletRadius, filletRadius, 0.0F, bgColor);
        invertedFillet(context, x + width, y, filletRadius, filletRadius, 1.0F, bgColor);
    }

    public static void attachedTabRightBody(DrawContext context, float x, float y, float width, float height, float cornerRadius, float filletRadius, int bgColor) {
        roundedRect(context, x, y, width, height, 0.0F, cornerRadius, cornerRadius, 0.0F, bgColor);
        if (filletRadius > 0.0F) {
            invertedFillet(context, x, y - filletRadius, filletRadius, filletRadius, 3.0F, bgColor);
            invertedFillet(context, x, y + height, filletRadius, filletRadius, 1.0F, bgColor);
        }
    }

    public static int color(int alpha, int red, int green, int blue) {
        return (alpha & 255) << 24 | (red & 255) << 16 | (green & 255) << 8 | blue & 255;
    }

    public static final class RectBatch implements AutoCloseable {
        private final Matrix4f matrix;
        private final BufferBuilder bufferBuilder;
        private boolean hasVertices;
        private boolean closed;

        public RectBatch(DrawContext context) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
            matrix = new Matrix4f(context.getMatrices().peek().getPositionMatrix());
            bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        }

        public void add(float x, float y, float width, float height, int color) {
            if (closed || width <= 0.0F || height <= 0.0F) {
                return;
            }
            int c = adjustColor(color);
            bufferBuilder.vertex(matrix, x, y, 0.0F).color(c);
            bufferBuilder.vertex(matrix, x, y + height, 0.0F).color(c);
            bufferBuilder.vertex(matrix, x + width, y + height, 0.0F).color(c);
            bufferBuilder.vertex(matrix, x + width, y, 0.0F).color(c);
            hasVertices = true;
        }

        @Override
        public void close() {
            if (closed) {
                return;
            }
            closed = true;
            if (bufferBuilder != null) {
                if (hasVertices) {
                    BuiltBuffer built = bufferBuilder.endNullable();
                    if (built != null) {
                        BufferRenderer.drawWithGlobalProgram(built);
                    }
                } else {
                    bufferBuilder.endNullable();
                }
            }
            RenderSystem.disableBlend();
        }
    }

    public static final class SoftShadowBatch implements AutoCloseable {
        private final DrawContext context;
        private final Matrix4f matrix;
        private final BufferBuilder bufferBuilder;
        private final float radius;
        private final float spread;
        private final float padding;
        private final boolean available;
        private boolean hasVertices;
        private boolean closed;

        public SoftShadowBatch(DrawContext context, float radius, float spread) {
            this.context = context;
            this.radius = radius;
            this.spread = spread;
            this.padding = spread + 1.0F;

            if (!bloomEnabled) {
                available = false;
                matrix = null;
                bufferBuilder = null;
                return;
            }

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            ShaderProgram shader = RenderSystem.setShader(SOFT_SHADOW_BATCH_SHADER);
            available = shader != null;
            if (available) {
                GlUniform radiusUniform = shader.getUniform("Radius");
                GlUniform spreadUniform = shader.getUniform("Spread");
                GlUniform paddingUniform = shader.getUniform("Padding");
                if (radiusUniform != null) radiusUniform.set(radius);
                if (spreadUniform != null) spreadUniform.set(spread);
                if (paddingUniform != null) paddingUniform.set(padding);
                matrix = new Matrix4f(context.getMatrices().peek().getPositionMatrix());
                bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            } else {
                matrix = null;
                bufferBuilder = null;
            }
        }

        public void add(float x, float y, float width, float height, int color) {
            if (closed || !bloomEnabled || width <= 0.0F || height <= 0.0F) {
                return;
            }
            int c = adjustColor(color);
            if (!available) {
                softShadow(context, x, y, width, height, radius, spread, c);
                return;
            }

            float left = x - padding;
            float top = y - padding;
            float paddedWidth = width + padding * 2.0F;
            float paddedHeight = height + padding * 2.0F;
            bufferBuilder.vertex(matrix, left, top, 0.0F).texture(width, height).color(c);
            bufferBuilder.vertex(matrix, left, top + paddedHeight, 0.0F).texture(width, height).color(c);
            bufferBuilder.vertex(matrix, left + paddedWidth, top + paddedHeight, 0.0F).texture(width, height).color(c);
            bufferBuilder.vertex(matrix, left + paddedWidth, top, 0.0F).texture(width, height).color(c);
            hasVertices = true;
        }

        @Override
        public void close() {
            if (closed) {
                return;
            }
            closed = true;
            if (available && bufferBuilder != null) {
                if (hasVertices) {
                    BuiltBuffer built = bufferBuilder.endNullable();
                    if (built != null) {
                        BufferRenderer.drawWithGlobalProgram(built);
                    }
                } else {
                    bufferBuilder.endNullable();
                }
                RenderSystem.disableBlend();
            }
        }
    }
}
