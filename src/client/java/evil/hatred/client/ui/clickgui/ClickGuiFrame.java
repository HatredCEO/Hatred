package evil.hatred.client.ui.clickgui;

import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.client.ui.clickgui.component.SearchField;
import evil.hatred.api.utils.clickgui.IMinecraft;
import evil.hatred.api.utils.clickgui.cursor.CursorManager;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ClickGuiFrame extends Screen implements IMinecraft {

    private final List<Panel> panels = new ArrayList<>();
    private final SearchField searchField;
    private final ThemeManagerWindow themeManager;
    private final evil.hatred.api.utils.clickgui.render.math.Animation fadeAnimation = new evil.hatred.api.utils.clickgui.render.math.Animation(Easing.EXPO_OUT, 240);
    private boolean closing = false;
    private boolean bindReady = false;

    public ClickGuiFrame() {
        super(Text.of("Avalora Frame"));
        searchField = new SearchField("Search...");
        for (Category category : Category.values()) {
            panels.add(new Panel(category, this));
        }
        themeManager = new ThemeManagerWindow(this);
        themeManager.setOpen(false);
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
        for (Panel panel : panels) {
            panel.getAnimationAlpha().setEasing(Easing.EXPO_OUT);
            panel.getAnimationAlpha().setDuration(240);
            panel.getAnimationAlpha().setValue(0.0f);
            panel.getAnimationAlpha().run(1.0f);
        }
    }

    @Override
    public void close() {
        resetAllBindings();
        if (!closing) {
            closing = true;
            fadeAnimation.setDuration(110);
            fadeAnimation.run(0.0f);
            for (Panel panel : panels) {
                panel.getAnimationAlpha().setDuration(110);
                panel.getAnimationAlpha().run(0.0f);
            }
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

        for (Panel panel : panels) {
            panel.getAnimationAlpha().run(closing ? 0.0f : 1.0f);
        }

        int windowWidth = mc.getWindow().getScaledWidth();
        int windowHeight = mc.getWindow().getScaledHeight();

        float scale = 0.94f + 0.06f * progress;
        float centerX = windowWidth / 2.0f;
        float centerY = windowHeight / 2.0f;

        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(centerX, centerY, 0.0f);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-centerX, -centerY, 0.0f);

        float panelWidth = 105f;
        float spacing = 4f;
        float panelHeight = Panel.PANEL_HEIGHT;
        float panelTotalWidth = panels.size() * (panelWidth + spacing) - spacing;

        float startX = (windowWidth - panelTotalWidth) / 2f;
        float panelY = (windowHeight - panelHeight) / 2f - 20;

        for (int i = 0; i < panels.size(); i++) {
            Panel panel = panels.get(i);
            panel.setX(startX + i * (panelWidth + spacing));
            panel.setY(panelY);
            panel.setWidth(panelWidth);
            panel.setHeight(panelHeight);

            panel.render(matrices, mouseX, mouseY, delta);
        }

        float searchW = 90;
        float searchH = 18;
        float searchX = windowWidth / 2f - searchW / 2f;
        float searchY = panelY + panelHeight + 15;

        searchField.setBounds(searchX, searchY, searchW, searchH);
        searchField.render(context, mouseX, mouseY, delta);

        themeManager.renderPresetStrip(matrices, startX, panelY - 32f, panelTotalWidth, mouseX, mouseY, delta);

        Module hoveredModule = null;
        for (Panel panel : panels) {
            boolean isMouseInPanel = HoverUtil.isHovered(mouseX, mouseY, panel.getX(), panel.getY(), panel.getWidth(), panel.getHeight());

            for (ModuleComponent component : panel.getModuleComponents()) {
                if (component.isHovered() && isMouseInPanel && searchField.isEmpty()) {
                    hoveredModule = component.getModule();
                }
            }
        }
        if (hoveredModule != null) {
            renderModuleDescription(windowWidth, windowHeight, hoveredModule);
        }

        matrices.pop();

        long window = mc.getWindow().getHandle();
        CursorManager.apply(window);
    }

    public boolean searchCheck(String text) {
        return !searchField.isEmpty() && !text.replaceAll(" ", "").toLowerCase().contains(searchField.text.replaceAll(" ", "").toLowerCase());
    }

    private void renderModuleDescription(int windowWidth, int windowHeight, Module module) {
        String desc = getModuleDescription(module);
        float fontSize = 7.5f;
        float textWidth = DrawUtil.textWidth(Fonts.SFREGULAR.get(), desc, fontSize);
        float paddingX = 6f;
        float boxWidth = textWidth + paddingX * 2f;
        float boxHeight = 14f;
        float boxX = windowWidth / 2f - boxWidth / 2f;
        float boxY = windowHeight / 2f - 179f;
        float textX = boxX + boxWidth / 2f - textWidth / 2f - 0.75f;
        float textY = boxY + boxHeight / 2f - fontSize / 2f + 0.1f;

        DrawUtil.drawRoundBlur(boxX, boxY, boxWidth, boxHeight, 4f, ColorProvider.rgba(75, 75, 75, 210), 20f);
        DrawUtil.drawRound(boxX, boxY, boxWidth, boxHeight, 4f, ColorProvider.setAlpha(ColorProvider.getColorWindowBg(), 58));
        DrawUtil.drawText(Fonts.SFREGULAR.get(), desc, textX, textY, ColorProvider.getColorText(), fontSize);
    }

    private String getModuleDescription(Module module) {
        return switch (module.getName()) {
            case "Aim Assist" -> "Smoothly aims at enemies";
            case "Aura" -> "Automatically attacks enemies";
            case "Air Stuck" -> "Lets you freeze in the air";
            case "Auto Anchor" -> "Automatically detonates anchors";
            case "Auto Totem" -> "Automatically equips a totem";
            case "AutoTrap" -> "Builds blocks around a target";
            case "Click Pearl" -> "Throws a pearl by bind";
            case "Crit Utils" -> "Enables crits in unusual conditions";
            case "Dog Fly" -> "Lets you fly with a chestplate";
            case "Elytra Helper" -> "Swaps elytra by bind";
            case "Elytra Motion" -> "Lets you levitate with elytra";
            case "ElytraTarget" -> "Advanced targeting for elytra chases";
            case "ElytraFly" -> "Lets you control elytra flight";
            case "Fake Lag" -> "Simulates lag";
            case "Fast Use" -> "Reduces the delay between item uses";
            case "Fast Place" -> "Increases block placement speed";
            case "FakePlayer" -> "Fake Player";
            case "Fast Stairs" -> "Lets you climb stairs faster";
            case "Cosmetics" -> "Opens the cosmetics manager";
            case "Hitbox" -> "Increases enemy hitboxes";
            case "Info Protect" -> "Hides information";
            case "Inventory Move" -> "Lets you move in inventory";
            case "Menu" -> "Menu";
            case "Nemos Helper" -> "Helps in Nemos";
            case "No Friend Hurt" -> "Prevents hitting friends";
            case "No Jump Delay" -> "Removes the vanilla jump cooldown";
            case "No Slow" -> "Prevents speed loss while eating";
            case "No Web" -> "Removes cobweb slowdown";
            case "NoPush" -> "Removes collision from selected things";
            case "Removals" -> "Removes selected things";
            case "Cleaner" -> "Disables modules, binds, and commands";
            case "Sprint" -> "Automatically sprints";
            case "Strafe" -> "Dynamic movement control";
            case "Trigger Bot" -> "Attacks when your crosshair is on enemies";
            case "Velocity" -> "Removes knockback";
            default -> "No description available";
        };
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (closing) return false;
        if (themeManager.mouseClickedPresetStrip(mouseX, mouseY, button)) {
            return true;
        }

        searchField.mouseClicked(mouseX, mouseY, button);

        if (searchField.isEmpty()) {
            for (Panel panel : panels) {
                if (HoverUtil.isHovered(mouseX, mouseY, panel.getX(), panel.getY(), panel.getWidth(), panel.getHeight())) {
                    panel.mouseClicked(mouseX, mouseY, button);
                }
            }
        } else {
            for (Panel panel : panels) {
                panel.mouseClicked(mouseX, mouseY, button);
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (closing) return false;
        for (Panel panel : panels) {
            panel.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (closing) return false;
        if (themeManager.mouseScrolledPresetStrip(mouseX, mouseY, horizontalAmount, verticalAmount)) {
            return true;
        }
        for (Panel panel : panels) {
            panel.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (closing) {
            return true;
        }

        boolean handled = false;
        for (Panel panel : panels) {
            if (panel.keyPressed(keyCode, scanCode, modifiers)) {
                handled = true;
            }
        }
        if (handled) {
            return true;
        }

        if (searchField.isFocused()) {
            searchField.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }

        if (themeManager.isOpen() && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            themeManager.setOpen(false);
            return true;
        }

        int bind = evil.hatred.client.modules.impl.render.ClickGUI.getInstance().getBind();
        if (bind != 0 && keyCode == bind && !bindReady) {
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || (bind != 0 && keyCode == bind)) {
            close();
            return true;
        }

        searchField.keyPressed(keyCode, scanCode, modifiers);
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
        if (closing) return false;
        searchField.charTyped(chr, modifiers);
        for (Panel panel : panels) {
            panel.charTyped(chr, modifiers);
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
        CursorManager.restoreDefault(mc.getWindow().getHandle());
        super.removed();
    }

    public void resetAllBindings() {
        for (Panel panel : panels) {
            for (ModuleComponent mc : panel.getModuleComponents()) {
                mc.resetBindings();
            }
        }
        if (searchField != null) {
            searchField.setFocused(false);
        }
    }
}
