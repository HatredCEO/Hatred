package moonward.free.utils.network;

import java.util.List;
import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class EntityNetworkUtil implements MinecraftAccess {
   public static native boolean isSpecialServer(String server);

   public static native int getPlayerPing(PlayerEntity entity);

   public static native boolean isBot(PlayerEntity entity);

   public static native boolean isValidTarget(LivingEntity entity);

   public static native boolean isSpecialServerMode();

   public static native String getServerAddress();

   public static native String getServerName();

   public static native List<String> getOnlinePlayerNames();

   public static native float getEffectiveHealth(LivingEntity entity, boolean gapple);

   @Generated
   public EntityNetworkUtil() {
      throw new UnsupportedOperationException(decryptString("+sfF3orC24nHh9HRy8/J1cef39HbyMuZ19nQldHS3t/h+6zv76vh5/Xz5ev26uH1+/s=", '턶' + 120));
   }

   static {
      Loader.registerNativesForClass(7, EntityNetworkUtil.class);
      Hidden0.special_clinit_7_110(EntityNetworkUtil.class);
   }
}
