package moonward.free.api.render.providers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.stream.Collectors;
import moonward.free.Moonward;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public final class RenderProvider02 {
   public static final ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
   public static final Gson gson = new Gson();

   public static Identifier createIdentifier01(String name) {
      return Moonward.id("core/" + name);
   }

   public static JsonObject createJsonObject01(Identifier identifier) {
      return JsonParser.parseString(createString01(identifier)).getAsJsonObject();
   }

   public static <T> T getGson(Identifier identifier, Class<T> clazz) {
      return (T)gson.fromJson(createString01(identifier), clazz);
   }

   public static String createString01(Identifier identifier) {
      return getResourceManager(identifier, "\n");
   }

   public static String getResourceManager(Identifier identifier, String delimiter) {
      try {
         InputStream var2 = resourceManager.open(identifier);

         String var4;
         try {
            BufferedReader var3 = new BufferedReader(new InputStreamReader(var2));

            try {
               var4 = (String)var3.lines().collect(Collectors.joining(delimiter));
            } catch (Throwable var8) {
               try {
                  var3.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }

               throw var8;
            }

            var3.close();
         } catch (Throwable var9) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var6) {
                  var9.addSuppressed(var6);
               }
            }

            throw var9;
         }

         if (var2 != null) {
            var2.close();
         }

         return var4;
      } catch (IOException var10) {
         throw new RuntimeException(var10);
      }
   }
}
