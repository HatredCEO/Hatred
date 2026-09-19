package org.figuramc.figura.backend2;

import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InsufficientPrivilegesException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.exceptions.UserBannedException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_320;
import org.figuramc.figura.FiguraMod;

public class AuthHandler {
   public static void auth(boolean reAuth) {
      NetworkStuff.async(() -> {
         if (reAuth || !NetworkStuff.isConnected()) {
            FiguraMod.LOGGER.info("Authenticating with Figura server...");
            NetworkStuff.backendStatus = 2;
            class_310 minecraft = class_310.method_1551();
            class_320 user = minecraft.method_1548();

            try {
               String username = user.method_1676();
               String serverID = getServerID(username);
               FiguraMod.debug("Joining \"{}\" on server \"{}\"", username, serverID);
               minecraft.method_1495().joinServer(user.method_44717(), user.method_1674(), serverID);
               NetworkStuff.authSuccess(getToken(serverID));
            } catch (AuthenticationUnavailableException var5) {
               NetworkStuff.authFail(class_2561.method_43471("disconnect.loginFailedInfo.serversUnavailable").getString());
            } catch (InvalidCredentialsException var6) {
               NetworkStuff.authFail(class_2561.method_43471("disconnect.loginFailedInfo.invalidSession").getString());
            } catch (InsufficientPrivilegesException var7) {
               NetworkStuff.authFail(class_2561.method_43471("disconnect.loginFailedInfo.insufficientPrivileges").getString());
            } catch (UserBannedException var8) {
               NetworkStuff.authFail(class_2561.method_43471("disconnect.loginFailedInfo.userBanned").getString());
            } catch (Exception var9) {
               NetworkStuff.authFail(var9.getMessage());
            }
         }
      });
   }

   protected static String request(HttpRequest request) throws Exception {
      HttpResponse<String> response = NetworkStuff.client.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (response.statusCode() != 200) {
         throw new Exception(response.body());
      } else {
         return response.body();
      }
   }

   private static String getServerID(String username) throws Exception {
      return request(HttpRequest.newBuilder(HttpAPI.getUri("/auth/id?username=" + username)).build());
   }

   private static String getToken(String serverID) throws Exception {
      return request(HttpRequest.newBuilder(HttpAPI.getUri("/auth/verify?id=" + serverID)).build());
   }
}
