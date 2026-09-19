package moonward.free.utils.combat;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import native0.Loader;
import native0.hidden.Hidden0;

public final class RotationGcdUtil implements MinecraftAccess {
   public static native double getSensitivityGcd();

   public static native int findClosestRotationIndex(float lastYaw, int[] vectors);

   @Generated
   public RotationGcdUtil() {
      throw new UnsupportedOperationException(decryptString("/MHD2IzE3Y/BgdfXzcnP08GZ2dfdzs2f0d/Wk9fU2Nnn/arp6a3n4fP14+3w7Ofz/f0=", '锖' - 878));
   }

   static {
      Loader.registerNativesForClass(9, RotationGcdUtil.class);
      Hidden0.special_clinit_9_40(RotationGcdUtil.class);
   }
}
