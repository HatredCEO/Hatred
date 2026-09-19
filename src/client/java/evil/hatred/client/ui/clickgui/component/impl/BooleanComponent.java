package evil.hatred.client.ui.clickgui.component.impl;

import net.minecraft.client.util.math.MatrixStack;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.client.ui.clickgui.component.Component;
import evil.hatred.api.utils.clickgui.cursor.CursorManager;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;

public class BooleanComponent extends Component {
    private final BooleanSetting setting;
    private final Animation enabledAnim = new Animation(Easing.QUINTIC_OUT, 250);

    public BooleanComponent(BooleanSetting setting) {
        this.setting = setting;
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        float alpha = Math.max(Math.min(getAlphaAnimSetting().getValue(), 1), 0);
        int alphaInt = (int) (255 * alpha);

        float toggleW = 15f;
        float toggleH = 8f;
        float toggleX = x + width - toggleW - 2.5f;
        float toggleY = y + 4f;

        if (HoverUtil.isHovered(mouseX, mouseY, toggleX, toggleY, toggleW, toggleH)) {
            CursorManager.requestHand();
        }

        DrawUtil.drawText(Fonts.SFREGULAR.get(), setting.getName(),
                x + 4.5f, y + 5f, ColorProvider.setAlpha(ColorProvider.getColorText(), alphaInt), 6.5f, 0.4f, 1f, width - toggleW - 8f);

        enabledAnim.run(Boolean.TRUE.equals(setting.getValue()));
        float anim = (float) enabledAnim.getValue();

        if (anim > 0.01f) {
            // Active indicator - colorIndicator.
            int indicator = ColorProvider.getColorIndicator();
            int darkIndicator = ColorProvider.rgba(
                Math.max(0, (int)(((indicator >> 16) & 0xFF) * 0.45f)),
                Math.max(0, (int)(((indicator >> 8) & 0xFF) * 0.45f)),
                Math.max(0, (int)((indicator & 0xFF) * 0.45f)),
                alphaInt
            );
            int lightIndicator = ColorProvider.setAlpha(indicator, alphaInt);
            // Inactive indicator - colorInactiveIndicator.
            int inactiveIndicator = ColorProvider.setAlpha(ColorProvider.getColorInactiveIndicator(), alphaInt);
            int bgLeft = ColorProvider.interpolateColor(inactiveIndicator, darkIndicator, anim);
            int bgRight = ColorProvider.interpolateColor(inactiveIndicator, lightIndicator, anim);
            DrawUtil.drawRound(toggleX, toggleY, toggleW, toggleH, 1.5f, bgLeft, bgRight);
        } else {
            // Inactive indicator - colorInactiveIndicator.
            DrawUtil.drawRound(toggleX, toggleY, toggleW, toggleH, 1.5f, ColorProvider.setAlpha(ColorProvider.getColorInactiveIndicator(), alphaInt));
        }

        float knobSize = toggleH - 1f;
        float knobMinX = toggleX + 0.5f;
        float knobMaxX = toggleX + toggleW - knobSize - 0.5f;
        float knobX = knobMinX + (knobMaxX - knobMinX) * anim;
        float knobY = toggleY + 0.5f;
        // Reuse slider knob color for the toggle.
        DrawUtil.drawRound(knobX, knobY, knobSize, knobSize, 1.5f, ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alphaInt));

        setHeight(16);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        float toggleW = 15f;
        float toggleH = 8f;
        float toggleX = x + width - toggleW - 2.5f;
        float toggleY = y + 4f;

        if (HoverUtil.isHovered(mouseX, mouseY, toggleX, toggleY, toggleW, toggleH)) {
            if (button == 0) setting.setValue(!setting.getValue());
        }
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
