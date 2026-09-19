/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package evil.hatred.client.ui.panelgui;

import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import evil.hatred.api.utils.render.fonts.Icons;
import evil.hatred.client.modules.impl.render.Themes;
import java.awt.Color;
import net.minecraft.client.gui.DrawContext;

public class SearchComponent
implements QuickImports {
    private float x = 0.0f;
    private float y = 0.0f;
    private float width = 190.0f;
    private float height = 24.0f;
    private String text = "";
    private boolean focused = false;

    public void setX(float x) {
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

    public void init() {
        this.text = "";
        this.focused = false;
    }

    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        int displayColor;
        Object display;
        boolean showCaret;
        int rectAlpha = (int)(parentAlpha * 175.0f);
        int textAlpha = (int)(parentAlpha * 255.0f);
        int accentAlpha = (int)(parentAlpha * 130.0f);
        int textColor = new Color(220, 220, 220, textAlpha).getRGB();
        int placeholderColor = new Color(160, 160, 160, textAlpha).getRGB();
        RenderUtil.RECT.draw(context.getMatrices(), this.x, this.y, this.width, this.height, 6.0f, Themes.getPanelBackgroundColor(rectAlpha));
        float iconSize = 9.0f;
        float iconX = this.x + 8.0f;
        float iconY = this.y + (this.height - iconSize) / 2.0f - 0.2f;
        Fonts.ICONS.drawText(context.getMatrices(), Icons.SEARCH.getLetter(), iconX, iconY, iconSize, Themes.getAccentColor(accentAlpha));
        boolean bl = showCaret = this.focused && System.currentTimeMillis() / 400L % 2L == 0L;
        if (this.text.isEmpty() && !this.focused) {
            display = "Search...";
            displayColor = placeholderColor;
        } else {
            display = showCaret ? this.text + "|" : this.text;
            displayColor = textColor;
        }
        Fonts.PS_REGULAR.drawText(context.getMatrices(), (String)display, this.x + 24.0f, this.y + this.height / 2.0f - 4.0f, 7.0f, new Color(displayColor, true));
    }

    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        if (mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height) {
            this.focused = true;
            return true;
        }
        this.focused = false;
        return false;
    }

    public boolean mouseReleased(float mouseX, float mouseY, int button) {
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.focused) {
            return false;
        }
        if (keyCode == 256) {
            this.focused = false;
            return true;
        }
        if (keyCode == 257 || keyCode == 335) {
            this.focused = false;
            return true;
        }
        if (keyCode == 259) {
            if (!this.text.isEmpty()) {
                this.text = this.text.substring(0, this.text.length() - 1);
            }
            return true;
        }
        return false;
    }

    public boolean charTyped(char codePoint, int modifiers) {
        if (!this.focused) {
            return false;
        }
        if (Character.isISOControl(codePoint)) {
            return false;
        }
        this.text = this.text + codePoint;
        return true;
    }

    public String getText() {
        return this.text;
    }
}

