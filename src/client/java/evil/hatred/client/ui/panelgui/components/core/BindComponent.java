/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package evil.hatred.client.ui.panelgui.components.core;

import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import evil.hatred.client.modules.impl.render.Themes;
import evil.hatred.client.ui.panelgui.components.core.SettingComponent;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;

public class BindComponent
extends SettingComponent<BindSetting> {
    private static final float LABEL_SIZE = 7.0f;
    private static final float VALUE_SIZE = 6.8f;
    private boolean listening = false;

    public BindComponent(BindSetting setting) {
        super(setting);
    }

    @Override
    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        int textAlpha = (int)(parentAlpha * 255.0f);
        int borderAlpha = (int)(parentAlpha * 45.0f);
        int boxAlpha = (int)(parentAlpha * 165.0f);
        int activeAlpha = (int)(parentAlpha * 190.0f);
        Fonts.PS_REGULAR.drawText(context.getMatrices(), ((BindSetting)this.setting).getName(), this.x + 10.0f, this.y + 3.0f, 7.0f, new Color(255, 255, 255, textAlpha));
        String bindText = this.listening ? "..." : KeyStorage.getBind((Integer)((BindSetting)this.setting).getValue());
        float textWidth = Fonts.PS_REGULAR.getWidth(bindText, 6.8f);
        float boxPadding = 5.0f;
        float boxW = Math.max(28.0f, textWidth + boxPadding * 2.0f);
        float boxH = 10.0f;
        float boxX = this.x + this.width - boxW - 10.0f;
        float boxY = this.y + (this.height - boxH) / 2.0f + 0.5f;
        RenderUtil.RECT.draw(context.getMatrices(), boxX, boxY, boxW, boxH, 3.0f, new Color(255, 255, 255, borderAlpha));
        RenderUtil.RECT.draw(context.getMatrices(), boxX + 1.0f, boxY + 1.0f, boxW - 2.0f, boxH - 2.0f, 2.5f, this.listening ? Themes.getAccentColor(activeAlpha) : Themes.getPanelBackgroundColor(boxAlpha));
        float textX = boxX + boxW / 2.0f - textWidth / 2.0f;
        float textY = boxY + boxH / 2.0f - 2.9f;
        Fonts.PS_REGULAR.drawText(context.getMatrices(), bindText, textX, textY, 6.8f, new Color(245, 245, 245, textAlpha));
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        String bindText = this.listening ? "..." : KeyStorage.getBind((Integer)((BindSetting)this.setting).getValue());
        float textWidth = Fonts.PS_REGULAR.getWidth(bindText, 6.8f);
        float boxPadding = 5.0f;
        float boxW = Math.max(28.0f, textWidth + boxPadding * 2.0f);
        float boxH = 10.0f;
        float boxX = this.x + this.width - boxW - 10.0f;
        float boxY = this.y + (this.height - boxH) / 2.0f + 0.5f;
        if (this.listening) {
            ((BindSetting)this.setting).setValue(KeyStorage.mouseButtonToBind(button));
            this.listening = false;
            return true;
        }
        if (button == 0 && this.isHovered(mouseX, mouseY, boxX, boxY, boxW, boxH)) {
            this.listening = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.listening) {
            return false;
        }
        if (keyCode == 256 || keyCode == 261) {
            ((BindSetting)this.setting).setValue(-999);
        } else {
            ((BindSetting)this.setting).setValue(keyCode);
        }
        this.listening = false;
        return true;
    }
}

