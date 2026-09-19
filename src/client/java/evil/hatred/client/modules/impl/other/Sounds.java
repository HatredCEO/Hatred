package evil.hatred.client.modules.impl.other;

import evil.hatred.api.module.Category;
import evil.hatred.api.module.Module;
import evil.hatred.api.module.ModuleRegister;
import evil.hatred.api.module.setting.ModeSetting;
import evil.hatred.api.module.setting.SliderSetting;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@ModuleRegister(name = "Sounds", category = Category.OTHER, description = "Воспроизводит выбранные звуки при определённых игровых событиях")
public class Sounds extends Module {
    private static final Sounds INSTANCE = new Sounds();
    private static final String NAMESPACE = "mre";
    private static final String MENU_MODULE_NAME = "Menu";

    private final ModeSetting sound = new ModeSetting("Sound")
            .value("Type 1")
            .values("Type 1", "Type 2", "Type 3", "Type 4")
            .onAction(() -> {
                if (this.isEnabled()) {
                    this.play(this.getSoundFile(true));
                }
            });

    private final SliderSetting volume = new SliderSetting("Volume")
            .value(0.25F)
            .range(0.0F, 1.0F)
            .step(0.05F);

    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Hatred-Sound-Thread");
        thread.setDaemon(true);
        return thread;
    });

    private Sounds() {
        this.addSettings(this.sound, this.volume);
    }

    public void playModuleToggleSound(Module module, boolean active) {
        if (!this.isEnabled()) {
            return;
        }

        if (MENU_MODULE_NAME.equals(module.getName())) {
            return;
        }

        this.play(this.getSoundFile(active));
    }

    @Override
    public void onEvent() {
    }

    public void play(String filename) {
        if (filename == null || filename.isEmpty() || mc.getResourceManager() == null) {
            return;
        }

        this.executor.execute(() -> this.playAsync(filename));
    }

    private void playAsync(String filename) {
        try {
            ResourceManager resourceManager = mc.getResourceManager();
            Identifier id = Identifier.of(NAMESPACE, "sounds/" + filename);
            InputStream inputStream = new BufferedInputStream(resourceManager.open(id));
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(inputStream);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            this.applyVolume(clip);
            clip.start();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                    try {
                        audioStream.close();
                    } catch (Exception ignored) {
                    }
                    try {
                        inputStream.close();
                    } catch (Exception ignored) {
                    }
                }
            });
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void applyVolume(Clip clip) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }

        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float value = Math.max(this.volume.getValue(), 1.0E-4F);
        float decibels = (float) (20.0D * Math.log10(value));
        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
    }

    private String getSoundFile(boolean active) {
        return switch (this.sound.getValue()) {
            case "Type 1" -> active ? "enable.wav" : "disable.wav";
            case "Type 2" -> active ? "enable1.wav" : "disable1.wav";
            case "Type 3" -> active ? "enable2.wav" : "disable2.wav";
            case "Type 4" -> active ? "enable3.wav" : "disable3.wav";
            default -> null;
        };
    }

    public static Sounds getInstance() {
        return INSTANCE;
    }
}
