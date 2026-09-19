package moonward.free.utils.world;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import lombok.Generated;
import moonward.free.Moonward;
import moonward.free.api.mixins.accessors.IClientPlayerInteractionManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.network.PacketUtil;
import net.minecraft.block.BlockState;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public final class WorldUtil02 implements MinecraftAccess {
   public static List<Inner07> list = new ArrayList();
   public static List<Inner05> list2 = new ArrayList();
   public static Inner07 inner07 = null;
   public static KeyBinding[] values;

   public static int calculateValue01(int index) {
      return index >= 0 && index <= 8 ? 36 + index : index;
   }

   public static void perform01(int slot) {
      if (slot != -1 && slot != Moonward.instance.serverManager.getIndex()) {
         PacketUtil.sendPacketSilently(new UpdateSelectedSlotC2SPacket(slot));
      }
   }

   public static void perform02(Inner01 mode, int slot, int previousSlot) {
      if (slot != -1 && previousSlot != -1 && slot != Moonward.instance.serverManager.getIndex()) {
         switch (mode.ordinal()) {
            case 0:
               client.player.getInventory().selectedSlot = slot;
               ((IClientPlayerInteractionManager)client.interactionManager).syncSelectedSlot$drug();
               break;
            case 1:
               PacketUtil.sendPacketSilently(new UpdateSelectedSlotC2SPacket(slot));
               break;
            case 2:
               perform04(WorldUtil02.Inner02.VALUE_2, slot, previousSlot);
         }

      }
   }

   public static void perform03(Inner01 mode, int slot, int previousSlot) {
      if (slot != -1 && previousSlot != -1 && slot != Moonward.instance.serverManager.getIndex()) {
         switch (mode.ordinal()) {
            case 0:
               client.player.getInventory().selectedSlot = previousSlot;
               ((IClientPlayerInteractionManager)client.interactionManager).syncSelectedSlot$drug();
               break;
            case 1:
               PacketUtil.sendPacketSilently(new UpdateSelectedSlotC2SPacket(previousSlot));
               break;
            case 2:
               perform04(WorldUtil02.Inner02.VALUE_2, slot, previousSlot);
         }

      }
   }

   public static void perform04(Inner02 mode, int slot, int targetSlot) {
      if (slot != -1 && targetSlot != -1) {
         switch (mode.ordinal()) {
            case 0:
               client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, calculateValue01(slot), 0, SlotActionType.PICKUP, client.player);
               client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, calculateValue01(targetSlot), 0, SlotActionType.PICKUP, client.player);
               client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, calculateValue01(slot), 0, SlotActionType.PICKUP, client.player);
               break;
            case 1:
               client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, slot, targetSlot, SlotActionType.SWAP, client.player);
         }

      }
   }

   public static void perform05(int slot, int targetSlot, long duration, boolean condition) {
      if (slot != -1 && targetSlot != -1) {
         getList(new Inner07(duration, 0L, () -> perform06(slot, targetSlot), condition));
      }
   }

   public static void perform06(int slot, int targetSlot) {
      if (slot != -1 && targetSlot != -1) {
         ScreenHandler var2 = client.player.currentScreenHandler;
         client.interactionManager.clickSlot(var2.syncId, slot, targetSlot, SlotActionType.SWAP, client.player);
         if (client.player.currentScreenHandler.syncId == 0) {
            PacketUtil.sendPacketSilently(new CloseHandledScreenC2SPacket(0));
         }

      }
   }

   public static void perform07(Inner04 mode) {
      switch (mode.ordinal()) {
         case 0 -> client.player.swingHand(Hand.MAIN_HAND);
         case 1 -> client.player.swingHand(Hand.OFF_HAND);
         case 2 -> PacketUtil.sendPacketSilently(new HandSwingC2SPacket(Hand.MAIN_HAND));
      }

   }

   public static int calculateValue02(int start, int end) {
      int var2 = -1;
      int var3 = -1;
      int var4 = -1;
      int var5 = -1;
      int var6 = -1;
      int var7 = -1;

      for(int var8 = end; var8 >= start; --var8) {
         ItemStack var9 = client.player.getInventory().getStack(var8);
         if (var9.getItem() == Items.NETHERITE_SWORD) {
            var2 = var8;
         } else if (var9.getItem() == Items.DIAMOND_SWORD) {
            var3 = var8;
         } else if (var9.getItem() == Items.IRON_SWORD) {
            var4 = var8;
         } else if (var9.getItem() == Items.GOLDEN_SWORD) {
            var5 = var8;
         } else if (var9.getItem() == Items.STONE_SWORD) {
            var6 = var8;
         } else if (var9.getItem() == Items.WOODEN_SWORD) {
            var7 = var8;
         }
      }

      if (var2 != -1) {
         return var2;
      } else if (var3 != -1) {
         return var3;
      } else if (var4 != -1) {
         return var4;
      } else if (var5 != -1) {
         return var5;
      } else if (var6 != -1) {
         return var6;
      } else {
         return var7;
      }
   }

   public static int calculateValue03(int start, int end) {
      int var2 = -1;
      int var3 = -1;
      int var4 = -1;
      int var5 = -1;
      int var6 = -1;
      int var7 = -1;

      for(int var8 = end; var8 >= start; --var8) {
         ItemStack var9 = client.player.getInventory().getStack(var8);
         if (var9.getItem() == Items.NETHERITE_AXE) {
            var2 = var8;
         } else if (var9.getItem() == Items.DIAMOND_AXE) {
            var3 = var8;
         } else if (var9.getItem() == Items.IRON_AXE) {
            var4 = var8;
         } else if (var9.getItem() == Items.GOLDEN_AXE) {
            var5 = var8;
         } else if (var9.getItem() == Items.STONE_AXE) {
            var6 = var8;
         } else if (var9.getItem() == Items.WOODEN_AXE) {
            var7 = var8;
         }
      }

      if (var2 != -1) {
         return var2;
      } else if (var3 != -1) {
         return var3;
      } else if (var4 != -1) {
         return var4;
      } else if (var5 != -1) {
         return var5;
      } else if (var6 != -1) {
         return var6;
      } else {
         return var7;
      }
   }

   public static int calculateValue04(BlockState blockState, int start, int end) {
      double var3 = -1.0;
      int var5 = -1;

      for(int var6 = start; var6 <= end; ++var6) {
         double var7 = (double)client.player.getInventory().getStack(var6).getMiningSpeedMultiplier(blockState);
         if (var7 > var3) {
            var3 = var7;
            var5 = var6;
         }
      }

      return var5;
   }

   public static int calculateValue05(int start, int end) {
      int var2 = -1;
      int var3 = -1;
      int var4 = -1;
      int var5 = -1;
      int var6 = -1;
      int var7 = -1;

      for(int var8 = end; var8 >= start; --var8) {
         ItemStack var9 = client.player.getInventory().getStack(var8);
         if (var9.getItem() == Items.LEATHER_CHESTPLATE) {
            var2 = var8;
         } else if (var9.getItem() == Items.CHAINMAIL_CHESTPLATE) {
            var3 = var8;
         } else if (var9.getItem() == Items.IRON_CHESTPLATE) {
            var4 = var8;
         } else if (var9.getItem() == Items.GOLDEN_CHESTPLATE) {
            var5 = var8;
         } else if (var9.getItem() == Items.DIAMOND_CHESTPLATE) {
            var6 = var8;
         } else if (var9.getItem() == Items.NETHERITE_CHESTPLATE) {
            var7 = var8;
         }
      }

      if (var7 != -1) {
         return var7;
      } else if (var6 != -1) {
         return var6;
      } else if (var5 != -1) {
         return var5;
      } else if (var4 != -1) {
         return var4;
      } else if (var3 != -1) {
         return var3;
      } else {
         return var2;
      }
   }

   public static int calculateValue06(PlayerEntity entity, int slot) {
      ItemStack var2 = entity.getInventory().getArmorStack(slot);
      return var2.isIn(ItemTags.DYEABLE) ? DyedColorComponent.getColor(var2, -6265536) : -1;
   }

   public static int calculateValue07(Item item) {
      return calculateValue13(item, 0, 35);
   }

   public static int calculateValue08(Item item) {
      return calculateValue13(item, 0, 8);
   }

   public static int calculateValue09(Item item) {
      return calculateValue13(item, 9, 35);
   }

   public static int calculateValue10(Class<? extends Item> item) {
      return calculateValue14(item, 0, 35);
   }

   public static int calculateValue11(Class<? extends Item> item) {
      return calculateValue14(item, 0, 8);
   }

   public static int calculateValue12(Class<? extends Item> item) {
      return calculateValue14(item, 9, 35);
   }

   public static int calculateValue13(Item item, int start, int end) {
      if (Module.isInputBlocked()) {
         return -1;
      } else {
         for(int var3 = end; var3 >= start; --var3) {
            if (client.player.currentScreenHandler.syncId != 0 && client.player.currentScreenHandler.getSlot(var3).getStack().getItem() == item) {
               return var3;
            }

            if (client.player.currentScreenHandler.syncId == 0 && client.player.getInventory().getStack(var3).getItem() == item) {
               return var3;
            }
         }

         return -1;
      }
   }

   public static int calculateValue14(Class<? extends Item> item, int start, int end) {
      for(int var3 = end; var3 >= start; --var3) {
         ItemStack var4 = client.player.getInventory().getStack(var3);
         if (item.isInstance(var4.getItem())) {
            return var3;
         }
      }

      return -1;
   }

   public static int calculateValue15(int start, int end) {
      if (Module.isInputBlocked()) {
         return -1;
      } else {
         for(int var2 = end; var2 >= start; --var2) {
            if (client.player.currentScreenHandler.syncId != 0 && client.player.currentScreenHandler.getSlot(var2).getStack().isEmpty()) {
               return var2;
            }

            if (client.player.currentScreenHandler.syncId == 0 && client.player.getInventory().getStack(var2).isEmpty()) {
               return var2;
            }
         }

         return -1;
      }
   }

   public static void perform08(Item item) {
      int var1 = calculateValue13(item, 9, 45);
      int var2 = calculateValue13(item, 0, 8);
      int var3 = client.player.getInventory().selectedSlot;
      if (var2 != -1) {
         PacketUtil.sendPacket(new UpdateSelectedSlotC2SPacket(var2));
         client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
         PacketUtil.sendPacket(new UpdateSelectedSlotC2SPacket(var3));
      }

      if (var2 == -1 && var1 != -1) {
         client.interactionManager.clickSlot(0, var1, 8, SlotActionType.SWAP, client.player);
         client.player.playerScreenHandler.sendContentUpdates();
         PacketUtil.sendPacket(new CloseHandledScreenC2SPacket(0));
         PacketUtil.sendPacket(new UpdateSelectedSlotC2SPacket(8));
         client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
         PacketUtil.sendPacket(new UpdateSelectedSlotC2SPacket(client.player.getInventory().selectedSlot));
         PacketUtil.sendPacket(new CloseHandledScreenC2SPacket(0));
         client.interactionManager.clickSlot(0, var1, 8, SlotActionType.SWAP, client.player);
         client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
         client.player.playerScreenHandler.sendContentUpdates();
      }

   }

   public static void getList(Inner07 task) {
      if (task.runnable != null) {
         for(Inner07 var2 : list) {
            if (Objects.equals(var2.runnable, task.runnable)) {
               return;
            }
         }
      }

      inner07 = task;
      list.add(task);
   }

   public static void getInner07() {
      long var0 = System.currentTimeMillis();
      if (inner07 != null) {
         if (var0 - inner07.timestamp2 < inner07.timestamp) {
            for(KeyBinding var5 : new KeyBinding[]{client.options.forwardKey, client.options.leftKey, client.options.rightKey, client.options.backKey, client.options.jumpKey, client.options.sprintKey}) {
               var5.setPressed(false);
            }
         } else {
            for(KeyBinding var14 : values) {
               if (client.currentScreen == null) {
                  var14.setPressed(InputUtil.isKeyPressed(client.getWindow().getHandle(), var14.getDefaultKey().getCode()));
               }
            }
         }
      }

      for(Inner07 var12 : new ArrayList(list)) {
         if (var0 - var12.timestamp2 > var12.timestamp - var12.timestamp3 && var12.runnable != null) {
            var12.runnable.run();
            var12.runnable = null;
         }
      }

      Iterator var10 = list.iterator();

      while(var10.hasNext()) {
         Inner07 var13 = (Inner07)var10.next();
         if (var0 - var13.timestamp2 > var13.timestamp || !var13.flag) {
            var10.remove();
         }
      }

   }

   public static void getList2(Inner05 task) {
      if (task.runnable != null) {
         for(Inner05 var2 : list2) {
            if (Objects.equals(var2.runnable, task.runnable)) {
               return;
            }
         }
      }

      list2.add(task);
   }

   public static void getList2() {
      long var0 = System.currentTimeMillis();

      for(Inner05 var3 : new ArrayList(list2)) {
         if (var0 - var3.timestamp2 > var3.timestamp && var3.runnable != null) {
            var3.runnable.run();
            var3.runnable = null;
         }
      }

      Iterator var4 = list2.iterator();

      while(var4.hasNext()) {
         Inner05 var5 = (Inner05)var4.next();
         if (var0 - var5.timestamp2 > var5.timestamp || !var5.flag) {
            var4.remove();
         }
      }

   }

   @Generated
   public WorldUtil02() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   static {
      values = new KeyBinding[]{client.options.forwardKey, client.options.leftKey, client.options.rightKey, client.options.backKey, client.options.jumpKey, client.options.sprintKey};
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("settings.normal"),
      VALUE_2("settings.switch.silent"),
      VALUE_3("settings.switch.alternative"),
      VALUE_4("settings.none");

      public final String text;

      public String getName() {
         return this.text;
      }

      @Generated
      public Inner01(final String name) {
         this.text = name;
      }
   }

   public static enum Inner02 {
      VALUE_1,
      VALUE_2;
   }

   public static enum Inner03 implements SettingVisibility {
      VALUE_1("settings.packet"),
      VALUE_2("settings.legit");

      public final String text;

      public String getName() {
         return this.text;
      }

      @Generated
      public Inner03(final String name) {
         this.text = name;
      }
   }

   public static enum Inner04 implements SettingVisibility {
      VALUE_1("settings.swing.mainhand"),
      VALUE_2("settings.swing.offhand"),
      VALUE_3("settings.packet"),
      VALUE_4("settings.none");

      public final String text;

      public String getName() {
         return this.text;
      }

      @Generated
      public Inner04(final String name) {
         this.text = name;
      }
   }

   public static class Inner05 {
      public long timestamp;
      public long timestamp2;
      public Runnable runnable;
      public boolean flag;

      public Inner05(long duration, Runnable runnable, boolean condition) {
         this.timestamp = duration;
         this.runnable = runnable;
         this.timestamp2 = System.currentTimeMillis();
         this.flag = condition;
      }
   }

   public static enum Inner06 implements SettingVisibility {
      VALUE_1("1.17+"),
      VALUE_2("1.16.5");

      public final String text;

      public String getName() {
         return this.text;
      }

      @Generated
      public Inner06(final String name) {
         this.text = name;
      }
   }

   public static class Inner07 {
      public long timestamp;
      public long timestamp2;
      public long timestamp3;
      public Runnable runnable;
      public boolean flag;

      public Inner07(long duration, long reflection, Runnable runnable) {
         this.timestamp = duration;
         this.timestamp3 = reflection;
         this.runnable = runnable;
         this.timestamp2 = System.currentTimeMillis();
         this.flag = true;
      }

      public Inner07(long duration, long reflection, Runnable runnable, boolean condition) {
         this.timestamp = duration;
         this.timestamp3 = reflection;
         this.runnable = runnable;
         this.timestamp2 = System.currentTimeMillis();
         this.flag = condition;
      }

      public Inner07(long duration, Runnable runnable) {
         this.timestamp = duration;
         this.timestamp3 = 20L;
         this.runnable = runnable;
         this.timestamp2 = System.currentTimeMillis();
         this.flag = true;
      }

      public Inner07(long duration, Runnable runnable, boolean condition) {
         this.timestamp = duration;
         this.timestamp3 = 20L;
         this.runnable = runnable;
         this.timestamp2 = System.currentTimeMillis();
         this.flag = condition;
      }
   }
}
