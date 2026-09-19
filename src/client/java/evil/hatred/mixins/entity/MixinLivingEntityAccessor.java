package evil.hatred.mixins.entity;

import evil.hatred.api.system.interfaces.IJumpingCooldown;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntityAccessor implements IJumpingCooldown {
	@Override
	@Accessor("jumpingCooldown")
	public abstract void hatred$setJumpingCooldown(int cooldown);
}
