package evil.hatred.mixins.other;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import evil.hatred.api.event.events.player.render.SoundEvent;
import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSoundInstance.class)
public abstract class MixinAbstractSoundInstance {
    @ModifyReturnValue(method = "getVolume", at = @At("RETURN"))
    private float onGetVolume(float original) {
        SoundEvent.SoundEventData event = new SoundEvent.SoundEventData((SoundInstance) this, original);
        SoundEvent.getInstance().call(event);
        return event.volume();
    }
}
