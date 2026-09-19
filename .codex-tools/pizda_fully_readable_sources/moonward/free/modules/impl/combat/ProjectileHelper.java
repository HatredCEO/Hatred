package moonward.free.modules.impl.combat;

import java.util.ArrayList;
import java.util.Comparator;
import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientTickEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.managers.FriendManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.utils.network.EntityNetworkUtil;
import moonward.free.utils.rotations.Rotation;
import moonward.free.utils.rotations.RotationController;
import moonward.free.utils.rotations.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class ProjectileHelper extends Module {
   public LivingEntity livingEntity;

   public ProjectileHelper() {
      super("ProjectileHelper", ModuleCategory.COMBAT);
   }

   @EventHandler
   public void setLivingEntity(PlayerMotionEvent e) {
      if (!isInputBlocked()) {
         this.livingEntity = this.createLivingEntity01();
      }
   }

   @EventHandler
   public void getLivingEntity(ClientTickEvent e) {
      if (!isInputBlocked()) {
         if (this.livingEntity != null) {
            if (client.player.getMainHandStack().getItem() == Items.BOW && client.player.isUsingItem()) {
               Vec3d var2 = client.player.getPos().add(0.0, (double)client.player.getEyeHeight(client.player.getPose()), 0.0);
               Vec3d var3 = this.livingEntity.getPos().add(0.0, (double)this.livingEntity.getHeight() * 0.8, 0.0);
               Vec3d var4 = new Vec3d(-(this.livingEntity.prevX - this.livingEntity.getX()), -(this.livingEntity.prevY - this.livingEntity.getY()), -(this.livingEntity.prevZ - this.livingEntity.getZ()));
               double var5 = var2.distanceTo(var3);
               Vec3d var9 = var3.add(var4.multiply(var5, var5 / 8.0, var5));
               Vec2f var10 = RotationUtil.createVec2f02(var9);
               Rotation var11 = new Rotation(var10.x, var10.y);
               RotationController.getRotationController(var11, 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, false);
            }

         }
      }
   }

   public boolean checkCondition01(LivingEntity entity) {
      if (entity == client.player) {
         return false;
      } else if (entity.isAlive() && !(entity.getHealth() <= 0.0F)) {
         if (client.player.isAlive() && !(client.player.getHealth() <= 0.0F)) {
            if (entity instanceof PlayerEntity) {
               PlayerEntity var2 = (PlayerEntity)entity;
               FriendManager var10000 = Moonward.instance.friendManager;
               if (FriendManager.isList(entity.getName().getString())) {
                  return false;
               } else {
                  return !EntityNetworkUtil.isBot(var2);
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public LivingEntity createLivingEntity01() {
      ArrayList var1 = new ArrayList();

      for(Entity var3 : client.world.getEntities()) {
         if (var3 instanceof LivingEntity var4) {
            if (this.checkCondition01(var4)) {
               var1.add(var4);
            }
         }
      }

      if (!var1.isEmpty() && this.isEnabled()) {
         var1.sort(Comparator.comparingDouble((entity) -> {
            Vec2f var1 = RotationUtil.createVec2f02(entity.getBoundingBox().getCenter());
            double var2 = (double)Math.abs(MathHelper.wrapDegrees(var1.x - client.player.getYaw()));
            double var4 = (double)Math.abs(MathHelper.wrapDegrees(var1.y - client.player.getPitch()));
            return var2 + var4;
         }));
         return var1.isEmpty() ? null : (LivingEntity)var1.get(0);
      } else {
         return null;
      }
   }

   @Generated
   public LivingEntity getLivingEntity() {
      return this.livingEntity;
   }
}
