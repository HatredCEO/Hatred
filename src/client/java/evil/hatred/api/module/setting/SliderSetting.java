/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package evil.hatred.api.module.setting;

import evil.hatred.api.module.setting.Setting;
import java.util.function.Supplier;

public class SliderSetting
extends Setting<Float> {
    private float min = Float.MIN_VALUE;
    private float max = Float.MAX_VALUE;
    private float step = 1.0f;

    public SliderSetting(String name) {
        super(name);
    }

    public SliderSetting value(Float value) {
        this.setValue(value);
        return this;
    }

    @Override
    public void setValue(Float value) {
        if (this.sameValue(value)) {
            return;
        }
        super.setValue(value);
        this.runAction();
    }

    public SliderSetting setVisible(Supplier<Boolean> condition) {
        return (SliderSetting)super.setVisible(condition);
    }

    public SliderSetting onAction(Runnable action) {
        return (SliderSetting)super.onAction(action);
    }

    public SliderSetting range(float min, float max) {
        this.min = min;
        this.max = max;
        return this;
    }

    public SliderSetting step(float step) {
        this.step = step;
        return this;
    }
    public float getMin() {
        return this.min;
    }
    public float getMax() {
        return this.max;
    }
    public float getStep() {
        return this.step;
    }
}

