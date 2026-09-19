package org.figuramc.figura.lua;

import com.mojang.serialization.DynamicOps;
import java.util.HashMap;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.class_2479;
import net.minecraft.class_2481;
import net.minecraft.class_2483;
import net.minecraft.class_2487;
import net.minecraft.class_2489;
import net.minecraft.class_2494;
import net.minecraft.class_2495;
import net.minecraft.class_2497;
import net.minecraft.class_2499;
import net.minecraft.class_2501;
import net.minecraft.class_2503;
import net.minecraft.class_2509;
import net.minecraft.class_2516;
import net.minecraft.class_2520;
import net.minecraft.class_2960;
import net.minecraft.class_7923;
import net.minecraft.class_9323;
import org.figuramc.figura.lua.api.world.WorldAPI;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;

public class NbtToLua {
   private static final HashMap<Class<?>, Function<class_2520, LuaValue>> CONVERTERS = new HashMap<Class<?>, Function<class_2520, LuaValue>>() {
      {
         this.put(class_2481.class, tag -> LuaValue.valueOf(((class_2481)tag).method_10698()));
         this.put(class_2516.class, tag -> LuaValue.valueOf(((class_2516)tag).method_10696()));
         this.put(class_2497.class, tag -> LuaValue.valueOf(((class_2497)tag).method_10701()));
         this.put(class_2503.class, tag -> LuaValue.valueOf(((class_2503)tag).method_10699()));
         this.put(class_2494.class, tag -> LuaValue.valueOf(((class_2494)tag).method_10700()));
         this.put(class_2489.class, tag -> LuaValue.valueOf(((class_2489)tag).method_10697()));
         this.put(class_2487.class, tag -> {
            LuaTable table = new LuaTable();
            class_2487 compound = (class_2487)tag;

            for (String key : compound.method_10541()) {
               table.set(key, NbtToLua.convert(compound.method_10580(key)));
            }

            return table;
         });
         this.put(class_2479.class, tag -> NbtToLua.fromCollection((class_2483<?>)tag));
         this.put(class_2495.class, tag -> NbtToLua.fromCollection((class_2483<?>)tag));
         this.put(class_2501.class, tag -> NbtToLua.fromCollection((class_2483<?>)tag));
         this.put(class_2499.class, tag -> NbtToLua.fromCollection((class_2483<?>)tag));
      }
   };

   private static LuaValue fromCollection(class_2483<?> tag) {
      LuaTable table = new LuaTable();
      int i = 1;

      for (class_2520 children : tag) {
         table.set(i, convert(children));
         i++;
      }

      return table;
   }

   public static LuaValue convert(class_2520 tag) {
      if (tag == null) {
         return null;
      } else {
         Class<?> clazz = tag.getClass();
         Function<class_2520, LuaValue> builder = CONVERTERS.get(clazz);
         return (LuaValue)(builder == null ? LuaValue.valueOf(tag.method_10714()) : builder.apply(tag));
      }
   }

   public static class_2487 convertToNbt(class_9323 components) {
      if (components == null) {
         return null;
      } else {
         class_2487 tag = new class_2487();
         DynamicOps<class_2520> dynamicOps = WorldAPI.getCurrentWorld().method_30349().method_57093(class_2509.field_11560);
         components.forEach(typedDataComponent -> {
            Optional<class_2520> optional = typedDataComponent.method_57943(dynamicOps).result();
            class_2960 resourceLocation = class_7923.field_49658.method_10221(typedDataComponent.comp_2443());
            if (optional.isPresent() && resourceLocation != null) {
               tag.method_10566(resourceLocation.toString(), optional.get());
            }
         });
         return tag;
      }
   }
}
