package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.util.math.BlockPos;

public class BlockCollisionEvent extends Event {
   public BlockPos blockPos;

   @Generated
   public BlockCollisionEvent(BlockPos blockPos) {
      this.blockPos = blockPos;
   }

   @Generated
   public BlockPos getBlockPos() {
      return this.blockPos;
   }
}
