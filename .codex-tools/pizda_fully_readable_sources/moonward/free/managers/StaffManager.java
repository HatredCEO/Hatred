package moonward.free.managers;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.hud.HudAnchor;
import moonward.free.modules.api.Module;
import moonward.free.modules.impl.render.HUD;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.notify.Notification01;
import moonward.free.utils.notify.Notification02;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;

public class StaffManager implements MinecraftAccess {
   public final List<Notification01> list = new ArrayList();

   public StaffManager() {
      Moonward.instance.eventHandler.subscribe(this);
   }

   public void getList(Notification01 notify) {
      if (this.list.size() >= 4) {
         this.list.remove(0);
      }

      this.list.add(notify);
   }

   @EventHandler
   public void onEvent01(PacketSendEvent e) {
      if (!Module.isInputBlocked() && !Moonward.instance.panic) {
         Packet var3 = e.getPacket();
         if (var3 instanceof GameMessageS2CPacket) {
            GameMessageS2CPacket var2 = (GameMessageS2CPacket)var3;
            String var9 = var2.content().getString();
            String var4 = var9.trim().toLowerCase();
            if (var4.contains("spec") || var4.contains("спек") || var4.contains("spek") || var4.contains("ызус")) {
               PlayerEntity var5 = null;

               for(PlayerEntity var7 : client.world.getPlayers()) {
                  String var8 = var7.getGameProfile().getName();
                  if (var8 != null && !var8.isEmpty() && var9.contains(var8)) {
                     var5 = var7;
                     break;
                  }
               }

               if (var5 != null) {
                  double var10 = (double)var5.distanceTo(client.player);
                  if (var10 <= 100.0) {
                     String var10000 = var5.getGameProfile().getName();
                     String var11 = var10000 + " - " + I18n.translate("notifymanager.specrequest", new Object[0]);
                     this.getList(new Notification01(Notification02.notificationType3, var11, 1500L));
                  }
               }
            }
         }

      }
   }

   @EventHandler
   public void getList(HudRenderEvent e) {
      if (!Module.isInputBlocked() && !Moonward.instance.panic) {
         HUD var2 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         BooleanSetting var3 = var2.getMap("notifications");
         if (!this.list.isEmpty() && var3 != null && (Boolean)var3.getObject() && var2.isEnabled()) {
            this.list.removeIf(Notification01::isMathUtil03);
            boolean var4 = var2.settingGroup.getObject() == HudAnchor.VALUE_2;
            if (var4) {
               float var5 = 22.0F;
               float var6 = 4.0F;
               int var7 = client.getWindow().getScaledHeight();
               List var8 = Lists.reverse(Lists.newArrayList(this.list));
               float var9 = 10.0F;

               for(Notification01 var11 : var8) {
                  float var12 = (float)var7 - var9 - var5;
                  var11.perform02(var12);
                  var9 += var5 + var6;
               }
            } else {
               float var13 = (float)client.getWindow().getScaledHeight() / 2.0F + 26.0F;

               for(Notification01 var15 : Lists.newArrayList(this.list)) {
                  var13 -= 13.0F;
                  var15.perform02(var13 + (float)(this.list.size() * 13));
               }
            }

         }
      }
   }
}
