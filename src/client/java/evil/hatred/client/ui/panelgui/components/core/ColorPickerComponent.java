/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 */
package evil.hatred.client.ui.panelgui.components.core;

import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import evil.hatred.client.ui.clickgui.ColorPickerWindow;
import evil.hatred.client.ui.panelgui.components.core.SettingComponent;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public class ColorPickerComponent
extends SettingComponent<ColorSetting> {
    public ColorPickerComponent(ColorSetting setting) {
        super(setting);
        this.height = 16.0f;
    }

    @Override
    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        int textAlpha = (int)(parentAlpha * 255.0f);
        int borderAlpha = (int)(parentAlpha * 45.0f);
        float textX = this.x + 10.0f;
        float textY = this.y + 3.0f;
        Fonts.PS_REGULAR.drawText(context.getMatrices(), ((ColorSetting)this.setting).getName(), textX, textY, 7.0f, new Color(255, 255, 255, textAlpha));
        Color current = (Color)((ColorSetting)this.setting).getValue();
        int colorAlpha = (int)(parentAlpha * (float)Math.max(current.getAlpha(), 140));
        Color previewColor = new Color(current.getRed(), current.getGreen(), current.getBlue(), colorAlpha);
        float previewW = 18.0f;
        float previewH = 10.0f;
        float previewX = this.x + this.width - previewW - 10.0f;
        float previewY = this.y + (this.height - previewH) / 2.0f;
        RenderUtil.RECT.draw(context.getMatrices(), previewX - 1.0f, previewY - 1.0f, previewW + 2.0f, previewH + 2.0f, 2.0f, new Color(255, 255, 255, borderAlpha));
        RenderUtil.RECT.draw(context.getMatrices(), previewX, previewY, previewW, previewH, 2.0f, previewColor);
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (button == 0 && this.isHovered(mouseX, mouseY, this.x, this.y, this.width, this.height)) {
            Screen parent = ColorPickerComponent.mc.currentScreen;
            mc.setScreen((Screen)new ColorPickerWindow((ColorSetting)this.setting, parent));
            return true;
        }
        return false;
    }
}

