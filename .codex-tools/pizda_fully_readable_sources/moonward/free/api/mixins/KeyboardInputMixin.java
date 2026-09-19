package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.api.events.impl.MovementInputEvent;
import moonward.free.modules.impl.movement.NoSlow;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class KeyboardInputMixin extends Input {
   @Inject(
      method = {"tick"},
      at = {@At("RETURN")}
   )
   public void tick(CallbackInfo ci) {
      MovementInputEvent var2 = new MovementInputEvent(this.movementForward, this.movementSideways);
      Moonward.instance.eventHandler.post(var2);
      if (((NoSlow)Moonward.instance.moduleManager.getList(NoSlow.class)).isEnabled()) {
         NoSlow.perform01(var2);
      }

      this.movementForward = var2.getFloatValue();
      this.movementSideways = var2.getFloatValue2();
   }
}
