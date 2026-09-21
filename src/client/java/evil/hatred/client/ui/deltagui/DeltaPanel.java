package evil.hatred.client.ui.deltagui;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.api.utils.clickgui.IMinecraft;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.math.Scissor;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class DeltaPanel implements IMinecraft {
    static final int BACKGROUND = DeltaTheme.panelBackground();
    static final int PRIMARY = DeltaTheme.primary();
    static final int OUTLINE_SMALL = DeltaTheme.outlineSmall();
    static final int OUTLINE_MEDIUM = DeltaTheme.outlineMedium();
    static final int TEXT = DeltaTheme.text();
    static final int TEXT_DISABLED = DeltaTheme.textDisabled();

    private static final float HEADER_HEIGHT = 24.0f;
    private static final float SIDE_PADDING = 6.0f;
    private static final float MODULE_GAP = 4.0f;
    private static final float CONTENT_TOP = 28.0f;
    private static final float CONTENT_BOTTOM = 6.0f;
    private static final float SCROLL_STEP = 15.0f;

    private final Category category;
    private final List<DeltaModuleComponent> modules = new ArrayList<>();
    private final Animation openAnimation = new Animation(Easing.BACK_OUT, 260);
    private float x;
    private float y;
    private float width;
    private float height;
    private float scroll;
    private float animatedScroll;
    private float maxScroll;
    private Module hoveredModule;

    DeltaPanel(Category category) {
        this.category = category;
        ModuleManager.getInstance().getModules().stream()
                .filter(module -> module.getCategory() == category)
                .sorted(Comparator.comparing(module -> module.getName().toLowerCase()))
                .forEach(module -> modules.add(new DeltaModuleComponent(module)));
    }

    void setBounds(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    void render(DrawContext context, int mouseX, int mouseY, float delta, String search) {
        openAnimation.run(1.0f);
        hoveredModule = null;
        animatedScroll += (scroll - animatedScroll) * 0.35f;

        float open = openAnimation.getValue();
        float scale = 0.8f + 0.2f * open;
        context.getMatrices().push();
        context.getMatrices().translate(x + width / 2.0f, y + height / 2.0f + (1.0f - expoOut(open)) * 14.0f, 0.0f);
        context.getMatrices().scale(scale, scale, 1.0f);
        context.getMatrices().translate(-(x + width / 2.0f), -(y + height / 2.0f), 0.0f);

        drawPanel(context.getMatrices());
        drawHeader(context.getMatrices());
        drawModules(context, mouseX, mouseY, delta, search);

        context.getMatrices().pop();
    }

    private void drawPanel(MatrixStack matrices) {
        int background = DeltaTheme.panelBackground();
        DeltaDraw.round(matrices, x, y, width, height, 8.0f, background);
        DeltaDraw.round(matrices, x, y, width, height, 8.0f, 0.5f, OUTLINE_MEDIUM);
    }

    private void drawHeader(MatrixStack matrices) {
        String title = category == Category.OTHER ? "Misc" : category.getLabel();
        String icon = switch (category) {
            case COMBAT -> "V";
            case MOVEMENT -> "I";
            case RENDER -> "t";
            case PLAYER -> "L";
            case OTHER -> "D";
        };
        int color = DeltaTheme.lerp(ColorProvider.rgba(255, 255, 255, 255), DeltaTheme.applyAlpha(DeltaTheme.primary(), 1.0f), 0.25f);
        float center = y + HEADER_HEIGHT / 2.0f;
        float iconWidth = DeltaFonts.width(Fonts.DELTA_ICONS.get(), icon, 9.0f);

        DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), title, x + 10.0f, DeltaFonts.centeredY(Fonts.DELTA_ONEST.get(), title, 9.0f, center), 9.0f, color);
        DeltaFonts.draw(matrices, Fonts.DELTA_ICONS.get(), icon, x + width - 10.0f - iconWidth, DeltaFonts.centeredY(Fonts.DELTA_ICONS.get(), icon, 9.0f, center), 9.0f, color);
    }

    private void drawModules(DrawContext context, int mouseX, int mouseY, float delta, String search) {
        float viewportY = y + CONTENT_TOP;
        float viewportHeight = (((y + height) - CONTENT_BOTTOM) - viewportY) + 4.0f;
        float contentHeight = 0.0f;
        for (DeltaModuleComponent module : modules) {
            if (!matchesSearch(module, search)) {
                contentHeight += module.getHeight() + MODULE_GAP;
            }
        }

        maxScroll = Math.max(0.0f, contentHeight - viewportHeight);
        scroll = MathHelper.clamp(scroll, -maxScroll, 0.0f);
        animatedScroll = MathHelper.clamp(animatedScroll, -maxScroll, 0.0f);

        float currentY = viewportY + animatedScroll;
        float bottom = viewportY + viewportHeight;

        Scissor.push();
        Scissor.setFromComponentCoordinates(x, viewportY, width, viewportHeight);

        for (DeltaModuleComponent module : modules) {
            if (matchesSearch(module, search)) {
                continue;
            }

            module.setBounds(x + SIDE_PADDING, currentY, width - SIDE_PADDING * 2.0f);
            module.render(context, mouseX, mouseY, delta, viewportY, bottom);

            if (module.isHovered() && mouseY >= viewportY && mouseY <= bottom) {
                hoveredModule = module.getModule();
            }

            currentY += module.getHeight() + MODULE_GAP;
        }

        Scissor.unset();
        Scissor.pop();
    }

    boolean mouseClicked(double mouseX, double mouseY, int button, String search) {
        if (!HoverUtil.isHovered(mouseX, mouseY, x, y, width, height)) {
            return false;
        }

        float viewportY = y + CONTENT_TOP;
        float viewportHeight = height - CONTENT_TOP - CONTENT_BOTTOM + 4.0f;
        if (!HoverUtil.isHovered(mouseX, mouseY, x, viewportY, width, viewportHeight)) {
            return true;
        }

        if (button == 2) {
            for (DeltaModuleComponent module : modules) {
                module.setBinding(false);
            }
        }

        for (DeltaModuleComponent module : modules) {
            if (!matchesSearch(module, search)) {
                module.mouseClicked(mouseX, mouseY, button);
            }
        }
        return true;
    }

    void mouseReleased(double mouseX, double mouseY, int button, String search) {
        for (DeltaModuleComponent module : modules) {
            if (!matchesSearch(module, search)) {
                module.mouseReleased(mouseX, mouseY, button);
            }
        }
    }

    boolean mouseScrolled(double mouseX, double mouseY, double amount, String search) {
        if (!HoverUtil.isHovered(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        scroll += (float) amount * SCROLL_STEP;
        scroll = MathHelper.clamp(scroll, -maxScroll, 0.0f);
        return true;
    }

    boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (DeltaModuleComponent module : modules) {
            if (module.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return false;
    }

    boolean charTyped(char chr, int modifiers) {
        for (DeltaModuleComponent module : modules) {
            if (module.charTyped(chr, modifiers)) {
                return true;
            }
        }
        return false;
    }

    void renderPopups(DrawContext context, int mouseX, int mouseY, float delta) {
        for (DeltaModuleComponent module : modules) {
            module.renderPopups(context, mouseX, mouseY, delta);
        }
    }

    void resetOpenAnimation() {
        openAnimation.reset();
    }

    void resetBindings() {
        for (DeltaModuleComponent module : modules) {
            module.resetBindings();
        }
    }

    private boolean matchesSearch(DeltaModuleComponent module, String search) {
        if (search == null || search.isBlank()) {
            return false;
        }
        String normalizedName = module.getModule().getName().replace(" ", "").toLowerCase();
        String normalizedSearch = search.replace(" ", "").toLowerCase();
        return !normalizedName.contains(normalizedSearch);
    }

    static int applyAlpha(int color, float alpha) {
        return DeltaTheme.applyAlpha(color, alpha);
    }

    static float expoOut(float value) {
        return value >= 1.0f ? 1.0f : 1.0f - (float) Math.pow(2.0, -10.0f * value);
    }

    static float backOut(float value) {
        float c1 = 1.7015792f;
        float c3 = c1 + 1.0f;
        return 1.0f + c3 * (float) Math.pow(value - 1.0f, 3.0) + c1 * (float) Math.pow(value - 1.0f, 2.0);
    }

    float getX() {
        return x;
    }

    Module getHoveredModule() {
        return hoveredModule;
    }
}
