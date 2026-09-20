package evil.hatred.client.ui.interface2;

import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.draggable.Draggable;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Interface2ArrayList {
    private static final Interface2ArrayList INSTANCE = new Interface2ArrayList();

    private static final float BASE_WIDTH = 25.0F;
    private static final float MAX_WIDTH = 198.0F;
    private static final float FONT_SIZE = 7.7F;
    private static final float ROW_HEIGHT = 8.8F;
    private static final float ROW_GAP = 0.0F;
    private static final float HORIZONTAL_PADDING = 2.2F;
    private static final float SHADOW_SPREAD = 3.5F;
    private static final int SHADOW_COLOR = 0x800A0A0D;
    private static final int BACKGROUND_COLOR = 0xE80A0A0D;

    private final Map<Module, AnimatedModule> rows = new LinkedHashMap<>();
    private final List<AnimatedModule> orderedRows = new ArrayList<>();
    private float animatedWidth = BASE_WIDTH;
    private float animatedHeight = ROW_HEIGHT;
    private long nextModuleSyncNanos;
    private long lastFrameNanos = System.nanoTime();

    private Interface2ArrayList() {
    }

    public static Interface2ArrayList getInstance() {
        return INSTANCE;
    }

    private Interface2Font font() {
        return Interface2Fonts.text();
    }

    public void render(DrawContext context, int screenWidth, float yOffset) {
        float x = screenWidth - animatedWidth - 6.0F;
        renderInternal(context, x, yOffset, null);
    }

    public void render(DrawContext context, Draggable draggable) {
        float x = draggable != null ? draggable.getX() : (MinecraftClient.getInstance().getWindow().getScaledWidth() - animatedWidth - 6.0F);
        float y = draggable != null ? draggable.getY() : 6.0F;
        renderInternal(context, x, y, draggable);
    }

    private void renderInternal(DrawContext context, float x, float yOffset, Draggable draggable) {
        Interface2Font renderer = font();
        if (renderer == null) {
            return;
        }

        float delta = frameDelta();
        updateRows(renderer, delta);
        float targetWidth = targetWidth();
        animatedWidth = targetWidth > animatedWidth
                ? targetWidth
                : animate(animatedWidth, targetWidth, 16.0F, delta);

        float contentProgress = 0.0F;
        for (AnimatedModule row : orderedRows) {
            contentProgress += row.progress;
        }
        float contentHeight = contentProgress * (ROW_HEIGHT + ROW_GAP);
        float targetHeight = Math.max(ROW_HEIGHT, contentHeight - ROW_GAP);
        animatedHeight = animate(animatedHeight, targetHeight, 18.0F, delta);

        if (draggable != null) {
            draggable.setWidth(animatedWidth);
            draggable.setHeight(animatedHeight);
        }

        float rowY = yOffset;
        int accent = ColorProvider.getColorClient();
        if (accent == 0) {
            accent = 0xFFE97AF8;
        }

        for (AnimatedModule row : orderedRows) {
            row.drawProgress = easeOutCubic(row.progress);
            float textWidth = row.textWidth;
            float slide = (1.0F - row.drawProgress) * 7.0F;
            row.drawRight = x + animatedWidth + slide;
            row.drawWidth = Math.min(animatedWidth, textWidth + HORIZONTAL_PADDING * 2.0F);
            row.drawX = row.drawRight - row.drawWidth;
            row.drawY = rowY;
            rowY += (ROW_HEIGHT + ROW_GAP) * row.progress;
        }

        if (!orderedRows.isEmpty()) {
            try (Interface2Render.SoftShadowBatch shadows = Interface2Render.beginSoftShadowBatch(context, 0.0F, SHADOW_SPREAD)) {
                for (AnimatedModule row : orderedRows) {
                    shadows.add(row.drawX, row.drawY, row.drawWidth, ROW_HEIGHT,
                            withAlpha(SHADOW_COLOR, row.drawProgress));
                }
            }
            try (Interface2Render.RectBatch backgrounds = Interface2Render.beginRectBatch(context)) {
                for (AnimatedModule row : orderedRows) {
                    backgrounds.add(row.drawX, row.drawY, row.drawWidth, ROW_HEIGHT,
                            Interface2Render.backgroundColor(withAlpha(BACKGROUND_COLOR, row.drawProgress)));
                }
            }
        }

        for (AnimatedModule row : orderedRows) {
            float contentX = row.drawRight - HORIZONTAL_PADDING - row.textWidth;
            float centerY = row.drawY + ROW_HEIGHT * 0.5F;
            draw(renderer, context, row.module.getName(), contentX, centerY,
                    withAlpha(accent, row.drawProgress));
        }

        Interface2Font.flushPending();
    }

    private void updateRows(Interface2Font renderer, float delta) {
        boolean orderChanged = false;
        long now = System.nanoTime();
        if (now >= nextModuleSyncNanos) {
            nextModuleSyncNanos = now + 25_000_000L;
            for (AnimatedModule row : rows.values()) {
                row.target = false;
            }

            for (Module module : ModuleManager.getInstance().getModules()) {
                if (!module.isEnabled() || module.getName().equalsIgnoreCase("Interface")) {
                    continue;
                }
                AnimatedModule row = rows.get(module);
                float measuredWidth = moduleWidth(renderer, module);
                if (row == null) {
                    row = new AnimatedModule(module, measuredWidth);
                    rows.put(module, row);
                    orderedRows.add(row);
                    orderChanged = true;
                } else if (Math.abs(row.textWidth - measuredWidth) > 0.1F) {
                    row.textWidth = measuredWidth;
                    orderChanged = true;
                }
                row.target = true;
            }
        }

        Iterator<AnimatedModule> iterator = rows.values().iterator();
        while (iterator.hasNext()) {
            AnimatedModule row = iterator.next();
            row.progress = animate(row.progress, row.target ? 1.0F : 0.0F, 15.0F, delta);
            if (!row.target && row.progress <= 0.001F) {
                iterator.remove();
                orderedRows.remove(row);
                orderChanged = true;
            }
        }
        if (orderChanged) {
            orderedRows.sort(Comparator.comparingDouble((AnimatedModule m) -> m.textWidth).reversed());
        }
    }

    private float targetWidth() {
        float required = BASE_WIDTH;
        for (AnimatedModule row : orderedRows) {
            required = Math.max(required, row.textWidth + HORIZONTAL_PADDING * 2.0F);
        }
        return Math.min(MAX_WIDTH, required);
    }

    private float frameDelta() {
        long now = System.nanoTime();
        float delta = Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;
        return delta;
    }

    private static void draw(Interface2Font renderer, DrawContext context, String text, float x, float centerY, int color) {
        float baseline = renderer.centeredBaseline(text, FONT_SIZE, centerY);
        renderer.draw(context, text, x, baseline, FONT_SIZE, color, 0.0F, 0.025F);
    }

    private static float moduleWidth(Interface2Font renderer, Module module) {
        return renderer.width(module.getName(), FONT_SIZE);
    }

    private static float animate(float current, float target, float speed, float delta) {
        float result = current + (target - current) * (1.0F - (float) Math.exp(-speed * delta));
        return Math.abs(result - target) < 0.001F ? target : result;
    }

    private static float easeOutCubic(float value) {
        float inverse = 1.0F - Math.max(0.0F, Math.min(1.0F, value));
        return 1.0F - inverse * inverse * inverse;
    }

    private static int withAlpha(int color, float multiplier) {
        int sourceAlpha = color >>> 24;
        if (sourceAlpha == 0) {
            sourceAlpha = 255;
        }
        int alpha = Math.round(sourceAlpha * Math.max(0.0F, Math.min(1.0F, multiplier)));
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static final class AnimatedModule {
        private final Module module;
        private float textWidth;
        private float drawProgress;
        private float drawX;
        private float drawY;
        private float drawWidth;
        private float drawRight;
        private float progress;
        private boolean target = true;

        private AnimatedModule(Module module, float textWidth) {
            this.module = module;
            this.textWidth = textWidth;
        }
    }
}
