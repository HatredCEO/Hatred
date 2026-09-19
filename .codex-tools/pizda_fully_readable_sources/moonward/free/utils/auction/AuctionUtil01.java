package moonward.free.utils.auction;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.auction.nbt.NbtUtil01;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public final class AuctionUtil01 implements MinecraftAccess {
   public static int calculateValue01(NbtComponent component) {
      if (component != null) {
         NbtCompound var1 = component.copyNbt().getCompound("display");
         NbtList var2 = var1.getList("Lore", 8);

         for(int var3 = 0; var3 < var2.size(); ++var3) {
            String var4 = var2.getString(var3);
            if (var4.contains("$")) {
               var4 = var4.replaceAll("§.", "");
               Pattern var5 = Pattern.compile("\\$(\\d{1,3}(?:,\\d{3})*)");
               Matcher var6 = var5.matcher(var4);
               if (var6.find()) {
                  String var7 = var6.group(1).replace(",", "");
                  return Integer.parseInt(var7);
               }
            }
         }
      }

      return -1;
   }

   public static boolean checkCondition01(ItemStack stack1, ItemStack stack2) {
      NbtComponent var2 = (NbtComponent)stack1.getComponents().get(DataComponentTypes.CUSTOM_DATA);
      NbtComponent var3 = (NbtComponent)stack2.getComponents().get(DataComponentTypes.CUSTOM_DATA);
      if (var2 != null && var3 != null) {
         NbtCompound var4 = NbtUtil01.createNbtCompound02(var2.copyNbt(), "Enchantments");
         NbtCompound var5 = NbtUtil01.createNbtCompound02(var3.copyNbt(), "Enchantments");
         return NbtUtil01.checkCondition02(var4, var5);
      } else {
         return var2 == var3;
      }
   }

   @Generated
   public AuctionUtil01() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
