/*
 * Decompiled with CFR 0.152.
 */
package evil.hatred.api.module.setting;

import evil.hatred.api.module.setting.Setting;
import java.awt.Color;
import java.util.function.Supplier;

public class ColorSetting
extends Setting<Color> {
    public ColorSetting(String name) {
        super(name);
    }

    public ColorSetting value(Color value) {
        this.setValue(value);
        return this;
    }

    @Override
    public void setValue(Color value) {
        if (this.sameValue(value)) {
            return;
        }
        super.setValue(value);
        this.runAction();
    }

    public ColorSetting setVisible(Supplier<Boolean> condition) {
        return (ColorSetting)super.setVisible(condition);
    }

    public ColorSetting onAction(Runnable action) {
        return (ColorSetting)super.onAction(action);
    }
}

