package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.modules.impl.render.NameTags;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityRenderer.class})
public abstract class EntityRendererMixin<T extends Entity> {
   @Inject(
      method = {"getDisplayName"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void getDisplayName(T entity, CallbackInfoReturnable<Text> cir) {
      if (((NameTags)Moonward.instance.moduleManager.getList(NameTags.class)).isEnabled() && entity instanceof PlayerEntity) {
         cir.setReturnValue((Object)null);
      }

   }
}
