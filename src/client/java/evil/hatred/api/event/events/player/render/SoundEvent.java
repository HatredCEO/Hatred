package evil.hatred.api.event.events.player.render;

import evil.hatred.api.event.events.Event;
import lombok.Generated;
import net.minecraft.client.sound.SoundInstance;

public class SoundEvent extends Event<SoundEvent.SoundEventData> {
    private static final SoundEvent INSTANCE = new SoundEvent();

    @Generated
    public static SoundEvent getInstance() {
        return INSTANCE;
    }

    public static class SoundEventData {
        private final SoundInstance sound;
        private float volume;

        public SoundEventData(SoundInstance sound, float volume) {
            this.sound = sound;
            this.volume = volume;
        }

        public SoundInstance sound() {
            return sound;
        }

        public float volume() {
            return volume;
        }

        public void volume(float volume) {
            this.volume = volume;
        }
    }
}
