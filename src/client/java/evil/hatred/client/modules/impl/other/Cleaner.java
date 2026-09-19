package evil.hatred.client.modules.impl.other;

import evil.hatred.Hatred;
import evil.hatred.api.command.CommandManager;
import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleManager;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.BindSetting;
import evil.hatred.api.module.setting.Setting;
import evil.hatred.api.system.backend.ClientInfo;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@ModuleRegister(name = "Cleaner", category = Category.OTHER)
public class Cleaner extends Module {
    private static final Cleaner INSTANCE = new Cleaner();
    private static final int RESTORE_PRESS_COUNT = 5;
    private static final long RESTORE_TIMEOUT_NANOS = 5_000_000_000L;
    private final Path stateFile = Paths.get(ClientInfo.CONFIG_PATH_MAIN, ".cleaned");
    private boolean cleaned;
    private int restoreKeyPresses;
    private long firstRestoreKeyPressNanos;

    private Cleaner() {
    }

    @Override
    public void onEnable() {
        this.createStateFile();
        this.cleaned = true;
        this.resetRestoreSequence();
        Hatred.getInstance().saveBeforeCleaner();
        this.applyCleanedState();
        this.setEnabled(false);
    }

    public void restorePersistentState() {
        if (!Files.exists(this.stateFile)) {
            return;
        }

        this.cleaned = true;
        this.resetRestoreSequence();
        Hatred.getInstance().saveBeforeCleaner();
        this.applyCleanedState();
    }

    public boolean handleKeyPress(int key, int action, boolean mouse) {
        if (!this.cleaned) {
            return false;
        }

        if (!mouse && action == GLFW.GLFW_PRESS && key == GLFW.GLFW_KEY_Z) {
            long now = System.nanoTime();
            if (this.restoreKeyPresses == 0 || now - this.firstRestoreKeyPressNanos > RESTORE_TIMEOUT_NANOS) {
                this.restoreKeyPresses = 1;
                this.firstRestoreKeyPressNanos = now;
            } else {
                this.restoreKeyPresses++;
            }

            if (this.restoreKeyPresses >= RESTORE_PRESS_COUNT) {
                this.restoreNormalState();
            }
        }

        return true;
    }

    private void applyCleanedState() {
        CommandManager.getInstance().setCommandsEnabled(false);

        for (Module module : ModuleManager.getInstance().getModules()) {
            module.setBind(-999);
            clearBindSettings(module);

            if (module != this && module.isEnabled()) {
                module.setEnabled(false);
            }
        }
    }

    private void restoreNormalState() {
        try {
            Files.deleteIfExists(this.stateFile);
        } catch (IOException exception) {
            System.err.printf("Failed to remove Cleaner state: %s%n", exception.getMessage());
            return;
        }

        this.cleaned = false;
        this.resetRestoreSequence();
        Hatred.getInstance().loadAutoConfig();
    }

    private void resetRestoreSequence() {
        this.restoreKeyPresses = 0;
        this.firstRestoreKeyPressNanos = 0L;
    }

    private void createStateFile() {
        try {
            Files.createDirectories(this.stateFile.getParent());
            if (!Files.exists(this.stateFile)) {
                Files.createFile(this.stateFile);
            }
        } catch (IOException exception) {
            System.err.printf("Failed to persist Cleaner state: %s%n", exception.getMessage());
        }
    }

    @Override
    public void onEvent() {
    }

    private void clearBindSettings(Module module) {
        for (Setting<?> setting : module.getSettings()) {
            if (setting instanceof BindSetting bindSetting) {
                bindSetting.setValue(-999);
            }
        }
    }

    public static Cleaner getInstance() {
        return INSTANCE;
    }
}
