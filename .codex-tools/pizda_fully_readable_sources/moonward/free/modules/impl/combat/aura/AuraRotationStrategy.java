package moonward.free.modules.impl.combat.aura;

import net.minecraft.entity.LivingEntity;

public interface AuraRotationStrategy {
   void updateRotation(LivingEntity var1, AuraSettings var2);

   void resetRotation();
}
