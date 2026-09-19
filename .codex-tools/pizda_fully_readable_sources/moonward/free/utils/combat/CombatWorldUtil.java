package moonward.free.utils.combat;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import native0.Loader;
import native0.hidden.Hidden0;
import net.minecraft.block.Block;

public final class CombatWorldUtil implements MinecraftAccess {
   public static native float getAttackCooldownThreshold();

   public static native float getServerTps();

   public static native boolean checkCombatStateA();

   public static native boolean checkCombatStateB();

   public static native boolean checkCombatStateC();

   public static native Block getBlockAt(double x, double y, double z);

   public static native boolean canCriticalHit(float fallDistance);

   @Generated
   public CombatWorldUtil() {
      throw new UnsupportedOperationException(decryptString("jbCyqf21rP6w8KamvLi+orDoqKasv7zuoK6n4qalqaiWjNuYmNyWkIKEkpyBnZaCjIw=", '쬦' + 435));
   }

   static {
      Loader.registerNativesForClass(8, CombatWorldUtil.class);
      Hidden0.special_clinit_8_90(CombatWorldUtil.class);
   }
}
