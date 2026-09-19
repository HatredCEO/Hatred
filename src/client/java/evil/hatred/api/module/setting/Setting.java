/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package evil.hatred.api.module.setting;

import java.util.Objects;
import java.util.function.Supplier;

public abstract class Setting<T> {
    protected String name;
    protected T value;
    protected Supplier<Boolean> visibilityCondition = () -> true;
    protected Runnable action;

    public Setting(String name) {
        this.name = name;
    }

    public Setting<T> setVisible(Supplier<Boolean> condition) {
        this.visibilityCondition = condition;
        return this;
    }

    public void runAction() {
        if (this.action != null) {
            this.action.run();
        }
    }

    protected boolean sameValue(T newValue) {
        return Objects.equals(this.value, newValue);
    }

    public Setting<T> onAction(Runnable action) {
        this.action = action;
        return this;
    }

    public boolean isVisible() {
        return this.visibilityCondition.get();
    }

    public abstract Setting<T> value(T var1);
    public String getName() {
        return this.name;
    }
    public T getValue() {
        return this.value;
    }
    public Supplier<Boolean> getVisibilityCondition() {
        return this.visibilityCondition;
    }
    public Runnable getAction() {
        return this.action;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setValue(T value) {
        this.value = value;
    }
    public void setVisibilityCondition(Supplier<Boolean> visibilityCondition) {
        this.visibilityCondition = visibilityCondition;
    }
    public void setAction(Runnable action) {
        this.action = action;
    }
}

