package evil.hatred.mixins.render;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Element;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Screen.class)
public interface ScreenAccessor {
    @Invoker("clearChildren")
    void hatred$clearChildren();

    @Invoker("remove")
    void hatred$remove(Element element);
}
