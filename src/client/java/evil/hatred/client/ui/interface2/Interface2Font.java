package evil.hatred.client.ui.interface2;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Interface2Font {
    private static final int SPACE_CODE = 32;
    private static final float FALLBACK_SPACE_ADVANCE = 0.33F;
    private static final ShaderProgramKey MSDF_SHADER = new ShaderProgramKey(
            Identifier.of("modid", "core/fonts/msdf_font"),
            VertexFormats.POSITION_TEXTURE_COLOR,
            Defines.EMPTY
    );
    private static final List<TextCommand> PENDING = new ArrayList<>();
    private static boolean batching;
    private static int pendingCount;
    private static volatile int resourceGeneration;

    private final Identifier atlasLocation;
    private final Map<Integer, Glyph> glyphs = new HashMap<>();
    private final float textureWidth;
    private final float textureHeight;
    private final float lineHeight;
    private final float baseLine;
    private final float distanceRange;
    private int filteredGeneration = -1;

    public Interface2Font(Identifier atlasLocation, Identifier dataLocation) {
        this.atlasLocation = atlasLocation;

        JsonObject root = readJson(dataLocation);
        if (root.has("common")) {
            JsonObject common = root.getAsJsonObject("common");
            JsonObject distanceField = root.getAsJsonObject("distanceField");

            this.textureWidth = common.get("scaleW").getAsFloat();
            this.textureHeight = common.get("scaleH").getAsFloat();
            this.lineHeight = common.get("lineHeight").getAsFloat();
            this.baseLine = common.get("base").getAsFloat();
            this.distanceRange = distanceField.get("distanceRange").getAsFloat();

            JsonArray chars = root.getAsJsonArray("chars");
            for (int index = 0; index < chars.size(); index++) {
                JsonObject glyph = chars.get(index).getAsJsonObject();
                Glyph parsedGlyph = new Glyph(
                        glyph.get("id").getAsInt(),
                        glyph.get("x").getAsFloat(),
                        glyph.get("y").getAsFloat(),
                        glyph.get("width").getAsFloat(),
                        glyph.get("height").getAsFloat(),
                        glyph.get("xoffset").getAsFloat(),
                        glyph.get("yoffset").getAsFloat(),
                        glyph.get("width").getAsFloat(),
                        glyph.get("height").getAsFloat(),
                        glyph.get("xadvance").getAsFloat()
                );
                this.glyphs.put(parsedGlyph.code, parsedGlyph);
            }
        } else {
            JsonObject atlas = root.getAsJsonObject("atlas");
            JsonObject metrics = root.getAsJsonObject("metrics");

            this.textureWidth = atlas.get("width").getAsFloat();
            this.textureHeight = atlas.get("height").getAsFloat();
            this.lineHeight = metrics.get("lineHeight").getAsFloat();
            this.baseLine = 0.0F;
            this.distanceRange = atlas.get("distanceRange").getAsFloat();

            JsonArray glyphsArray = root.getAsJsonArray("glyphs");
            for (int index = 0; index < glyphsArray.size(); index++) {
                JsonObject glyph = glyphsArray.get(index).getAsJsonObject();
                if (!glyph.has("planeBounds") || !glyph.has("atlasBounds")) {
                    continue;
                }

                JsonObject planeBounds = glyph.getAsJsonObject("planeBounds");
                JsonObject atlasBounds = glyph.getAsJsonObject("atlasBounds");
                float atlasLeft = atlasBounds.get("left").getAsFloat();
                float atlasTop = atlasBounds.get("top").getAsFloat();
                float atlasRight = atlasBounds.get("right").getAsFloat();
                float atlasBottom = atlasBounds.get("bottom").getAsFloat();
                float planeLeft = planeBounds.get("left").getAsFloat();
                float planeTop = planeBounds.get("top").getAsFloat();
                float planeRight = planeBounds.get("right").getAsFloat();
                float planeBottom = planeBounds.get("bottom").getAsFloat();
                Glyph parsedGlyph = new Glyph(
                        glyph.get("unicode").getAsInt(),
                        atlasLeft,
                        textureHeight - atlasTop,
                        atlasRight - atlasLeft,
                        atlasTop - atlasBottom,
                        planeLeft,
                        -planeTop,
                        planeRight - planeLeft,
                        planeTop - planeBottom,
                        glyph.get("advance").getAsFloat()
                );
                this.glyphs.put(parsedGlyph.code, parsedGlyph);
            }
        }
    }

    public void draw(DrawContext context, String text, float x, float y, float size, int color) {
        draw(context, text, x, y, size, color, 0.0F);
    }

    public void draw(DrawContext context, String text, float x, float y, float size, int color, float letterSpacing) {
        draw(context, text, x, y, size, color, letterSpacing, 0.0F);
    }

    public void draw(DrawContext context, String text, float x, float y, float size, int color, float letterSpacing, float thickness) {
        if (text == null || text.isEmpty()) {
            return;
        }

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        if (batching) {
            TextCommand command;
            if (pendingCount < PENDING.size()) {
                command = PENDING.get(pendingCount);
            } else {
                command = new TextCommand();
                PENDING.add(command);
            }
            pendingCount++;
            command.set(this, matrix, text, x, y, size, color, letterSpacing, thickness);
            return;
        }

        drawImmediate(matrix, text, x, y, size, color, letterSpacing, thickness);
    }

    public static void beginBatching() {
        flushPending();
        batching = true;
    }

    public static void endBatching() {
        flushPending();
        batching = false;
    }

    public static void flushPending() {
        if (pendingCount == 0) {
            return;
        }

        int start = 0;
        while (start < pendingCount) {
            TextCommand first = PENDING.get(start);
            int end = start + 1;
            while (end < pendingCount) {
                TextCommand next = PENDING.get(end);
                if (next.renderer != first.renderer
                        || Float.floatToIntBits(next.thickness) != Float.floatToIntBits(first.thickness)) {
                    break;
                }
                end++;
            }
            first.renderer.drawBatch(start, end, first.thickness);
            start = end;
        }
        pendingCount = 0;
    }

    private void drawImmediate(Matrix4f matrix, String text, float x, float y, float size, int color, float letterSpacing, float thickness) {
        applyFiltering();
        setupShader(0xFFFFFFFF, thickness);
        RenderSystem.setShaderTexture(0, atlasLocation);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        if (!appendVertices(bufferBuilder, matrix, text, x, y, size, color, letterSpacing)) {
            RenderSystem.setShaderTexture(0, 0);
            return;
        }

        BuiltBuffer built = bufferBuilder.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }
        RenderSystem.setShaderTexture(0, 0);
    }

    private void drawBatch(int start, int end, float thickness) {
        applyFiltering();
        setupShader(0xFFFFFFFF, thickness);
        RenderSystem.setShaderTexture(0, atlasLocation);

        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        boolean hasVertices = false;
        for (int index = start; index < end; index++) {
            TextCommand command = PENDING.get(index);
            hasVertices |= appendVertices(
                    bufferBuilder,
                    command.matrix,
                    command.text,
                    command.x,
                    command.y,
                    command.size,
                    command.color,
                    command.letterSpacing
            );
        }

        if (hasVertices) {
            BuiltBuffer built = bufferBuilder.endNullable();
            if (built != null) {
                BufferRenderer.drawWithGlobalProgram(built);
            }
        }
        RenderSystem.setShaderTexture(0, 0);
    }

    private boolean appendVertices(BufferBuilder bufferBuilder, Matrix4f matrix, String text, float x, float y,
                                   float size, int color, float letterSpacing) {
        float scale = size / lineHeight;
        float cursorX = x;
        float drawY = y - baseLine * scale;
        boolean hasVertices = false;
        int c = Interface2Render.adjustColor(color);

        for (int index = 0; index < text.length(); index++) {
            int code = text.charAt(index);
            Glyph glyph = glyphs.get(code);
            if (glyph == null) {
                cursorX += missingGlyphAdvance(code) * scale + letterSpacing;
                continue;
            }

            float left = cursorX + glyph.xOffset * scale;
            float top = drawY + glyph.yOffset * scale;
            float right = left + glyph.width * scale;
            float bottom = top + glyph.height * scale;
            float minU = glyph.x / textureWidth;
            float maxU = (glyph.x + glyph.atlasWidth) / textureWidth;
            float minV = glyph.y / textureHeight;
            float maxV = (glyph.y + glyph.atlasHeight) / textureHeight;

            bufferBuilder.vertex(matrix, left, top, 0.0F).texture(minU, minV).color(c);
            bufferBuilder.vertex(matrix, left, bottom, 0.0F).texture(minU, maxV).color(c);
            bufferBuilder.vertex(matrix, right, bottom, 0.0F).texture(maxU, maxV).color(c);
            bufferBuilder.vertex(matrix, right, top, 0.0F).texture(maxU, minV).color(c);
            hasVertices = true;
            cursorX += glyph.xAdvance * scale + letterSpacing;
        }

        return hasVertices;
    }

    public float width(String text, float size) {
        if (text == null || text.isEmpty()) {
            return 0.0F;
        }

        float scale = size / lineHeight;
        float width = 0.0F;
        for (int index = 0; index < text.length(); index++) {
            int code = text.charAt(index);
            Glyph glyph = glyphs.get(code);
            if (glyph != null) {
                width += glyph.xAdvance * scale;
            } else {
                width += missingGlyphAdvance(code) * scale;
            }
        }
        return width;
    }

    public float centeredX(String text, float size, float centerX) {
        return centeredX(text, size, centerX, 0.0F);
    }

    public float centeredX(String text, float size, float centerX, float letterSpacing) {
        Bounds bounds = bounds(text, size, letterSpacing);
        if (bounds == null) {
            return centerX;
        }

        return centerX - (bounds.minX + bounds.maxX) / 2.0F;
    }

    public float visualHeight(String text, float size) {
        Bounds bounds = bounds(text, size, 0.0F);
        if (bounds == null) {
            return 0.0F;
        }

        return bounds.maxY - bounds.minY;
    }

    public float visualSize(String text, float size) {
        Bounds bounds = bounds(text, size, 0.0F);
        if (bounds == null) {
            return 0.0F;
        }

        return Math.max(bounds.maxX - bounds.minX, bounds.maxY - bounds.minY);
    }

    public float centeredBaseline(String text, float size, float centerY) {
        Bounds bounds = bounds(text, size, 0.0F);
        if (bounds == null) {
            return centerY;
        }

        return centerY - (bounds.minY + bounds.maxY) / 2.0F + baseLine * (size / lineHeight);
    }

    private Bounds bounds(String text, float size, float letterSpacing) {
        if (text == null || text.isEmpty()) {
            return null;
        }

        float scale = size / lineHeight;
        float cursorX = 0.0F;
        float minX = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        for (int index = 0; index < text.length(); index++) {
            int code = text.charAt(index);
            Glyph glyph = glyphs.get(code);
            if (glyph != null) {
                minX = Math.min(minX, cursorX + glyph.xOffset * scale);
                maxX = Math.max(maxX, cursorX + (glyph.xOffset + glyph.width) * scale);
                minY = Math.min(minY, glyph.yOffset * scale);
                maxY = Math.max(maxY, (glyph.yOffset + glyph.height) * scale);
                cursorX += glyph.xAdvance * scale + letterSpacing;
            } else {
                cursorX += missingGlyphAdvance(code) * scale + letterSpacing;
            }
        }

        if (minX == Float.MAX_VALUE) {
            return null;
        }

        return new Bounds(minX, maxX, minY, maxY);
    }

    private float missingGlyphAdvance(int code) {
        if (!Character.isWhitespace(code)) {
            return 0.0F;
        }

        Glyph space = glyphs.get(SPACE_CODE);
        if (space != null) {
            return space.xAdvance;
        }

        Glyph reference = glyphs.get((int) 'n');
        if (reference == null) {
            reference = glyphs.get((int) 'a');
        }
        if (reference == null) {
            reference = glyphs.get((int) '0');
        }

        return reference == null ? lineHeight * FALLBACK_SPACE_ADVANCE : reference.xAdvance * 0.45F;
    }

    private void setupShader(int color, float glyphThickness) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();

        ShaderProgram shader = RenderSystem.setShader(MSDF_SHADER);
        if (shader == null) {
            return;
        }

        GlUniform textureSize = shader.getUniform("TextureSize");
        GlUniform range = shader.getUniform("Range");
        GlUniform edgeStrength = shader.getUniform("EdgeStrength");
        GlUniform thickness = shader.getUniform("Thickness");
        GlUniform colorUniform = shader.getUniform("Color");

        if (textureSize != null) {
            textureSize.set(textureWidth, textureHeight);
        }
        if (range != null) {
            range.set(distanceRange);
        }
        if (edgeStrength != null) {
            edgeStrength.set(0.5F);
        }
        if (thickness != null) {
            thickness.set(glyphThickness);
        }
        if (colorUniform != null) {
            colorUniform.set(
                    ((color >> 16) & 255) / 255.0F,
                    ((color >> 8) & 255) / 255.0F,
                    (color & 255) / 255.0F,
                    ((color >> 24) & 255) / 255.0F
            );
        }
    }

    private void applyFiltering() {
        if (filteredGeneration == resourceGeneration) {
            return;
        }
        try {
            AbstractTexture texture = MinecraftClient.getInstance().getTextureManager().getTexture(atlasLocation);
            if (texture != null) {
                texture.setFilter(true, false);
            }
        } catch (Exception ignored) {
        }
        filteredGeneration = resourceGeneration;
    }

    public static void onResourceReload() {
        resourceGeneration++;
    }

    private static JsonObject readJson(Identifier location) {
        try (
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        MinecraftClient.getInstance().getResourceManager().open(location),
                        StandardCharsets.UTF_8
                ))
        ) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to read MSDF font data: " + location, exception);
        }
    }

    private record Glyph(int code, float x, float y, float atlasWidth, float atlasHeight, float xOffset, float yOffset, float width, float height, float xAdvance) {
    }

    private record Bounds(float minX, float maxX, float minY, float maxY) {
    }

    private static final class TextCommand {
        private final Matrix4f matrix = new Matrix4f();
        private Interface2Font renderer;
        private String text;
        private float x;
        private float y;
        private float size;
        private int color;
        private float letterSpacing;
        private float thickness;

        private void set(Interface2Font renderer, Matrix4f matrix, String text, float x, float y,
                        float size, int color, float letterSpacing, float thickness) {
            this.renderer = renderer;
            this.matrix.set(matrix);
            this.text = text;
            this.x = x;
            this.y = y;
            this.size = size;
            this.color = color;
            this.letterSpacing = letterSpacing;
            this.thickness = thickness;
        }
    }
}
