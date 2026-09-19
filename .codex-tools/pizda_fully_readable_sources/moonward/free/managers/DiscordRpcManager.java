package moonward.free.managers;

import dev.firstdark.rpc.DiscordRpc;
import dev.firstdark.rpc.enums.ActivityType;
import dev.firstdark.rpc.enums.ErrorCode;
import dev.firstdark.rpc.handlers.RPCEventHandler;
import dev.firstdark.rpc.models.DiscordRichPresence;
import dev.firstdark.rpc.models.User;
import dev.firstdark.rpc.models.DiscordRichPresence.RPCButton;
import java.io.PrintStream;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;

public class DiscordRpcManager implements MinecraftAccess {
   public DiscordRpc discordRpc;
   public static final String text = "1479479412914258053";
   public boolean flag = false;
   public boolean flag2 = false;

   public DiscordRpcManager() {
      Moonward.instance.eventHandler.subscribe(this);
      this.discordRpc = new DiscordRpc();
      RPCEventHandler var1 = new RPCEventHandler() {
         public void ready(User user) {
            DiscordRpcManager.this.flag = true;
         }

         public void disconnected(ErrorCode errorCode, String message) {
            DiscordRpcManager.this.flag = false;
         }

         public void errored(ErrorCode errorCode, String message) {
            PrintStream var10000 = System.err;
            String var10001 = String.valueOf(errorCode);
            var10000.println("Discord RPC Error: " + var10001 + " - " + message);
         }
      };

      try {
         this.discordRpc.init("1479479412914258053", var1, false);
      } catch (Exception var3) {
         System.err.println("Failed to connect to Discord IPC: " + var3.getMessage());
      }

   }

   @EventHandler
   public void getDiscordRpc(ClientStopEvent e) {
      if (this.discordRpc != null && this.flag) {
         String var2;
         if (client.player != null && client.world != null) {
            if (client.getCurrentServerEntry() != null && client.getCurrentServerEntry().address != null) {
               var2 = "На сервере: " + client.getCurrentServerEntry().address;
            } else if (client.isInSingleplayer()) {
               var2 = "В одиночной игре";
            } else {
               var2 = "В игре";
            }
         } else if (client.currentScreen != null) {
            String var3 = client.currentScreen.getClass().getSimpleName();
            if (client.currentScreen instanceof TitleScreen) {
               var2 = "В главном меню";
            } else if (client.currentScreen instanceof MultiplayerScreen) {
               var2 = "В списке серверов";
            } else if (client.currentScreen instanceof OptionsScreen) {
               var2 = "В настройках";
            } else if (!var3.contains("Alt") && !var3.contains("Account")) {
               var2 = "В главном меню";
            } else {
               var2 = "Выбирает аккаунт";
            }
         } else {
            var2 = "В главном меню";
         }

         DiscordRichPresence.DiscordRichPresenceBuilder var4 = DiscordRichPresence.builder().details(var2).state("Version: Test 22.04.2026").largeImageKey("logo").largeImageText("Moonward 1.21.4").startTimestamp(Moonward.instance.initTime / 1000L).activityType(ActivityType.PLAYING);
         if (!this.flag2) {
            var4.button(RPCButton.of("Дискорд чита", "https://discord.gg/HHnNmnExK8"));
            this.flag2 = true;
         }

         this.discordRpc.updatePresence(var4.build());
      }
   }

   public void getDiscordRpc() {
      if (this.discordRpc != null) {
         try {
            this.discordRpc.shutdown();
         } catch (Exception var2) {
            System.err.println("Error closing Discord IPC: " + var2.getMessage());
         }
      }

   }
}
