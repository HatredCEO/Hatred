package moonward.free.api.mixins;

import com.mojang.blaze3d.systems.RenderSystem;
import moonward.free.Moonward;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.modules.impl.render.NoRender;
import moonward.free.utils.world.WorldUtil04;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.ObjectAllocator;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
public abstract class WorldRendererMixin {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   public void render(ObjectAllocator allocator, RenderTickCounter tickCounter, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, Matrix4f positionMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
      WorldRenderEvent.Inner01 var9 = new WorldRenderEvent.Inner01(camera, positionMatrix, tickCounter);
      Moonward.instance.eventHandler.post(var9);
      WorldUtil04.matrix4f.set(positionMatrix);
      WorldUtil04.matrix4f2.set(RenderSystem.getProjectionMatrix());
      WorldUtil04.matrix4f3.set(RenderSystem.getModelViewMatrix());
   }

   @Inject(
      method = {"renderWeather"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderWeather(CallbackInfo ci) {
      NoRender var2 = (NoRender)Moonward.instance.moduleManager.getList(NoRender.class);
      if (var2 != null && var2.isEnabled() && (Boolean)var2.booleanSetting11.getObject()) {
         ci.cancel();
      }

   }
}
