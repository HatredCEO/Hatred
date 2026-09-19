package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.api.events.impl.rotations.RotationEvent;
import moonward.free.api.mixins.accessors.ICamera;
import moonward.free.modules.impl.render.NoRender;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({Camera.class})
public abstract class CameraMixin {
   @Redirect(
      method = {"update"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"
)
   )
   private void redirectSetRotation(Camera instance, float yaw, float pitch, BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta) {
      RotationEvent var9 = new RotationEvent(yaw, pitch, tickDelta);
      Moonward.instance.eventHandler.post(var9);
      float var10 = var9.getFloatValue();
      float var11 = var9.getFloatValue2();
      if (thirdPerson && inverseView) {
         var10 += 180.0F;
         var11 = -var11;
      }

      ((ICamera)instance).setCustomRotation(var10, var11);
   }

   @ModifyArgs(
      method = {"update"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/Camera;moveBy(FFF)V",
   ordinal = 0
)
   )
   public void update2(Args args) {
      if (((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting10.getObject()) {
         args.set(0, -3.5F);
      }

   }

   @Inject(
      method = {"clipToSpace"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void clipToSpace(float f, CallbackInfoReturnable<Float> cir) {
      if (((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).isEnabled() && (Boolean)((NoRender)Moonward.instance.moduleManager.getList(NoRender.class)).booleanSetting10.getObject()) {
         cir.setReturnValue(3.5F);
      }

   }
}
