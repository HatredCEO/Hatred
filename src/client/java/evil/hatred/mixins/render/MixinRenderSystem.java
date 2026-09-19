package evil.hatred.mixins.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import evil.hatred.client.modules.impl.render.Ambience;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSystem.class)
public class MixinRenderSystem {
    @Inject(method = "clearColor", at = @At("HEAD"), cancellable = true)
    private static void onClearColor(float red, float green, float blue, float alpha, CallbackInfo ci) {
        Ambience ambience = Ambience.getInstance();
        if (!ambience.isCustomFog()) {
            return;
        }

        float[] rgba = ambience.fogColorComponents();
        GlStateManager._clearColor(rgba[0], rgba[1], rgba[2], rgba[3]);
        ci.cancel();
    }
}
