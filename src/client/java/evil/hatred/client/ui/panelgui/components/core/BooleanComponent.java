/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package evil.hatred.client.ui.panelgui.components.core;

import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import evil.hatred.client.modules.impl.render.Themes;
import evil.hatred.client.ui.panelgui.components.core.SettingComponent;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;

public class BooleanComponent
extends SettingComponent<BooleanSetting> {
    private static final float FONT_SIZE = 7.0f;
    private static final String ELLIPSIS = "...";

    public BooleanComponent(BooleanSetting setting) {
        super(setting);
    }

    @Override
    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        float checkboxSize = 8.0f;
        float checkboxX = this.x + this.width - 20.0f;
        float checkboxY = this.y + (this.height - checkboxSize) / 2.0f;
        int textAlpha = (int)(parentAlpha * 255.0f);
        int borderAlpha = (int)(parentAlpha * 45.0f);
        int textColor = new Color(255, 255, 255, textAlpha).getRGB();
        int borderColor = new Color(255, 255, 255, borderAlpha).getRGB();
        int fillAlpha = (int)(parentAlpha * 220.0f);
        int disabledFillColor = new Color(20, 20, 20, (int)(parentAlpha * 200.0f)).getRGB();
        String name = ((BooleanSetting)this.setting).getName();
        float startX = this.x + 10.0f;
        float maxVisibleWidth = this.width - 30.0f - checkboxSize;
        String displayName = this.clipText(name, maxVisibleWidth);
        Fonts.PS_REGULAR.drawText(context.getMatrices(), displayName, startX, this.y + 3.0f, 7.0f, new Color(textColor, true));
        RenderUtil.RECT.draw(context.getMatrices(), checkboxX, checkboxY - 1.0f, checkboxSize + 2.0f, checkboxSize + 2.0f, 3.0f, new Color(255, 255, 255, borderAlpha));
        if (((Boolean)((BooleanSetting)this.setting).getValue()).booleanValue()) {
            RenderUtil.RECT.draw(context.getMatrices(), checkboxX + 1.0f, checkboxY, checkboxSize, checkboxSize, 2.0f, Themes.getAccentColor(fillAlpha));
        } else {
            RenderUtil.RECT.draw(context.getMatrices(), checkboxX + 1.0f, checkboxY, checkboxSize, checkboxSize, 2.0f, new Color(disabledFillColor, true));
        }
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (this.isHovered(mouseX, mouseY, this.x, this.y, this.width, this.height) && button == 0) {
            ((BooleanSetting)this.setting).toggle();
            return true;
        }
        return false;
    }

    private String clipText(String text, float maxWidth) {
        if (Fonts.PS_REGULAR.getWidth(text, 7.0f) <= maxWidth) {
            return text;
        }
        String clipped = text;
        while (!clipped.isEmpty() && Fonts.PS_REGULAR.getWidth(clipped + ELLIPSIS, 7.0f) > maxWidth) {
            clipped = clipped.substring(0, clipped.length() - 1);
        }
        return clipped + ELLIPSIS;
    }
}

