package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public class AttackEntityEvent extends Event {
   public final PlayerEntity playerEntity;
   public final Entity entity;

   @Generated
   public AttackEntityEvent(PlayerEntity player, Entity target) {
      this.playerEntity = player;
      this.entity = target;
   }

   @Generated
   public PlayerEntity getPlayerEntity() {
      return this.playerEntity;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }
}
