package evil.hatred.client.ui.interface2;

import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class Interface2PotionList {
    private static final Interface2PotionList INSTANCE = new Interface2PotionList();

    private static final float HUD_SCALE = 1.05F;
    private static final float BASE_WIDTH = 52.8F * HUD_SCALE;
    private static final float MAX_WIDTH = 216.0F * HUD_SCALE;
    private static final float FONT_SIZE = 8.05F * HUD_SCALE;
    private static final float DURATION_FONT_SIZE = FONT_SIZE * 0.80F;
    private static final float HEADER_HEIGHT = 10.6F * HUD_SCALE;
    private static final float ROW_HEIGHT = 8.65F * HUD_SCALE;
    private static final float HEADER_FONT_SIZE = FONT_SIZE * 1.56F * 0.85F * 0.85F * 0.85F * 1.05F;
    private static final float ROW_START = HEADER_HEIGHT + 0.5F * HUD_SCALE;
    private static final float BOTTOM_PADDING = 1.2F * HUD_SCALE;
    private static final float PADDING = 2.88F * HUD_SCALE;
    private static final float NAME_GAP = 1.44F * HUD_SCALE;
    private static final float TIME_GAP = 2.40F * HUD_SCALE;
    private static final float HEADER_ICON_GAP = 25.0F * HUD_SCALE;
    private static final float CORNER_RADIUS = 6.6F * HUD_SCALE;
    private static final float SHADOW_SPREAD = 7.2F * HUD_SCALE;
    private static final int SHADOW_COLOR = 0x800A0A0D;
    private static final float ICON_SIZE = FONT_SIZE * 0.85F;
    private static final int EXPIRING_TICKS = 100;

    private static final Identifier FONT_TEXTURE = Identifier.of("modid", "fonts/msdf/inter/font.png");
    private static final Identifier FONT_DATA = Identifier.of("modid", "fonts/msdf/inter/font.json");

    private static final Identifier ICON_FONT_TEXTURE = Identifier.of("modid", "fonts/msdf/custom_potion/font.png");
    private static final Identifier ICON_FONT_DATA = Identifier.of("modid", "fonts/msdf/custom_potion/font.json");

    private Interface2Font font;
    private Interface2Font iconFont;

    private final Map<String, AnimatedEffect> rows = new LinkedHashMap<>();
    private final List<StatusEffectInstance> activeEffects = new ArrayList<>();
    private float animatedWidth = BASE_WIDTH;
    private float animatedHeight = HEADER_HEIGHT;
    private long lastSyncTick = Long.MAX_VALUE;
    private long lastFrameNanos = System.nanoTime();

    private Interface2PotionList() {
    }

    public static Interface2PotionList getInstance() {
        return INSTANCE;
    }

    public float getWidth() {
        return animatedWidth;
    }

    public float getHeight() {
        return animatedHeight;
    }

    private void ensureFonts() {
        if (MinecraftClient.getInstance().getResourceManager() == null) return;
        font = Interface2Fonts.text();
        if (iconFont == null) {
            try { iconFont = new Interface2Font(ICON_FONT_TEXTURE, ICON_FONT_DATA); } catch (Exception ignored) {}
        }
    }

    public void render(DrawContext context, float x, float y) {
        ensureFonts();
        if (font == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        float delta = frameDelta();
        updateRows(mc, delta);
        float targetWidth = targetWidth(font);
        animatedWidth = targetWidth > animatedWidth
                ? targetWidth
                : animate(animatedWidth, targetWidth, 16.0F, delta);

        float contentProgress = 0.0F;
        for (AnimatedEffect row : rows.values()) {
            contentProgress += row.progress;
        }
        float contentHeight = contentProgress * ROW_HEIGHT;
        float targetHeight = rows.isEmpty()
                ? HEADER_HEIGHT
                : Math.max(HEADER_HEIGHT, ROW_START + contentHeight + BOTTOM_PADDING);
        animatedHeight = animate(animatedHeight, targetHeight, 18.0F, delta);

        int accent = ColorProvider.getColorClient();
        if (accent == 0) {
            accent = 0xFFE97AF8;
        }

        float radius = Interface2Render.getRounding(CORNER_RADIUS);
        Interface2Render.softShadow(context, x, y, animatedWidth, animatedHeight, radius, SHADOW_SPREAD, SHADOW_COLOR);
        Interface2Render.background(context, x, y, animatedWidth, animatedHeight, radius, 0xE80A0A0D);

        // Render Effects title on the left, then potion icon pinned to the right
        float titleBaseline = font.centeredBaseline("Effects", HEADER_FONT_SIZE, y + HEADER_HEIGHT * 0.5F);
        font.draw(context, "Effects", x + PADDING, titleBaseline, HEADER_FONT_SIZE, 0xFFFFFFFF, 0.0F, 0.05F);

        float headerIconSize = HEADER_FONT_SIZE * 1.10F * 0.85F;
        float headerIconWidth = iconFont != null ? iconFont.width("p", headerIconSize) : headerIconSize;
        float headerIconX = x + animatedWidth - PADDING - headerIconWidth;
        if (iconFont != null) {
            float iconBaseline = iconFont.centeredBaseline("p", headerIconSize, y + HEADER_HEIGHT * 0.5F);
            iconFont.draw(context, "p", headerIconX, iconBaseline, headerIconSize, accent, 0.0F, 0.05F);
        }

        context.enableScissor(Math.round(x), Math.round(y), Math.round(x + animatedWidth), Math.round(y + animatedHeight));
        float rowY = y + ROW_START;
        for (AnimatedEffect row : rows.values()) {
            float progress = easeOutCubic(row.progress);
            StatusEffectInstance effect = row.effect;
            boolean expiring = !effect.isInfinite() && effect.getDuration() <= EXPIRING_TICKS;
            if (expiring) {
                float pulse = 0.5F + 0.5F * (float) Math.sin(System.nanoTime() / 180_000_000.0D);
                int alpha = Math.round((35.0F + 30.0F * pulse) * progress);
                Interface2Render.roundedRect(context, x + 3.0F * HUD_SCALE, rowY + 1.0F * HUD_SCALE, animatedWidth - 6.0F * HUD_SCALE, ROW_HEIGHT - 2.0F * HUD_SCALE, 1.0F * HUD_SCALE, alpha << 24 | accent & 0x00FFFFFF);
            }

            float centerY = rowY + ROW_HEIGHT * 0.5F;
            Sprite sprite = mc.getStatusEffectSpriteManager().getSprite(effect.getEffectType());
            float scale = 0.70F + 0.30F * progress;
            float effectiveSize = ICON_SIZE * scale;
            float iconX = x + PADDING + (ICON_SIZE - effectiveSize) * 0.5F;
            float iconY = centerY - effectiveSize * 0.5F;
            Interface2Render.sprite(context, sprite, iconX, iconY, effectiveSize, effectiveSize, withAlpha(0xFFFFFFFF, progress));

            String duration = duration(effect);
            float durationWidth = font.width(duration, DURATION_FONT_SIZE);
            String name = effectName(effect);
            draw(font, context, name, x + PADDING + ICON_SIZE + NAME_GAP, centerY, withAlpha(0xFFD4D4D9, progress));
            int durationColor = expiring ? 0xFF000000 | accent & 0x00FFFFFF : 0xFF92929C;
            draw(font, context, duration, x + animatedWidth - PADDING - durationWidth, centerY, DURATION_FONT_SIZE, withAlpha(durationColor, progress));
            rowY += ROW_HEIGHT * row.progress;
        }
        Interface2Font.flushPending();
        context.disableScissor();
    }

    private void updateRows(MinecraftClient mc, float delta) {
        long syncTick = mc.player == null ? Long.MIN_VALUE : mc.player.age;
        if (syncTick != lastSyncTick) {
            lastSyncTick = syncTick;
            syncRows(mc);
        }

        Iterator<Map.Entry<String, AnimatedEffect>> iterator = rows.entrySet().iterator();
        while (iterator.hasNext()) {
            AnimatedEffect row = iterator.next().getValue();
            row.progress = animate(row.progress, row.target ? 1.0F : 0.0F, 15.0F, delta);
            if (!row.target && row.progress <= 0.001F) {
                iterator.remove();
            }
        }
    }

    private void syncRows(MinecraftClient mc) {
        activeEffects.clear();
        if (mc.player != null) {
            for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
                if (effect != null && effect.shouldShowIcon()) {
                    activeEffects.add(effect);
                }
            }
        }
        activeEffects.sort(Comparator.comparing(StatusEffectInstance::getTranslationKey));
        for (AnimatedEffect row : rows.values()) {
            row.target = false;
        }
        for (StatusEffectInstance effect : activeEffects) {
            String key = effect.getTranslationKey();
            AnimatedEffect row = rows.computeIfAbsent(key, ignored -> new AnimatedEffect(effect));
            row.effect = effect;
            row.target = true;
        }
    }

    private float frameDelta() {
        long now = System.nanoTime();
        float delta = Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;
        return delta;
    }

    private float targetWidth(Interface2Font renderer) {
        float headerIconSize = HEADER_FONT_SIZE * 1.10F * 0.85F;
        float iconWidth = iconFont != null ? iconFont.width("p", headerIconSize) : headerIconSize;
        float titleWidth = renderer.width("Effects", HEADER_FONT_SIZE);
        float headerWidth = PADDING + titleWidth + HEADER_ICON_GAP + iconWidth + PADDING;
        float required = headerWidth;
        for (AnimatedEffect row : rows.values()) {
            String name = effectName(row.effect);
            float rowWidth = PADDING * 2.0F
                    + ICON_SIZE
                    + NAME_GAP
                    + renderer.width(name, FONT_SIZE)
                    + TIME_GAP
                    + durationColumnWidth(renderer, row.effect);
            required = Math.max(required, rowWidth);
        }
        return Math.min(MAX_WIDTH, required);
    }

    private float durationColumnWidth(Interface2Font renderer, StatusEffectInstance effect) {
        return renderer.width(duration(effect), DURATION_FONT_SIZE);
    }

    private static String effectName(StatusEffectInstance effect) {
        String name = Text.translatable(effect.getTranslationKey()).getString();
        return effect.getAmplifier() <= 0 ? name : name + " " + roman(effect.getAmplifier() + 1);
    }

    private static String roman(int value) {
        return switch (value) {
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> Integer.toString(value);
        };
    }

    private static String duration(StatusEffectInstance effect) {
        if (effect.isInfinite()) {
            return "INF";
        }
        int seconds = Math.max(0, (effect.getDuration() + 19) / 20);
        int hours = seconds / 3600;
        int minutes = seconds % 3600 / 60;
        int remainingSeconds = seconds % 60;
        return hours > 0
                ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, remainingSeconds)
                : String.format(Locale.ROOT, "%02d:%02d", minutes, remainingSeconds);
    }

    private static void draw(Interface2Font renderer, DrawContext context, String text, float x, float centerY, int color) {
        float baseline = renderer.centeredBaseline(text, FONT_SIZE, centerY);
        renderer.draw(context, text, x, baseline, FONT_SIZE, color);
    }

    private static void draw(Interface2Font renderer, DrawContext context, String text, float x, float centerY, float size, int color) {
        float baseline = renderer.centeredBaseline(text, size, centerY);
        renderer.draw(context, text, x, baseline, size, color);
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
        int alpha = Math.round((color >>> 24) * Math.max(0.0F, Math.min(1.0F, multiplier)));
        return alpha << 24 | color & 0x00FFFFFF;
    }

    private static final class AnimatedEffect {
        private StatusEffectInstance effect;
        private float progress;
        private boolean target = true;

        private AnimatedEffect(StatusEffectInstance effect) {
            this.effect = effect;
        }
    }
}
