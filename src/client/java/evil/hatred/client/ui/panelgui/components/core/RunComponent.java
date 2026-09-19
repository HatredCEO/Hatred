/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package evil.hatred.client.ui.panelgui.components.core;

import evil.hatred.api.module.setting.RunSetting;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import evil.hatred.client.modules.impl.render.Themes;
import evil.hatred.client.ui.panelgui.components.core.SettingComponent;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;

public class RunComponent
extends SettingComponent<RunSetting> {
    public RunComponent(RunSetting setting) {
        super(setting);
        this.height = 16.0f;
    }

    @Override
    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        int textAlpha = (int)(parentAlpha * 255.0f);
        int buttonAlpha = (int)(parentAlpha * 170.0f);
        int borderAlpha = (int)(parentAlpha * 40.0f);
        float buttonX = this.x + 8.0f;
        float buttonY = this.y + 1.0f;
        float buttonWidth = this.width - 16.0f;
        float buttonHeight = this.height - 2.0f;
        RenderUtil.RECT.draw(context.getMatrices(), buttonX, buttonY, buttonWidth, buttonHeight, 3.0f, new Color(255, 255, 255, borderAlpha));
        RenderUtil.RECT.draw(context.getMatrices(), buttonX, buttonY, buttonWidth, buttonHeight, 3.0f, Themes.getAccentColor(buttonAlpha));
        float fontSize = 7.0f;
        String text = ((RunSetting)this.setting).getName();
        float textWidth = Fonts.PS_REGULAR.getWidth(text, fontSize);
        float textX = buttonX + buttonWidth / 2.0f - textWidth / 2.0f;
        float textY = buttonY + buttonHeight / 2.0f - 3.7f;
        Fonts.PS_REGULAR.drawText(context.getMatrices(), text, textX, textY, fontSize, new Color(255, 255, 255, textAlpha));
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (button == 0 && this.isHovered(mouseX, mouseY, this.x + 8.0f, this.y + 1.0f, this.width - 16.0f, this.height - 2.0f)) {
            Runnable action = (Runnable)((RunSetting)this.setting).getValue();
            if (action != null) {
                action.run();
            }
            return true;
        }
        return false;
    }
}

