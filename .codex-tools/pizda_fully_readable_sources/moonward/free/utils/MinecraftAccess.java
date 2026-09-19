package moonward.free.utils;

import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.client.MinecraftClient;

public interface MinecraftAccess {
   MinecraftClient client;

   static {
      Loader.registerNativesForClass(6, MinecraftAccess.class);
      Hidden0.special_clinit_6_00(MinecraftAccess.class);
   }
}
