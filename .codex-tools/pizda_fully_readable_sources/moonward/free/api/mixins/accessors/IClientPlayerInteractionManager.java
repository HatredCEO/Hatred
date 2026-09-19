package moonward.free.api.mixins.accessors;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({ClientPlayerInteractionManager.class})
public interface IClientPlayerInteractionManager {
   @Invoker("syncSelectedSlot")
   void syncSelectedSlot$drug();

   @Accessor("currentBreakingProgress")
   void currentBreaking(float var1);
}
