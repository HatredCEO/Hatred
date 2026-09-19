package moonward.free.modules.impl.movement;

import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.movement.MovementUtil02;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
   public final SliderSetting sliderSetting = new SliderSetting("Сила буста", 8.0F, 1.0F, 20.0F, 0.1F);
   public final SliderSetting sliderSetting2 = new SliderSetting("Радиус цели", 3.0F, 0.5F, 10.0F, 0.1F);
   public final SliderSetting sliderSetting3 = new SliderSetting("Радиус контакта", 0.5F, 0.1F, 2.0F, 0.1F);
   public final BooleanSetting booleanSetting = new BooleanSetting("Только игроки", true);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("Только в движении", true);
   public final BooleanSetting booleanSetting3 = new BooleanSetting("Только с Aura", false);
   public final BooleanSetting booleanSetting4 = new BooleanSetting("Предикт", true);
   public final SliderSetting sliderSetting4 = new SliderSetting("Сила предикта", 2.0F, 0.1F, 10.0F, 0.1F);
   public final BooleanSetting booleanSetting5 = new BooleanSetting("Замедлять ротацию", true);

   public Speed() {
      super("Speed", ModuleCategory.MOVEMENT);
   }

   @EventHandler
   public void getBooleanSetting3(ClientStopEvent event) {
      if (!isInputBlocked()) {
         if ((Boolean)this.booleanSetting3.getObject()) {
            Aura var2 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
            if (var2 == null || !var2.isEnabled() || var2.getTarget() == null) {
               return;
            }
         }

         int var11 = 0;
         Box var3 = client.player.getBoundingBox().expand((double)(Float)this.sliderSetting3.getObject());

         for(Entity var5 : client.world.getEntities()) {
            if (this.isBooleanSetting(var5) && var3.intersects(var5.getBoundingBox())) {
               ++var11;
            }
         }

         if (var11 > 0) {
            if (!(Boolean)this.booleanSetting2.getObject() || MovementUtil02.checkCondition01()) {
               double var12 = (double)(Float)this.sliderSetting.getObject() * 0.01 * (double)var11;
               if (!(var12 <= 0.0)) {
                  Entity var6 = this.createEntity01((Float)this.sliderSetting2.getObject());
                  if (var6 != null) {
                     Vec3d var7 = var6.getPos();
                     if ((Boolean)this.booleanSetting4.getObject()) {
                        Vec3d var8 = var6.getVelocity();
                        double var9 = var8.x * var8.x + var8.z * var8.z;
                        if (var9 > 1.0E-4) {
                           var7 = var7.add(var8.x * (double)(Float)this.sliderSetting4.getObject(), 0.0, var8.z * (double)(Float)this.sliderSetting4.getObject());
                        }
                     }

                     double[] var13 = this.getValues01(client.player.getPos(), var7, var12);
                     client.player.addVelocity(var13[0], 0.0, var13[1]);
                  }
               }
            }
         }
      }
   }

   public Entity createEntity01(float maxRange) {
      Entity var2 = null;
      double var3 = 1.7976931348623157E308;
      double var5 = (double)(maxRange * maxRange);

      for(Entity var8 : client.world.getEntities()) {
         if (this.isBooleanSetting(var8)) {
            double var9 = var8.getX() - client.player.getX();
            double var11 = var8.getZ() - client.player.getZ();
            double var13 = var9 * var9 + var11 * var11;
            if (var13 <= var5 && var13 < var3) {
               var3 = var13;
               var2 = var8;
            }
         }
      }

      return var2;
   }

   public boolean isBooleanSetting(Entity entity) {
      if (entity == client.player) {
         return false;
      } else if ((Boolean)this.booleanSetting.getObject() && !(entity instanceof PlayerEntity)) {
         return false;
      } else {
         return entity instanceof LivingEntity || entity instanceof BoatEntity;
      }
   }

   public double[] getValues01(Vec3d from, Vec3d to, double speedValue) {
      double var5 = to.x - from.x;
      double var7 = to.z - from.z;
      double var9 = Math.sqrt(var5 * var5 + var7 * var7);
      return var9 == 0.0 ? new double[]{0.0, 0.0} : new double[]{var5 / var9 * speedValue, var7 / var9 * speedValue};
   }
}
