package evil.hatred.client.ui.deltagui;

import evil.hatred.api.utils.clickgui.render.msdf.MsdfFont;
import evil.hatred.api.utils.clickgui.render.msdf.MsdfRenderer;
import net.minecraft.client.util.math.MatrixStack;

final class DeltaFonts {
    private DeltaFonts() {
    }

    static void draw(MatrixStack matrices, MsdfFont font, String text, float x, float y, float size, int color) {
        if (font == null || !font.isUsable() || text == null || text.isEmpty()) {
            return;
        }
        float baselineY = y + (font.getMetrics().baselineHeight() * size);
        MsdfRenderer.renderText(font, text, size, color, matrices.peek().getPositionMatrix(), x + 0.75f, baselineY - (size * 0.7f), 0.0f);
    }

    static void drawCentered(MatrixStack matrices, MsdfFont font, String text, float centerX, float y, float size, int color) {
        draw(matrices, font, text, centerX - width(font, text, size) / 2.0f, y, size, color);
    }

    static float width(MsdfFont font, String text, float size) {
        if (font == null || text == null || text.isEmpty()) {
            return 0.0f;
        }
        return font.getWidth(text, size);
    }

    static float height(float size) {
        return size;
    }

    static float centeredY(MsdfFont font, String text, float size, float centerY) {
        if (font == null || !font.isUsable() || text == null || text.isEmpty()) {
            return centerY - size / 2.0f;
        }
        float top = font.getVisualTopOffset(text.substring(0, 1), size);
        float height = font.getVisualHeight(text.substring(0, 1), size);
        float inkCenter = (font.getMetrics().baselineHeight() * size - top) + height / 2.0f;
        return centerY - inkCenter;
    }
}
