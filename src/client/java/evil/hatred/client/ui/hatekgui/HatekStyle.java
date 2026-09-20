package evil.hatred.client.ui.hatekgui;

import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.api.utils.clickgui.render.builders.Builder;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadColorState;
import evil.hatred.api.utils.clickgui.render.builders.states.QuadRadiusState;
import evil.hatred.api.utils.clickgui.render.builders.states.SizeState;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

final class HatekStyle {
    static final float PANEL_W = 924.0F;
    static final float PANEL_H = 624.0F;
    static final float PANEL_R = 25.0F;

    static final float SIDEBAR_X = 15.0F;
    static final float SIDEBAR_W = 52.0F;
    static final float SIDEBAR_H = 221.0F;
    static final float SIDEBAR_R = 15.0F;
    static final float SIDEBAR_STEP = 40.5F;

    static final float CONTENT_X = 78.0F;
    static final float CONTENT_TOP = 15.0F;
    static final float CONTENT_W = 834.0F;
    static final float CONTENT_H = 594.0F;
    static final int COLUMNS = 3;
    static final float CARD_W = 272.0F;
    static final float COLUMN_PITCH = 281.0F;
    static final float CARD_GAP = 9.0F;
    static final float CARD_R = 15.0F;

    static final float HEADER_H = 49.0F;
    static final float COLLAPSED_H = 45.0F;
    static final float TITLE_X = 33.0F;
    static final float TITLE_BASELINE = 27.0F;
    static final float DESC_X = 13.0F;
    static final float DESC_BASELINE = 43.0F;
    static final float DESC_LINE = 13.0F;
    static final float DESC_MAX_W = 216.0F;
    static final float ROW_X = 11.0F;
    static final float ROW_W = 250.0F;
    static final float CARD_BOTTOM_PAD = 16.0F;

    static final float DRAWER_W = 285.0F;
    static final float DRAWER_ROW_W = 263.0F;
    static final float DRAWER_H = 500.0F;
    static final float DRAWER_FILLET_R = 18.0F;
    static final float DRAWER_CORNER_R = 18.0F;
    static final float DRAWER_PAD = 14.0F;

    static final float NAV_X = SIDEBAR_X;
    static final float NAV_Y = 517.0F;
    static final float NAV_W = SIDEBAR_W;
    static final float NAV_H = 92.0F;
    static final float NAV_R = 15.0F;
    static final float NAV_FIRST = 26.0F;
    static final float NAV_STEP = 40.0F;

    static final int PANEL = 0xFF0A0A0D;
    static final int PANEL_RAISED = 0xFF121217;
    static final int SIDEBAR_BG = 0xFF0E0E13;
    static final int CARD_BG = 0xFF101015;
    static final int CARD_BG_HOVER = 0xFF15151C;
    static final int ROW_BG = 0xFF13131A;
    static final int TRACK_BG = 0xFF1C1C24;

    static final int WHITE = 0xFFFFFFFF;
    static final int WHITE_45 = 0xFF92929C;
    static final int WHITE_25 = 0xFF7A7A82;
    static final int WHITE_08 = 0x14FFFFFF;
    static final int WHITE_04 = 0x0AFFFFFF;
    static final int WHITE_02 = 0x06FFFFFF;
    static final int DANGER = 0xFFFF6164;
    static final int DEFAULT_ACCENT = 0xFFE97AF8;

    static int getClientAccent() {
        int color = evil.hatred.api.utils.clickgui.render.providers.ColorProvider.getColorClient();
        if (color == 0) {
            color = evil.hatred.api.utils.clickgui.render.providers.ColorProvider.getThemeColor();
        }
        return color != 0 ? color : DEFAULT_ACCENT;
    }

    static void drawInvertedFilletTopRight(MatrixStack matrices, float x, float y, float r, int color, float alpha) {
        if (r <= 0.0F) return;
        Matrix4f mat = matrices.peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        int c = withAlpha(color, alpha);
        buffer.vertex(mat, x, y, 0.0F).color(c);
        float cx = x + r;
        float cy = y - r;
        int segments = 16;
        for (int i = 0; i <= segments; i++) {
            double angle = Math.PI - (Math.PI * 0.5) * (i / (double) segments);
            float px = (float) (cx + r * Math.cos(angle));
            float py = (float) (cy + r * Math.sin(angle));
            buffer.vertex(mat, px, py, 0.0F).color(c);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }

    static void drawInvertedFilletBottomRight(MatrixStack matrices, float x, float y, float r, int color, float alpha) {
        if (r <= 0.0F) return;
        Matrix4f mat = matrices.peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        int c = withAlpha(color, alpha);
        buffer.vertex(mat, x, y, 0.0F).color(c);
        float cx = x + r;
        float cy = y + r;
        int segments = 16;
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 1.5) - (Math.PI * 0.5) * (i / (double) segments);
            float px = (float) (cx + r * Math.cos(angle));
            float py = (float) (cy + r * Math.sin(angle));
            buffer.vertex(mat, px, py, 0.0F).color(c);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }

    static void drawAttachedTabRightBody(MatrixStack matrices, float x, float y, float width, float height,
                                         float cornerRadius, float filletRadius, int bgColor, float alpha) {
        Builder.rectangle()
                .size(new SizeState(width, height))
                .radius(new QuadRadiusState(0.0F, cornerRadius, cornerRadius, 0.0F))
                .color(new QuadColorState(withAlpha(bgColor, alpha)))
                .smoothness(1.0F)
                .build()
                .render(matrices.peek().getPositionMatrix(), x, y, 0.0F);

        if (filletRadius > 0.0F) {
            drawInvertedFilletTopRight(matrices, x, y, filletRadius, bgColor, alpha);
            drawInvertedFilletBottomRight(matrices, x, y + height, filletRadius, bgColor, alpha);
        }
    }

    static void drawAttachedTabRightOutline(MatrixStack matrices, float x, float y, float width, float height,
                                            float cornerRadius, float filletRadius, float thickness, int color, float alpha) {
        if (alpha <= 0.005F) return;
        Matrix4f mat = matrices.peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int c = withAlpha(color, alpha);
        int segs = 16;

        // 1. Top reverse fillet arc: from (x, y - filletRadius) to (x + filletRadius, y)
        float cxT = x + filletRadius;
        float cyT = y - filletRadius;
        float prevX = x;
        float prevY = y - filletRadius;
        for (int i = 1; i <= segs; i++) {
            double angle = Math.PI - (Math.PI * 0.5) * (i / (double) segs);
            float nextX = cxT + (float) (filletRadius * Math.cos(angle));
            float nextY = cyT + (float) (filletRadius * Math.sin(angle));
            addSegmentQuad(builder, mat, prevX, prevY, nextX, nextY, thickness, c);
            prevX = nextX;
            prevY = nextY;
        }

        // 2. Top horizontal line: from (x + filletRadius, y) to (x + width - cornerRadius, y)
        addSegmentQuad(builder, mat, x + filletRadius, y, x + width - cornerRadius, y, thickness, c);

        // 3. Top-right convex corner: center (x + width - cornerRadius, y + cornerRadius)
        float cxTR = x + width - cornerRadius;
        float cyTR = y + cornerRadius;
        prevX = x + width - cornerRadius;
        prevY = y;
        for (int i = 1; i <= segs; i++) {
            double angle = (Math.PI * 1.5) + (Math.PI * 0.5) * (i / (double) segs);
            float nextX = cxTR + (float) (cornerRadius * Math.cos(angle));
            float nextY = cyTR + (float) (cornerRadius * Math.sin(angle));
            addSegmentQuad(builder, mat, prevX, prevY, nextX, nextY, thickness, c);
            prevX = nextX;
            prevY = nextY;
        }

        // 4. Right vertical line: from (x + width, y + cornerRadius) to (x + width, y + height - cornerRadius)
        addSegmentQuad(builder, mat, x + width, y + cornerRadius, x + width, y + height - cornerRadius, thickness, c);

        // 5. Bottom-right convex corner: center (x + width - cornerRadius, y + height - cornerRadius)
        float cxBR = x + width - cornerRadius;
        float cyBR = y + height - cornerRadius;
        prevX = x + width;
        prevY = y + height - cornerRadius;
        for (int i = 1; i <= segs; i++) {
            double angle = (Math.PI * 0.0) + (Math.PI * 0.5) * (i / (double) segs);
            float nextX = cxBR + (float) (cornerRadius * Math.cos(angle));
            float nextY = cyBR + (float) (cornerRadius * Math.sin(angle));
            addSegmentQuad(builder, mat, prevX, prevY, nextX, nextY, thickness, c);
            prevX = nextX;
            prevY = nextY;
        }

        // 6. Bottom horizontal line: from (x + width - cornerRadius, y + height) to (x + filletRadius, y + height)
        addSegmentQuad(builder, mat, x + width - cornerRadius, y + height, x + filletRadius, y + height, thickness, c);

        // 7. Bottom reverse fillet arc: from (x + filletRadius, y + height) to (x, y + height + filletRadius)
        float cxB = x + filletRadius;
        float cyB = y + height + filletRadius;
        prevX = x + filletRadius;
        prevY = y + height;
        for (int i = 1; i <= segs; i++) {
            double angle = (Math.PI * 1.5) - (Math.PI * 0.5) * (i / (double) segs);
            float nextX = cxB + (float) (filletRadius * Math.cos(angle));
            float nextY = cyB + (float) (filletRadius * Math.sin(angle));
            addSegmentQuad(builder, mat, prevX, prevY, nextX, nextY, thickness, c);
            prevX = nextX;
            prevY = nextY;
        }

        BufferRenderer.drawWithGlobalProgram(builder.end());
        RenderSystem.disableBlend();
    }

    private static void addSegmentQuad(BufferBuilder builder, Matrix4f matrix, float x1, float y1, float x2, float y2, float thickness, int color) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 0.0001F) return;
        float nx = (-dy / len) * (thickness * 0.5F);
        float ny = (dx / len) * (thickness * 0.5F);

        builder.vertex(matrix, x1 + nx, y1 + ny, 0.0F).color(color);
        builder.vertex(matrix, x1 - nx, y1 - ny, 0.0F).color(color);
        builder.vertex(matrix, x2 - nx, y2 - ny, 0.0F).color(color);
        builder.vertex(matrix, x2 + nx, y2 + ny, 0.0F).color(color);
    }

    private HatekStyle() {
    }

    static int withAlpha(int color, float alpha) {
        int source = (color >>> 24) & 255;
        int result = Math.round(source * clamp(alpha, 0.0F, 1.0F));
        return (result << 24) | (color & 0x00FFFFFF);
    }

    static int lerp(int from, int to, float progress) {
        progress = clamp(progress, 0.0F, 1.0F);
        int a = Math.round(((from >>> 24) & 255) + (((to >>> 24) & 255) - ((from >>> 24) & 255)) * progress);
        int r = Math.round(((from >>> 16) & 255) + (((to >>> 16) & 255) - ((from >>> 16) & 255)) * progress);
        int g = Math.round(((from >>> 8) & 255) + (((to >>> 8) & 255) - ((from >>> 8) & 255)) * progress);
        int b = Math.round((from & 255) + ((to & 255) - (from & 255)) * progress);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    static boolean hovered(double mouseX, double mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseY >= y && mouseX <= x + width && mouseY <= y + height;
    }

    static final class Anim {
        private float value;
        private float target;
        private final float speed;

        Anim(float value, float speed) {
            this.value = value;
            this.target = value;
            this.speed = speed;
        }

        void to(boolean state) {
            this.target = state ? 1.0F : 0.0F;
        }

        void to(float target) {
            this.target = target;
        }

        void snap(float value) {
            this.value = value;
            this.target = value;
        }

        float update(float delta) {
            value += (target - value) * (1.0F - (float) Math.exp(-speed * delta));
            if (Math.abs(target - value) < 0.001F) {
                value = target;
            }
            return value;
        }

        float get() {
            return value;
        }
    }
}
