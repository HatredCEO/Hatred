package moonward.free.modules.impl.movement;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStartedEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.network.ChatUtil;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

public class AirStuck extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Свапать нагрудник", true);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("При выкл возвращать", true, () -> (Boolean)this.booleanSetting.getObject());
   public final BooleanSetting booleanSetting3 = new BooleanSetting("Лонигриф фикс", true);
   public Vec3d vec3d = new Vec3d(0.0, 0.0, 0.0);
   public boolean flag;

   public AirStuck() {
      super("AirStuck", ModuleCategory.MOVEMENT);
   }

   @EventHandler
   public void onEvent01(PacketSendEvent e) {
      if (!isInputBlocked()) {
         if (e.getPacket() instanceof PlayerMoveC2SPacket) {
            e.cancel();
         }

      }
   }

   @EventHandler
   public void onEvent02(ClientStartedEvent e) {
      if (!isInputBlocked()) {
         client.player.setVelocity(0.0, 0.0, 0.0);
      }
   }

   public void onEnable() {
      super.onEnable();
      if (!isInputBlocked()) {
         if (client.player.fallDistance == 0.0F && (Boolean)this.booleanSetting3.getObject()) {
            ChatUtil.sendClientMessage("Вам нужно падать");
            this.setEnabled(false);
         } else {
            this.vec3d = client.player.getVelocity();
            boolean var1 = client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA;
            this.flag = var1;
            int var2 = var1 ? WorldUtil02.calculateValue05(9, 45) : WorldUtil02.calculateValue13(Items.ELYTRA, 9, 45);
            int var3 = var1 ? WorldUtil02.calculateValue05(0, 8) : WorldUtil02.calculateValue13(Items.ELYTRA, 0, 8);
            if (var1) {
               if (var2 == -1 && var3 == -1) {
                  ChatUtil.sendClientMessage("Нагрудник не найден в инвентаре.");
               } else {
                  if ((Boolean)this.booleanSetting.getObject()) {
                     if (var3 != -1) {
                        WorldUtil02.perform06(6, var3);
                     }

                     if (var3 == -1) {
                        WorldUtil02.perform06(var2, 7);
                        WorldUtil02.perform06(6, 7);
                        WorldUtil02.perform06(var2, 7);
                     }
                  }

                  ChatUtil.sendClientMessage("Свапнул на нагрудник.");
               }
            }
         }
      }
   }

   public void onDisable() {
      super.onDisable();
      if (!isInputBlocked()) {
         if (client.player.fallDistance != 0.0F || !(Boolean)this.booleanSetting3.getObject()) {
            if (this.vec3d != null) {
               client.player.setVelocity(this.vec3d);
            }

            boolean var1 = client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.LEATHER_CHESTPLATE || client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.CHAINMAIL_CHESTPLATE || client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.IRON_CHESTPLATE || client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.GOLDEN_CHESTPLATE || client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.DIAMOND_CHESTPLATE || client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.NETHERITE_CHESTPLATE;
            int var2 = !var1 ? WorldUtil02.calculateValue05(9, 45) : WorldUtil02.calculateValue13(Items.ELYTRA, 9, 45);
            int var3 = !var1 ? WorldUtil02.calculateValue05(0, 8) : WorldUtil02.calculateValue13(Items.ELYTRA, 0, 8);
            if (var1 && this.flag) {
               if (var2 == -1 && var3 == -1) {
                  ChatUtil.sendClientMessage("Элитра не найдена в инвентаре.");
               } else {
                  if ((Boolean)this.booleanSetting.getObject() && (Boolean)this.booleanSetting2.getObject()) {
                     if (var3 != -1) {
                        WorldUtil02.perform06(6, var3);
                     }

                     if (var3 == -1) {
                        WorldUtil02.perform06(var2, 7);
                        WorldUtil02.perform06(6, 7);
                        WorldUtil02.perform06(var2, 7);
                     }
                  }

                  ChatUtil.sendClientMessage("Свапнул на элитру.");
               }
            }
         }
      }
   }
}
