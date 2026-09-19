package org.figuramc.figura;

import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import net.minecraft.class_1297;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_3695;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.local.CacheAvatarLoader;
import org.figuramc.figura.avatar.local.LocalAvatarFetcher;
import org.figuramc.figura.avatar.local.LocalAvatarLoader;
import org.figuramc.figura.backend2.NetworkStuff;
import org.figuramc.figura.compat.GeckoLibCompat;
import org.figuramc.figura.compat.SimpleVCCompat;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.entries.EntryPointManager;
import org.figuramc.figura.font.Emojis;
import org.figuramc.figura.lua.FiguraLuaPrinter;
import org.figuramc.figura.lua.docs.FiguraDocsManager;
import org.figuramc.figura.mixin.MinecraftAccesor;
import org.figuramc.figura.mixin.SkullBlockEntityAccessor;
import org.figuramc.figura.permissions.PermissionManager;
import org.figuramc.figura.resources.FiguraRuntimeResources;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.FiguraModMetadata;
import org.figuramc.figura.utils.FiguraResourceListener;
import org.figuramc.figura.utils.IOUtils;
import org.figuramc.figura.utils.PlatformUtils;
import org.figuramc.figura.utils.TextUtils;
import org.figuramc.figura.utils.Version;
import org.figuramc.figura.wizards.AvatarWizard;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FiguraMod {
   public static final String MOD_ID = "figura";
   public static final String MOD_NAME = "Figura";
   public static final FiguraModMetadata METADATA = FiguraModMetadata.getMetadataForMod("figura");
   public static final Version VERSION = new Version(PlatformUtils.getFiguraModVersionString());
   public static final Calendar CALENDAR = Calendar.getInstance();
   public static final Path GAME_DIR = PlatformUtils.getGameDir().normalize();
   public static final Logger LOGGER = LoggerFactory.getLogger("Figura");
   public static final float VERTEX_OFFSET = -5.0E-4F;
   public static int ticks;
   public static class_1297 extendedPickEntity;
   public static class_2561 splashText;
   public static boolean parseMessages = true;
   public static boolean processingKeybind;

   public static boolean debugModeEnabled() {
      return Configs.DEBUG_MODE != null && Configs.DEBUG_MODE.value;
   }

   public static void onClientInit() {
      EntryPointManager.init();
      PermissionManager.init();
      LocalAvatarFetcher.init();
      CacheAvatarLoader.init();
      FiguraDocsManager.init();
      FiguraRuntimeResources.init();
      GeckoLibCompat.init();
      SimpleVCCompat.init();
   }

   public static List<FiguraResourceListener> getResourceListeners() {
      List<FiguraResourceListener> listeners = new ArrayList<>();
      listeners.add(LocalAvatarLoader.AVATAR_LISTENER);
      listeners.add(Emojis.RESOURCE_LISTENER);
      listeners.add(AvatarWizard.RESOURCE_LISTENER);
      listeners.add(AvatarManager.RESOURCE_RELOAD_EVENT);
      return listeners;
   }

   public static void tick() {
      pushProfiler("network");
      NetworkStuff.tick();
      popPushProfiler("files");
      LocalAvatarLoader.tick();
      LocalAvatarFetcher.tick();
      if (class_310.method_1551().field_1724 != null) {
         popPushProfiler("avatars");
         AvatarManager.tickLoadedAvatars();
      }

      popPushProfiler("chatPrint");
      FiguraLuaPrinter.printChatFromQueue();
      popPushProfiler("emojiAnim");
      Emojis.tickAnimations();
      popProfiler();
      ticks++;
   }

   public static void debug(String str, Object... args) {
      if (debugModeEnabled()) {
         LOGGER.info("[DEBUG] " + str, args);
      } else {
         LOGGER.debug(str, args);
      }
   }

   public static Path getFiguraDirectory() {
      String config = Configs.MAIN_DIR.value;
      Path p = config.isBlank() ? GAME_DIR.resolve("figura") : Path.of(config);
      return IOUtils.createDirIfNeeded(p);
   }

   public static Path getCacheDirectory() {
      return IOUtils.getOrCreateDir(getFiguraDirectory(), Configs.LOCAL_ASSETS.value ? "local_cache" : "cache");
   }

   public static UUID getLocalPlayerUUID() {
      class_1297 player = class_310.method_1551().field_1724;
      return player != null ? player.method_5667() : class_310.method_1551().method_1548().method_44717();
   }

   public static boolean isLocal(UUID other) {
      return getLocalPlayerUUID().equals(other);
   }

   public static void sendChatMessage(class_2561 message) {
      if (class_310.method_1551().field_1705 != null) {
         parseMessages = false;
         class_310.method_1551().field_1705.method_1743().method_1812(TextUtils.replaceTabs(message));
         parseMessages = true;
      } else {
         LOGGER.info(message.getString());
      }
   }

   public static UUID playerNameToUUID(String playerName) {
      LoadingCache<String, CompletableFuture<Optional<GameProfile>>> cache = SkullBlockEntityAccessor.getProfileCache();
      if (cache == null) {
         return null;
      } else {
         Optional<GameProfile> profile = Optional.empty();

         try {
            try {
               profile = (Optional<GameProfile>)((CompletableFuture)cache.get(playerName)).get();
            } catch (InterruptedException var4) {
            }
         } catch (ExecutionException var5) {
         }

         return profile.<UUID>map(GameProfile::getId).orElse(null);
      }
   }

   public static class_2583 getAccentColor() {
      Avatar avatar = AvatarManager.getAvatarForPlayer(getLocalPlayerUUID());
      int color = avatar != null
         ? ColorUtils.rgbToInt(ColorUtils.userInputHex(avatar.color, ColorUtils.Colors.AWESOME_BLUE.vec))
         : ColorUtils.Colors.AWESOME_BLUE.hex;
      return class_2583.field_24360.method_36139(color);
   }

   public static void pushProfiler(String name) {
      ((MinecraftAccesor)class_310.method_1551()).figura$invokeGetMetricsRecorder().method_34774().method_15396(name);
   }

   public static void pushProfiler(Avatar avatar) {
      ((MinecraftAccesor)class_310.method_1551())
         .figura$invokeGetMetricsRecorder()
         .method_34774()
         .method_15396(avatar.entityName.isBlank() ? avatar.owner.toString() : avatar.entityName);
   }

   public static void popPushProfiler(String name) {
      ((MinecraftAccesor)class_310.method_1551()).figura$invokeGetMetricsRecorder().method_34774().method_15405(name);
   }

   public static void popProfiler() {
      ((MinecraftAccesor)class_310.method_1551()).figura$invokeGetMetricsRecorder().method_34774().method_15407();
   }

   public static <T> T popReturnProfiler(T var) {
      ((MinecraftAccesor)class_310.method_1551()).figura$invokeGetMetricsRecorder().method_34774().method_15407();
      return var;
   }

   public static void popProfiler(int times) {
      class_3695 profiler = ((MinecraftAccesor)class_310.method_1551()).figura$invokeGetMetricsRecorder().method_34774();

      for (int i = 0; i < times; i++) {
         profiler.method_15407();
      }
   }

   public static enum Links {
      Wiki,
      Kofi,
      OpenCollective,
      Discord,
      Github,
      Modrinth,
      Curseforge,
      LuaManual;

      public final String url;
      public final class_2583 style;

      private Links(String url, class_2583 style) {
         this.url = url;
         this.style = style;
      }

      // $VF: Failed to inline enum fields
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      static {
         Wiki = new FiguraMod.Links("https://wiki.figuramc.org/", ColorUtils.Colors.AWESOME_BLUE.style);
         Kofi = new FiguraMod.Links("https://ko-fi.com/skyrina", ColorUtils.Colors.KOFI.style);
         OpenCollective = new FiguraMod.Links("https://opencollective.com/figura", ColorUtils.Colors.KOFI.style);
         Discord = new FiguraMod.Links("https://discord.figuramc.org/", ColorUtils.Colors.DISCORD.style);
         Github = new FiguraMod.Links("https://github.com/FiguraMC/Figura", ColorUtils.Colors.GITHUB.style);
         Modrinth = new FiguraMod.Links("https://modrinth.com/mod/figura", ColorUtils.Colors.MODRINTH.style);
         Curseforge = new FiguraMod.Links("https://www.curseforge.com/minecraft/mc-mods/figura", ColorUtils.Colors.CURSEFORGE.style);
         LuaManual = new FiguraMod.Links("https://www.lua.org/manual/5.2/manual.html", ColorUtils.Colors.LUA_LOG.style);
      }
   }
}
