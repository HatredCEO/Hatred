package moonward.free.api.mixins;

import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientStartedEvent;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.events.impl.ClientTickEvent;
import moonward.free.utils.math.MathUtil01;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftClient.class})
public abstract class MinecraftClientMixin {
   @Unique
   private long lastHookTime = Util.getMeasuringTimeNano();
   @Unique
   private int accumulatedCalls = 0;

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   public void tick(CallbackInfo ci) {
      if (Moonward.instance != null && Moonward.instance.eventHandler != null) {
         Moonward.instance.eventHandler.post(new ClientStopEvent());
      }

      MathUtil01.getIndex();
   }

   @Inject(
      method = {"tick"},
      at = {@At("RETURN")}
   )
   public void tickEnd(CallbackInfo ci) {
      if (Moonward.instance != null && Moonward.instance.eventHandler != null) {
         Moonward.instance.eventHandler.post(new ClientStartedEvent());
      }

   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void render(boolean tick, CallbackInfo ci) {
      long var3 = Util.getMeasuringTimeNano();
      long var5 = var3 - this.lastHookTime;
      this.accumulatedCalls += (int)(var5 / 4166666L);
      this.lastHookTime += (long)this.accumulatedCalls * 4166666L;

      for(this.accumulatedCalls = Math.min(this.accumulatedCalls, 240); this.accumulatedCalls > 0; --this.accumulatedCalls) {
         if (Moonward.instance != null && Moonward.instance.eventHandler != null) {
            Moonward.instance.eventHandler.post(new ClientTickEvent());
         }
      }

   }
}
