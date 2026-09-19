package moonward.free.modules.impl.misc;

import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.mixins.accessors.IClientPlayerInteractionManager;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.utils.network.PacketUtil;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public class AutoTool extends Module {
   public final SettingGroup<Inner01> settingGroup;
   public int index;
   public int index2;
   public boolean flag;

   public AutoTool() {
      super("AutoTool", ModuleCategory.MISC);
      this.settingGroup = new SettingGroup<Inner01>("Мод", AutoTool.Inner01.VALUE_1);
      this.index = -1;
      this.index2 = -1;
   }

   @EventHandler
   public void setIndex(ClientStopEvent ignored) {
      if (client.player != null && !client.player.isCreative()) {
         if (!client.player.isUsingItem()) {
            if (this.checkCondition01()) {
               if (this.index2 == -1) {
                  this.index = this.calculateValue01();
                  if (this.index != -1) {
                     if (this.index >= 0 && this.index <= 8) {
                        this.index2 = client.player.getInventory().selectedSlot;
                        client.player.getInventory().selectedSlot = this.index;
                        ((IClientPlayerInteractionManager)client.interactionManager).syncSelectedSlot$drug();
                        this.flag = true;
                     } else {
                        switch (((Inner01)this.settingGroup.getObject()).ordinal()) {
                           case 0:
                              this.getIndex();
                              break;
                           case 1:
                              this.perform01(this::getIndex);
                              break;
                           case 2:
                              if (client.player.isOnGround()) {
                                 this.perform02(this::getIndex);
                              } else {
                                 this.perform01(this::getIndex);
                              }
                        }

                        this.index2 = this.index;
                     }
                  }
               }
            } else if (this.index2 != -1) {
               if (this.index2 >= 0 && this.index2 <= 8) {
                  client.player.getInventory().selectedSlot = this.index2;
                  ((IClientPlayerInteractionManager)client.interactionManager).syncSelectedSlot$drug();
                  this.index2 = -1;
                  this.flag = false;
               } else {
                  switch (((Inner01)this.settingGroup.getObject()).ordinal()) {
                     case 0:
                        this.getIndex2();
                        break;
                     case 1:
                        this.perform01(this::getIndex2);
                        break;
                     case 2:
                        if (client.player.isOnGround()) {
                           this.perform02(this::getIndex2);
                        } else {
                           this.perform01(this::getIndex2);
                        }
                  }
               }
            }

         }
      } else {
         this.index = -1;
      }
   }

   public void getIndex() {
      if (this.index != -1) {
         this.flag = true;
         client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, this.index, client.player.getInventory().selectedSlot, SlotActionType.SWAP, client.player);
      }
   }

   public void getIndex2() {
      if (this.index2 != -1 && this.flag) {
         client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, this.index2, client.player.getInventory().selectedSlot, SlotActionType.SWAP, client.player);
         this.index2 = -1;
         this.flag = false;
      }
   }

   public void perform01(Runnable runnable) {
      if (client.player != null && client.getNetworkHandler() != null) {
         try {
            PacketUtil.sendPacketSilently(new PlayerInputC2SPacket(new PlayerInput(false, false, false, false, false, false, false)));
            if (Moonward.instance.serverManager.isFlag2()) {
               client.player.setSprinting(false);
               PacketUtil.sendPacketSilently(new ClientCommandC2SPacket(client.player, Mode.STOP_SPRINTING));
            }

            runnable.run();
            PacketUtil.sendPacket(new CloseHandledScreenC2SPacket(0));
            PacketUtil.sendPacketSilently(new PlayerInputC2SPacket(client.player.input.playerInput));
         } catch (Exception var3) {
         }

      }
   }

   public void perform02(Runnable runnable) {
      if (client.player != null && client.getNetworkHandler() != null) {
         WorldUtil02.getList(new WorldUtil02.Inner07(100L, () -> {
            if (client.player.isUsingItem()) {
               client.interactionManager.stopUsingItem(client.player);
            }

            runnable.run();
            PacketUtil.sendPacket(new CloseHandledScreenC2SPacket(0));
         }));
      }
   }

   public void onDisable() {
      super.onDisable();
      this.flag = false;
      this.index = -1;
      this.index2 = -1;
   }

   public int calculateValue01() {
      HitResult var2 = client.crosshairTarget;
      if (var2 instanceof BlockHitResult var1) {
         BlockPos var9 = var1.getBlockPos();
         BlockState var3 = client.world.getBlockState(var9);
         int var4 = -1;
         float var5 = 1.0F;

         for(int var6 = 0; var6 < 36; ++var6) {
            ItemStack var7 = client.player.getInventory().getStack(var6);
            float var8 = var7.getMiningSpeedMultiplier(var3);
            if (var8 > var5) {
               var5 = var8;
               var4 = var6;
            }
         }

         return var4;
      } else {
         return -1;
      }
   }

   public boolean checkCondition01() {
      return client.crosshairTarget != null && client.options.attackKey.isPressed();
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Vanilla"),
      VALUE_2("Grim"),
      VALUE_3("ReallyWorld");

      public final String text;

      public Inner01(String name) {
         this.text = name;
      }

      public String getName() {
         return this.text;
      }
   }
}
