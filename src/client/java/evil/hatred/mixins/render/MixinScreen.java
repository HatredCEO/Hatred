package evil.hatred.mixins.render;

import evil.hatred.api.event.events.render.ScreenRenderEvent;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class MixinScreen {
    @Inject(method = "renderWithTooltip", at = @At("TAIL"))
    private void onRenderWithTooltip(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ScreenRenderEvent.INSTANCE.call(new ScreenRenderEvent.Data(
                (Screen) (Object) this,
                context,
                mouseX,
                mouseY,
                delta
        ));
    }
}
