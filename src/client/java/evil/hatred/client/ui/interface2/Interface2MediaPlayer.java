package evil.hatred.client.ui.interface2;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.client.media.MediaCoverManager;
import evil.hatred.client.media.MediaInfo;
import evil.hatred.client.media.MediaSessionProvider;
import evil.hatred.client.media.NativeMediaInfo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.util.Locale;

public final class Interface2MediaPlayer {
    private static final Interface2MediaPlayer INSTANCE = new Interface2MediaPlayer();
    private static final float WIDTH  = 134.0F;
    private static final float HEIGHT = 41.0F;
    private static final float PADDING = 4.0F;
    private static final float COVER   = HEIGHT - PADDING * 2.0F;

    private static final Identifier MEDIA_ICONS_TEXTURE = Identifier.of("modid", "fonts/msdf/media_player/font.png");
    private static final Identifier MEDIA_ICONS_DATA    = Identifier.of("modid", "fonts/msdf/media_player/font.json");

    private Interface2Font font;
    private Interface2Font mediaIconsFont;
    private MediaInfo shown = MediaInfo.EMPTY;

    private float prevBtnCx, playBtnCx, nextBtnCx;
    private float ctrlCy;

    private Interface2MediaPlayer() {}

    public static Interface2MediaPlayer getInstance() { return INSTANCE; }
    public float getWidth()  { return WIDTH; }
    public float getHeight() { return HEIGHT; }

    /** Handle button clicks from chat screen */
    public boolean handleClick(float mouseX, float mouseY) {
        if (mouseY < ctrlCy - 6.0F || mouseY > ctrlCy + 6.0F) return false;

        if (Math.abs(mouseX - prevBtnCx) <= 5.5F) {
            NativeMediaInfo.control("previous");
            return true;
        }
        if (Math.abs(mouseX - playBtnCx) <= 6.0F) {
            MediaInfo cur = MediaSessionProvider.INSTANCE.getCurrent();
            NativeMediaInfo.control(cur.playing() ? "pause" : "play");
            return true;
        }
        if (Math.abs(mouseX - nextBtnCx) <= 5.5F) {
            NativeMediaInfo.control("next");
            return true;
        }
        return false;
    }

    public void render(DrawContext context, float x, float y) {
        if (font == null) font = Interface2Fonts.text();
        if (font == null) return;

        MediaInfo current = MediaSessionProvider.INSTANCE.getCurrent();
        boolean preview = !current.displayable();
        if (!preview) shown = current;
        if (!preview) MediaCoverManager.request(current.coverBase64());
        else if (!(MinecraftClient.getInstance().currentScreen instanceof ChatScreen)) return;

        int accent = ColorProvider.getColorClient();
        if (accent == 0) accent = 0xFFE97AF8;
        float radius = Interface2Render.getRounding(5.5F);

        // One unified compact card background
        Interface2Render.softShadow(context, x, y, WIDTH, HEIGHT, radius, 6.5F, 0x800A0A0D);
        Interface2Render.background(context, x, y, WIDTH, HEIGHT, radius, 0xE80A0A0D);

        // Cover art
        float coverX = x + PADDING;
        float coverY = y + PADDING;
        Identifier cover = preview ? null : MediaCoverManager.textureId();
        if (cover != null) {
            Interface2Render.texturedQuad(context, cover, coverX, coverY, COVER, COVER, 0, 0, 1, 1, 0xFFFFFFFF);
        } else {
            Interface2Render.roundedRect(context, coverX, coverY, COVER, COVER, 3.5F, 0xFF151519);
            float disc = 16.0F;
            Interface2Render.roundedRect(context, coverX + (COVER - disc) / 2.0F, coverY + (COVER - disc) / 2.0F,
                    disc, disc, disc / 2.0F, accent);
            Interface2Render.roundedRect(context, coverX + COVER / 2.0F - 2.0F, coverY + COVER / 2.0F - 2.0F,
                    4.0F, 4.0F, 2.0F, 0xFF151519);
        }

        // Title & artist
        float textX = coverX + COVER + 5.0F;
        float textWidth = WIDTH - PADDING - (textX - x);
        String title  = preview ? "Media Player"    : shown.displayTitle();
        String artist = preview ? "Nothing playing" : shown.displayArtist();
        draw(context, fit(title, 7.2F, textWidth),  textX, y + 8.5F,  7.2F, 0xFFF4F4F6);
        draw(context, fit(artist, 6.0F, textWidth), textX, y + 17.5F, 6.0F, 0xFF92929C);

        // Progress bar
        float progress = preview || shown.durationSeconds() <= 0L ? 0.0F
                : Math.min(1.0F, MediaSessionProvider.INSTANCE.positionMillis(shown) / (shown.durationSeconds() * 1000.0F));
        float barY = y + 25.0F;
        float barHeight = 2.0F;
        float barRadius = barHeight * 0.5F;
        Interface2Render.roundedRect(context, textX, barY, textWidth, barHeight,
                barRadius, barRadius, barRadius, barRadius, 0xFF292930);
        if (progress > 0.0F) {
            float fillWidth = textWidth * progress;
            float fillRadius = Math.min(barRadius, fillWidth * 0.5F);
            Interface2Render.roundedRect(context, textX, barY, fillWidth, barHeight,
                    fillRadius, fillRadius, fillRadius, fillRadius, accent);
        }

        // Timestamps and controls under progress bar
        ctrlCy = y + 33.5F;
        String elapsed  = time(preview ? 0L : MediaSessionProvider.INSTANCE.positionMillis(shown) / 1000L);
        String duration = time(preview ? 0L : shown.durationSeconds());
        draw(context, elapsed, textX, ctrlCy, 5.0F, 0xFF777780);
        float durationWidth = font.width(duration, 5.0F);
        draw(context, duration, x + WIDTH - PADDING - durationWidth, ctrlCy, 5.0F, 0xFF777780);

        // Buttons positioned centered between elapsed and duration
        float midX = textX + textWidth * 0.5F;
        prevBtnCx = midX - 13.0F;
        playBtnCx = midX;
        nextBtnCx = midX + 13.0F;

        // Hover detection if inside ChatScreen
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean inChat = mc.currentScreen instanceof ChatScreen;
        float mouseX = inChat ? (float)(mc.mouse.getX() * mc.getWindow().getScaledWidth() / mc.getWindow().getWidth()) : -1;
        float mouseY = inChat ? (float)(mc.mouse.getY() * mc.getWindow().getScaledHeight() / mc.getWindow().getHeight()) : -1;

        boolean prevHover = inChat && Math.abs(mouseX - prevBtnCx) <= 5.5F && Math.abs(mouseY - ctrlCy) <= 5.5F;
        boolean playHover = inChat && Math.abs(mouseX - playBtnCx) <= 6.0F && Math.abs(mouseY - ctrlCy) <= 6.0F;
        boolean nextHover = inChat && Math.abs(mouseX - nextBtnCx) <= 5.5F && Math.abs(mouseY - ctrlCy) <= 5.5F;

        if (prevHover) Interface2Render.roundedRect(context, prevBtnCx - 5.0F, ctrlCy - 5.0F, 10.0F, 10.0F, 2.5F, 0x22FFFFFF);
        if (playHover) Interface2Render.roundedRect(context, playBtnCx - 5.5F, ctrlCy - 5.5F, 11.0F, 11.0F, 3.0F, 0x25FFFFFF);
        if (nextHover) Interface2Render.roundedRect(context, nextBtnCx - 5.0F, ctrlCy - 5.0F, 10.0F, 10.0F, 2.5F, 0x22FFFFFF);

        boolean playing = !preview && shown.playing();
        int normalIconColor = 0xCCFFFFFF;
        int hoverIconColor  = 0xFFFFFFFF;
        int playIconColor   = playHover ? hoverIconColor : normalIconColor;

        // Draw control buttons via MSDF font generated directly from SVGs
        if (mediaIconsFont == null) {
            try {
                mediaIconsFont = new Interface2Font(MEDIA_ICONS_TEXTURE, MEDIA_ICONS_DATA);
            } catch (Exception ignored) {}
        }

        if (mediaIconsFont != null) {
            float iconSize = 6.5F;
            float commonBaseline = mediaIconsFont.centeredBaseline("s", iconSize, ctrlCy);

            // Previous: "s"
            float prevX = mediaIconsFont.centeredX("s", iconSize, prevBtnCx);
            mediaIconsFont.draw(context, "s", prevX, commonBaseline, iconSize, prevHover ? hoverIconColor : normalIconColor);

            // Pause: "o" / Resume (Play): "p"
            String playChar = playing ? "o" : "p";
            float playX = mediaIconsFont.centeredX(playChar, iconSize, playBtnCx);
            mediaIconsFont.draw(context, playChar, playX, commonBaseline, iconSize, playIconColor);

            // Next: "n"
            float nextX = mediaIconsFont.centeredX("n", iconSize, nextBtnCx);
            mediaIconsFont.draw(context, "n", nextX, commonBaseline, iconSize, nextHover ? hoverIconColor : normalIconColor);
        } else {
            drawPrevIcon(context, prevBtnCx, ctrlCy, 4.5F, prevHover ? hoverIconColor : normalIconColor);
            if (playing) {
                drawPauseIcon(context, playBtnCx, ctrlCy, 5.0F, playIconColor);
            } else {
                drawPlayIcon(context, playBtnCx, ctrlCy, 5.0F, playIconColor);
            }
            drawNextIcon(context, nextBtnCx, ctrlCy, 4.5F, nextHover ? hoverIconColor : normalIconColor);
        }

        Interface2Font.flushPending();
    }

    // ── Sharp Icon Geometry (No blur, no circle) ────────────────────────────

    /**
     * Pause: Two vertical bars with rounded caps (no outer circle).
     */
    private void drawPauseIcon(DrawContext ctx, float cx, float cy, float size, int color) {
        float barW   = 1.4F;
        float barH   = size;
        float gap    = 1.5F;
        float totalW = barW * 2.0F + gap;
        float lx     = cx - totalW * 0.5F;
        float ty     = cy - barH * 0.5F;
        float rad    = 0.5F;
        Interface2Render.roundedRect(ctx, lx,              ty, barW, barH, rad, color);
        Interface2Render.roundedRect(ctx, lx + barW + gap, ty, barW, barH, rad, color);
    }

    /**
     * Play: Clean right-pointing filled triangle (no outer circle).
     */
    private void drawPlayIcon(DrawContext ctx, float cx, float cy, float size, int color) {
        float h  = size;
        float w  = size * 0.9F;
        float lx = cx - w * 0.42F;
        float rx = cx + w * 0.58F;
        float ty = cy - h * 0.5F;
        float by = cy + h * 0.5F;
        drawTriangle(ctx, lx, ty, lx, by, rx, cy, color);
    }

    /**
     * Previous: Vertical bar on the left + triangle pointing to the left.
     */
    private void drawPrevIcon(DrawContext ctx, float cx, float cy, float size, int color) {
        float h      = size;
        float triW   = size * 0.72F;
        float barW   = 1.0F;
        float gap    = 1.0F;
        float totalW = barW + gap + triW;
        float startX = cx - totalW * 0.5F;

        // Vertical bar on left
        Interface2Render.roundedRect(ctx, startX, cy - h * 0.5F, barW, h, 0.4F, color);

        // Triangle pointing left (tip on left, base on right)
        float tipX   = startX + barW + gap;
        float baseX  = tipX + triW;
        float ty     = cy - h * 0.5F;
        float by     = cy + h * 0.5F;
        drawTriangle(ctx, baseX, ty, baseX, by, tipX, cy, color);
    }

    /**
     * Next: Triangle pointing to the right + vertical bar on the right.
     */
    private void drawNextIcon(DrawContext ctx, float cx, float cy, float size, int color) {
        float h      = size;
        float triW   = size * 0.72F;
        float barW   = 1.0F;
        float gap    = 1.0F;
        float totalW = triW + gap + barW;
        float startX = cx - totalW * 0.5F;

        // Triangle pointing right (base on left, tip on right)
        float baseX = startX;
        float tipX  = startX + triW;
        float ty    = cy - h * 0.5F;
        float by    = cy + h * 0.5F;
        drawTriangle(ctx, baseX, ty, baseX, by, tipX, cy, color);

        // Vertical bar on right
        float barX = tipX + gap;
        Interface2Render.roundedRect(ctx, barX, cy - h * 0.5F, barW, h, 0.4F, color);
    }

    /** Draws a filled triangle using POSITION_COLOR global program */
    private static void drawTriangle(DrawContext ctx, float x0, float y0, float x1, float y1, float x2, float y2, int color) {
        Interface2Font.flushPending();
        int r = (color >>> 16) & 0xFF;
        int g = (color >>>  8) & 0xFF;
        int b = (color       ) & 0xFF;
        int a = (color >>> 24) & 0xFF;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Matrix4f mat = ctx.getMatrices().peek().getPositionMatrix();
        BufferBuilder bb = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        bb.vertex(mat, x0, y0, 0.0F).color(r, g, b, a);
        bb.vertex(mat, x1, y1, 0.0F).color(r, g, b, a);
        bb.vertex(mat, x2, y2, 0.0F).color(r, g, b, a);
        BuiltBuffer built = bb.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);
        RenderSystem.disableBlend();
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private void draw(DrawContext context, String text, float x, float centerY, float size, int color) {
        font.draw(context, text, x, font.centeredBaseline(text, size, centerY), size, color);
    }

    private String fit(String value, float size, float maxWidth) {
        String text = value == null ? "" : value.strip();
        if (font.width(text, size) <= maxWidth) return text;
        for (int i = text.length() - 1; i > 0; i--) {
            String candidate = text.substring(0, i).stripTrailing() + "...";
            if (font.width(candidate, size) <= maxWidth) return candidate;
        }
        return "...";
    }

    private static String time(long seconds) {
        seconds = Math.max(0L, seconds);
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
    }
}
