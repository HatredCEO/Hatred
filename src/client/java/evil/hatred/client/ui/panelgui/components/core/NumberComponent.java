/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.util.Mth
 */
package evil.hatred.client.ui.panelgui.components.core;

import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.utils.render.RenderUtil;
import evil.hatred.api.utils.render.fonts.Fonts;
import evil.hatred.client.modules.impl.render.Themes;
import evil.hatred.client.ui.panelgui.components.core.SettingComponent;
import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public class NumberComponent
extends SettingComponent<SliderSetting> {
    private boolean dragging = false;
    private float targetValue;
    private float animatedValue;
    private static final float ANIMATION_SPEED = 0.8f;
    private static final float SLIDER_HEIGHT = 4.0f;
    private static final float CIRCLE_RADIUS = 4.0f;

    public NumberComponent(SliderSetting setting) {
        super(setting);
        this.height = 20.0f;
        this.targetValue = ((Float)setting.getValue()).floatValue();
        this.animatedValue = ((Float)setting.getValue()).floatValue();
    }

    @Override
    public void draw(DrawContext context, float mouseX, float mouseY, float partialTicks, float parentAlpha) {
        float currentValue;
        this.targetValue = currentValue = ((Float)((SliderSetting)this.setting).getValue()).floatValue();
        float lerpFactor = MathHelper.clamp((float)(0.8f * partialTicks), (float)0.0f, (float)1.0f);
        float currentValueForRender = this.animatedValue = MathHelper.lerp((float)lerpFactor, (float)this.animatedValue, (float)this.targetValue);
        int baseAlpha = (int)(parentAlpha * 255.0f);
        int sliderBgAlpha = (int)(parentAlpha * 45.0f);
        int accentAlpha = (int)(parentAlpha * 255.0f);
        int textAlpha = (int)(parentAlpha * 255.0f);
        int valueAlpha = (int)(parentAlpha * 170.0f);
        float sliderX = this.x + 10.0f;
        float sliderWidth = this.width - 20.0f;
        float sliderY = this.y + 10.0f;
        int scale = Math.max(0, new BigDecimal(Float.toString(((SliderSetting)this.setting).getStep())).stripTrailingZeros().scale());
        String valueStr = new BigDecimal(Float.toString(currentValue)).setScale(scale, RoundingMode.HALF_UP).toPlainString();
        float valueWidth = Fonts.PS_REGULAR.getWidth(valueStr, 7.0f);
        float valueX = this.x + this.width - valueWidth - 10.0f;
        float textY = this.y - 1.0f;
        int nameColor = new Color(255, 255, 255, textAlpha).getRGB();
        Color valueBackgroundColor = Themes.getAccentColor(valueAlpha);
        int valueColor = this.getContrastTextColor(valueBackgroundColor, textAlpha).getRGB();
        float padding = 2.0f;
        RenderUtil.RECT.draw(context.getMatrices(), valueX - 2.0f, textY - 2.0f + 1.0f, valueWidth + 4.0f, 10.0f, 1.0f, valueBackgroundColor);
        Fonts.PS_REGULAR.drawText(context.getMatrices(), ((SliderSetting)this.setting).getName(), this.x + 10.0f, textY, 7.0f, new Color(nameColor, true));
        Fonts.PS_REGULAR.drawText(context.getMatrices(), valueStr, valueX, textY, 7.0f, new Color(valueColor, true));
        int bgColor = new Color(255, 255, 255, sliderBgAlpha).getRGB();
        RenderUtil.RECT.draw(context.getMatrices(), sliderX, sliderY - 0.5f, sliderWidth, 5.0f, 1.0f, new Color(bgColor, true));
        float range = ((SliderSetting)this.setting).getMax() - ((SliderSetting)this.setting).getMin();
        float percentage = range == 0.0f ? 0.0f : (currentValueForRender - ((SliderSetting)this.setting).getMin()) / range;
        float filledWidth = sliderWidth * percentage;
        RenderUtil.RECT.draw(context.getMatrices(), sliderX, sliderY, filledWidth, 4.0f, 1.0f, Themes.getAccentColor(accentAlpha));
        float circleCenterX = sliderX + filledWidth - 4.0f;
        float circleCenterY = sliderY + 2.0f - 4.0f;
        int circleColor = new Color(255, 255, 255, baseAlpha).getRGB();
        RenderUtil.RECT.draw(context.getMatrices(), circleCenterX, circleCenterY, 8.0f, 8.0f, 3.0f, new Color(circleColor, true));
    }

    private Color getContrastTextColor(Color background, int alpha) {
        int luminance = (int)(0.299 * (double)background.getRed() + 0.587 * (double)background.getGreen() + 0.114 * (double)background.getBlue());
        if (luminance >= 150) {
            return new Color(30, 30, 30, alpha);
        }
        return new Color(245, 245, 245, alpha);
    }

    @Override
    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        float hitAreaX = this.x + 10.0f - 4.0f;
        float hitAreaWidth = this.width - 20.0f + 8.0f;
        float hitAreaY = this.y;
        float hitAreaHeight = this.height;
        if (button == 0 && this.isHovered(mouseX, mouseY, hitAreaX, hitAreaY, hitAreaWidth, hitAreaHeight)) {
            this.dragging = true;
            this.updateValue(mouseX);
            return true;
        }
        return false;
    }

    @Override
    public void mouseDragged(double mouseX, double mouseY, int button) {
        if (this.dragging && button == 0) {
            this.updateValue((float)mouseX);
        }
    }

    @Override
    public void mouseReleased(float mouseX, float mouseY, int button) {
        if (button == 0) {
            this.dragging = false;
        }
    }

    private void updateValue(float mouseX) {
        float sliderX = this.x + 10.0f;
        float sliderWidth = this.width - 20.0f;
        float min = ((SliderSetting)this.setting).getMin();
        float max = ((SliderSetting)this.setting).getMax();
        float percentage = MathHelper.clamp((float)((mouseX - sliderX) / sliderWidth), (float)0.0f, (float)1.0f);
        float calculatedValue = min + (max - min) * percentage;
        float increment = ((SliderSetting)this.setting).getStep();
        if (increment > 0.0f) {
            BigDecimal inc = new BigDecimal(Float.toString(increment)).stripTrailingZeros();
            int scale = Math.max(0, inc.scale());
            BigDecimal bdNum = new BigDecimal(Float.toString(calculatedValue));
            calculatedValue = bdNum.divide(inc, 0, RoundingMode.HALF_UP).multiply(inc).setScale(scale, RoundingMode.HALF_UP).floatValue();
        }
        calculatedValue = MathHelper.clamp((float)calculatedValue, (float)min, (float)max);
        if (Math.abs(((Float)((SliderSetting)this.setting).getValue()).floatValue() - calculatedValue) > 1.0E-4f) {
            ((SliderSetting)this.setting).setValue(Float.valueOf(calculatedValue));
        }
        this.targetValue = calculatedValue;
    }
}

