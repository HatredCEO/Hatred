package moonward.free.modules.impl.combat;

import java.util.Objects;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStartedEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.math.MathUtil03;
import moonward.free.utils.other.ClientUtil08;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class AutoTotem extends Module {
   public final SliderSetting sliderSetting = new SliderSetting("Здоровье", 4.0F, 1.0F, 20.0F, 0.1F);
   public final SliderSetting sliderSetting2 = new SliderSetting("Здоровье на элитре", 11.0F, 1.0F, 20.0F, 0.1F);
   public final BooleanSetting booleanSetting = new BooleanSetting("Работать на кристалы", false);
   public final SliderSetting sliderSetting3 = new SliderSetting("Дистанция до кристалла", 3.0F, 0.0F, 10.0F, 0.1F);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("Работать на тнт вагонетки", false);
   public final SliderSetting sliderSetting4;
   public final BooleanSetting booleanSetting3;
   public Item item;
   public int index;
   public final MathUtil03 mathUtil03;
   public final MathUtil03 mathUtil032;

   public AutoTotem() {
      super("AutoTotem", ModuleCategory.COMBAT);
      BooleanSetting var10008 = this.booleanSetting2;
      Objects.requireNonNull(var10008);
      this.sliderSetting4 = new SliderSetting("Дистанция до тнт вагонетки", 5.0F, 0.0F, 10.0F, 0.1F, var10008::getObject);
      this.booleanSetting3 = new BooleanSetting("Замедление", false);
      this.item = null;
      this.index = -1;
      this.mathUtil03 = new MathUtil03();
      this.mathUtil032 = new MathUtil03();
   }

   @EventHandler
   public void getMathUtil03(ClientStartedEvent e) {
      if (!isInputBlocked()) {
         Item var2 = client.player.getOffHandStack().isEmpty() ? null : client.player.getOffHandStack().getItem();
         if (this.isSliderSetting()) {
            if (var2 != Items.TOTEM_OF_UNDYING && this.mathUtil03.isTimestamp(300L)) {
               int var3 = WorldUtil02.calculateValue07(Items.TOTEM_OF_UNDYING);
               Screen var5 = client.currentScreen;
               if (var5 instanceof GenericContainerScreen) {
                  GenericContainerScreen var4 = (GenericContainerScreen)var5;
                  if (var4.getTitle().getString().contains("сундук")) {
                     var3 = WorldUtil02.calculateValue13(Items.TOTEM_OF_UNDYING, 54, 89);
                  }
               }

               if (var3 != -1) {
                  if (this.item == null && !client.player.getInventory().getStack(40).isEmpty()) {
                     this.item = client.player.getInventory().getStack(40).getItem();
                     this.index = var3;
                  }

                  if ((Boolean)this.booleanSetting3.getObject()) {
                     if (var3 >= 0 && var3 <= 8 && client.player.currentScreenHandler.syncId == 0) {
                        WorldUtil02.perform05(45, var3, 65L, this.isSliderSetting());
                     } else {
                        WorldUtil02.perform05(var3, 40, 65L, this.isSliderSetting());
                     }
                  } else if (var3 >= 0 && var3 <= 8 && client.player.currentScreenHandler.syncId == 0) {
                     WorldUtil02.perform06(45, var3);
                  } else {
                     WorldUtil02.perform06(var3, 7);
                     WorldUtil02.perform06(45, 7);
                     WorldUtil02.perform06(var3, 7);
                  }

                  ClientUtil08.flag2 = false;
               }

               this.mathUtil03.setTimestamp();
            }
         } else if (this.item != null && this.mathUtil032.isTimestamp(300L) && client.currentScreen == null) {
            int var6 = this.getItem();
            if (var6 != -1) {
               if ((Boolean)this.booleanSetting3.getObject()) {
                  if (var6 >= 0 && var6 <= 8) {
                     WorldUtil02.perform05(45, var6, 65L, !this.isSliderSetting());
                  } else {
                     WorldUtil02.perform05(var6, 40, 65L, !this.isSliderSetting());
                  }
               } else if (var6 >= 0 && var6 <= 8) {
                  WorldUtil02.getList2(new WorldUtil02.Inner05(250L, () -> WorldUtil02.perform06(45, var6), !this.isSliderSetting()));
               } else {
                  WorldUtil02.getList2(new WorldUtil02.Inner05(250L, () -> WorldUtil02.perform06(var6, 40), !this.isSliderSetting()));
               }

               ClientUtil08.flag2 = false;
               this.item = null;
               this.index = -1;
            }

            this.mathUtil032.setTimestamp();
         }

      }
   }

   public int getItem() {
      if (this.item == null) {
         return -1;
      } else if (this.index >= 0 && this.index <= 35 && client.player.getInventory().getStack(this.index).getItem() == this.item) {
         return this.index;
      } else {
         int var1 = -1;

         for(int var2 = 35; var2 >= 0; --var2) {
            if (client.player.getInventory().getStack(var2).getItem() == this.item) {
               if (var1 != -1) {
                  return -1;
               }

               var1 = var2;
            }
         }

         return var1;
      }
   }

   public boolean isSliderSetting() {
      if (!client.player.isCreative() && !client.player.isSpectator()) {
         float var1 = client.player.getHealth() + client.player.getAbsorptionAmount();
         if (var1 <= (Float)this.sliderSetting.getObject()) {
            return true;
         } else if (client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA && var1 <= (Float)this.sliderSetting2.getObject()) {
            return true;
         } else {
            if ((Boolean)this.booleanSetting.getObject()) {
               for(Entity var3 : client.world.getEntities()) {
                  if (var3 instanceof EndCrystalEntity) {
                     EndCrystalEntity var4 = (EndCrystalEntity)var3;
                     if (client.player.getY() >= var4.getY() && client.player.getEyePos().distanceTo(var4.getBoundingBox().getCenter()) <= (double)(Float)this.sliderSetting3.getObject()) {
                        return true;
                     }
                  }
               }
            }

            if ((Boolean)this.booleanSetting2.getObject()) {
               for(Entity var6 : client.world.getEntities()) {
                  if (var6 instanceof TntMinecartEntity) {
                     TntMinecartEntity var7 = (TntMinecartEntity)var6;
                     if (client.player.getEyePos().distanceTo(var7.getBoundingBox().getCenter()) <= (double)(Float)this.sliderSetting4.getObject()) {
                        return true;
                     }
                  }
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }
}
