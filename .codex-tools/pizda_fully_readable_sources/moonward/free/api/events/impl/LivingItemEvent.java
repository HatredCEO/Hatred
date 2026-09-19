package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public class LivingItemEvent extends Event {
   public final LivingEntity livingEntity;
   public final ItemStack itemStack;

   @Generated
   public LivingItemEvent(LivingEntity entity, ItemStack itemStack) {
      this.livingEntity = entity;
      this.itemStack = itemStack;
   }
}
