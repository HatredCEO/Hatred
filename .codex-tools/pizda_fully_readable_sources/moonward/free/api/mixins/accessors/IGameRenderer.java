package moonward.free.api.mixins.accessors;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({GameRenderer.class})
public interface IGameRenderer {
   @Invoker("getFov")
   float getFov$drug(Camera var1, float var2, boolean var3);
}
