package moonward.free.modules.impl.movement;

import java.awt.Color;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.utils.network.PacketUtil;
import moonward.free.utils.render.RenderUtil03;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Mode;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.math.Box;

public class Blink extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Dummy", true);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("Ambush", false);
   public final BooleanSetting booleanSetting3 = new BooleanSetting("RenderBox", true);
   public final BooleanSetting booleanSetting4 = new BooleanSetting("AutoReset", false);
   public final SliderSetting sliderSetting;
   public final SettingGroup<Inner01> settingGroup;
   public final BooleanSetting booleanSetting5;
   public final CopyOnWriteArrayList<Packet<?>> copyOnWriteArrayList;
   public OtherClientPlayerEntity otherClientPlayerEntity;
   public Box box;
   public static int index = -1;

   public Blink() {
      super("Blink", ModuleCategory.MOVEMENT);
      BooleanSetting var10008 = this.booleanSetting4;
      Objects.requireNonNull(var10008);
      this.sliderSetting = new SliderSetting("ResetAfter", 100.0F, 1.0F, 1000.0F, 1.0F, var10008::getObject);
      Inner01 var10004 = Blink.Inner01.VALUE_2;
      BooleanSetting var10005 = this.booleanSetting4;
      Objects.requireNonNull(var10005);
      this.settingGroup = new SettingGroup<Inner01>("ResetAction", var10004, var10005::getObject);
      Boolean var1 = true;
      var10005 = this.booleanSetting4;
      Objects.requireNonNull(var10005);
      this.booleanSetting5 = new BooleanSetting("AutoDisable", var1, var10005::getObject);
      this.copyOnWriteArrayList = new CopyOnWriteArrayList();
      this.otherClientPlayerEntity = null;
      this.box = null;
   }

   public void onEnable() {
      super.onEnable();
      if (!isInputBlocked()) {
         this.box = client.player.getBoundingBox();
         this.copyOnWriteArrayList.clear();
         if ((Boolean)this.booleanSetting.getObject()) {
            this.setOtherClientPlayerEntity();
         }

      }
   }

   public void onDisable() {
      super.onDisable();
      this.getCopyOnWriteArrayList();
      this.getOtherClientPlayerEntity();
      this.copyOnWriteArrayList.clear();
      this.box = null;
   }

   @EventHandler
   public void getBooleanSetting2(PacketSendEvent e) {
      if (!isInputBlocked()) {
         Packet var2 = e.getPacket();
         if (e.getInner01() != PacketSendEvent.Inner01.VALUE_2 || !(var2 instanceof PlayerRespawnS2CPacket) && !(var2 instanceof GameJoinS2CPacket)) {
            if (e.getInner01() == PacketSendEvent.Inner01.VALUE_1) {
               if (var2 instanceof ClientStatusC2SPacket) {
                  ClientStatusC2SPacket var3 = (ClientStatusC2SPacket)var2;
                  if (var3.getMode() == Mode.PERFORM_RESPAWN) {
                     this.setEnabled(false);
                     return;
                  }
               }

               if ((Boolean)this.booleanSetting2.getObject() && var2 instanceof PlayerInteractEntityC2SPacket) {
                  this.setEnabled(false);
                  return;
               }

               if (index < 0) {
                  this.copyOnWriteArrayList.add(var2);
                  e.cancel();
               }
            }

         } else {
            this.setEnabled(false);
         }
      }
   }

   @EventHandler
   public void getIndex(PlayerMotionEvent e) {
      if (!isInputBlocked()) {
         --index;
         if (index >= 0 && !this.copyOnWriteArrayList.isEmpty()) {
            this.box = client.player.getBoundingBox();
            this.getCopyOnWriteArrayList();
         }

         if ((Boolean)this.booleanSetting4.getObject() && this.copyOnWriteArrayList.size() > ((Float)this.sliderSetting.getObject()).intValue()) {
            switch (((Inner01)this.settingGroup.getObject()).ordinal()) {
               case 0:
                  this.getCopyOnWriteArrayList2();
                  break;
               case 1:
                  this.getCopyOnWriteArrayList();
                  if (this.otherClientPlayerEntity != null) {
                     this.otherClientPlayerEntity.copyPositionAndRotation(client.player);
                  }

                  this.box = client.player.getBoundingBox();
            }

            if ((Boolean)this.booleanSetting5.getObject()) {
               this.setEnabled(false);
            }
         }

      }
   }

   @EventHandler
   public void getBooleanSetting3(WorldRenderEvent.Inner02 e) {
      if (!isInputBlocked() && (Boolean)this.booleanSetting3.getObject() && this.box != null) {
         RenderUtil03.render02(e.getMatrixStack(), this.box, true, new Color(255, 255, 255, 50), true, Color.WHITE);
      }
   }

   public void setOtherClientPlayerEntity() {
      if (client.player != null && client.world != null) {
         this.otherClientPlayerEntity = new OtherClientPlayerEntity(client.world, client.player.getGameProfile());
         this.otherClientPlayerEntity.setHeadYaw(client.player.getHeadYaw());
         this.otherClientPlayerEntity.copyPositionAndRotation(client.player);
         this.otherClientPlayerEntity.setUuid(UUID.randomUUID());
         client.world.addEntity(this.otherClientPlayerEntity);
      }
   }

   public void getOtherClientPlayerEntity() {
      if (this.otherClientPlayerEntity != null && client.world != null) {
         client.world.removeEntity(this.otherClientPlayerEntity.getId(), RemovalReason.DISCARDED);
         this.otherClientPlayerEntity = null;
      }

   }

   public void getCopyOnWriteArrayList() {
      for(Packet var2 : this.copyOnWriteArrayList) {
         PacketUtil.sendPacket(var2);
      }

      this.copyOnWriteArrayList.clear();
   }

   public void getCopyOnWriteArrayList2() {
      this.copyOnWriteArrayList.clear();
   }

   public static enum Inner01 implements SettingVisibility {
      VALUE_1("Reset"),
      VALUE_2("Blink");

      public final String text;

      public Inner01(String name) {
         this.text = name;
      }

      public String getName() {
         return this.text;
      }
   }
}
