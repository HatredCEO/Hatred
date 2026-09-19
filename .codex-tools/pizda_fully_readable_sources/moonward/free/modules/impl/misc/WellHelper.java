package moonward.free.modules.impl.misc;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.impl.BooleanSetting;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class WellHelper extends Module {
   public final BooleanSetting booleanSetting = new BooleanSetting("Invsee элитры", true);
   public final List<String> list = new ArrayList();
   public String text = null;
   public boolean flag = false;
   public boolean flag2 = false;
   public int index = 0;
   public int index2 = 0;
   public static final Pattern pattern = Pattern.compile("([a-zA-Z0-9_]{3,16})\\s+\\d+");

   public WellHelper() {
      super("WellHelper", ModuleCategory.MISC);
   }

   @EventHandler
   public void getBooleanSetting(PacketSendEvent e) {
      if (!isInputBlocked()) {
         if (e.getInner01() == PacketSendEvent.Inner01.VALUE_2) {
            Packet var3 = e.getPacket();
            if (var3 instanceof GameMessageS2CPacket) {
               GameMessageS2CPacket var2 = (GameMessageS2CPacket)var3;
               if ((Boolean)this.booleanSetting.getObject()) {
                  String var6 = var2.content().getString();
                  if (var6.toLowerCase().contains("игроки рядом")) {
                     this.list.clear();
                     this.text = null;
                     this.flag = false;
                     this.flag2 = true;
                     this.index2 = 15;
                     return;
                  }

                  if (this.flag2) {
                     Matcher var4 = pattern.matcher(var6);
                     if (var4.find()) {
                        String var5 = var4.group(1);
                        if (!var5.equalsIgnoreCase(client.player.getName().getString()) && !this.list.contains(var5)) {
                           this.list.add(var5);
                        }

                        this.index2 = 15;
                     }
                  }
               }
            }

         }
      }
   }

   @EventHandler
   public void getBooleanSetting(ClientStopEvent e) {
      if (!isInputBlocked() && (Boolean)this.booleanSetting.getObject()) {
         if (this.flag2) {
            --this.index2;
            if (this.index2 <= 0) {
               this.flag2 = false;
               if (!this.list.isEmpty()) {
                  this.index = 10;
               }
            }

         } else if (this.index > 0) {
            --this.index;
            if (this.index == 0 && !this.list.isEmpty() && !this.flag) {
               this.getList();
            }

         } else {
            if (this.flag && this.text != null) {
               Screen var3 = client.currentScreen;
               if (var3 instanceof GenericContainerScreen) {
                  GenericContainerScreen var2 = (GenericContainerScreen)var3;
                  boolean var8 = false;
                  int var4 = ((GenericContainerScreenHandler)var2.getScreenHandler()).getRows() * 9;

                  for(int var5 = 0; var5 < var4; ++var5) {
                     Slot var6 = (Slot)((GenericContainerScreenHandler)var2.getScreenHandler()).slots.get(var5);
                     ItemStack var7 = var6.getStack();
                     if (var7.getItem() == Items.ELYTRA) {
                        var8 = true;
                        break;
                     }
                  }

                  if (var8) {
                     client.inGameHud.getChatHud().addMessage(Text.literal(this.text).formatted(Formatting.GREEN).append(Text.literal(" имеет ЭЛИТРЫ!").formatted(Formatting.LIGHT_PURPLE)));
                  }

                  client.player.closeHandledScreen();
                  this.text = null;
                  this.flag = false;
                  if (!this.list.isEmpty()) {
                     this.index = 15;
                  }
               }
            }

         }
      }
   }

   public void getList() {
      if (!this.list.isEmpty() && client.getNetworkHandler() != null) {
         this.text = (String)this.list.remove(0);
         this.flag = true;
         client.getNetworkHandler().sendChatCommand("invsee " + this.text);
      }
   }
}
