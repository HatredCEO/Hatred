package evil.hatred.mixins.render;

import evil.hatred.client.cosmetics.HeadCosmeticFeatureRenderer;
import evil.hatred.client.modules.impl.render.SantaHatFeatureRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class MixinPlayerEntityRenderer {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void addSantaHatFeature(EntityRendererFactory.Context context, boolean slim, CallbackInfo ci) {
        PlayerEntityRenderer renderer = (PlayerEntityRenderer) (Object) this;
        ((LivingEntityRendererAccessor) (Object) renderer)
                .hatred$addFeature(new SantaHatFeatureRenderer(renderer));
        ((LivingEntityRendererAccessor) (Object) renderer)
                .hatred$addFeature(new HeadCosmeticFeatureRenderer(renderer));
    }
}
