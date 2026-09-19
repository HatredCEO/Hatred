package org.figuramc.figura.lua.api.net;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Locale;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_5250;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.docs.LuaFieldDoc;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.lua.docs.LuaMethodOverload;
import org.figuramc.figura.lua.docs.LuaTypeDoc;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.ColorUtils;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaValue;

@LuaWhitelist
@LuaTypeDoc(
   name = "NetworkingAPI",
   value = "net"
)
public class NetworkingAPI {
   private static FileOutputStream logFileOutputStream;
   private static final String NETWORKING_IS_HOST_ONLY = "NetworkingAPI is only allowed in a host environment!";
   private static final String NETWORKING_DISABLED_ERROR_TEXT = "Networking is disabled in config";
   private static final String NO_PERMISSION_ERROR_TEXT = "This avatar doesn't have networking permissions";
   private static final String NETWORKING_DISALLOWED_FOR_LINK_ERROR = "Networking whitelist/blacklist does not allow access to link: %s";
   private static final String MALFORMED_LINK_ERROR = "Link is malformed: %s (%s)";
   final Avatar owner;
   @LuaWhitelist
   @LuaFieldDoc("net.http")
   public final HttpRequestsAPI http;

   public NetworkingAPI(Avatar owner) {
      this.owner = owner;
      this.http = new HttpRequestsAPI(this);
   }

   public void securityCheck(String link) throws RuntimeException {
      if (!this.owner.isHost) {
         throw new LuaError("NetworkingAPI is only allowed in a host environment!");
      } else if (!Configs.ALLOW_NETWORKING.value) {
         throw new LuaError("Networking is disabled in config");
      } else if (this.owner.permissions.get(Permissions.NETWORKING) < 1) {
         this.owner.noPermissions.add(Permissions.NETWORKING);
         throw new LuaError("This avatar doesn't have networking permissions");
      } else if (!this.isLinkAllowed(link)) {
         throw new NetworkingAPI.LinkNotAllowedException("Networking whitelist/blacklist does not allow access to link: %s".formatted(link));
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      value = "net.is_networking_allowed",
      overloads = {@LuaMethodOverload(
         returnType = Boolean.class
      )}
   )
   public boolean isNetworkingAllowed() {
      return this.owner.isHost && Configs.ALLOW_NETWORKING.value && this.owner.permissions.get(Permissions.NETWORKING) >= 1;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      value = "net.is_link_allowed",
      overloads = {@LuaMethodOverload(
         argumentNames = {"link"},
         argumentTypes = {String.class},
         returnType = Boolean.class
      )}
   )
   public boolean isLinkAllowed(String link) {
      if (!this.owner.isHost) {
         throw new LuaError("NetworkingAPI is only allowed in a host environment!");
      } else {
         NetworkingAPI.RestrictionLevel level = NetworkingAPI.RestrictionLevel.getById(Configs.NETWORKING_RESTRICTION.value);
         if (level == null) {
            return false;
         } else {
            ArrayList<NetworkingAPI.Filter> filters = Configs.NETWORK_FILTER.getFilters();

            try {
               URL url = new URL(link);
               if (url.getPort() != -1 && url.getPort() != 80 && url.getPort() != 443) {
                  throw new LuaError("Port %s not allowed, only 80 (HTTP) and 443 (HTTPS) are permitted.".formatted(url.getPort()));
               } else {
                  return switch (level) {
                     case WHITELIST -> filters.stream().anyMatch(f -> f.matches(url.getHost()));
                     case BLACKLIST -> filters.stream().noneMatch(f -> f.matches(url.getHost()));
                     case NONE -> true;
                  };
               }
            } catch (MalformedURLException var5) {
               throw new LuaError("Link is malformed: %s (%s)".formatted(link, var5.getMessage()));
            }
         }
      }
   }

   void log(NetworkingAPI.LogSource source, class_2561 text) {
      int log = Configs.LOG_NETWORKING.value;
      if (log != 3) {
         class_5250 finalText = class_2561.method_43470("[networking:%s:%s] ".formatted(source.name().toLowerCase(Locale.US), this.owner.entityName))
            .method_27696(ColorUtils.Colors.LUA_PING.style)
            .method_10852(text.method_27661().method_27692(class_124.field_1068));
         String logTextString = finalText.getString();
         switch (log) {
            case 1:
               FiguraMod.LOGGER.info(logTextString);
               break;
            case 2:
               FiguraMod.sendChatMessage(finalText);
         }

         if (logFileOutputStream == null) {
            prepareLogStream();
         }

         try {
            LocalTime t = LocalTime.now();
            writeToLogStream("[%02d:%02d:%02d] [INFO] %s\n".formatted(t.getHour(), t.getMinute(), t.getSecond(), finalText.getString()));
         } catch (IOException var7) {
            throw new RuntimeException(var7);
         }
      }
   }

   void error(NetworkingAPI.LogSource source, class_2561 text) {
      int log = Configs.LOG_NETWORKING.value;
      if (log != 3) {
         class_5250 finalText = class_2561.method_43470("[networking:%s:%s] ".formatted(source.name().toLowerCase(Locale.US), this.owner.entityName))
            .method_27696(ColorUtils.Colors.LUA_ERROR.style)
            .method_10852(text.method_27661().method_27692(class_124.field_1068));
         String logTextString = finalText.getString();
         switch (log) {
            case 1:
               FiguraMod.LOGGER.error(logTextString);
               break;
            case 2:
               FiguraMod.sendChatMessage(finalText);
         }

         if (logFileOutputStream == null) {
            prepareLogStream();
         }

         try {
            LocalTime t = LocalTime.now();
            writeToLogStream("[%02d:%02d:%02d] [ERROR] %s\n".formatted(t.getHour(), t.getMinute(), t.getSecond(), finalText.getString()));
         } catch (IOException var7) {
            throw new RuntimeException(var7);
         }
      }
   }

   private static void writeToLogStream(String s) throws IOException {
      logFileOutputStream.write(s.getBytes(StandardCharsets.UTF_8));
      logFileOutputStream.flush();
   }

   private static void prepareLogStream() {
      try {
         Path p = FiguraMod.getFiguraDirectory().resolve("logs");
         File folder = p.toFile();
         folder.mkdirs();
         LocalDate d = LocalDate.now();
         File logFile = p.resolve(String.format("%d-%02d-%02d.log", d.getYear(), d.getMonthValue(), d.getDayOfMonth())).toFile();
         logFileOutputStream = new FileOutputStream(logFile, true);
      } catch (FileNotFoundException var4) {
         throw new RuntimeException(var4);
      }
   }

   @LuaWhitelist
   public Object __index(LuaValue key) {
      if (!key.isstring()) {
         return null;
      } else {
         return key.tojstring().equals("http") ? this.http : null;
      }
   }

   @Override
   public String toString() {
      return "NetworkingAPI";
   }

   public static class Filter {
      private String filterSource;

      public Filter(String source) {
         this.setSource(source.trim());
      }

      public String getSource() {
         return this.filterSource;
      }

      public void setSource(String filterSource) {
         this.filterSource = filterSource;
      }

      public boolean matches(String s) {
         return s.trim().equalsIgnoreCase(this.filterSource);
      }
   }

   static class LinkNotAllowedException extends RuntimeException {
      public final LuaError luaError;

      public LinkNotAllowedException(String message) {
         this.luaError = new LuaError(message);
      }

      @Override
      public String toString() {
         return "LinkNotAllowedException";
      }
   }

   static enum LogSource {
      HTTP,
      SOCKET;
   }

   public static enum RestrictionLevel {
      WHITELIST(0),
      BLACKLIST(1),
      NONE(2);

      private final int id;

      private RestrictionLevel(int id) {
         this.id = id;
      }

      public int getId() {
         return this.id;
      }

      public static NetworkingAPI.RestrictionLevel getById(int id) {
         for (NetworkingAPI.RestrictionLevel t : values()) {
            if (t.id == id) {
               return t;
            }
         }

         return null;
      }
   }
}
