package moonward.free.modules.impl.movement;

import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.utils.combat.PredictionUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class ElytraMotion extends Module {
   public boolean flag;

   public ElytraMotion() {
      super("ElytraMotion", ModuleCategory.MOVEMENT);
   }

   @EventHandler
   public void getFlag(PlayerMotionEvent e) {
      if (!isInputBlocked()) {
         LivingEntity var2 = ((Aura)Moonward.instance.moduleManager.getList(Aura.class)).getTarget();
         if (var2 == null) {
            if (!this.flag) {
               client.player.setNoGravity(false);
               this.flag = true;
            }

         } else {
            this.flag = false;
            int var3 = ((Float)((ElytraForward)Moonward.instance.moduleManager.getList(ElytraForward.class)).sliderSetting.getObject()).intValue();
            Vec3d var4 = PredictionUtil.extrapolatePosition(var2, var2.getBoundingBox().getCenter(), (float)var3);
            if ((client.player.getEyePos().distanceTo(var2.getBoundingBox().getCenter().add(0.0, (var2.getY() - var2.prevY) * 2.0, 0.0)) < 3.0 && !var2.isGliding() || client.player.getEyePos().distanceTo(var4) < 3.0 && var2.isGliding() && Math.hypot(var2.getX() - var2.prevX, var2.getZ() - var2.prevZ) * 20.0 < 6.0) && client.player.isGliding()) {
               client.player.setVelocity(0.0, 0.0, 0.0);
               client.player.setNoGravity(true);
            } else {
               client.player.setNoGravity(false);
            }

         }
      }
   }

   public void onDisable() {
      super.onDisable();
      if (!isInputBlocked()) {
         this.flag = false;
         client.player.setNoGravity(false);
      }
   }
}
