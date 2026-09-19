package moonward.free;

import java.io.File;
import java.lang.invoke.MethodHandles;
import meteordevelopment.orbit.EventBus;
import meteordevelopment.orbit.IEventBus;
import moonward.free.managers.CommandManager;
import moonward.free.managers.ConfigManager;
import moonward.free.managers.DiscordRpcManager;
import moonward.free.managers.DragManager;
import moonward.free.managers.FriendManager;
import moonward.free.managers.MacroManager;
import moonward.free.managers.ModuleManager;
import moonward.free.managers.RotationManager;
import moonward.free.managers.ServerListManager;
import moonward.free.managers.StaffManager;
import moonward.free.managers.TextureManager;
import moonward.free.managers.WaypointManager;
import moonward.free.screen.clickgui.ClickGui01;
import moonward.free.screen.mainmenu.MainMenu01;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.other.ClientUtil06;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Moonward implements ModInitializer, MinecraftAccess {
   public static Moonward instance;
   public IEventBus eventHandler;
   public StaffManager notifyManager;
   public FriendManager friendManager;
   public ServerListManager staffManager;
   public ModuleManager moduleManager;
   public CommandManager commandManager;
   public RotationManager serverManager;
   public MacroManager macroManager;
   public DragManager hudManager;
   public ConfigManager configManager;
   public TextureManager waypointManager;
   public WaypointManager partyManager;
   public DiscordRpcManager discordRPCManager;
   public ClickGui01 clickGui;
   public MainMenu01 mainMenu;
   public ClientUtil06 tpsGetter;
   public boolean panic = false;
   public long initTime;
   public static Logger LOGGER = LogManager.getLogger(Moonward.class);
   public final File globalsDir;
   public final File configsDir;
   public final File abItemsDir;

   public Moonward() {
      this.globalsDir = new File(client.runDirectory, "moonward");
      this.configsDir = new File(this.globalsDir, "configs");
      this.abItemsDir = new File(this.globalsDir, "abitems");
   }

   public void onInitialize() {
      LOGGER.info("[Moonward] Starting initialization.");
      this.initTime = System.currentTimeMillis();
      instance = this;
      this.createDirs(this.globalsDir, this.configsDir);
      this.eventHandler = new EventBus();
      this.eventHandler.registerLambdaFactory(Moonward.class.getPackageName(), (lookupInMethod, klass) -> (MethodHandles.Lookup)lookupInMethod.invoke((Object)null, klass, MethodHandles.lookup()));
      this.notifyManager = new StaffManager();
      this.friendManager = new FriendManager();
      this.staffManager = new ServerListManager();
      this.partyManager = new WaypointManager();
      this.moduleManager = new ModuleManager();
      this.commandManager = new CommandManager();
      this.serverManager = new RotationManager();
      this.macroManager = new MacroManager();
      this.hudManager = new DragManager();
      this.configManager = new ConfigManager();
      this.waypointManager = new TextureManager();
      this.discordRPCManager = new DiscordRpcManager();
      this.clickGui = new ClickGui01();
      this.mainMenu = new MainMenu01();
      this.tpsGetter = new ClientUtil06();
      File var1 = new File("moonward/configs/");
      if (!var1.exists()) {
         var1.mkdirs();
      }

      LOGGER.info("[Moonward] Successfully initialized for {} ms.", System.currentTimeMillis() - this.initTime);
   }

   private void createDirs(File... file) {
      for(File var5 : file) {
         var5.mkdirs();
      }

   }

   public static Identifier id(String texture) {
      return Identifier.of("moonward", texture);
   }
}
