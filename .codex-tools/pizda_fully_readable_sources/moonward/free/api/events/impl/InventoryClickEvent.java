package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.screen.slot.SlotActionType;

public class InventoryClickEvent extends Event {
   public final SlotActionType slotActionType;
   public final int index;
   public final int index2;
   public final int index3;

   @Generated
   public SlotActionType getSlotActionType() {
      return this.slotActionType;
   }

   @Generated
   public int getIndex() {
      return this.index;
   }

   @Generated
   public int getIndex2() {
      return this.index2;
   }

   @Generated
   public int getIndex3() {
      return this.index3;
   }

   @Generated
   public InventoryClickEvent(SlotActionType slotActionType, int slot, int button, int id) {
      this.slotActionType = slotActionType;
      this.index = slot;
      this.index2 = button;
      this.index3 = id;
   }
}
