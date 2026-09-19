/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package evil.hatred.client.ui.panelgui.components;

import evil.hatred.api.module.Module;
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
import evil.hatred.api.utils.render.fonts.Fonts;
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
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public class ModuleComponent
implements QuickImports {
    private static final float MODULE_NAME_SIZE = 8.0f;
    private final Module module;
    private final List<SettingComponent<?>> settingComponents = new ArrayList();
    private final String moduleName;
    private final String moduleNameLower;
    private final float moduleNameWidth;
    private float x;
    private float y;
    private float width;
    private final float height = 18.0f;
    private boolean binding = false;
    private boolean expanded = false;
    private float animatedHeight = 18.0f;

    public ModuleComponent(Module module) {
        this.module = module;
        this.moduleName = module.getName();
        this.moduleNameLower = this.moduleName.toLowerCase();
        this.moduleNameWidth = Fonts.PS_REGULAR.getWidth(this.moduleName, 8.0f);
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

    public float updateAnimation(float partialTicks) {
        float targetHeight = this.getLayoutHeight();
        this.animatedHeight += (targetHeight - this.animatedHeight) * 0.1f * (1.0f - partialTicks);
        if (Math.abs(targetHeight - this.animatedHeight) < 0.1f) {
            this.animatedHeight = targetHeight;
        }
        return this.animatedHeight;
    }

    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        int rectAlpha = (int)(parentAlpha * 170.0f);
        int borderAlpha = (int)(parentAlpha * 45.0f);
        int textAlpha = (int)(parentAlpha * 255.0f);
        float targetHeight = this.getLayoutHeight();
        float animFactor = targetHeight == 18.0f ? 0.0f : Math.min(1.0f, (this.animatedHeight - 18.0f) / (targetHeight - 18.0f));
        float settingsAlpha = parentAlpha * animFactor;
        int borderColor = new Color(255, 255, 255, borderAlpha).getRGB();
        int textColor = new Color(220, 220, 220, textAlpha).getRGB();
        RenderUtil.RECT.draw(context.getMatrices(), this.x + 6.0f, this.y, this.width - 12.0f, this.animatedHeight, 4.0f, new Color(borderColor, true));
        RenderUtil.RECT.draw(context.getMatrices(), this.x + 6.0f, this.y, this.width - 12.0f, this.animatedHeight, 4.0f, this.module.isEnabled() ? Themes.getModuleEnabledColor(rectAlpha) : Themes.getModuleBaseColor(rectAlpha));
        float moduleNameX = this.x + this.width / 2.0f - this.moduleNameWidth / 2.0f;
        Fonts.PS_REGULAR.drawText(context.getMatrices(), this.moduleName, moduleNameX, this.y + 4.0f, 8.0f, new Color(textColor, true));
        if (!this.settingComponents.isEmpty()) {
            float dotsSize = 8.0f;
            float dotsY = this.y + 4.0f;
            Fonts.PS_REGULAR.drawText(context.getMatrices(), "...", this.x + this.width - 16.0f, dotsY, dotsSize, Themes.getAccentColor(textAlpha));
        }
        if (this.animatedHeight > 19.0f) {
            float settingY = this.y + 18.0f - 2.0f;
            for (SettingComponent<?> component : this.settingComponents) {
                if (!((Setting)component.getSetting()).isVisible()) continue;
                component.setX(this.x);
                component.setY(settingY);
                component.setWidth(this.width);
                component.draw(context, mouseX, mouseY, partialTicks, settingsAlpha);
                settingY += component.getHeight();
            }
        }
        if (this.binding) {
            int bindOverlayAlpha = (int)(parentAlpha * 145.0f);
            int bindTextColor = new Color(255, 255, 255, textAlpha).getRGB();
            float bindX = this.x + 6.0f;
            float bindY = this.y;
            float bindW = this.width - 12.0f;
            float bindH = 18.0f;
            RenderUtil.RECT.draw(context.getMatrices(), bindX, bindY, bindW, bindH, 4.0f, Themes.getAccentColor(bindOverlayAlpha));
            String text = "Press key or ESC";
            float textSize = 7.0f;
            float textWidth = Fonts.PS_BOLD.getWidth(text, textSize);
            float textX = bindX + bindW / 2.0f - textWidth / 2.0f;
            float textY = bindY + bindH / 2.0f - 3.5f;
            Fonts.PS_BOLD.drawText(context.getMatrices(), text, textX, textY, textSize, new Color(bindTextColor, true));
        }
    }

    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        boolean hovered = this.isHovered(mouseX, mouseY, this.x, this.y, this.width, 18.0f);
        if (this.binding) {
            this.module.setBind(evil.hatred.api.system.backend.KeyStorage.mouseButtonToBind(button));
            this.binding = false;
            return true;
        }
        if (hovered) {
            if (button == 0) {
                this.module.toggle();
                return true;
            }
            if (button == 1) {
                if (!this.settingComponents.isEmpty()) {
                    this.expanded = !this.expanded;
                }
                return true;
            }
            if (button == 2) {
                this.binding = true;
                return true;
            }
        }
        if (this.expanded) {
            for (SettingComponent<?> component : this.settingComponents) {
                if (!((Setting)component.getSetting()).isVisible() || !component.mouseClicked(mouseX, mouseY, button)) continue;
                return true;
            }
        }
        return false;
    }

    public void mouseDragged(double mouseX, double mouseY, int button) {
        if (this.expanded) {
            for (SettingComponent<?> component : this.settingComponents) {
                if (!((Setting)component.getSetting()).isVisible()) continue;
                component.mouseDragged(mouseX, mouseY, button);
            }
        }
    }

    public boolean mouseReleased(float mouseX, float mouseY, int button) {
        if (this.expanded) {
            for (SettingComponent<?> component : this.settingComponents) {
                if (!((Setting)component.getSetting()).isVisible()) continue;
                component.mouseReleased(mouseX, mouseY, button);
            }
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.binding) {
            if (keyCode == 256 || keyCode == 261) {
                this.module.setBind(-999);
            } else {
                this.module.setBind(keyCode);
            }
            this.binding = false;
            return true;
        }
        if (!this.expanded) {
            return false;
        }
        for (SettingComponent<?> component : this.settingComponents) {
            if (!((Setting)component.getSetting()).isVisible() || !component.keyPressed(keyCode, scanCode, modifiers)) continue;
            return true;
        }
        return false;
    }

    public boolean charTyped(char chr, int modifiers) {
        if (!this.expanded) {
            return false;
        }
        for (SettingComponent<?> component : this.settingComponents) {
            if (!((Setting)component.getSetting()).isVisible() || !component.charTyped(chr, modifiers)) continue;
            return true;
        }
        return false;
    }

    public float getLayoutHeight() {
        float totalHeight = 18.0f;
        if (this.expanded) {
            for (SettingComponent<?> component : this.settingComponents) {
                component.setWidth(this.width);
                if (!((Setting)component.getSetting()).isVisible()) continue;
                totalHeight += component.getHeight();
            }
        }
        return totalHeight;
    }

    private boolean isHovered(float mouseX, float mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public Module getModule() {
        return this.module;
    }

    public String getModuleNameLower() {
        return this.moduleNameLower;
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

    public float getAnimatedHeight() {
        return this.animatedHeight;
    }
}

