package moonward.free.modules.impl.combat.aura.modes;

import moonward.free.modules.impl.combat.aura.AbstractAuraRotation;
import moonward.free.modules.impl.combat.aura.AuraSettings;
import moonward.free.utils.rotations.RotationUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class VanillaRotation extends AbstractAuraRotation {
   public void updateRotation(LivingEntity target, AuraSettings config) {
      Vec3d var3 = this.getAimPoint(target, config);
      Vec2f var4 = RotationUtil.createVec2f02(var3);
      float var5 = var4.x;
      float var6 = var4.y;
      this.applyRotation(var5, var6, config, target);
   }
}
