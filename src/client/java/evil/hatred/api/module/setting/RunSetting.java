/*
 * Decompiled with CFR 0.152.
 */
package evil.hatred.api.module.setting;

import evil.hatred.api.module.setting.Setting;
import java.util.function.Supplier;

public class RunSetting
extends Setting<Runnable> {
    public RunSetting(String name) {
        super(name);
    }

    public RunSetting value(Runnable value) {
        this.value = value;
        return this;
    }

    public RunSetting setVisible(Supplier<Boolean> condition) {
        return (RunSetting)super.setVisible(condition);
    }
}

