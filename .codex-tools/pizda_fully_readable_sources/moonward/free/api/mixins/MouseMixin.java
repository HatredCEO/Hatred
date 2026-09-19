package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.api.events.impl.rotations.MoveVectorEvent;
import moonward.free.modules.impl.combat.aura.modes.AssistRotation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.util.math.Smoother;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Mouse.class})
public abstract class MouseMixin {
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   private double cursorDeltaX;
   @Shadow
   private double cursorDeltaY;
   @Shadow
   private Smoother cursorXSmoother;
   @Shadow
   private Smoother cursorYSmoother;

   @Inject(
      method = {"onMouseButton"},
      at = {@At("HEAD")},
      cancellable = false
   )
   private void onMouseButton(long window, int button, int action, int mods, CallbackInfo ci) {
      try {
         if (this.client.player == null) {
            return;
         }

         int var8 = action == 1 ? 1 : 0;
         MouseButtonEvent var9 = new MouseButtonEvent(button, var8);
         Moonward.instance.eventHandler.post(var9);
      } catch (Exception var10) {
      }

   }

   @Inject(
      method = {"updateMouse"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onUpdateMouse(double timeDelta, CallbackInfo ci) {
      try {
         if (this.client.player == null) {
            return;
         }

         double var4 = (Double)this.client.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
         double var6 = var4 * var4 * var4 * 8.0;
         double var8;
         double var10;
         if (this.client.options.smoothCameraEnabled) {
            var8 = this.cursorXSmoother.smooth(this.cursorDeltaX * var6, timeDelta * var6);
            var10 = this.cursorYSmoother.smooth(this.cursorDeltaY * var6, timeDelta * var6);
         } else if (this.client.options.getPerspective().isFirstPerson() && this.client.player.isUsingSpyglass()) {
            this.cursorXSmoother.clear();
            this.cursorYSmoother.clear();
            var8 = this.cursorDeltaX * var4 * var4 * var4;
            var10 = this.cursorDeltaY * var4 * var4 * var4;
         } else {
            this.cursorXSmoother.clear();
            this.cursorYSmoother.clear();
            var8 = this.cursorDeltaX * var6;
            var10 = this.cursorDeltaY * var6;
         }

         int var12 = (Boolean)this.client.options.getInvertYMouse().getValue() ? -1 : 1;
         double var15 = var10 * (double)var12;
         MoveVectorEvent var17 = new MoveVectorEvent(var8, var15);
         Moonward.instance.eventHandler.post(var17);
         if (Math.abs(var8) > 0.01 || Math.abs(var15) > 0.01) {
            AssistRotation.timestamp3 = System.currentTimeMillis();
            AssistRotation.floatValue = (float)var8;
            AssistRotation.floatValue2 = (float)var15;
         }

         if (!var17.isCancelled()) {
            this.client.getTutorialManager().onUpdateMouse(var17.getDoubleValue(), var17.getDoubleValue2());
            this.client.player.changeLookDirection(var17.getDoubleValue(), var17.getDoubleValue2());
         }

         this.cursorDeltaX = 0.0;
         this.cursorDeltaY = 0.0;
         ci.cancel();
      } catch (Exception var18) {
      }

   }
}
