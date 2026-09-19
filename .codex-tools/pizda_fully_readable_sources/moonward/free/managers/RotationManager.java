package moonward.free.managers;

import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.api.events.impl.PlayerEvent;
import moonward.free.modules.api.Module;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;

public class RotationManager implements MinecraftAccess {
   public int index;
   public float floatValue;
   public float floatValue2;
   public float floatValue3;
   public double doubleValue;
   public double doubleValue2;
   public double doubleValue3;
   public boolean flag;
   public boolean flag2;
   public boolean flag3;
   public boolean flag4;

   public RotationManager() {
      Moonward.instance.eventHandler.subscribe(this);
   }

   @EventHandler
   public void setFloatValue3(ClientStopEvent e) {
      if (!Module.isInputBlocked()) {
         double var2 = client.player.prevY - client.player.getY();
         if (client.player.isOnGround()) {
            this.floatValue3 = 0.0F;
         } else if (var2 > 0.0) {
            this.floatValue3 += (float)var2;
         }

      }
   }

   @EventHandler
   public void setDoubleValue(PacketSendEvent e) {
      if (!Module.isInputBlocked()) {
         Packet var3 = e.getPacket();
         if (var3 instanceof PlayerMoveC2SPacket) {
            PlayerMoveC2SPacket var2 = (PlayerMoveC2SPacket)var3;
            if (var2.changesPosition()) {
               this.doubleValue = var2.getX(client.player.getX());
               this.doubleValue2 = var2.getY(client.player.getY());
               this.doubleValue3 = var2.getZ(client.player.getZ());
            }

            if (var2.changesLook()) {
               this.floatValue = var2.getYaw(client.player.getYaw());
               this.floatValue2 = var2.getPitch(client.player.getPitch());
            }

            this.flag = var2.isOnGround();
            this.flag4 = var2.horizontalCollision();
         }

         var3 = e.getPacket();
         if (var3 instanceof UpdateSelectedSlotC2SPacket) {
            UpdateSelectedSlotC2SPacket var4 = (UpdateSelectedSlotC2SPacket)var3;
            this.index = var4.getSelectedSlot();
         }

         var3 = e.getPacket();
         if (var3 instanceof ClientCommandC2SPacket) {
            ClientCommandC2SPacket var5 = (ClientCommandC2SPacket)var3;
            switch (var5.getMode()) {
               case START_SPRINTING -> this.flag2 = true;
               case STOP_SPRINTING -> this.flag2 = false;
               case PRESS_SHIFT_KEY -> this.flag3 = true;
               case RELEASE_SHIFT_KEY -> this.flag3 = false;
            }
         }

      }
   }

   @EventHandler
   public void onEvent01(PacketSendEvent e) {
      if (!Module.isInputBlocked()) {
         Packet var3 = e.getPacket();
         if (var3 instanceof EntityStatusS2CPacket) {
            EntityStatusS2CPacket var2 = (EntityStatusS2CPacket)var3;
            if (var2.getStatus() == 35) {
               Entity var4 = var2.getEntity(client.world);
               if (!(var4 instanceof PlayerEntity)) {
                  return;
               }

               PlayerEntity var5 = (PlayerEntity)var4;
               Moonward.instance.eventHandler.post(new PlayerEvent(var5));
            }
         }

      }
   }

   @Generated
   public int getIndex() {
      return this.index;
   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }

   @Generated
   public float getFloatValue2() {
      return this.floatValue2;
   }

   @Generated
   public float getFloatValue3() {
      return this.floatValue3;
   }

   @Generated
   public double getDoubleValue() {
      return this.doubleValue;
   }

   @Generated
   public double getDoubleValue2() {
      return this.doubleValue2;
   }

   @Generated
   public double getDoubleValue3() {
      return this.doubleValue3;
   }

   @Generated
   public boolean isFlag() {
      return this.flag;
   }

   @Generated
   public boolean isFlag2() {
      return this.flag2;
   }

   @Generated
   public boolean isFlag3() {
      return this.flag3;
   }

   @Generated
   public boolean isFlag4() {
      return this.flag4;
   }
}
