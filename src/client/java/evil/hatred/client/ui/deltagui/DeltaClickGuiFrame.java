package evil.hatred.client.ui.deltagui;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.utils.clickgui.IMinecraft;
import evil.hatred.api.utils.clickgui.cursor.CursorManager;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class DeltaClickGuiFrame extends Screen implements IMinecraft {
    private static final String SEARCH_PLACEHOLDER = "\u041f\u043e\u0438\u0441\u043a \u043f\u043e \u043c\u043e\u0434\u0443\u043b\u044f\u043c";
    private static final float PANEL_WIDTH = 125.0f;
    private static final float PANEL_HEIGHT = 270.0f;
    private static final float PANEL_GAP = 8.0f;
    private static final float SEARCH_WIDTH = 100.0f;
    private static final float SEARCH_HEIGHT = 20.0f;

    private final List<DeltaPanel> panels = new ArrayList<>();
    private final Animation descriptionAnimation = new Animation(Easing.EXPO_OUT, 260);
    private final Animation fadeAnimation = new Animation(Easing.EXPO_OUT, 240);
    private boolean closing = false;
    private boolean bindReady = false;
    private String searchText = "";
    private String description;
    private boolean searchFocused;
    private float searchX;
    private float searchY;

    public DeltaClickGuiFrame() {
        super(Text.of("Delta GUI"));
        for (Category category : Category.values()) {
            panels.add(new DeltaPanel(category));
        }
    }

    @Override
    protected void init() {
        super.init();
        closing = false;
        resetAllBindings();
        long window = mc.getWindow().getHandle();
        int bind = evil.hatred.client.modules.impl.render.ClickGUI.getInstance().getBind();
        bindReady = bind == 0 || bind == -1 || bind == -999 || GLFW.glfwGetKey(window, bind) != GLFW.GLFW_PRESS;
        fadeAnimation.setDuration(240);
        fadeAnimation.setValue(0.0f);
        fadeAnimation.run(1.0f);
        for (DeltaPanel panel : panels) {
            panel.resetOpenAnimation();
        }
    }

    @Override
    public void close() {
        resetAllBindings();
        if (!closing) {
            closing = true;
            fadeAnimation.setDuration(110);
            fadeAnimation.run(0.0f);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        CursorManager.resetRequests();

        fadeAnimation.run(closing ? 0.0f : 1.0f);
        float progress = fadeAnimation.getValue();
        if (closing && progress <= 0.03f) {
            CursorManager.restoreDefault(mc.getWindow().getHandle());
            mc.setScreen(null);
            closing = false;
            return;
        }

        float scale = 0.94f + 0.06f * progress;
        float centerX = context.getScaledWindowWidth() / 2.0f;
        float centerY = context.getScaledWindowHeight() / 2.0f;

        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(centerX, centerY, 0.0f);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-centerX, -centerY, 0.0f);

        super.render(context, mouseX, mouseY, delta);

        float totalWidth = panels.size() * PANEL_WIDTH + (panels.size() - 1) * PANEL_GAP;
        float startX = (context.getScaledWindowWidth() - totalWidth) / 2.0f;
        float panelY = (context.getScaledWindowHeight() - PANEL_HEIGHT) / 2.0f;

        Module hovered = null;
        for (int i = 0; i < panels.size(); i++) {
            DeltaPanel panel = panels.get(i);
            panel.setBounds(startX + i * (PANEL_WIDTH + PANEL_GAP), panelY, PANEL_WIDTH, PANEL_HEIGHT);
            panel.render(context, mouseX, mouseY, delta, searchText);
            if (panel.getHoveredModule() != null) {
                hovered = panel.getHoveredModule();
            }
        }

        for (DeltaPanel panel : panels) {
            panel.renderPopups(context, mouseX, mouseY, delta);
        }

        float totalCenterX = startX + totalWidth / 2.0f;
        searchX = totalCenterX - SEARCH_WIDTH / 2.0f;
        searchY = panelY + PANEL_HEIGHT + 12.0f;
        renderSearch(matrices, mouseX, mouseY);
        renderDescription(matrices, hovered, totalCenterX, panelY);

        matrices.pop();

        CursorManager.apply(mc.getWindow().getHandle());
    }

    private void renderSearch(MatrixStack matrices, int mouseX, int mouseY) {
        if (HoverUtil.isHovered(mouseX, mouseY, searchX, searchY, SEARCH_WIDTH, SEARCH_HEIGHT)) {
            CursorManager.requestIBeam();
        }

        int background = DeltaTheme.applyAlpha(DeltaTheme.lerp(DeltaTheme.backgroundGui(), DeltaTheme.primary(), 0.05f), 0.9f);
        DeltaDraw.round(matrices, searchX, searchY, SEARCH_WIDTH, SEARCH_HEIGHT, 6.0f, background);
        DeltaDraw.round(matrices, searchX, searchY, SEARCH_WIDTH, SEARCH_HEIGHT, 6.0f, 0.5f,
                DeltaTheme.applyAlpha(DeltaTheme.outlineMedium(), DeltaTheme.alphaFloat(DeltaTheme.outlineMedium())));

        String text = searchText.isEmpty() && !searchFocused ? SEARCH_PLACEHOLDER : searchText;
        String cursor = searchFocused && System.currentTimeMillis() % 1000L > 500L ? "|" : "";
        int color = searchText.isEmpty() && !searchFocused
                ? DeltaTheme.textDisabled()
                : DeltaTheme.text();

        DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), text + cursor, searchX + 6.0f, searchY + 6.25f, 7.0f, color);
    }

    private void renderDescription(MatrixStack matrices, Module hovered, float centerX, float panelTop) {
        String hoveredDescription = hovered == null ? null : hovered.getDescription();
        if (hoveredDescription != null && hoveredDescription.isEmpty()) {
            hoveredDescription = null;
        }
        if (hoveredDescription != null && !hoveredDescription.equals(description)) {
            description = hoveredDescription;
            descriptionAnimation.reset();
        }
        descriptionAnimation.run(hoveredDescription != null);
        float fade = descriptionAnimation.getValue();
        if (fade <= 0.0f || description == null) {
            return;
        }

        float size = 10.0f;
        float width = DeltaFonts.width(Fonts.DELTA_ONEST.get(), description, size);
        float x = centerX - width / 2.0f;
        float y = panelTop - size - 8.0f + (1.0f - fade) * 4.0f;
        DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), description, x + 0.5f, y + 0.5f,
                size, DeltaTheme.applyAlpha(ColorProvider.rgba(0, 0, 0, 255), 0.5f * fade));
        DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), description, x, y,
                size, DeltaTheme.applyAlpha(DeltaTheme.text(), fade));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        searchFocused = HoverUtil.isHovered(mouseX, mouseY, searchX, searchY, SEARCH_WIDTH, SEARCH_HEIGHT);
        for (DeltaPanel panel : panels.stream().sorted(Comparator.comparing(DeltaPanel::getX).reversed()).toList()) {
            if (panel.mouseClicked(mouseX, mouseY, button, searchText)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (DeltaPanel panel : panels) {
            panel.mouseReleased(mouseX, mouseY, button, searchText);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (searchFocused && button == 0) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for (DeltaPanel panel : panels) {
            if (panel.mouseScrolled(mouseX, mouseY, verticalAmount, searchText)) {
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (closing) {
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_F && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            searchFocused = !searchFocused;
            return true;
        }

        for (DeltaPanel panel : panels) {
            if (panel.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }

        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchText.isEmpty()) {
                searchText = searchText.substring(0, searchText.length() - 1);
            }
            if (keyCode == GLFW.GLFW_KEY_DELETE) {
                searchText = "";
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
            }
            return true;
        }

        int bind = evil.hatred.client.modules.impl.render.ClickGUI.getInstance().getBind();
        if (bind != 0 && keyCode == bind && !bindReady) {
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || (bind != 0 && keyCode == bind)) {
            CursorManager.restoreDefault(mc.getWindow().getHandle());
            close();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        int bind = evil.hatred.client.modules.impl.render.ClickGUI.getInstance().getBind();
        if (keyCode == bind) {
            bindReady = true;
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && searchText.length() < 32 && !Character.isISOControl(chr)) {
            searchText += chr;
            return true;
        }
        for (DeltaPanel panel : panels) {
            if (panel.charTyped(chr, modifiers)) {
                return true;
            }
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        resetAllBindings();
        for (DeltaPanel panel : panels) {
            panel.resetOpenAnimation();
        }
        descriptionAnimation.reset();
        description = null;
        CursorManager.restoreDefault(mc.getWindow().getHandle());
        super.removed();
    }

    public void resetAllBindings() {
        for (DeltaPanel panel : panels) {
            panel.resetBindings();
        }
        searchFocused = false;
    }
}
