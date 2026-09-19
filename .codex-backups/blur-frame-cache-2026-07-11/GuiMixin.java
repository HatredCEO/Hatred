package evil.hatred.mixins.render;

import evil.hatred.api.event.events.render.Render2DEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class GuiMixin {
	@Inject(method = "render", at = @At("TAIL"))
	private void onRender(DrawContext graphics, RenderTickCounter deltaTracker, CallbackInfo ci) {
		if (MinecraftClient.getInstance().player == null) {
			return;
		}

		Render2DEvent.INSTANCE.call(new Render2DEvent.Data(
			graphics,
			deltaTracker.getTickDelta(false)
		));
	}
}

