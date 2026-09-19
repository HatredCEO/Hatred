package evil.hatred.mixins.input;

import evil.hatred.api.event.events.client.KeyEvent;
import evil.hatred.api.event.events.client.MouseScrollEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseHandlerMixin {
	@Inject(method = "onMouseButton", at = @At("HEAD"))
	private void onMousePress(long window, int button, int action, int modifiers, CallbackInfo ci) {
		if (MinecraftClient.getInstance().player == null) {
			return;
		}

		KeyEvent.INSTANCE.call(new KeyEvent.Data(button, action, true));
	}

	@Inject(method = "onMouseScroll", at = @At("HEAD"))
	private void onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
		if (MinecraftClient.getInstance().player == null) {
			return;
		}

		MouseScrollEvent.getInstance().call(new MouseScrollEvent.Data(horizontal, vertical));
	}
}

