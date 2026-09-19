package moonward.free.utils.network;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import native0.Loader;
import native0.hidden.Hidden0;

public final class ChatUtil implements MinecraftAccess {
   public static native void sendClientMessage(Object message);

   @Generated
   public ChatUtil() {
      throw new UnsupportedOperationException(decryptString("eEVHXAhAWQtFBVNTSU1LV0UdXVNZSkkbVVtSF1NQXF1jeS5tbSljZXdxZ2l0aGN3eXk=", -392 + 436));
   }

   static {
      Loader.registerNativesForClass(4, ChatUtil.class);
      Hidden0.special_clinit_4_30(ChatUtil.class);
   }
}
