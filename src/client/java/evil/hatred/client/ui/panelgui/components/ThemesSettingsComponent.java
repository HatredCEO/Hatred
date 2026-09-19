/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package evil.hatred.client.ui.panelgui.components;

import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.RunSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.module.setting.StringSetting;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.client.modules.impl.render.Themes;
import evil.hatred.client.ui.panelgui.components.core.BindComponent;
import evil.hatred.client.ui.panelgui.components.core.BooleanComponent;
import evil.hatred.client.ui.panelgui.components.core.ColorPickerComponent;
import evil.hatred.client.ui.panelgui.components.core.ModeComponent;
import evil.hatred.client.ui.panelgui.components.core.ModeListComponent;
import evil.hatred.client.ui.panelgui.components.core.NumberComponent;
import evil.hatred.client.ui.panelgui.components.core.RunComponent;
import evil.hatred.client.ui.panelgui.components.core.SettingComponent;
import evil.hatred.client.ui.panelgui.components.core.TextComponent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public class ThemesSettingsComponent
implements QuickImports {
    private final List<SettingComponent<?>> settingComponents = new ArrayList();
    private float x;
    private float y;
    private float width;
    private static final float PADDING_TOP = 4.0f;
    private static final float PADDING_BOTTOM = 4.0f;

    public ThemesSettingsComponent(Themes module) {
        for (Setting<?> setting : module.getSettings()) {
            if (setting instanceof BooleanSetting) {
                BooleanSetting boolSetting = (BooleanSetting)setting;
                this.settingComponents.add(new BooleanComponent(boolSetting));
                continue;
            }
            if (setting instanceof BindSetting) {
                BindSetting bindSetting = (BindSetting)setting;
                this.settingComponents.add(new BindComponent(bindSetting));
                continue;
            }
            if (setting instanceof ColorSetting) {
                ColorSetting colorSetting = (ColorSetting)setting;
                this.settingComponents.add(new ColorPickerComponent(colorSetting));
                continue;
            }
            if (setting instanceof SliderSetting) {
                SliderSetting sliderSetting = (SliderSetting)setting;
                this.settingComponents.add(new NumberComponent(sliderSetting));
                continue;
            }
            if (setting instanceof ModeSetting) {
                ModeSetting modeSetting = (ModeSetting)setting;
                this.settingComponents.add(new ModeComponent(modeSetting));
                continue;
            }
            if (setting instanceof MultiBooleanSetting) {
                MultiBooleanSetting multiBooleanSetting = (MultiBooleanSetting)setting;
                this.settingComponents.add(new ModeListComponent(multiBooleanSetting));
                continue;
            }
            if (setting instanceof RunSetting) {
                RunSetting runSetting = (RunSetting)setting;
                this.settingComponents.add(new RunComponent(runSetting));
                continue;
            }
            if (!(setting instanceof StringSetting)) continue;
            StringSetting stringSetting = (StringSetting)setting;
            this.settingComponents.add(new TextComponent(stringSetting));
        }
    }

    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        int bgAlpha = (int)(parentAlpha * 170.0f);
        RenderUtil.RECT.draw(context.getMatrices(), this.x, this.y, this.width, this.getHeight(), 6.0f, Themes.getPanelBackgroundColor(bgAlpha));
        float currentY = this.y + 4.0f;
        for (SettingComponent<?> component : this.settingComponents) {
            if (!((Setting)component.getSetting()).isVisible()) continue;
            component.setX(this.x);
            component.setY(currentY);
            component.setWidth(this.width);
            component.draw(context, mouseX, mouseY, partialTicks, parentAlpha);
            currentY += component.getHeight();
        }
    }

    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        for (SettingComponent<?> component : this.settingComponents) {
            if (!((Setting)component.getSetting()).isVisible() || !component.mouseClicked(mouseX, mouseY, button)) continue;
            return true;
        }
        return false;
    }

    public void mouseDragged(double mouseX, double mouseY, int button) {
        for (SettingComponent<?> component : this.settingComponents) {
            if (!((Setting)component.getSetting()).isVisible()) continue;
            component.mouseDragged(mouseX, mouseY, button);
        }
    }

    public void mouseReleased(float mouseX, float mouseY, int button) {
        for (SettingComponent<?> component : this.settingComponents) {
            if (!((Setting)component.getSetting()).isVisible()) continue;
            component.mouseReleased(mouseX, mouseY, button);
        }
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (SettingComponent<?> component : this.settingComponents) {
            if (!((Setting)component.getSetting()).isVisible() || !component.keyPressed(keyCode, scanCode, modifiers)) continue;
            return true;
        }
        return false;
    }

    public boolean charTyped(char chr, int modifiers) {
        for (SettingComponent<?> component : this.settingComponents) {
            if (!((Setting)component.getSetting()).isVisible() || !component.charTyped(chr, modifiers)) continue;
            return true;
        }
        return false;
    }

    public float getHeight() {
        float total = 8.0f;
        for (SettingComponent<?> component : this.settingComponents) {
            component.setWidth(this.width);
            if (!((Setting)component.getSetting()).isVisible()) continue;
            total += component.getHeight();
        }
        return total;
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
}

