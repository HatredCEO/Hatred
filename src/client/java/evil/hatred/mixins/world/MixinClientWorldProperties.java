package evil.hatred.mixins.world;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import evil.hatred.client.modules.impl.render.Ambience;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientWorld.Properties.class)
public class MixinClientWorldProperties {
    @ModifyReturnValue(method = "getTimeOfDay", at = @At("RETURN"))
    private long onGetTimeOfDay(long original) {
        return Ambience.getInstance().modifyTimeOfDay(original);
    }
}
