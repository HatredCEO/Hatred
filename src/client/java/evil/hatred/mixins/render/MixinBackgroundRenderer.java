package evil.hatred.mixins.render;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import evil.hatred.client.modules.impl.render.Ambience;
import evil.hatred.client.modules.impl.render.Removals;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class MixinBackgroundRenderer {
    @Inject(method = "getFogModifier(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/client/render/BackgroundRenderer$StatusEffectFogModifier;", at = @At("HEAD"), cancellable = true)
    private static void onGetFogModifier(Entity entity, float tickDelta, CallbackInfoReturnable<Object> cir) {
        if (!(entity instanceof LivingEntity living)) {
            return;
        }

        if (living.hasStatusEffect(StatusEffects.BLINDNESS) && Removals.getInstance().isBlindness()) {
            cir.setReturnValue(null);
            return;
        }

        if (living.hasStatusEffect(StatusEffects.DARKNESS) && Removals.getInstance().isDarkness()) {
            cir.setReturnValue(null);
        }
    }

    @ModifyReturnValue(method = "applyFog", at = @At("RETURN"))
    private static Fog onApplyFog(Fog original, @Local(argsOnly = true) Camera camera, @Local(argsOnly = true, ordinal = 0) float viewDistance) {
        return Ambience.getInstance().modifyFog(camera, viewDistance, original);
    }
}
