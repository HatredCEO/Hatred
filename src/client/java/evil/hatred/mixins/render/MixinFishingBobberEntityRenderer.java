package evil.hatred.mixins.render;

import evil.hatred.api.system.backend.SharedClass;
import evil.hatred.client.modules.impl.render.Removals;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.FishingBobberEntityRenderer;
import net.minecraft.entity.projectile.FishingBobberEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingBobberEntityRenderer.class)
public class MixinFishingBobberEntityRenderer {
    @Inject(method = "shouldRender(Lnet/minecraft/entity/projectile/FishingBobberEntity;Lnet/minecraft/client/render/Frustum;DDD)Z", at = @At("HEAD"), cancellable = true)
    private void hideHookedBobber(FishingBobberEntity bobber, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (SharedClass.player() != null && Removals.getInstance().isFishingRod() && bobber.getHookedEntity() == SharedClass.player()) {
            cir.setReturnValue(false);
        }
    }
}
