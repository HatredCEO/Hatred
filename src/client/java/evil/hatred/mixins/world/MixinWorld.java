package evil.hatred.mixins.world;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import evil.hatred.client.modules.impl.render.Ambience;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(World.class)
public class MixinWorld {
    @ModifyReturnValue(method = "getRainGradient", at = @At("RETURN"))
    private float onGetRainGradient(float original) {
        return Ambience.getInstance().modifyRainGradient(original);
    }

    @ModifyReturnValue(method = "getThunderGradient", at = @At("RETURN"))
    private float onGetThunderGradient(float original) {
        return Ambience.getInstance().modifyThunderGradient(original);
    }
}
