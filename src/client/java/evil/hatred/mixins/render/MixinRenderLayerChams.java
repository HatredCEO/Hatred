package evil.hatred.mixins.render;

import evil.hatred.client.render.ChamsRenderLayers;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderLayer.class)
public abstract class MixinRenderLayerChams {
    @Inject(method = "getArmorCutoutNoCull", at = @At("RETURN"), cancellable = true, require = 0)
    private static void armor(Identifier texture, CallbackInfoReturnable<RenderLayer> cir) {
        if (ChamsRenderLayers.armorActive()) cir.setReturnValue(ChamsRenderLayers.armor(texture));
    }

    @Inject(method = "getEntityCutout(Lnet/minecraft/util/Identifier;)Lnet/minecraft/client/render/RenderLayer;", at = @At("RETURN"), cancellable = true, require = 0)
    private static void cutout(Identifier texture, CallbackInfoReturnable<RenderLayer> cir) {
        replaceLayer(texture, cir);
    }

    @Inject(method = "getEntityCutoutNoCull(Lnet/minecraft/util/Identifier;)Lnet/minecraft/client/render/RenderLayer;", at = @At("RETURN"), cancellable = true, require = 0)
    private static void cutoutNoCull(Identifier texture, CallbackInfoReturnable<RenderLayer> cir) {
        replaceLayer(texture, cir);
    }

    @Inject(method = "getEntityCutoutNoCull(Lnet/minecraft/util/Identifier;Z)Lnet/minecraft/client/render/RenderLayer;", at = @At("RETURN"), cancellable = true, require = 0)
    private static void cutoutNoCull(Identifier texture, boolean outline, CallbackInfoReturnable<RenderLayer> cir) {
        replaceLayer(texture, cir);
    }

    @Inject(method = "getEntityCutoutNoCullZOffset(Lnet/minecraft/util/Identifier;)Lnet/minecraft/client/render/RenderLayer;", at = @At("RETURN"), cancellable = true, require = 0)
    private static void cutoutOffset(Identifier texture, CallbackInfoReturnable<RenderLayer> cir) {
        replaceLayer(texture, cir);
    }

    @Inject(method = "getEntityCutoutNoCullZOffset(Lnet/minecraft/util/Identifier;Z)Lnet/minecraft/client/render/RenderLayer;", at = @At("RETURN"), cancellable = true, require = 0)
    private static void cutoutOffset(Identifier texture, boolean outline, CallbackInfoReturnable<RenderLayer> cir) {
        replaceLayer(texture, cir);
    }

    @Inject(method = "getEntityTranslucent(Lnet/minecraft/util/Identifier;)Lnet/minecraft/client/render/RenderLayer;", at = @At("RETURN"), cancellable = true, require = 0)
    private static void translucent(Identifier texture, CallbackInfoReturnable<RenderLayer> cir) {
        replaceLayer(texture, cir);
    }

    @Inject(method = "getEntityTranslucent(Lnet/minecraft/util/Identifier;Z)Lnet/minecraft/client/render/RenderLayer;", at = @At("RETURN"), cancellable = true, require = 0)
    private static void translucent(Identifier texture, boolean outline, CallbackInfoReturnable<RenderLayer> cir) {
        replaceLayer(texture, cir);
    }

    private static void replaceLayer(Identifier texture, CallbackInfoReturnable<RenderLayer> cir) {
        if (ChamsRenderLayers.layerActive()) cir.setReturnValue(ChamsRenderLayers.layer(texture));
    }
}
