package evil.hatred.api.module.setting;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * Двойной слайдер (диапазон значений Min - Max).
 * Наследуется от SliderSetting для максимальной совместимости со всеми GUI-системами клиента.
 */
public class RangeSetting extends SliderSetting {
    private float secondValue;

    public RangeSetting(String name) {
        super(name);
        this.secondValue = this.getValue() != null ? this.getValue() : 1.0f;
    }

    public RangeSetting values(float first, float second) {
        setValues(first, second);
        return this;
    }

    @Override
    public RangeSetting value(Float value) {
        super.value(value);
        if (this.secondValue < value) {
            this.secondValue = value;
        }
        return this;
    }

    @Override
    public RangeSetting range(float min, float max) {
        super.range(min, max);
        return this;
    }

    @Override
    public RangeSetting step(float step) {
        super.step(step);
        return this;
    }

    @Override
    public RangeSetting setVisible(Supplier<Boolean> condition) {
        return (RangeSetting) super.setVisible(condition);
    }

    @Override
    public RangeSetting onAction(Runnable action) {
        return (RangeSetting) super.onAction(action);
    }

    public void setFirstValue(float first) {
        float clampedFirst = Math.max(getMin(), Math.min(first, getMax()));
        setValue(clampedFirst);
        if (this.secondValue < clampedFirst) {
            this.secondValue = clampedFirst;
        }
        runAction();
    }

    public void setSecondValue(float second) {
        float clampedSecond = Math.max(getMin(), Math.min(second, getMax()));
        if (clampedSecond < getFirstValue()) {
            clampedSecond = getFirstValue();
        }
        this.secondValue = clampedSecond;
        runAction();
    }

    public void setValues(float first, float second) {
        float lo = Math.min(first, second);
        float hi = Math.max(first, second);
        setValue(Math.max(getMin(), Math.min(lo, getMax())));
        this.secondValue = Math.max(getMin(), Math.min(hi, getMax()));
        runAction();
    }

    public float getFirstValue() {
        return getValue() != null ? getValue() : getMin();
    }

    public float getSecondValue() {
        return this.secondValue >= getFirstValue() ? this.secondValue : getFirstValue();
    }

    /**
     * Возвращает случайное число из текущего выбранного диапазона [firstValue, secondValue].
     */
    public float getRandomValue() {
        float lo = getFirstValue();
        float hi = getSecondValue();
        if (Math.abs(hi - lo) < 1e-4f) {
            return lo;
        }
        return (float) ThreadLocalRandom.current().nextDouble(lo, hi);
    }
}
