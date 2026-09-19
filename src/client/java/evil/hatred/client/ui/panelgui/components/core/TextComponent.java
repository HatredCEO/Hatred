/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package evil.hatred.client.ui.panelgui.components.core;

import evil.hatred.api.module.setting.StringSetting;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import evil.hatred.client.modules.impl.render.Themes;
import evil.hatred.client.ui.panelgui.components.core.SettingComponent;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;

public class TextComponent
extends SettingComponent<StringSetting> {
    private static final float LABEL_SIZE = 7.0f;
    private static final float TEXT_SIZE = 6.8f;
    private static final int MAX_LENGTH = 32;
    private boolean typing = false;

    public TextComponent(StringSetting setting) {
        super(setting);
        this.height = 28.0f;
    }

    @Override
    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        boolean showCaret;
        int textAlpha = (int)(parentAlpha * 255.0f);
        int borderAlpha = (int)(parentAlpha * 35.0f);
        int fillAlpha = (int)(parentAlpha * 165.0f);
        int accentAlpha = (int)(parentAlpha * 190.0f);
        float boxX = this.x + 8.0f;
        float boxY = this.y + 12.0f;
        float boxW = this.width - 16.0f;
        float boxH = 12.0f;
        Fonts.PS_REGULAR.drawText(context.getMatrices(), ((StringSetting)this.setting).getName(), this.x + 10.0f, this.y + 2.0f, 7.0f, new Color(255, 255, 255, textAlpha));
        RenderUtil.RECT.draw(context.getMatrices(), boxX, boxY, boxW, boxH, 3.0f, new Color(255, 255, 255, borderAlpha));
        RenderUtil.RECT.draw(context.getMatrices(), boxX + 1.0f, boxY + 1.0f, boxW - 2.0f, boxH - 2.0f, 2.5f, Themes.getPanelBackgroundColor(fillAlpha));
        if (this.typing) {
            RenderUtil.RECT.draw(context.getMatrices(), boxX + 1.0f, boxY + 1.0f, boxW - 2.0f, boxH - 2.0f, 2.5f, Themes.getAccentColor(accentAlpha));
        }
        String value = ((StringSetting)this.setting).getValue() == null ? "" : (String)((StringSetting)this.setting).getValue();
        boolean bl = showCaret = this.typing && System.currentTimeMillis() / 400L % 2L == 0L;
        Object text = value.isEmpty() && !this.typing ? "Enter text..." : (showCaret ? value + "|" : value);
        int drawColor = value.isEmpty() && !this.typing ? new Color(180, 180, 180, (int)(parentAlpha * 180.0f)).getRGB() : new Color(245, 245, 245, textAlpha).getRGB();
        String clipped = this.clipTextFromEnd((String)text, boxW - 8.0f);
        Fonts.PS_REGULAR.drawText(context.getMatrices(), clipped, boxX + 4.0f, boxY + 2.5f, 6.8f, new Color(drawColor, true));
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        float boxX = this.x + 8.0f;
        float boxY = this.y + 12.0f;
        float boxW = this.width - 16.0f;
        float boxH = 12.0f;
        boolean hovered = this.isHovered(mouseX, mouseY, boxX, boxY, boxW, boxH);
        if (button == 0) {
            this.typing = hovered;
            return hovered;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.typing) {
            return false;
        }
        if (keyCode == 256 || keyCode == 257 || keyCode == 335) {
            this.typing = false;
            return true;
        }
        if (keyCode == 259) {
            String value = (String)((StringSetting)this.setting).getValue();
            if (value != null && !value.isEmpty()) {
                ((StringSetting)this.setting).setValue(value.substring(0, value.length() - 1));
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (!this.typing || Character.isISOControl(chr)) {
            return false;
        }
        String value = (String)((StringSetting)this.setting).getValue();
        if (value == null) {
            value = "";
        }
        if (value.length() >= 32) {
            return true;
        }
        ((StringSetting)this.setting).setValue(value + chr);
        return true;
    }

    private String clipTextFromEnd(String text, float maxWidth) {
        if (Fonts.PS_REGULAR.getWidth(text, 6.8f) <= maxWidth) {
            return text;
        }
        String clipped = text;
        while (!clipped.isEmpty() && Fonts.PS_REGULAR.getWidth(clipped, 6.8f) > maxWidth) {
            clipped = clipped.substring(1);
        }
        return clipped;
    }
}

