package moonward.free.modules.impl.combat;

import java.util.ArrayList;
import java.util.List;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.utils.math.MathUtil03;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class AntiBot extends Module {
   public final List<PlayerEntity> list = new ArrayList();
   public final MathUtil03 mathUtil03 = new MathUtil03();

   public AntiBot() {
      super("AntiBot", ModuleCategory.COMBAT);
   }

   @EventHandler
   public void getMathUtil03(ClientStopEvent e) {
      if (!isInputBlocked()) {
         if (this.mathUtil03.isTimestamp(10000L) && !this.list.isEmpty()) {
            this.list.clear();
            this.mathUtil03.setTimestamp();
         }

         for(PlayerEntity var3 : client.world.getPlayers()) {
            if (var3 != null && var3 != client.player && this.checkCondition01(var3) && !this.list.contains(var3)) {
               this.list.add(var3);
            }
         }

      }
   }

   public boolean checkCondition01(PlayerEntity entity) {
      return this.createItemStack01(entity, 3).getItem() == Items.LEATHER_HELMET && this.checkCondition02(entity, 3) && !this.createItemStack01(entity, 3).hasEnchantments() || this.createItemStack01(entity, 2).getItem() == Items.LEATHER_CHESTPLATE && this.checkCondition02(entity, 2) && !this.createItemStack01(entity, 2).hasEnchantments() || this.createItemStack01(entity, 1).getItem() == Items.LEATHER_LEGGINGS && this.checkCondition02(entity, 1) && !this.createItemStack01(entity, 1).hasEnchantments() || this.createItemStack01(entity, 0).getItem() == Items.LEATHER_BOOTS && this.checkCondition02(entity, 0) && !this.createItemStack01(entity, 0).hasEnchantments() || this.createItemStack01(entity, 2).getItem() == Items.IRON_CHESTPLATE && !this.createItemStack01(entity, 2).hasEnchantments() || this.createItemStack01(entity, 1).getItem() == Items.IRON_LEGGINGS && !this.createItemStack01(entity, 1).hasEnchantments();
   }

   public ItemStack createItemStack01(PlayerEntity entity, int slot) {
      return entity.getInventory().getArmorStack(slot);
   }

   public boolean checkCondition02(PlayerEntity entity, int slot) {
      return !this.createItemStack01(entity, slot).contains(DataComponentTypes.DYED_COLOR);
   }

   public void onEnable() {
      super.onEnable();
      if (!this.list.isEmpty()) {
         this.list.clear();
      }

   }

   public void onDisable() {
      super.onDisable();
      if (!this.list.isEmpty()) {
         this.list.clear();
      }

   }
}
