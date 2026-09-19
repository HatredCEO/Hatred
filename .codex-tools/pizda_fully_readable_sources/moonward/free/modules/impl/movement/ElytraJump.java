package moonward.free.modules.impl.movement;

import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;

public class ElytraJump extends Module {
   public boolean flag = false;
   public boolean flag2 = false;
   public int index = -1;
   public boolean flag3 = false;
   public boolean flag4 = false;
   public final SliderSetting sliderSetting = new SliderSetting("Вертикальная скорость", 0.4F, 0.0F, 3.0F, 0.05F);

   public ElytraJump() {
      super("ElytraJump", ModuleCategory.MOVEMENT);
   }

   public void onEnable() {
      super.onEnable();
      this.setFlag3();
      this.perform01();
      client.player.jump();
      this.flag = true;
      this.flag2 = false;
      client.options.forwardKey.setPressed(false);
      this.flag4 = true;
   }

   public void setFlag3() {
      if (client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() != Items.ELYTRA) {
         int var1 = this.calculateValue01();
         if (var1 != -1) {
            this.flag3 = true;
            this.index = var1;
            WorldUtil02.perform06(var1, 6);
         }
      }

   }

   public int calculateValue01() {
      int var1 = WorldUtil02.calculateValue13(Items.ELYTRA, 0, 8);
      return var1 != -1 ? var1 : WorldUtil02.calculateValue13(Items.ELYTRA, 9, 35);
   }

   public void perform01() {
      byte var1 = 6;
      if (client.player.getInventory().getStack(var1).getItem() != Items.ELYTRA) {
         int var2 = WorldUtil02.calculateValue13(Items.ELYTRA, 0, 35);
         if (var2 != -1 && var2 != var1) {
            WorldUtil02.perform06(var2, var1);
         }

      }
   }

   @EventHandler
   public void getFlag4(PlayerMotionEvent e) {
      if (this.isEnabled() && client.player != null) {
         if (this.flag4 && client.player.getEquippedStack(EquipmentSlot.CHEST).getItem() != Items.ELYTRA) {
            this.setEnabled(false);
         } else {
            if (this.flag && !client.player.isGliding() && client.player.getVelocity().y < 0.0) {
               client.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(client.player, Mode.START_FALL_FLYING));
            }

            if (client.player.isGliding() && !this.flag2) {
               client.player.setVelocity(0.0, client.player.getVelocity().y, 0.0);
               int var2 = WorldUtil02.calculateValue08(Items.FIREWORK_ROCKET);
               if (var2 == -1) {
                  var2 = WorldUtil02.calculateValue13(Items.FIREWORK_ROCKET, 0, 35);
               }

               if (var2 != -1) {
                  int var3 = client.player.getInventory().selectedSlot;
                  WorldUtil02.perform02(WorldUtil02.Inner01.VALUE_2, var2, var3);
                  float var4 = client.player.getPitch() < 0.0F ? -90.0F : 90.0F;
                  client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(client.player.getYaw(), var4, client.player.isOnGround(), false));
                  client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
                  WorldUtil02.perform07(WorldUtil02.Inner04.VALUE_1);
                  client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(client.player.getYaw(), client.player.getPitch(), client.player.isOnGround(), false));
                  WorldUtil02.perform03(WorldUtil02.Inner01.VALUE_2, var2, var3);
                  this.flag2 = true;
               }
            }

            if (this.flag2) {
               double var5 = client.player.getPitch() < 0.0F ? (double)(Float)this.sliderSetting.getObject() : (double)(-(Float)this.sliderSetting.getObject());
               client.player.setVelocity(0.0, var5, 0.0);
            }

         }
      }
   }

   public void onDisable() {
      super.onDisable();
      this.flag = false;
      this.flag2 = false;
      if (this.flag3) {
         WorldUtil02.perform06(this.index, 6);
      }

      client.player.setPose(EntityPose.STANDING);
   }
}
