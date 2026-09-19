package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.entity.player.PlayerEntity;

public class PlayerEvent extends Event {
   public final PlayerEntity playerEntity;

   @Generated
   public PlayerEvent(PlayerEntity player) {
      this.playerEntity = player;
   }

   @Generated
   public PlayerEntity getPlayerEntity() {
      return this.playerEntity;
   }
}
