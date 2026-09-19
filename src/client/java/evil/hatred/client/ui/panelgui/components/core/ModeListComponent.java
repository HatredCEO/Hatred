/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package evil.hatred.client.ui.panelgui.components.core;

import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import evil.hatred.client.modules.impl.render.Themes;
import evil.hatred.client.ui.panelgui.components.core.SettingComponent;
import java.awt.Color;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public class ModeListComponent
extends SettingComponent<MultiBooleanSetting> {
    private static final float PADDING_X = 10.0f;
    private static final float PADDING_Y = 1.0f;
    private static final float TEXT_HEIGHT = 10.0f;
    private static final float MODE_SPACING_X = 8.0f;
    private static final float FONT_SIZE = 7.0f;
    private static final float MODE_FONT_SIZE = 6.8f;
    private static final float BACKGROUND_PADDING = 4.0f;
    private static final float MODE_HEIGHT = 10.0f;

    public ModeListComponent(MultiBooleanSetting setting) {
        super(setting);
    }

    @Override
    public float getHeight() {
        int modeLines = this.calculateModeLines();
        float totalHeight = 12.0f;
        totalHeight += (float)modeLines * 10.0f;
        totalHeight += modeLines > 0 ? (float)(modeLines - 1) * 1.0f : 0.0f;
        return totalHeight += 1.0f;
    }

    private int calculateModeLines() {
        if (this.width <= 0.0f) {
            return 1;
        }
        int lines = 1;
        float currentX = 10.0f;
        List<String> modes = ((MultiBooleanSetting)this.setting).getAllNames();
        for (String mode : modes) {
            float modeWidth = Fonts.PS_REGULAR.getWidth(mode, 6.8f);
            float itemWidth = modeWidth + 8.0f;
            if (currentX + itemWidth > this.width - 10.0f) {
                ++lines;
                currentX = 10.0f + itemWidth;
                continue;
            }
            currentX += itemWidth;
        }
        return lines;
    }

    @Override
    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        int headerTextAlpha = (int)(parentAlpha * 255.0f);
        int modeTextAlpha = (int)(parentAlpha * 180.0f);
        String headerText = ((MultiBooleanSetting)this.setting).getName();
        int headerColor = new Color(255, 255, 255, headerTextAlpha).getRGB();
        Fonts.PS_REGULAR.drawText(context.getMatrices(), headerText, this.x + 10.0f, this.y + 1.0f, 7.0f, new Color(headerColor, true));
        int selected = ((MultiBooleanSetting)this.setting).getList().size();
        int total = ((MultiBooleanSetting)this.setting).getAllNames().size();
        Fonts.PS_REGULAR.drawText(context.getMatrices(), selected + " of " + total, this.x + 10.0f + 76.0f, this.y + 1.0f, 7.0f, new Color(headerColor, true));
        List<String> modes = ((MultiBooleanSetting)this.setting).getAllNames();
        float currentX = this.x + 10.0f;
        float currentY = this.y + 10.0f + 2.0f;
        for (String mode : modes) {
            boolean selectedMode;
            int textColor;
            float modeWidth = Fonts.PS_REGULAR.getWidth(mode, 6.8f);
            float itemWidth = modeWidth + 8.0f;
            if (currentX + itemWidth > this.x + this.width - 10.0f) {
                currentX = this.x + 10.0f;
                currentY += 11.0f;
            }
            int n = textColor = (selectedMode = ((MultiBooleanSetting)this.setting).isEnabled(mode)) ? new Color(255, 255, 255, modeTextAlpha).getRGB() : new Color(180, 180, 180, modeTextAlpha).getRGB();
            float rectX = currentX - 2.0f;
            float rectY = currentY + 1.0f;
            float rectW = itemWidth;
            if (selectedMode) {
                RenderUtil.RECT.draw(context.getMatrices(), rectX, rectY, rectW, MODE_HEIGHT, 2.0f, Themes.getAccentColor((int)(parentAlpha * 255.0f)));
            }
            float textX = rectX + (rectW - modeWidth) / 2.0f;
            float fontSize = 6.8f;
            float visualHeight = Fonts.PS_REGULAR.getVisualHeight(mode, fontSize);
            float baseline = rectY + (MODE_HEIGHT - visualHeight) / 2.0f + Fonts.PS_REGULAR.getVisualTopOffset(mode, fontSize);
            float textY = baseline - Fonts.PS_REGULAR.getMetrics().baselineHeight() * fontSize;
            Fonts.PS_REGULAR.drawText(context.getMatrices(), mode, textX, textY, fontSize, new Color(textColor, true));
            currentX += itemWidth;
        }
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (this.isHovered(mouseX, mouseY, this.x, this.y, this.width, this.getHeight())) {
            float modesYStart = this.y + 10.0f + 1.0f;
            if (mouseY < modesYStart) {
                return false;
            }
            List<String> modes = ((MultiBooleanSetting)this.setting).getAllNames();
            float currentX = this.x + 10.0f;
            float currentY = modesYStart + 1.0f;
            for (String mode : modes) {
                float modeWidth = Fonts.PS_REGULAR.getWidth(mode, 6.8f);
                float itemWidth = modeWidth + 8.0f;
                if (currentX + itemWidth > this.x + this.width - 10.0f) {
                    currentX = this.x + 10.0f;
                    currentY += 11.0f;
                }
                if (this.isHovered(mouseX, mouseY, currentX - 2.0f, currentY + 1.0f, itemWidth, MODE_HEIGHT)) {
                    ((MultiBooleanSetting)this.setting).toggle(mode);
                    return true;
                }
                currentX += itemWidth;
            }
        }
        return false;
    }
}

