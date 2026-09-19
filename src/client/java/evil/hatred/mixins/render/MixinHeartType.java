package evil.hatred.mixins.render;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import evil.hatred.client.modules.impl.render.Removals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.hud.InGameHud$HeartType")
public class MixinHeartType {
    @ModifyExpressionValue(method = "fromPlayerState", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;hasStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Z", ordinal = 1))
    private static boolean onFromPlayerState(boolean original) {
        return original && !Removals.getInstance().isBlackHearts();
    }
}
