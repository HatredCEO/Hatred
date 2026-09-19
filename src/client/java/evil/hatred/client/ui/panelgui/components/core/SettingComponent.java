/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package evil.hatred.client.ui.panelgui.components.core;

import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.system.interfaces.QuickImports;
import net.minecraft.client.gui.DrawContext;

public abstract class SettingComponent<T extends Setting<?>>
implements QuickImports {
    protected final T setting;
    protected float x;
    protected float y;
    protected float width;
    protected float height;

    protected SettingComponent(T setting) {
        this.setting = setting;
        this.height = 15.0f;
    }

    public abstract void draw(DrawContext var1, float var2, float var3, float var4, float var5);

    public abstract boolean mouseClicked(float var1, float var2, int var3);

    public void mouseDragged(double mouseX, double mouseY, int button) {
    }

    public void mouseReleased(float mouseX, float mouseY, int button) {
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    public boolean charTyped(char chr, int modifiers) {
        return false;
    }

    protected boolean isHovered(float mouseX, float mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public void setX(float x) {
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getHeight() {
        return this.height;
    }

    public T getSetting() {
        return this.setting;
    }
}

