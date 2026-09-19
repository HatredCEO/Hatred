package evil.hatred.mixins.render;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

@Mixin(value = GameMenuScreen.class, priority = 500)
public abstract class MixinGameMenuScreen {
    @Inject(method = "init", at = @At("TAIL"))
    private void hatred$removeFiguraPauseButtonOnInit(CallbackInfo ci) {
        hatred$removeFiguraPauseButton();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void hatred$removeFiguraPauseButtonBeforeRender(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        hatred$removeFiguraPauseButton();
    }

    private void hatred$removeFiguraPauseButton() {
        Screen screen = (Screen) (Object) this;
        ScreenAccessor accessor = (ScreenAccessor) screen;
        for (Element child : new ArrayList<>(screen.children())) {
            if (hatred$isFiguraPauseButton(child)) {
                accessor.hatred$remove(child);
            }
        }
    }

    private static boolean hatred$isFiguraPauseButton(Element child) {
        String className = child.getClass().getName();
        return className.startsWith("org.figuramc.figura.mixin.gui.PauseScreenMixin$")
                || className.startsWith("org.figuramc.figura.gui.widgets.");
    }
}
