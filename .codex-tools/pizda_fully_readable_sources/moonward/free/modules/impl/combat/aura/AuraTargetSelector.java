package moonward.free.modules.impl.combat.aura;

import java.util.ArrayList;
import java.util.Comparator;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.network.EntityNetworkUtil;
import moonward.free.utils.rotations.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;

public class AuraTargetSelector implements MinecraftAccess {
   public final AuraSettings settings;

   public AuraTargetSelector(AuraSettings config) {
      this.settings = config;
   }

   public LivingEntity findTarget() {
      ArrayList var1 = new ArrayList();

      for(Entity var3 : client.world.getEntities()) {
         if (var3 instanceof LivingEntity var4) {
            if (this.isValidTarget(var4)) {
               var1.add(var4);
            }
         }
      }

      if (var1.isEmpty()) {
         return null;
      } else {
         switch ((Aura.TargetPriority)this.settings.targetPriority.getObject()) {
            case DISTANCE:
               var1.sort(Comparator.comparingDouble((entity) -> entity.getBoundingBox().getCenter().squaredDistanceTo(client.player.getEyePos())));
               break;
            case HEALTH:
               var1.sort(Comparator.comparingDouble(LivingEntity::getHealth));
               break;
            case ANGLE:
               var1.sort(Comparator.comparingDouble((entity) -> {
                  Vec2f var1 = RotationUtil.createVec2f02(entity.getBoundingBox().getCenter());
                  double var2 = (double)Math.abs(MathHelper.wrapDegrees(var1.x - client.player.getYaw()));
                  double var4 = (double)Math.abs(MathHelper.wrapDegrees(var1.y - client.player.getPitch()));
                  return var2 + var4;
               }));
            case NONE:
         }

         return var1.isEmpty() ? null : (LivingEntity)var1.get(0);
      }
   }

   public boolean isValidTarget(LivingEntity entity) {
      if (entity != null && entity != client.player) {
         if (!EntityNetworkUtil.isValidTarget(entity)) {
            return false;
         } else {
            float var2 = (Float)this.settings.attackDistance.getObject() + (Float)this.settings.aimDistance.getObject();
            if (client.player.isGliding()) {
               var2 = (Float)this.settings.elytraAimDistance.getObject();
            }

            return !(client.player.getEyePos().distanceTo(entity.getBoundingBox().getCenter()) > (double)var2);
         }
      } else {
         return false;
      }
   }
}
