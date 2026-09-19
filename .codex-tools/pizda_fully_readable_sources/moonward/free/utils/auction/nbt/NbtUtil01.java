package moonward.free.utils.auction.nbt;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.RegistryWrapper;

public final class NbtUtil01 implements MinecraftAccess {
   public static <T extends NbtUtil02<?>> NbtList createNbtList01(Iterable<T> list) {
      NbtList var1 = new NbtList();

      for(NbtUtil02 var3 : list) {
         var1.add(var3.createNbtCompound01());
      }

      return var1;
   }

   public static <T> List<T> createList01(NbtList tag, Inner01<T> toItem) {
      ArrayList var2 = new ArrayList(tag.size());

      for(NbtElement var4 : tag) {
         Object var5 = toItem.createObject01(var4);
         if (var5 != null) {
            var2.add(var5);
         }
      }

      return var2;
   }

   public static <K, V extends NbtUtil02<?>> NbtCompound createNbtCompound01(Map<K, V> map) {
      NbtCompound var1 = new NbtCompound();

      for(Object var3 : map.keySet()) {
         var1.put(var3.toString(), ((NbtUtil02)map.get(var3)).createNbtCompound01());
      }

      return var1;
   }

   public static <K, V> Map<K, V> createMap01(NbtCompound tag, Inner02<K> toKey, Inner01<V> toValue) {
      HashMap var3 = new HashMap(tag.getSize());

      for(String var5 : tag.getKeys()) {
         var3.put(toKey.createObject01(var5), toValue.createObject01(tag.get(var5)));
      }

      return var3;
   }

   public static boolean checkCondition01(NbtCompound source, NbtCompound required) {
      for(String var3 : required.getKeys()) {
         if (!source.contains(var3)) {
            return false;
         }
      }

      return true;
   }

   public static boolean checkCondition02(NbtCompound source, NbtCompound required) {
      for(String var3 : required.getKeys()) {
         if (!source.contains(var3)) {
            return false;
         }

         NbtElement var4 = source.get(var3);
         NbtElement var5 = required.get(var3);
         if (!var4.equals(var5)) {
            return false;
         }
      }

      return true;
   }

   public static NbtCompound createNbtCompound02(NbtCompound source, String... keys) {
      NbtCompound var2 = new NbtCompound();

      for(String var6 : keys) {
         if (source.contains(var6)) {
            var2.put(var6, source.get(var6).copy());
         }
      }

      return var2;
   }

   public static boolean checkCondition03(NbtCompound nbt, String key, byte type) {
      return nbt.contains(key, type);
   }

   public static boolean checkCondition04(NbtUtil02<?> serializable) {
      return checkCondition05(serializable.createNbtCompound01());
   }

   public static boolean checkCondition05(NbtCompound tag) {
      String var1 = client.keyboard.getClipboard();

      try {
         ByteArrayOutputStream var2 = new ByteArrayOutputStream();
         NbtIo.writeCompressed(tag, var2);
         client.keyboard.setClipboard(Base64.getEncoder().encodeToString(var2.toByteArray()));
         return true;
      } catch (Exception var3) {
         var3.printStackTrace();
         client.keyboard.setClipboard(var1);
         return false;
      }
   }

   public static boolean checkCondition06(NbtUtil02<?> serializable) {
      NbtCompound var1 = createNbtCompound03();
      if (var1 == null) {
         return false;
      } else {
         NbtCompound var2 = serializable.createNbtCompound01();

         for(String var4 : var2.getKeys()) {
            if (!var1.contains(var4)) {
               return false;
            }
         }

         serializable.perform01(var1);
         return true;
      }
   }

   public static NbtCompound createNbtCompound03() {
      try {
         byte[] var0 = Base64.getDecoder().decode(client.keyboard.getClipboard().trim());
         ByteArrayInputStream var1 = new ByteArrayInputStream(var0);
         return NbtIo.readCompressed(new DataInputStream(var1), NbtSizeTracker.ofUnlimitedBytes());
      } catch (Exception var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public static boolean checkCondition07(NbtCompound tag, File file) {
      try {
         FileOutputStream var2 = new FileOutputStream(file);

         boolean var3;
         try {
            NbtIo.writeCompressed(tag, var2);
            var3 = true;
         } catch (Throwable var6) {
            try {
               var2.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }

            throw var6;
         }

         var2.close();
         return var3;
      } catch (Exception var7) {
         var7.printStackTrace();
         return false;
      }
   }

   public static NbtCompound createNbtCompound04(File file) {
      if (!file.exists()) {
         return null;
      } else {
         try {
            FileInputStream var1 = new FileInputStream(file);

            NbtCompound var2;
            try {
               var2 = NbtIo.readCompressed(var1, NbtSizeTracker.ofUnlimitedBytes());
            } catch (Throwable var5) {
               try {
                  var1.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }

               throw var5;
            }

            var1.close();
            return var2;
         } catch (Exception var6) {
            var6.printStackTrace();
            return null;
         }
      }
   }

   public static boolean checkCondition08(String name, ItemStack stack, File directory, RegistryWrapper.WrapperLookup registries) {
      if (!directory.exists() && !directory.mkdirs()) {
         return false;
      } else {
         File var4 = new File(directory, name + ".nbt");

         try {
            NbtElement var5 = (NbtElement)ItemStack.CODEC.encodeStart(registries.getOps(NbtOps.INSTANCE), stack).getOrThrow();
            if (var5 instanceof NbtCompound) {
               NbtCompound var6 = (NbtCompound)var5;
               return checkCondition07(var6, var4);
            }
         } catch (Exception var7) {
            var7.printStackTrace();
         }

         return false;
      }
   }

   public static ItemStack createItemStack01(String name, File directory, RegistryWrapper.WrapperLookup registries) {
      try {
         File var3 = new File(directory, name + ".nbt");
         NbtCompound var4 = createNbtCompound04(var3);
         if (var4 == null) {
            return ItemStack.EMPTY;
         } else {
            Optional var5 = ItemStack.CODEC.parse(registries.getOps(NbtOps.INSTANCE), var4).result();
            return (ItemStack)var5.orElse(ItemStack.EMPTY);
         }
      } catch (Exception var6) {
         var6.printStackTrace();
         return ItemStack.EMPTY;
      }
   }

   @Generated
   public NbtUtil01() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public interface Inner01<T> {
      T createObject01(NbtElement var1);
   }

   public interface Inner02<T> {
      T createObject01(String var1);
   }
}
