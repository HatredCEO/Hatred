/*
 * Decompiled with CFR 0.152.
 */
package evil.hatred.api.module.setting;

import evil.hatred.api.module.setting.Setting;
import java.util.function.Supplier;

public class StringSetting
extends Setting<String> {
    public StringSetting(String name) {
        super(name);
    }

    public StringSetting value(String value) {
        this.setValue(value);
        return this;
    }

    @Override
    public void setValue(String value) {
        String safeValue;
        String string = safeValue = value == null ? "" : value;
        if (this.sameValue(safeValue)) {
            return;
        }
        super.setValue(safeValue);
        this.runAction();
    }

    public StringSetting setVisible(Supplier<Boolean> condition) {
        return (StringSetting)super.setVisible(condition);
    }

    public StringSetting onAction(Runnable action) {
        return (StringSetting)super.onAction(action);
    }
}

