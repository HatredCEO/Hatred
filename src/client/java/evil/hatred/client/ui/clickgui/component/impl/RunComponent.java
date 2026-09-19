package evil.hatred.client.ui.clickgui.component.impl;

import evil.hatred.api.module.setting.RunSetting;
import net.minecraft.client.util.math.MatrixStack;
import evil.hatred.client.ui.clickgui.component.Component;
import evil.hatred.api.utils.clickgui.cursor.CursorManager;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;

public class RunComponent extends Component {
    private final RunSetting setting;

    public RunComponent(RunSetting setting) {
        this.setting = setting;
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        float alpha = Math.max(Math.min(getAlphaAnimSetting().getValue(), 1), 0);
        int alphaInt = (int) (255 * alpha);
        if ("Open Menu".equals(setting.getName())) {
            renderSettingsRow(mouseX, mouseY, alphaInt);
            return;
        }

        float btnX = x + 4.5f;
        float btnY = y + 2f;
        float btnW = width - 9f;
        float btnH = 11f;
        boolean hovered = HoverUtil.isHovered(mouseX, mouseY, btnX, btnY, btnW, btnH);

        if (hovered) {
            CursorManager.requestHand();
        }

        int bgBase = hovered ? ColorProvider.getColorButton() : ColorProvider.getColorInactiveButton();
        DrawUtil.drawRound(btnX, btnY, btnW, btnH, 1f,
                ColorProvider.setAlpha(bgBase, (int) (80 * alpha)));

        float textW = Fonts.SFREGULAR.get().getWidth(setting.getName(), 6.5f);
        int textColor = hovered
                ? ColorProvider.readableTextFor(bgBase, alphaInt)
                : ColorProvider.setAlpha(ColorProvider.getColorText(), alphaInt);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), setting.getName(), btnX + btnW / 2f - textW / 2f, btnY + 1.75f,
                textColor, 6.5f);
        setHeight(15f);
    }

    private void renderSettingsRow(int mouseX, int mouseY, int alpha) {
        float fontSize = 6.5f;
        float buttonWidth = width - 9.0f;
        float buttonHeight = 11.0f;
        float buttonX = x + 4.5f;
        float buttonY = y + 4.0f;
        boolean hovered = HoverUtil.isHovered(mouseX, mouseY, buttonX, buttonY, buttonWidth, buttonHeight);
        if (hovered) {
            CursorManager.requestHand();
        }

        int buttonColor = hovered
                ? ColorProvider.getColorButton()
                : ColorProvider.getColorInactiveButton();
        DrawUtil.drawRound(buttonX, buttonY, buttonWidth, buttonHeight, 1.0f,
                ColorProvider.setAlpha(buttonColor, alpha));

        float labelWidth = Fonts.SFREGULAR.get().getWidth(setting.getName(), fontSize);
        DrawUtil.drawText(Fonts.SFREGULAR.get(), setting.getName(),
                buttonX + (buttonWidth - labelWidth) * 0.5f,
                buttonY + 1.75f,
                hovered
                        ? ColorProvider.readableTextFor(buttonColor, alpha)
                        : ColorProvider.setAlpha(ColorProvider.getColorText(), alpha),
                fontSize);
        setHeight(17.0f);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if ("Open Menu".equals(setting.getName())) {
            float buttonWidth = width - 9.0f;
            float buttonX = x + 4.5f;
            if (button == 0 && HoverUtil.isHovered(mouseX, mouseY, buttonX, y + 4.0f, buttonWidth, 11.0f)
                    && setting.getValue() != null) {
                setting.getValue().run();
            }
            return;
        }

        if (button == 0 && HoverUtil.isHovered(mouseX, mouseY, x + 4.5f, y + 2f, width - 9f, 11f) && setting.getValue() != null) {
            setting.getValue().run();
        }
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
