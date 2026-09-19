package moonward.free.modules.impl.client;

import moonward.free.Moonward;
import moonward.free.managers.FriendManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.utils.network.EntityNetworkUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

public class AuraTargets extends Module {
   public final MultiBooleanSetting multiBooleanSetting = new MultiBooleanSetting("Таргеты", new BooleanSetting[]{new BooleanSetting("Игроки", true), new BooleanSetting("Животные", false), new BooleanSetting("Мобы", true)});

   public AuraTargets() {
      super("Aura Targets", ModuleCategory.CLIENT);
      this.setEnabled(true);
   }

   public boolean isMultiBooleanSetting(LivingEntity entity) {
      if (entity == client.player) {
         return false;
      } else if (entity.isAlive() && !(entity.getHealth() <= 0.0F)) {
         if (client.player.isAlive() && !(client.player.getHealth() <= 0.0F)) {
            if (entity instanceof PlayerEntity) {
               PlayerEntity var2 = (PlayerEntity)entity;
               if (!(Boolean)this.multiBooleanSetting.createBooleanSetting01("Игроки").getObject()) {
                  return false;
               } else {
                  FriendManager var10000 = Moonward.instance.friendManager;
                  if (FriendManager.isList(entity.getName().getString())) {
                     return false;
                  } else {
                     return !EntityNetworkUtil.isBot(var2);
                  }
               }
            } else if (!(entity instanceof PassiveEntity) && !(entity instanceof FishEntity) || (Boolean)this.multiBooleanSetting.createBooleanSetting01("Животные").getObject() && !EntityNetworkUtil.isSpecialServerMode()) {
               if (!(entity instanceof HostileEntity) && !(entity instanceof AmbientEntity) || (Boolean)this.multiBooleanSetting.createBooleanSetting01("Мобы").getObject() && !EntityNetworkUtil.isSpecialServerMode()) {
                  return !(entity instanceof ArmorStandEntity);
               } else {
                  return false;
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

   public void onDisable() {
      super.onDisable();
      this.setEnabled(true);
   }
}
