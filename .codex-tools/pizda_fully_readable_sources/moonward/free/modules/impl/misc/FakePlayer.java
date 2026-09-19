package moonward.free.modules.impl.misc;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;

public class FakePlayer extends Module {
   public OtherClientPlayerEntity otherClientPlayerEntity;

   public FakePlayer() {
      super("FakePlayer", ModuleCategory.MISC);
   }

   public void onEnable() {
      if (!isInputBlocked()) {
         GameProfile var1 = new GameProfile(UUID.randomUUID(), client.player.getName().getString());
         this.otherClientPlayerEntity = new OtherClientPlayerEntity(client.world, var1);
         this.otherClientPlayerEntity.copyFrom(client.player);
         this.otherClientPlayerEntity.setYaw(client.player.getYaw());
         this.otherClientPlayerEntity.setPitch(client.player.getPitch());
         this.otherClientPlayerEntity.setBodyYaw(client.player.getBodyYaw());
         this.otherClientPlayerEntity.setHeadYaw(client.player.getHeadYaw());
         this.otherClientPlayerEntity.setHealth(client.player.getHealth());
         this.otherClientPlayerEntity.hurtTime = 0;
         this.otherClientPlayerEntity.timeUntilRegen = 0;
         this.otherClientPlayerEntity.setVelocity(0.0, 0.0, 0.0);
         client.world.addEntity(this.otherClientPlayerEntity);
         super.onEnable();
      }
   }

   public void onDisable() {
      this.getOtherClientPlayerEntity();
      super.onDisable();
   }

   @EventHandler
   public void onEvent01(PacketSendEvent event) {
      if (event.getPacket() instanceof GameJoinS2CPacket || event.getPacket() instanceof PlayerRespawnS2CPacket || event.getPacket() instanceof DisconnectS2CPacket) {
         this.setEnabled(false);
      }

   }

   public void getOtherClientPlayerEntity() {
      if (client.world != null && this.otherClientPlayerEntity != null) {
         client.world.removeEntity(this.otherClientPlayerEntity.getId(), RemovalReason.DISCARDED);
         this.otherClientPlayerEntity = null;
      }

   }
}
