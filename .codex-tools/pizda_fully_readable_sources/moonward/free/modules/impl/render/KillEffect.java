package moonward.free.modules.impl.render;

import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class KillEffect extends Module implements MinecraftAccess {
   public LivingEntity livingEntity = null;
   public boolean flag = true;

   public KillEffect() {
      super("KillEffect", ModuleCategory.RENDER);
   }

   @EventHandler
   public void getLivingEntity(ClientStopEvent event) {
      if (!isInputBlocked()) {
         Aura var2 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
         if (var2 != null && var2.isEnabled()) {
            LivingEntity var3 = var2.getTarget();
            if (var3 != null) {
               if (this.livingEntity != var3) {
                  this.livingEntity = var3;
                  this.flag = var3.isAlive();
               }

               if (this.flag && (!var3.isAlive() || var3.getHealth() <= 0.0F)) {
                  this.render01(var3);
                  this.flag = false;
               }
            } else {
               this.livingEntity = null;
               this.flag = true;
            }

         }
      }
   }

   public void render01(LivingEntity entity) {
      if (entity != null && client.world != null) {
         LightningEntity var2 = new LightningEntity(EntityType.LIGHTNING_BOLT, client.world);
         var2.refreshPositionAfterTeleport(entity.getX(), entity.getY(), entity.getZ());
         var2.setCosmetic(true);
         client.world.addEntity(var2);
         client.world.playSound((PlayerEntity)null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 5.0F, 1.0F);
      }
   }
}
