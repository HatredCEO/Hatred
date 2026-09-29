package evil.hatred.client.ui.deltagui;

import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.module.setting.BooleanSetting;
import evil.hatred.api.module.setting.ColorSetting;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.MultiBooleanSetting;
import evil.hatred.api.module.setting.RunSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.module.setting.SliderSetting;
import evil.hatred.api.module.setting.StringSetting;
import evil.hatred.api.system.backend.KeyStorage;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class DeltaSettingComponent {
    private final Setting<?> setting;
    private final Animation visibleAnimation = new Animation(Easing.CIRC_IN, 240);
    private final Animation activationAnimation = new Animation(Easing.CIRC_IN, 240);
    private final Map<String, Animation> optionAnimations = new HashMap<>();
    private float x;
    private float y;
    private float width;
    private float height = 11.0f;
    private boolean dragging;
    private boolean binding;
    private boolean focused;

    DeltaSettingComponent(Setting<?> setting) {
        this.setting = setting;
        if (setting instanceof ModeSetting mode) {
            for (String option : mode.getModes()) {
                optionAnimations.put(option, new Animation(Easing.CIRC_IN, 200));
            }
        }
        if (setting instanceof MultiBooleanSetting multi) {
            for (BooleanSetting option : multi.getValue()) {
                optionAnimations.put(option.getName(), new Animation(Easing.CIRC_IN, 200));
            }
        }
    }

    void setBounds(float x, float y, float width) {
        this.x = x;
        this.y = y;
        this.width = width;
    }

    void render(DrawContext context, double mouseX, double mouseY, float delta, float alpha) {
        MatrixStack matrices = context.getMatrices();
        if (!setting.isVisible() && visibleAnimation.getValue() <= 0.0f) {
            return;
        }
        if (setting instanceof BooleanSetting option) {
            renderBoolean(matrices, option, mouseX, mouseY, alpha);
        } else if (setting instanceof ModeSetting option) {
            renderMode(matrices, option, alpha);
        } else if (setting instanceof SliderSetting option) {
            renderSlider(matrices, option, mouseX, alpha);
        } else if (setting instanceof MultiBooleanSetting option) {
            renderMulti(matrices, option, alpha);
        } else if (setting instanceof ColorSetting option) {
            renderColor(matrices, option, alpha);
        } else if (setting instanceof BindSetting option) {
            renderBind(matrices, option, alpha);
        } else if (setting instanceof StringSetting option) {
            renderString(matrices, option, alpha);
        } else if (setting instanceof RunSetting) {
            renderButton(matrices, alpha);
        } else {
            renderLabel(matrices, setting.getName(), x, y, alpha);
            height = 11.0f;
        }
    }

    private void renderBoolean(MatrixStack matrices, BooleanSetting option, double mouseX, double mouseY, float alpha) {
        activationAnimation.run(Boolean.TRUE.equals(option.getValue()));
        float value = activationAnimation.getValue();
        float centerY = y + 5.5f;
        boolean hovered = HoverUtil.isHovered(mouseX, mouseY, x, y, width, 11.0f);
        renderLabel(matrices, option.getName(), x, y, alpha);
        float boxX = x + width - 11.0f;
        DeltaDraw.round(matrices, boxX, centerY - 5.5f, 11.0f, 11.0f, 3.0f,
                DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, 0.039215688f * alpha));
        DeltaDraw.round(matrices, boxX, centerY - 5.5f, 11.0f, 11.0f, 3.0f, 0.5f,
                DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_SMALL, 0.019607844f * alpha));
        String icon = value > 0.5f ? "m" : "u";
        float size = value > 0.5f ? 9.0f : 6.0f;
        int color = value > 0.5f ? ColorProvider.rgba(130, 220, 150, 255) : ColorProvider.rgba(200, 25, 25, 255);
        float iconWidth = DeltaFonts.width(Fonts.DELTA_ICONS.get(), icon, size);
        DeltaFonts.draw(matrices, Fonts.DELTA_ICONS.get(), icon, boxX + (11.0f - iconWidth) / 2.0f,
                DeltaFonts.centeredY(Fonts.DELTA_ICONS.get(), icon, size, centerY), size, DeltaPanel.applyAlpha(color, alpha));
        if (hovered) {
            DeltaDraw.round(matrices, boxX, centerY - 5.5f, 11.0f, 11.0f, 3.0f,
                    DeltaPanel.applyAlpha(ColorProvider.rgba(255, 255, 255, 255), 0.02f * alpha));
        }
        height = 11.0f;
    }

    private void renderMode(MatrixStack matrices, ModeSetting option, float alpha) {
        renderLabel(matrices, option.getName(), x, y, alpha);
        float chipX = x;
        float chipY = y + 11.5f;
        for (String mode : option.getModes()) {
            float chipWidth = DeltaFonts.width(Fonts.DELTA_ONEST.get(), mode, 6.25f) + 6.0f;
            if (chipX + chipWidth > x + width) {
                chipX = x;
                chipY += 12.0f;
            }
            Animation animation = optionAnimations.computeIfAbsent(mode, ignored -> new Animation(Easing.CIRC_IN, 200));
            animation.run(option.is(mode));
            float active = animation.getValue();
            DeltaDraw.round(matrices, chipX, chipY, chipWidth, 9.0f, 2.0f,
                    DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, ((5.0f + 65.0f * active) / 255.0f) * alpha));
            DeltaDraw.round(matrices, chipX, chipY, chipWidth, 9.0f, 2.0f, 0.5f,
                    DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_SMALL, 0.019607844f * alpha));
            int textColor = ColorProvider.interpolateColor(DeltaPanel.TEXT_DISABLED, DeltaPanel.TEXT, active);
            drawCenteredText(matrices, mode, chipX, chipY, chipWidth, 9.0f, 6.25f, DeltaPanel.applyAlpha(textColor, alpha));
            chipX += chipWidth + 3.0f;
        }
        height = chipY + 9.0f - y;
    }

    private void renderSlider(MatrixStack matrices, SliderSetting option, double mouseX, float alpha) {
        if (dragging) {
            updateSlider(option, mouseX);
        }
        float min = option.getMin();
        float max = option.getMax();
        float progress = MathHelper.clamp((option.getValue() - min) / (max - min), 0.0f, 1.0f);
        activationAnimation.setValue(activationAnimation.getValue() + (progress - activationAnimation.getValue()) * 0.45f);
        progress = activationAnimation.getValue();

        int scale = Math.max(0, new java.math.BigDecimal(Float.toString(option.getStep())).stripTrailingZeros().scale());
        String value = new java.math.BigDecimal(Float.toString(option.getValue())).setScale(scale, java.math.RoundingMode.HALF_UP).toPlainString();
        float boxWidth = DeltaFonts.width(Fonts.DELTA_ONEST.get(), value, 6.25f) + 6.0f;
        float boxHeight = 9.0f;
        float boxX = x + width - boxWidth;
        renderLabel(matrices, option.getName(), x, y + 0.5f, alpha);
        DeltaDraw.round(matrices, boxX, y, boxWidth, boxHeight, 2.0f,
                DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, 0.03137255f * alpha));
        DeltaDraw.round(matrices, boxX, y, boxWidth, boxHeight, 2.0f, 0.5f,
                DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_SMALL, 0.019607844f * alpha));
        drawCenteredText(matrices, value, boxX, y, boxWidth, boxHeight, 6.25f, DeltaPanel.applyAlpha(DeltaPanel.TEXT, alpha));

        float trackY = y + 13.0f;
        DeltaDraw.round(matrices, x, trackY, width, 3.0f, 0.75f,
                DeltaPanel.applyAlpha(ColorProvider.rgba(50, 52, 60, 255), 0.35f * alpha));
        DeltaDraw.round(matrices, x, trackY, width * progress, 3.0f, 0.75f,
                DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, alpha));
        DeltaDraw.round(matrices, x + (width - 6.0f) * progress, trackY - 1.5f, 6.0f, 6.0f, 2.0f,
                DeltaPanel.applyAlpha(DeltaPanel.TEXT, alpha));
        height = 18.0f;
    }

    private void renderMulti(MatrixStack matrices, MultiBooleanSetting option, float alpha) {
        renderLabel(matrices, option.getName(), x, y, alpha);
        float chipX = x;
        float chipY = y + 11.5f;
        List<BooleanSetting> values = option.getValue();
        for (BooleanSetting value : values) {
            float chipWidth = DeltaFonts.width(Fonts.DELTA_ONEST.get(), value.getName(), 6.25f) + 6.0f;
            if (chipX + chipWidth > x + width) {
                chipX = x;
                chipY += 12.0f;
            }
            Animation animation = optionAnimations.computeIfAbsent(value.getName(), ignored -> new Animation(Easing.CIRC_IN, 200));
            animation.run(Boolean.TRUE.equals(value.getValue()));
            float active = animation.getValue();
            DeltaDraw.round(matrices, chipX, chipY, chipWidth, 9.0f, 2.0f,
                    DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, ((5.0f + 65.0f * active) / 255.0f) * alpha));
            DeltaDraw.round(matrices, chipX, chipY, chipWidth, 9.0f, 2.0f, 0.5f,
                    DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_SMALL, 0.019607844f * alpha));
            drawCenteredText(matrices, value.getName(), chipX, chipY, chipWidth, 9.0f, 6.25f,
                    DeltaPanel.applyAlpha(ColorProvider.interpolateColor(DeltaPanel.TEXT_DISABLED, DeltaPanel.TEXT, active), alpha));
            chipX += chipWidth + 3.0f;
        }
        height = chipY + 9.0f - y;
    }

    private void renderColor(MatrixStack matrices, ColorSetting option, float alpha) {
        renderLabel(matrices, option.getName(), x, y, alpha);
        Color color = option.getValue();
        int argb = ColorProvider.rgba(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        DeltaDraw.round(matrices, x + width - 18.0f, y + 1.0f, 18.0f, 9.0f, 2.0f, DeltaPanel.applyAlpha(argb, alpha));
        DeltaDraw.round(matrices, x + width - 18.0f, y + 1.0f, 18.0f, 9.0f, 2.0f, 0.5f,
                DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_MEDIUM, 0.039215688f * alpha));
        height = 11.0f;
    }

    private void renderBind(MatrixStack matrices, BindSetting option, float alpha) {
        renderLabel(matrices, option.getName(), x, y, alpha);
        String text = binding ? "?" : KeyStorage.getBind(option.getValue());
        float boxWidth = Math.max(26.0f, DeltaFonts.width(Fonts.DELTA_ONEST.get(), text, 6.25f) + 8.0f);
        DeltaDraw.round(matrices, x + width - boxWidth, y, boxWidth, 9.0f, 2.0f,
                DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, 0.03137255f * alpha));
        DeltaDraw.round(matrices, x + width - boxWidth, y, boxWidth, 9.0f, 2.0f, 0.5f,
                DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_SMALL, 0.019607844f * alpha));
        drawCenteredText(matrices, text, x + width - boxWidth, y, boxWidth, 9.0f, 6.25f, DeltaPanel.applyAlpha(DeltaPanel.TEXT, alpha));
        height = 11.0f;
    }

    private void renderString(MatrixStack matrices, StringSetting option, float alpha) {
        renderLabel(matrices, option.getName(), x, y, alpha);
        float boxWidth = width * 0.48f;
        DeltaDraw.round(matrices, x + width - boxWidth, y, boxWidth, 10.0f, 2.0f,
                DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, 0.011764706f * alpha));
        DeltaDraw.round(matrices, x + width - boxWidth, y, boxWidth, 10.0f, 2.0f, 0.5f,
                DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_SMALL, 0.019607844f * alpha));
        String value = focused ? option.getValue() + "|" : option.getValue();
        DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), value, x + width - boxWidth + 4.0f, y + 1.8f,
                6.25f, DeltaPanel.applyAlpha(DeltaPanel.TEXT, alpha));
        height = 12.0f;
    }

    private void renderButton(MatrixStack matrices, float alpha) {
        DeltaDraw.round(matrices, x, y, width, 10.0f, 2.0f,
                DeltaPanel.applyAlpha(DeltaPanel.PRIMARY, 0.03137255f * alpha));
        DeltaDraw.round(matrices, x, y, width, 10.0f, 2.0f, 0.5f,
                DeltaPanel.applyAlpha(DeltaPanel.OUTLINE_SMALL, 0.019607844f * alpha));
        drawCenteredText(matrices, setting.getName(), x, y, width, 10.0f, 6.5f, DeltaPanel.applyAlpha(DeltaPanel.TEXT, alpha));
        height = 12.0f;
    }

    boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!setting.isVisible()) {
            return false;
        }
        if (setting instanceof BooleanSetting option && HoverUtil.isHovered(mouseX, mouseY, x, y, width, 11.0f) && button == 0) {
            option.toggle();
            return true;
        }
        if (setting instanceof ModeSetting option && button == 0) {
            float chipX = x;
            float chipY = y + 11.5f;
            for (String mode : option.getModes()) {
                float chipWidth = DeltaFonts.width(Fonts.DELTA_ONEST.get(), mode, 6.25f) + 6.0f;
                if (chipX + chipWidth > x + width) {
                    chipX = x;
                    chipY += 12.0f;
                }
                if (HoverUtil.isHovered(mouseX, mouseY, chipX, chipY, chipWidth, 9.0f)) {
                    option.setValue(mode);
                    return true;
                }
                chipX += chipWidth + 3.0f;
            }
        }
        if (setting instanceof SliderSetting option && HoverUtil.isHovered(mouseX, mouseY, x, y + 10.0f, width, 9.5f) && button == 0) {
            dragging = true;
            updateSlider(option, mouseX);
            return true;
        }
        if (setting instanceof MultiBooleanSetting option && button == 0) {
            float chipX = x;
            float chipY = y + 11.5f;
            for (BooleanSetting value : option.getValue()) {
                float chipWidth = DeltaFonts.width(Fonts.DELTA_ONEST.get(), value.getName(), 6.25f) + 6.0f;
                if (chipX + chipWidth > x + width) {
                    chipX = x;
                    chipY += 12.0f;
                }
                if (HoverUtil.isHovered(mouseX, mouseY, chipX, chipY, chipWidth, 9.0f)) {
                    value.toggle();
                    option.runAction();
                    return true;
                }
                chipX += chipWidth + 3.0f;
            }
        }
        if (setting instanceof BindSetting && HoverUtil.isHovered(mouseX, mouseY, x, y, width, 11.0f) && button == 0) {
            binding = true;
            return true;
        }
        if (setting instanceof StringSetting && HoverUtil.isHovered(mouseX, mouseY, x, y, width, 12.0f) && button == 0) {
            focused = true;
            return true;
        }
        focused = false;
        if (setting instanceof RunSetting option && HoverUtil.isHovered(mouseX, mouseY, x, y, width, 12.0f) && button == 0) {
            if (option.getValue() != null) {
                option.getValue().run();
            }
            return true;
        }
        return false;
    }

    void mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
    }

    boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding && setting instanceof BindSetting option) {
            option.setValue(keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE ? -999 : keyCode);
            binding = false;
            return true;
        }
        if (focused && setting instanceof StringSetting option) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) {
                focused = false;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !option.getValue().isEmpty()) {
                option.setValue(option.getValue().substring(0, option.getValue().length() - 1));
                return true;
            }
        }
        return false;
    }

    void setBinding(boolean binding) {
        this.binding = binding;
    }

    void setFocused(boolean focused) {
        this.focused = focused;
    }

    boolean charTyped(char chr, int modifiers) {
        if (focused && setting instanceof StringSetting option && !Character.isISOControl(chr)) {
            option.setValue(option.getValue() + chr);
            return true;
        }
        return false;
    }

    boolean isVisible() {
        return setting.isVisible() || visibleAnimation.getValue() > 0.0f;
    }

    void tickVisibility() {
        visibleAnimation.run(setting.isVisible());
    }

    float getVisibleValue() {
        return visibleAnimation.getValue();
    }

    float getHeight() {
        return height;
    }

    private void updateSlider(SliderSetting option, double mouseX) {
        float progress = MathHelper.clamp((float) ((mouseX - x) / width), 0.0f, 1.0f);
        float value = option.getMin() + (option.getMax() - option.getMin()) * progress;
        float step = option.getStep();
        if (step > 0.0f) {
            java.math.BigDecimal inc = new java.math.BigDecimal(Float.toString(step)).stripTrailingZeros();
            int scale = Math.max(0, inc.scale());
            java.math.BigDecimal bdNum = new java.math.BigDecimal(Float.toString(value));
            float rounded = bdNum.divide(inc, 0, java.math.RoundingMode.HALF_UP).multiply(inc).setScale(scale, java.math.RoundingMode.HALF_UP).floatValue();
            option.setValue(MathHelper.clamp(rounded, option.getMin(), option.getMax()));
        } else {
            option.setValue(MathHelper.clamp(value, option.getMin(), option.getMax()));
        }
    }

    private void renderLabel(MatrixStack matrices, String text, float x, float y, float alpha) {
        DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), text, x, y + 0.5f,
                6.5f, DeltaPanel.applyAlpha(DeltaPanel.TEXT, alpha));
    }

    private void drawCenteredText(MatrixStack matrices, String text, float x, float y, float width, float height, float size, int color) {
        float textWidth = DeltaFonts.width(Fonts.DELTA_ONEST.get(), text, size);
        DeltaFonts.draw(matrices, Fonts.DELTA_ONEST.get(), text, x + (width - textWidth) / 2.0f,
                DeltaFonts.centeredY(Fonts.DELTA_ONEST.get(), text, size, y + height / 2.0f) - 0.75f, size, color);
    }
}
