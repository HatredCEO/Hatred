package moonward.free.modules.impl.combat;

import java.util.function.Predicate;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStartedEvent;
import moonward.free.api.events.impl.KeyboardEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BindSetting;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class AutoSwap extends Module {
   public final SettingGroup<Inner01> settingGroup;
   public final SettingGroup<Inner01> settingGroup2;
   public final BindSetting bindSetting;
   public final BooleanSetting booleanSetting;
   public boolean flag;

   public AutoSwap() {
      super("AutoSwap", ModuleCategory.COMBAT);
      this.settingGroup = new SettingGroup<Inner01>("Свапать с", AutoSwap.Inner01.VALUE_3);
      this.settingGroup2 = new SettingGroup<Inner01>("Свапать на", AutoSwap.Inner01.VALUE_1);
      this.bindSetting = new BindSetting("Клавиша свапа", new Bind(-1, false));
      this.booleanSetting = new BooleanSetting("Замедление", false);
      this.flag = false;
   }

   @EventHandler
   public void getFlag(ClientStartedEvent event) {
      if (!isInputBlocked()) {
         if (this.flag) {
            this.flag = false;
            boolean var2 = this.settingGroup.getObject() == this.settingGroup2.getObject();
            int var3 = this.calculateValue01((Inner01)this.settingGroup.getObject(), var2);
            int var4 = this.calculateValue01((Inner01)this.settingGroup2.getObject(), var2);
            if (var3 == 40 && var4 == 40) {
               var4 = this.calculateValue02((item) -> item.getItem() == Items.PLAYER_HEAD && item != client.player.getOffHandStack());
            }

            if (var3 == -1 && var4 == -1) {
               return;
            }

            if (var3 == 40 || var3 == -1 && var4 != 40) {
               if (var4 >= 0 && var4 <= 8) {
                  this.getBooleanSetting(45, var4);
               } else if (var4 != -1) {
                  this.getBooleanSetting(var4, 40);
               }
            } else {
               if (var3 == -1) {
                  return;
               }

               if (var3 >= 0 && var3 <= 8) {
                  this.getBooleanSetting(45, var3);
               } else {
                  this.getBooleanSetting(var3, 40);
               }
            }
         }

      }
   }

   public void getBooleanSetting(int slot1, int slot2) {
      if ((Boolean)this.booleanSetting.getObject()) {
         WorldUtil02.perform05(slot1, slot2, 65L, true);
      } else {
         WorldUtil02.perform06(slot1, slot2);
      }

   }

   @EventHandler
   public void getBindSetting(KeyboardEvent e) {
      if (e.getIndex2() != 0 && e.getIndex2() != 2) {
         if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex() && !((Bind)this.bindSetting.getObject()).isFlag() && client.currentScreen == null) {
            this.flag = true;
         }

      }
   }

   public int calculateValue01(Inner01 type, boolean ignoreOffhand) {
      switch (type.ordinal()) {
         case 0:
            if (!ignoreOffhand && client.player.getOffHandStack().getItem() == Items.GOLDEN_APPLE) {
               return 40;
            }

            return WorldUtil02.calculateValue07(Items.GOLDEN_APPLE);
         case 1:
            if (!ignoreOffhand && client.player.getOffHandStack().getItem() == Items.SHIELD) {
               return 40;
            }

            return WorldUtil02.calculateValue07(Items.SHIELD);
         case 2:
            if (!ignoreOffhand && client.player.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
               return 40;
            }

            return WorldUtil02.calculateValue07(Items.TOTEM_OF_UNDYING);
         case 3:
            if (!ignoreOffhand && client.player.getOffHandStack().getItem() == Items.PLAYER_HEAD && client.player.getOffHandStack().get(DataComponentTypes.ATTRIBUTE_MODIFIERS) != null && !((AttributeModifiersComponent)client.player.getOffHandStack().get(DataComponentTypes.ATTRIBUTE_MODIFIERS)).modifiers().isEmpty()) {
               return 40;
            }

            return this.calculateValue02((item) -> item.getItem() == Items.PLAYER_HEAD && item.get(DataComponentTypes.ATTRIBUTE_MODIFIERS) != null && !((AttributeModifiersComponent)item.get(DataComponentTypes.ATTRIBUTE_MODIFIERS)).modifiers().isEmpty());
         default:
            return -1;
      }
   }

   public int calculateValue02(Predicate<ItemStack> predicate) {
      for(int var2 = 35; var2 >= 0; --var2) {
         ItemStack var3 = client.player.getInventory().getStack(var2);
         if (predicate.test(var3)) {
            return var2;
         }
      }

      return -1;
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Гепл"),
      VALUE_2("Щит"),
      VALUE_3("Талисман"),
      VALUE_4("Шар");

      public final String text;

      public Inner01(String name) {
         this.text = name;
      }

      public String getName() {
         return this.text;
      }
   }
}
