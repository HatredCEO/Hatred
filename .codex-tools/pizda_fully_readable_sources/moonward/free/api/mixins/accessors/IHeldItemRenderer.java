package moonward.free.api.mixins.accessors;

import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({HeldItemRenderer.class})
public interface IHeldItemRenderer {
   @Accessor("equipProgressMainHand")
   float getEquipProgressMainHand();

   @Accessor("prevEquipProgressMainHand")
   float getPrevEquipProgressMainHand();
}
