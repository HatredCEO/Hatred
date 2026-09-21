package evil.hatred.client.ui.clickgui.component.impl;

import evil.hatred.api.module.setting.StringSetting;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;
import evil.hatred.client.ui.clickgui.component.Component;
import evil.hatred.api.utils.clickgui.cursor.CursorManager;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;

public class TextComponent extends Component {
    private final StringSetting setting;
    private boolean focused;

    public TextComponent(StringSetting setting) {
        this.setting = setting;
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        float alpha = Math.max(Math.min(getAlphaAnimSetting().getValue(), 1), 0);
        int alphaInt = (int) (255 * alpha);
        float fieldX = x + 4.5f;
        float fieldY = y + 10f;
        float fieldW = width - 9f;
        float fieldH = 11f;

        if (HoverUtil.isHovered(mouseX, mouseY, fieldX, fieldY, fieldW, fieldH)) {
            CursorManager.requestIBeam();
        }

        DrawUtil.drawText(Fonts.SFREGULAR.get(), setting.getName(), x + 4.5f, y + 1.5f,
                ColorProvider.setAlpha(ColorProvider.getColorText(), alphaInt), 6.5f);
        DrawUtil.drawRound(fieldX, fieldY, fieldW, fieldH, 1f,
                ColorProvider.setAlpha(focused ? ColorProvider.getColorField() : ColorProvider.getColorInactiveField(), (int) (95 * alpha)));

        String value = setting.getValue() == null ? "" : setting.getValue();
        String cursor = focused && System.currentTimeMillis() % 1000 > 500 ? "|" : "";
        DrawUtil.drawText(Fonts.SFREGULAR.get(), value + cursor, fieldX + 3f, fieldY + 1.75f,
                ColorProvider.setAlpha(ColorProvider.getColorText(), alphaInt), 6.5f, 0.6f, 1f, fieldW - 5f);
        setHeight(24f);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        focused = button == 0 && HoverUtil.isHovered(mouseX, mouseY, x + 4.5f, y + 10f, width - 9f, 11f);
    }

    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!focused) {
            return;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            String value = setting.getValue() == null ? "" : setting.getValue();
            if (!value.isEmpty()) {
                setting.setValue(value.substring(0, value.length() - 1));
            }
        } else if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_ESCAPE) {
            focused = false;
        }
    }

    @Override
    public void charTyped(char chr, int modifiers) {
        if (focused && chr >= 32) {
            setting.setValue((setting.getValue() == null ? "" : setting.getValue()) + chr);
        }
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }

    public boolean isFocused() {
        return focused;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
    }
}
