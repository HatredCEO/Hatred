package moonward.free.api.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import moonward.free.Moonward;
import moonward.free.modules.impl.render.NoRender;
import net.minecraft.entity.LimbAnimator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({LimbAnimator.class})
public abstract class LimbAnimatorMixin {
   @ModifyReturnValue(
      method = {"getPos()F"},
      at = {@At("RETURN")}
   )
   public float getPos(float original) {
      return ((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting9.getObject() ? 0.0F : original;
   }

   @ModifyReturnValue(
      method = {"getPos(F)F"},
      at = {@At("RETURN")}
   )
   public float getPos2(float original) {
      return ((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting9.getObject() ? 0.0F : original;
   }

   @ModifyReturnValue(
      method = {"getSpeed()F"},
      at = {@At("RETURN")}
   )
   public float getSpeed(float original) {
      return ((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting9.getObject() ? 0.0F : original;
   }

   @ModifyReturnValue(
      method = {"getSpeed(F)F"},
      at = {@At("RETURN")}
   )
   public float getSpeed2(float original) {
      return ((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting9.getObject() ? 0.0F : original;
   }
}
