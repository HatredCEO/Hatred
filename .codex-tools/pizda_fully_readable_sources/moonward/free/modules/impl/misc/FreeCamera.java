package moonward.free.modules.impl.misc;

import com.mojang.authlib.GameProfile;
import java.util.Set;
import java.util.UUID;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.movement.MovementUtil02;
import moonward.free.utils.network.PacketUtil;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.player.PlayerPosition;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.util.math.Vec3d;

public class FreeCamera extends Module {
   public final SliderSetting sliderSetting = new SliderSetting("Скорость по Y", 0.5F, 0.1F, 1.0F, 0.1F);
   public Vec3d vec3d;
   public float floatValue;
   public float floatValue2;
   public OtherClientPlayerEntity otherClientPlayerEntity;
   public Vec3d vec3d2;

   public FreeCamera() {
      super("FreeCamera", ModuleCategory.MISC);
   }

   public void onEnable() {
      if (client.player != null && client.world != null && client.getNetworkHandler() != null) {
         this.vec3d = client.player.getPos();
         this.floatValue = client.player.getYaw();
         this.floatValue2 = client.player.getPitch();
         GameProfile var1 = new GameProfile(UUID.randomUUID(), client.player.getName().getString());
         this.otherClientPlayerEntity = new OtherClientPlayerEntity(client.world, var1);
         this.otherClientPlayerEntity.copyFrom(client.player);
         this.otherClientPlayerEntity.setPos(this.vec3d.x, this.vec3d.y, this.vec3d.z);
         this.otherClientPlayerEntity.setYaw(this.floatValue);
         this.otherClientPlayerEntity.setPitch(this.floatValue2);
         client.world.addEntity(this.otherClientPlayerEntity);
         client.player.noClip = true;
         if (this.vec3d2 == null) {
            this.vec3d2 = client.player.getVelocity();
         }

         client.player.setVelocity(Vec3d.ZERO);
         super.onEnable();
      }
   }

   public void onDisable() {
      if (client.player != null && client.world != null) {
         client.player.noClip = false;
         client.player.setPos(this.vec3d.x, this.vec3d.y, this.vec3d.z);
         client.player.setYaw(this.floatValue);
         client.player.setPitch(this.floatValue2);
         if (this.vec3d2 != null) {
            client.player.setVelocity(this.vec3d2);
            this.vec3d2 = null;
         }

         if (this.otherClientPlayerEntity != null) {
            client.world.removeEntity(this.otherClientPlayerEntity.getId(), RemovalReason.DISCARDED);
            this.otherClientPlayerEntity = null;
         }

         super.onDisable();
      }
   }

   @EventHandler
   public void getSliderSetting(ClientStopEvent e) {
      if (client.player != null) {
         if (client.currentScreen instanceof DownloadingTerrainScreen) {
            client.setScreen((Screen)null);
         }

         client.player.noClip = true;
         client.player.setVelocity(Vec3d.ZERO);
         float var2 = (Float)this.sliderSetting.getObject();
         Vec3d var3 = Vec3d.ZERO;
         MovementUtil02.perform02(1.0);
         if (client.options.jumpKey.isPressed()) {
            var3 = var3.add(0.0, (double)var2, 0.0);
         }

         if (client.options.sneakKey.isPressed()) {
            var3 = var3.subtract(0.0, (double)var2, 0.0);
         }

         client.player.setVelocity(client.player.getVelocity().x, var3.y, client.player.getVelocity().z);
      }
   }

   public void getOtherClientPlayerEntity(PlayerPosition pos, Set<PositionFlag> flags) {
      PlayerPosition var3 = PlayerPosition.fromEntityLerpTarget(this.otherClientPlayerEntity);
      PlayerPosition var4 = PlayerPosition.apply(var3, pos, flags);
      this.vec3d = new Vec3d(var4.position().getX(), var4.position().getY(), var4.position().getZ());
      this.floatValue = var4.yaw();
      this.floatValue2 = var4.pitch();
   }

   @EventHandler
   public void getVec3d(PacketSendEvent e) {
      Packet var3 = e.getPacket();
      if (var3 instanceof PlayerPositionLookS2CPacket var2) {
         if (client.world == null || client.player == null || !client.player.isAlive()) {
            return;
         }

         PacketUtil.sendPacketSilently(new TeleportConfirmC2SPacket(var2.teleportId()));
         if (!client.player.hasVehicle()) {
            this.getOtherClientPlayerEntity(var2.change(), var2.relatives());
         }

         PacketUtil.sendPacket(new PlayerMoveC2SPacket.Full(this.vec3d.getX(), this.vec3d.getY(), this.vec3d.getZ(), this.floatValue, this.floatValue2, false, false));
         e.cancel();
      }

      if (e.getPacket() instanceof PlayerMoveC2SPacket) {
         e.cancel();
      }

      var3 = e.getPacket();
      if (var3 instanceof PlayerInteractBlockC2SPacket var4) {
         PacketUtil.sendPacketSilently(new PlayerInteractItemC2SPacket(var4.getHand(), var4.getSequence(), client.player.getYaw(), client.player.getPitch()));
         e.cancel();
      }

      if (e.getPacket() instanceof GameJoinS2CPacket) {
         this.setEnabled(false);
      }

      if (e.getPacket() instanceof DisconnectS2CPacket) {
         this.setEnabled(false);
      }

      if (e.getPacket() instanceof PlayerRespawnS2CPacket) {
         this.setEnabled(false);
      }

   }
}
