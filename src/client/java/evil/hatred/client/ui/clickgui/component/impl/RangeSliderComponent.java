package evil.hatred.client.ui.clickgui.component.impl;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import evil.hatred.api.module.setting.RangeSetting;
import evil.hatred.client.ui.clickgui.component.Component;
import evil.hatred.api.utils.clickgui.render.helper.HoverUtil;
import evil.hatred.api.utils.clickgui.render.math.Animation;
import evil.hatred.api.utils.clickgui.render.math.Easing;
import evil.hatred.api.utils.clickgui.render.msdf.Fonts;
import evil.hatred.api.utils.clickgui.render.providers.ColorProvider;
import evil.hatred.api.utils.clickgui.render.renderers.DrawUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class RangeSliderComponent extends Component {
    private final RangeSetting setting;
    private boolean dragMin;
    private boolean dragMax;
    private final Animation minAnimation = new Animation(Easing.QUINTIC_OUT, 100);
    private final Animation maxAnimation = new Animation(Easing.QUINTIC_OUT, 100);

    public RangeSliderComponent(RangeSetting setting) {
        this.setting = setting;
    }

    private int getDecimalPlaces(float step) {
        if (step <= 0) return 2;
        BigDecimal inc = new BigDecimal(Float.toString(step)).stripTrailingZeros();
        return Math.max(0, inc.scale());
    }

    private double round(double num, float increment) {
        if (increment <= 0 || Double.isNaN(num) || Double.isInfinite(num)) {
            return num;
        }
        BigDecimal inc = new BigDecimal(Float.toString(increment)).stripTrailingZeros();
        int scale = Math.max(0, inc.scale());
        BigDecimal bdNum = new BigDecimal(Double.toString(num));
        BigDecimal rounded = bdNum.divide(inc, 0, RoundingMode.HALF_UP).multiply(inc);
        return rounded.setScale(scale, RoundingMode.HALF_UP).doubleValue();
    }

    private String formatNumber(float value) {
        int scale = getDecimalPlaces(setting.getStep());
        BigDecimal val = new BigDecimal(Float.toString(value));
        return val.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        float alpha = Math.min(getAlphaAnimSetting().getValue(), 1);
        int alphaInt = (int) (255 * alpha);

        float trackWidth = width - 9f;
        float trackX = x + 3.5f;
        float trackY = y + 14f;

        if (dragMin) {
            double val = (mouseX - trackX) / trackWidth * (setting.getMax() - setting.getMin()) + setting.getMin();
            float clamped = (float) MathHelper.clamp(round(val, setting.getStep()), setting.getMin(), setting.getSecondValue());
            setting.setFirstValue(clamped);
        } else if (dragMax) {
            double val = (mouseX - trackX) / trackWidth * (setting.getMax() - setting.getMin()) + setting.getMin();
            float clamped = (float) MathHelper.clamp(round(val, setting.getStep()), setting.getFirstValue(), setting.getMax());
            setting.setSecondValue(clamped);
        }

        String numberText = formatNumber(setting.getFirstValue()) + " - " + formatNumber(setting.getSecondValue());

        float minPos = (float) (trackWidth * (setting.getFirstValue() - setting.getMin()) / (setting.getMax() - setting.getMin()));
        float maxPos = (float) (trackWidth * (setting.getSecondValue() - setting.getMin()) / (setting.getMax() - setting.getMin()));

        minAnimation.run(minPos);
        maxAnimation.run(maxPos);

        // Название настройки
        DrawUtil.drawText(Fonts.SFREGULAR.get(), setting.getName(), x + 4.5f, y + 3f,
                ColorProvider.setAlpha(ColorProvider.getColorText(), alphaInt), 6.5f, 0.6f, 1.0f, trackWidth);

        // Диапазон значений (1.30 - 1.80)
        DrawUtil.drawText(Fonts.SFREGULAR.get(), numberText, x + width - 4.5f - Fonts.SFREGULAR.get().getWidth(numberText, 6.5f), y + 1f,
                ColorProvider.setAlpha(ColorProvider.getColorInactiveText(), alphaInt), 6.5f);

        // Фоновый трек
        DrawUtil.drawRound(x + 3f, trackY - 3.5f, trackWidth + 1, 4, 1f, ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), (int) (100 * alpha)));
        DrawUtil.drawRound(trackX, trackY - 3, trackWidth, 3, 1f, ColorProvider.setAlpha(ColorProvider.getColorSliderWindow(), alphaInt));

        // Заполненная полоса между двумя ползунками
        float fillStart = MathHelper.clamp(minAnimation.getValue(), 0, trackWidth);
        float fillEnd = MathHelper.clamp(maxAnimation.getValue(), 0, trackWidth);
        float fillWidth = Math.max(0, fillEnd - fillStart);

        int sliderColor = ColorProvider.setAlpha(ColorProvider.getColorSlider(), alphaInt);
        int sliderDark = ColorProvider.rgba(
                (int) (((ColorProvider.getColorSlider() >> 16) & 0xFF) * 0.25f),
                (int) (((ColorProvider.getColorSlider() >> 8) & 0xFF) * 0.25f),
                (int) ((ColorProvider.getColorSlider() & 0xFF) * 0.25f),
                alphaInt
        );

        if (fillWidth > 0) {
            DrawUtil.drawRound(trackX + fillStart, trackY - 3.5f, fillWidth, 4, 1f, sliderDark, sliderColor);
        }

        // Левый ползунок (Min)
        float circleMinX = trackX + fillStart;
        DrawUtil.drawRound(circleMinX - 2.5f, trackY - 4f, 5, 5, 1.75f, ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alphaInt));

        // Правый ползунок (Max)
        float circleMaxX = trackX + fillEnd;
        DrawUtil.drawRound(circleMaxX - 2.5f, trackY - 4f, 5, 5, 1.75f, ColorProvider.setAlpha(ColorProvider.getColorSliderCircle(), alphaInt));

        setHeight(15);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (HoverUtil.isHovered(mouseX, mouseY, x + 3f, y + 8f, width - 6f, 8f) && button == 0) {
            float trackWidth = width - 9f;
            float trackX = x + 3.5f;

            float minPos = trackX + (float) (trackWidth * (setting.getFirstValue() - setting.getMin()) / (setting.getMax() - setting.getMin()));
            float maxPos = trackX + (float) (trackWidth * (setting.getSecondValue() - setting.getMin()) / (setting.getMax() - setting.getMin()));

            double distToMin = Math.abs(mouseX - minPos);
            double distToMax = Math.abs(mouseX - maxPos);

            if (distToMin <= distToMax) {
                dragMin = true;
                dragMax = false;
                double val = (mouseX - trackX) / trackWidth * (setting.getMax() - setting.getMin()) + setting.getMin();
                setting.setFirstValue((float) MathHelper.clamp(round(val, setting.getStep()), setting.getMin(), setting.getSecondValue()));
            } else {
                dragMax = true;
                dragMin = false;
                double val = (mouseX - trackX) / trackWidth * (setting.getMax() - setting.getMin()) + setting.getMin();
                setting.setSecondValue((float) MathHelper.clamp(round(val, setting.getStep()), setting.getFirstValue(), setting.getMax()));
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        dragMin = false;
        dragMax = false;
    }

    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            dragMin = false;
            dragMax = false;
        }
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
