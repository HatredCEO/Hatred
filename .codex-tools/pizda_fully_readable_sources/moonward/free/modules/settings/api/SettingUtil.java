package moonward.free.modules.settings.api;

import lombok.Generated;

public final class SettingUtil {
   public static int calculateValue01(Enum<?> clazz) {
      for(int var1 = 0; var1 < ((Enum[])clazz.getDeclaringClass().getEnumConstants()).length; ++var1) {
         Enum var2 = ((Enum[])clazz.getDeclaringClass().getEnumConstants())[var1];
         if (var2.name().equalsIgnoreCase(clazz.name())) {
            return var1;
         }
      }

      return -1;
   }

   public static Enum<?> createEnum01(Enum<?> clazz) {
      int var1 = calculateValue01(clazz);

      for(int var2 = 0; var2 < ((Enum[])clazz.getDeclaringClass().getEnumConstants()).length; ++var2) {
         Enum var3 = ((Enum[])clazz.getDeclaringClass().getEnumConstants())[var2];
         if (var2 == var1 + 1) {
            return var3;
         }
      }

      return ((Enum[])clazz.getDeclaringClass().getEnumConstants())[0];
   }

   @Generated
   public SettingUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
