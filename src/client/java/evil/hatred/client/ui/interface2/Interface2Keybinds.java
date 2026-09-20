package evil.hatred.client.ui.interface2;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class Interface2Keybinds {
    private static final Interface2Keybinds INSTANCE = new Interface2Keybinds();

    private static final float HUD_SCALE = 1.05F;
    private static final float CONTENT_SCALE = 1.32F * HUD_SCALE;
    private static final float BASE_WIDTH = 42.0F * HUD_SCALE;
    private static final float MAX_WIDTH = 176.0F * HUD_SCALE;
    private static final float FONT_SIZE = 6.3F * CONTENT_SCALE;
    private static final float BIND_FONT_SIZE = FONT_SIZE * 0.90F;
    private static final float TITLE_FONT_SIZE = FONT_SIZE * 1.3F * 0.85F * 0.85F * 1.05F;
    private static final float HEADER_HEIGHT = 10.6F * HUD_SCALE;
    private static final float ORIGINAL_ROW_HEIGHT = 12.0F * CONTENT_SCALE;
    private static final float ROW_HEIGHT = FONT_SIZE + (ORIGINAL_ROW_HEIGHT - FONT_SIZE) * 0.252F;
    private static final float ROW_START = HEADER_HEIGHT + 0.5F * HUD_SCALE;
    private static final float BOTTOM_PADDING = 1.2F * 0.65F * 0.75F * HUD_SCALE;
    private static final float BIND_GAP = 3.1F * HUD_SCALE;
    private static final float CATEGORY_ICON_SIZE = 8.03F * HUD_SCALE;
    private static final float CATEGORY_ICON_GAP = 2.15F * HUD_SCALE;
    private static final float HEADER_ICON_GAP = 1.2F * HUD_SCALE;
    private static final float CORNER_RADIUS = 5.5F * HUD_SCALE;
    private static final float SHADOW_SPREAD = 6.6F * HUD_SCALE;
    private static final int SHADOW_COLOR = 0x800A0A0D;
    private static final float PADDING = 2.4F * HUD_SCALE;

    private static final Identifier FONT_TEXTURE = Identifier.of("modid", "fonts/msdf/inter/font.png");
    private static final Identifier FONT_DATA = Identifier.of("modid", "fonts/msdf/inter/font.json");

    private static final String SWORDS_ICON = "\uE000";
    private static final String WIND_ICON = "\uE001";
    private static final String RENDER_ICON = "c";
    private static final String PLAYER_ICON = "d";
    private static final String OTHER_ICON = "e";

    private static final Identifier CUSTOM_KEYBOARD_TEXTURE = Identifier.of("modid", "fonts/msdf/custom_keyboard/font.png");
    private static final Identifier CUSTOM_KEYBOARD_DATA = Identifier.of("modid", "fonts/msdf/custom_keyboard/font.json");

    private static final Identifier ICONS_TEXTURE = Identifier.of("modid", "fonts/msdf/icons/font.png");
    private static final Identifier ICONS_DATA = Identifier.of("modid", "fonts/msdf/icons/font.json");

    private static final Identifier CATEGORY_ICONS_TEXTURE = Identifier.of("modid", "fonts/msdf/hatred/category_icons/font.png");
    private static final Identifier CATEGORY_ICONS_DATA = Identifier.of("modid", "fonts/msdf/hatred/category_icons/font.json");

    private static final Identifier MINCED_ICONS_TEXTURE = Identifier.of("modid", "fonts/msdf/hatred/iconsminced/font.png");
    private static final Identifier MINCED_ICONS_DATA = Identifier.of("modid", "fonts/msdf/hatred/iconsminced/font.json");

    private Interface2Font font;
    private Interface2Font keyboardIconFont;
    private Interface2Font sidebarIconFont;
    private Interface2Font hatredCategoryIconFont;
    private Interface2Font hatredMincedIconFont;

    private final Map<Module, AnimatedBind> rows = new LinkedHashMap<>();
    private float animatedWidth = BASE_WIDTH;
    private float animatedHeight = HEADER_HEIGHT;
    private long nextModuleSyncNanos;
    private long lastFrameNanos = System.nanoTime();

    private Interface2Keybinds() {
    }

    public static Interface2Keybinds getInstance() {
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
        if (keyboardIconFont == null) {
            try { keyboardIconFont = new Interface2Font(CUSTOM_KEYBOARD_TEXTURE, CUSTOM_KEYBOARD_DATA); } catch (Exception ignored) {}
        }
        if (sidebarIconFont == null) {
            try { sidebarIconFont = new Interface2Font(ICONS_TEXTURE, ICONS_DATA); } catch (Exception ignored) {}
        }
        if (hatredCategoryIconFont == null) {
            try { hatredCategoryIconFont = new Interface2Font(CATEGORY_ICONS_TEXTURE, CATEGORY_ICONS_DATA); } catch (Exception ignored) {}
        }
        if (hatredMincedIconFont == null) {
            try { hatredMincedIconFont = new Interface2Font(MINCED_ICONS_TEXTURE, MINCED_ICONS_DATA); } catch (Exception ignored) {}
        }
    }

    public void render(DrawContext context, float x, float y) {
        ensureFonts();
        if (font == null) return;

        float delta = frameDelta();
        updateRows(font, delta);
        float targetWidth = targetWidth(font);
        animatedWidth = targetWidth > animatedWidth
                ? targetWidth
                : animate(animatedWidth, targetWidth, 16.0F, delta);

        float contentProgress = 0.0F;
        for (AnimatedBind row : rows.values()) {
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

        // Render custom vector keyboard icon in header
        float headerIconSize = TITLE_FONT_SIZE * 1.45F;
        if (keyboardIconFont != null) {
            float iconBaseline = keyboardIconFont.centeredBaseline("k", headerIconSize, y + HEADER_HEIGHT * 0.5F);
            keyboardIconFont.draw(context, "k", x + PADDING, iconBaseline, headerIconSize, accent, 0.0F, 0.05F);
        }
        float iconWidth = keyboardIconFont != null ? keyboardIconFont.width("k", headerIconSize) : headerIconSize;
        float titleX = x + PADDING + iconWidth + HEADER_ICON_GAP;
        float titleBaseline = font.centeredBaseline("H", TITLE_FONT_SIZE, y + HEADER_HEIGHT * 0.5F);
        font.draw(context, "Hotkeys", titleX, titleBaseline, TITLE_FONT_SIZE, 0xFFFFFFFF, 0.0F, 0.05F);

        context.enableScissor(Math.round(x), Math.round(y), Math.round(x + animatedWidth), Math.round(y + animatedHeight));
        float rowY = y + ROW_START;
        for (AnimatedBind row : rows.values()) {
            float progress = easeOutCubic(row.progress);
            float centerY = rowY + ROW_HEIGHT * 0.5F;
            int color = withAlpha(0xFFD3D3D8, progress);
            String key = row.keyName;
            float keyWidth = row.keyWidth;
            String name = row.module.getName();
            drawCategoryIcon(context, row.module.getCategory(), x + PADDING, centerY, withAlpha(accent, progress));
            draw(font, context, name, x + PADDING + CATEGORY_ICON_SIZE + CATEGORY_ICON_GAP, centerY, color);
            float keyX = x + animatedWidth - PADDING - keyWidth;
            draw(font, context, key, keyX, centerY, BIND_FONT_SIZE, withAlpha(0xFF8E8E98, progress));
            rowY += ROW_HEIGHT * row.progress;
        }
        Interface2Font.flushPending();
        context.disableScissor();
    }

    private void updateRows(Interface2Font renderer, float delta) {
        long now = System.nanoTime();
        if (now >= nextModuleSyncNanos) {
            nextModuleSyncNanos = now + 25_000_000L;
            for (AnimatedBind row : rows.values()) {
                row.target = false;
            }
            for (Module module : ModuleManager.getInstance().getModules()) {
                if (!module.isEnabled() || !module.hasBind() || module.getBind() <= 0 || module.getName().equalsIgnoreCase("Interface")) {
                    continue;
                }
                AnimatedBind row = rows.get(module);
                if (row == null) {
                    row = new AnimatedBind(module, renderer);
                    rows.put(module, row);
                } else {
                    row.updateMetrics(renderer);
                }
                row.target = true;
            }
        }

        Iterator<AnimatedBind> iterator = rows.values().iterator();
        while (iterator.hasNext()) {
            AnimatedBind row = iterator.next();
            row.progress = animate(row.progress, row.target ? 1.0F : 0.0F, 15.0F, delta);
            if (!row.target && row.progress <= 0.001F) {
                iterator.remove();
            }
        }
    }

    private float frameDelta() {
        long now = System.nanoTime();
        float delta = Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1_000_000_000.0F));
        lastFrameNanos = now;
        return delta;
    }

    private float targetWidth(Interface2Font renderer) {
        float headerIconSize = TITLE_FONT_SIZE * 1.45F;
        float iconWidth = keyboardIconFont != null ? keyboardIconFont.width("k", headerIconSize) : headerIconSize;
        float required = PADDING + iconWidth + HEADER_ICON_GAP + renderer.width("Hotkeys", TITLE_FONT_SIZE) + PADDING + 1.0F * HUD_SCALE;
        for (AnimatedBind row : rows.values()) {
            float rowWidth = PADDING * 2.0F
                    + CATEGORY_ICON_SIZE
                    + CATEGORY_ICON_GAP
                    + row.nameWidth
                    + BIND_GAP
                    + row.keyWidth;
            required = Math.max(required, rowWidth);
        }
        return Math.min(MAX_WIDTH, required);
    }

    private void draw(Interface2Font renderer, DrawContext context, String text, float x, float centerY, int color) {
        draw(renderer, context, text, x, centerY, FONT_SIZE, color);
    }

    private void draw(Interface2Font renderer, DrawContext context, String text, float x, float centerY, float size, int color) {
        float baseline = renderer.centeredBaseline(text, size, centerY);
        renderer.draw(context, text, x, baseline, size, color);
    }

    private void drawCategoryIcon(DrawContext context, Category category, float x, float centerY, int color) {
        String icon = categoryIcon(category);
        Interface2Font renderer = categoryIconFont(category);
        if (renderer == null) {
            return;
        }
        float size = categoryIconSize(category);
        float centerX = x + CATEGORY_ICON_SIZE * 0.5F;
        renderer.draw(
                context,
                icon,
                renderer.centeredX(icon, size, centerX),
                renderer.centeredBaseline(icon, size, centerY),
                size,
                color
        );
    }

    private static String categoryIcon(Category category) {
        return switch (category) {
            case COMBAT -> SWORDS_ICON;
            case MOVEMENT -> WIND_ICON;
            case RENDER -> RENDER_ICON;
            case PLAYER -> PLAYER_ICON;
            default -> OTHER_ICON;
        };
    }

    private Interface2Font categoryIconFont(Category category) {
        return switch (category) {
            case RENDER, PLAYER -> hatredCategoryIconFont;
            case OTHER -> hatredMincedIconFont;
            default -> sidebarIconFont;
        };
    }

    private float categoryIconSize(Category category) {
        if (category == Category.COMBAT || category == Category.MOVEMENT) {
            return CATEGORY_ICON_SIZE;
        }

        Interface2Font baseFont = sidebarIconFont;
        Interface2Font iconFont = categoryIconFont(category);
        if (baseFont == null || iconFont == null) {
            return CATEGORY_ICON_SIZE;
        }

        float targetSize = baseFont.visualSize(SWORDS_ICON, CATEGORY_ICON_SIZE);
        float currentSize = iconFont.visualSize(categoryIcon(category), CATEGORY_ICON_SIZE);
        if (currentSize <= 0.0F) {
            return CATEGORY_ICON_SIZE;
        }
        return CATEGORY_ICON_SIZE * targetSize / currentSize;
    }

    public static String keyName(int keyCode) {
        String name = GLFW.glfwGetKeyName(keyCode, 0);
        if (name != null && !name.isEmpty()) {
            return name.toUpperCase(Locale.ROOT);
        }
        return switch (keyCode) {
            case GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT -> "SHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL -> "CTRL";
            case GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT -> "ALT";
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            case GLFW.GLFW_KEY_ENTER -> "ENTER";
            default -> "KEY" + keyCode;
        };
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

    private static final class AnimatedBind {
        private final Module module;
        private final float nameWidth;
        private int keyCode = Integer.MIN_VALUE;
        private String keyName = "";
        private float keyWidth;
        private float progress;
        private boolean target = true;

        private AnimatedBind(Module module, Interface2Font renderer) {
            this.module = module;
            this.nameWidth = renderer.width(module.getName(), FONT_SIZE);
            updateMetrics(renderer);
        }

        private void updateMetrics(Interface2Font renderer) {
            int currentKeyCode = module.getBind();
            if (currentKeyCode == keyCode) {
                return;
            }
            keyCode = currentKeyCode;
            keyName = Interface2Keybinds.keyName(currentKeyCode);
            keyWidth = renderer.width(keyName, BIND_FONT_SIZE);
        }
    }
}
