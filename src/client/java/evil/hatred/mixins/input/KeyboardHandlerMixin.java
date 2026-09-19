package evil.hatred.mixins.input;

import evil.hatred.api.event.events.client.KeyEvent;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardHandlerMixin {
	@Inject(method = "onKey", at = @At("HEAD"))
	private void onKeyPress(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
		if (MinecraftClient.getInstance().player == null) {
			return;
		}

		KeyEvent.INSTANCE.call(new KeyEvent.Data(key, action, false));
	}
}

