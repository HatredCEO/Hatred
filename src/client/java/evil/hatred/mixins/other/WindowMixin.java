package evil.hatred.mixins.other;

import evil.hatred.api.event.events.other.FramebufferResizeEvent;
import evil.hatred.api.event.events.other.WindowResizeEvent;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class WindowMixin {
	@Shadow
	@Final
	private long handle;

	@Inject(method = "onWindowSizeChanged", at = @At("RETURN"))
	private void onResize(long resizedWindow, int width, int height, CallbackInfo ci) {
		if (resizedWindow == handle) {
			WindowResizeEvent.INSTANCE.call();
		}
	}

	@Inject(method = "onFramebufferSizeChanged", at = @At("RETURN"))
	private void onFramebufferResize(long resizedWindow, int width, int height, CallbackInfo ci) {
		if (resizedWindow == handle) {
			FramebufferResizeEvent.INSTANCE.call();
		}
	}
}

