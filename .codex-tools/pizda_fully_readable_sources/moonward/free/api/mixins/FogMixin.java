package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.modules.impl.render.Ambience;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.FogShape;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BackgroundRenderer.class})
public class FogMixin {
   @Inject(
      method = {"applyFog"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private static void onApplyFog(Camera camera, BackgroundRenderer.FogType fogType, Vector4f color, float viewDistance, boolean thickenFog, float tickDelta, CallbackInfoReturnable<Fog> cir) {
      try {
         if (Moonward.instance == null) {
            return;
         }

         if (Moonward.instance.moduleManager == null) {
            return;
         }

         Ambience var7 = (Ambience)Moonward.instance.moduleManager.getList(Ambience.class);
         if (var7 != null && var7.isEnabled() && var7.isBooleanSetting()) {
            float var8 = var7.getSliderSetting();
            Fog var9 = new Fog(var8 * 0.25F, var8, FogShape.SPHERE, color.x, color.y, color.z, color.w);
            cir.setReturnValue(var9);
         }
      } catch (Exception var10) {
      }

   }
}
