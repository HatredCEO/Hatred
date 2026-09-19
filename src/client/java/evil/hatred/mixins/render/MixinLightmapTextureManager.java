package evil.hatred.mixins.render;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import evil.hatred.client.modules.impl.render.Removals;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightmapTextureManager.class)
public class MixinLightmapTextureManager {
    @ModifyReturnValue(method = "getDarknessFactor", at = @At("RETURN"))
    private float onGetDarknessFactor(float original) {
        return Removals.getInstance().isDarkness() ? 0.0f : original;
    }
}
