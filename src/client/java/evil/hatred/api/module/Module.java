package evil.hatred.api.module;

import evil.hatred.api.system.backend.Configurable;
import evil.hatred.api.system.interfaces.QuickImports;
import evil.hatred.client.modules.impl.other.Sounds;

public abstract class Module extends Configurable implements QuickImports {
    private final String name;
    private final String description;
    private final Category category;
    private int bind;
    private boolean enabled;

    protected Module() {
        ModuleRegister data = this.getClass().getAnnotation(ModuleRegister.class);
        if (data != null) {
            this.name = data.name();
            this.description = data.description();
            this.category = data.category();
            this.bind = data.bind();
            return;
        }

        throw new IllegalStateException("No @ModuleRegister for " + this.getClass().getName());
    }

    public boolean hasBind() {
        return this.bind != -999;
    }

    public void toggle() {
        this.setEnabled(!this.enabled, false);
    }

    public void setEnabled(boolean newState) {
        this.setEnabled(newState, false);
    }

    public void setEnabled(boolean newState, boolean config) {
        if (this.enabled == newState) {
            return;
        }
        this.enabled = newState;
        if (this.enabled) {
            this.onEnable();
            this.onEvent();
        } else {
            this.onDisable();
            this.removeAllEvents();
        }
        Sounds.getInstance().playModuleToggleSound(this, this.enabled);
    }

    public abstract void onEvent();

    public void onEnable() {
    }

    public void onDisable() {
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public Category getCategory() {
        return this.category;
    }

    public int getBind() {
        return this.bind;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setBind(int bind) {
        this.bind = bind;
    }
}
