package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.modules.impl.render.NoRender;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BackgroundRenderer.class})
public class BackgroundRendererMixin {
   @Inject(
      method = {"getFogModifier"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onGetFogModifier(Entity entity, float tickDelta, CallbackInfoReturnable<Object> cir) {
      NoRender var3 = (NoRender)Moonward.instance.moduleManager.getList(NoRender.class);
      if (var3 != null && var3.isEnabled() && (Boolean)var3.booleanSetting12.getObject() && entity instanceof LivingEntity var4) {
         if (var4.hasStatusEffect(StatusEffects.BLINDNESS) || var4.hasStatusEffect(StatusEffects.DARKNESS)) {
            cir.setReturnValue((Object)null);
         }
      }

   }
}
