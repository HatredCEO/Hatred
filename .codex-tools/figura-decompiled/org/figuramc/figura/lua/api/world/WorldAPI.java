package org.figuramc.figura.lua.api.world;

import com.mojang.brigadier.StringReader;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_1959;
import net.minecraft.class_20;
import net.minecraft.class_22;
import net.minecraft.class_2246;
import net.minecraft.class_2257;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_7157;
import net.minecraft.class_9209;
import net.minecraft.class_2902.class_2903;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.lua.LuaNotNil;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.ReadOnlyLuaTable;
import org.figuramc.figura.lua.api.entity.EntityAPI;
import org.figuramc.figura.lua.api.entity.PlayerAPI;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.lua.docs.LuaMethodOverload;
import org.figuramc.figura.lua.docs.LuaTypeDoc;
import org.figuramc.figura.math.vector.FiguraVec2;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.utils.EntityUtils;
import org.figuramc.figura.utils.LuaUtils;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;

@LuaWhitelist
@LuaTypeDoc(
   name = "WorldAPI",
   value = "world"
)
public class WorldAPI {
   public static final WorldAPI INSTANCE = new WorldAPI();
   private static class_1937 cached;

   public static class_1937 getCurrentWorld() {
      class_1937 level = class_310.method_1551().field_1687;
      if (cached != level && level != null) {
         cached = level;
         return level;
      } else {
         return cached;
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      value = "world.get_biome"
   )
   public static BiomeAPI getBiome(Object x, Double y, Double z) {
      FiguraVec3 pos = LuaUtils.parseVec3("getBiome", x, y, z);
      return new BiomeAPI((class_1959)getCurrentWorld().method_23753(pos.asBlockPos()).comp_349(), pos.asBlockPos());
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      value = "world.get_block_state"
   )
   public static BlockStateAPI getBlockState(Object x, Double y, Double z) {
      FiguraVec3 pos = LuaUtils.parseVec3("getBlockState", x, y, z);
      class_2338 blockPos = pos.asBlockPos();
      class_1937 world = getCurrentWorld();
      return !world.method_22340(blockPos)
         ? new BlockStateAPI(class_2246.field_10243.method_9564(), blockPos)
         : new BlockStateAPI(world.method_8320(blockPos), blockPos);
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      value = "world.is_chunk_loaded"
   )
   public static boolean isChunkLoaded(Object x, Double y, Double z) {
      FiguraVec3 pos = LuaUtils.parseVec3("getBlockState", x, y, z);
      class_2338 blockPos = pos.asBlockPos();
      class_1937 world = getCurrentWorld();
      return world.method_22340(blockPos);
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class, FiguraVec3.class},
         argumentNames = {"min", "max"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class, FiguraVec3.class},
         argumentNames = {"minX", "minY", "minZ", "max"}
      ), @LuaMethodOverload(
         argumentTypes = {FiguraVec3.class, Double.class, Double.class, Double.class},
         argumentNames = {"min", "maxX", "maxY", "maxZ"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class, Double.class, Double.class, Double.class},
         argumentNames = {"minX", "minY", "minZ", "maxX", "maxY", "maxZ"}
      )},
      value = "world.get_blocks"
   )
   public static List<BlockStateAPI> getBlocks(Object x, Object y, Double z, Double w, Double t, Double h) {
      Pair<FiguraVec3, FiguraVec3> pair = LuaUtils.parse2Vec3("getBlocks", x, y, z, w, t, h, 1);
      List<BlockStateAPI> list = new ArrayList<>();
      class_2338 min = ((FiguraVec3)pair.getFirst()).asBlockPos();
      class_2338 max = ((FiguraVec3)pair.getSecond()).asBlockPos();
      max = new class_2338(
         Math.min(min.method_10263() + 8, max.method_10263()),
         Math.min(min.method_10264() + 8, max.method_10264()),
         Math.min(min.method_10260() + 8, max.method_10260())
      );
      if (min.method_10265(max) > 0) {
         throw new LuaError("Your max value can't be smaller than your min!");
      } else {
         class_1937 world = getCurrentWorld();
         if (!world.method_22343(min, max)) {
            return list;
         } else {
            class_2338.method_20437(min, max).forEach(blockPos -> {
               class_2338 pos = new class_2338(blockPos);
               list.add(new BlockStateAPI(world.method_8320(pos), pos));
            });
            return list;
         }
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"id"}
      )},
      value = "world.get_map_data"
   )
   public static HashMap<String, Object> getMapData(String id) {
      if (id.contains("map_")) {
         id = id.replace("map_", "");
      }

      class_22 data;
      try {
         data = getCurrentWorld().method_17891(new class_9209(Integer.parseInt(id)));
      } catch (NumberFormatException var7) {
         throw new LuaError("Invalid map id: " + id);
      }

      if (data == null) {
         return null;
      } else {
         HashMap<String, Object> map = new HashMap<>();
         map.put("center_x", data.field_116);
         map.put("center_z", data.field_115);
         map.put("locked", data.field_17403);
         map.put("scale", data.field_119);
         ArrayList<HashMap<String, Object>> decorations = new ArrayList<>();

         for (class_20 decoration : data.method_32373()) {
            HashMap<String, Object> decorationMap = new HashMap<>();
            decorationMap.put("type", decoration.comp_1842().toString());
            decorationMap.put(
               "name", decoration.comp_1846() != null && !decoration.comp_1846().isEmpty() ? ((class_2561)decoration.comp_1846().get()).getString() : ""
            );
            decorationMap.put("x", decoration.comp_1843());
            decorationMap.put("y", decoration.comp_1844());
            decorationMap.put("rot", decoration.comp_1845());
            decorationMap.put("image", decoration.method_58451());
            decorations.add(decorationMap);
         }

         map.put("decorations", decorations);
         return map;
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      value = "world.get_redstone_power"
   )
   public static int getRedstonePower(Object x, Double y, Double z) {
      FiguraVec3 pos = LuaUtils.parseVec3("getRedstonePower", x, y, z);
      class_2338 blockPos = pos.asBlockPos();
      return getCurrentWorld().method_8500(blockPos) == null ? 0 : getCurrentWorld().method_49804(blockPos);
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      value = "world.get_strong_redstone_power"
   )
   public static int getStrongRedstonePower(Object x, Double y, Double z) {
      FiguraVec3 pos = LuaUtils.parseVec3("getStrongRedstonePower", x, y, z);
      class_2338 blockPos = pos.asBlockPos();
      return getCurrentWorld().method_8500(blockPos) == null ? 0 : getCurrentWorld().method_49809(blockPos);
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload, @LuaMethodOverload(
         argumentTypes = {Double.class},
         argumentNames = {"delta"}
      )},
      value = "world.get_time"
   )
   public static double getTime(double delta) {
      return getCurrentWorld().method_8510() + delta;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload, @LuaMethodOverload(
         argumentTypes = {Double.class},
         argumentNames = {"delta"}
      )},
      value = "world.get_time_of_day"
   )
   public static double getTimeOfDay(double delta) {
      return getCurrentWorld().method_8532() + delta;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload, @LuaMethodOverload(
         argumentTypes = {Double.class},
         argumentNames = {"delta"}
      )},
      value = "world.get_day_time"
   )
   public static double getDayTime(double delta) {
      return (getCurrentWorld().method_8532() + delta) % 24000.0;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload, @LuaMethodOverload(
         argumentTypes = {Double.class},
         argumentNames = {"delta"}
      )},
      value = "world.get_day"
   )
   public static double getDay(double delta) {
      return Math.floor((getCurrentWorld().method_8532() + delta) / 24000.0);
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload},
      value = "world.get_moon_phase"
   )
   public static int getMoonPhase() {
      return getCurrentWorld().method_30273();
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload, @LuaMethodOverload(
         argumentTypes = {Double.class},
         argumentNames = {"delta"}
      )},
      value = "world.get_rain_gradient"
   )
   public static double getRainGradient(Float delta) {
      if (delta == null) {
         delta = 1.0F;
      }

      return getCurrentWorld().method_8430(delta);
   }

   @LuaWhitelist
   @LuaMethodDoc("world.is_thundering")
   public static boolean isThundering() {
      return getCurrentWorld().method_8546();
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      value = "world.get_light_level"
   )
   public static Integer getLightLevel(Object x, Double y, Double z) {
      FiguraVec3 pos = LuaUtils.parseVec3("getLightLevel", x, y, z);
      class_2338 blockPos = pos.asBlockPos();
      class_1937 world = getCurrentWorld();
      if (world.method_8500(blockPos) == null) {
         return null;
      } else {
         world.method_8533();
         return world.method_22336().method_22363(blockPos, world.method_8594());
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      value = "world.get_sky_light_level"
   )
   public static Integer getSkyLightLevel(Object x, Double y, Double z) {
      FiguraVec3 pos = LuaUtils.parseVec3("getSkyLightLevel", x, y, z);
      class_2338 blockPos = pos.asBlockPos();
      class_1937 world = getCurrentWorld();
      return world.method_8500(blockPos) == null ? null : world.method_8314(class_1944.field_9284, blockPos);
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      value = "world.get_block_light_level"
   )
   public static Integer getBlockLightLevel(Object x, Double y, Double z) {
      FiguraVec3 pos = LuaUtils.parseVec3("getBlockLightLevel", x, y, z);
      class_2338 blockPos = pos.asBlockPos();
      class_1937 world = getCurrentWorld();
      return world.method_8500(blockPos) == null ? null : world.method_8314(class_1944.field_9282, blockPos);
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec2.class, String.class},
         argumentNames = {"pos", "heightmap"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, String.class},
         argumentNames = {"x", "z", "heightmap"}
      )},
      value = "world.get_height"
   )
   public static Integer getHeight(Object x, Double z, String heightmap) {
      FiguraVec2 pos = LuaUtils.parseVec2("getHeight", x, z);
      class_1937 world = getCurrentWorld();
      class_2338 blockPos = new class_2338((int)pos.x(), 0, (int)pos.y());
      if (world.method_8500(blockPos) == null) {
         return null;
      } else {
         class_2903 heightmapType;
         try {
            heightmapType = heightmap != null ? class_2903.valueOf(heightmap.toUpperCase(Locale.US)) : class_2903.field_13197;
         } catch (IllegalArgumentException var8) {
            throw new LuaError("Invalid heightmap type provided");
         }

         return world.method_8624(heightmapType, (int)pos.x(), (int)pos.y());
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class},
         argumentNames = {"pos"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class},
         argumentNames = {"x", "y", "z"}
      )},
      value = "world.is_open_sky"
   )
   public static Boolean isOpenSky(Object x, Double y, Double z) {
      FiguraVec3 pos = LuaUtils.parseVec3("isOpenSky", x, y, z);
      class_2338 blockPos = pos.asBlockPos();
      class_1937 world = getCurrentWorld();
      return world.method_8500(blockPos) == null ? null : world.method_8311(blockPos);
   }

   @LuaWhitelist
   @LuaMethodDoc("world.get_dimension")
   public static String getDimension() {
      class_1937 world = getCurrentWorld();
      return world.method_27983().method_29177().toString();
   }

   @LuaWhitelist
   @LuaMethodDoc("world.get_players")
   public static Map<String, EntityAPI<?>> getPlayers() {
      HashMap<String, EntityAPI<?>> playerList = new HashMap<>();

      for (class_1657 player : getCurrentWorld().method_18456()) {
         playerList.put(player.method_5477().getString(), PlayerAPI.wrap(player));
      }

      return playerList;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {FiguraVec3.class, FiguraVec3.class},
         argumentNames = {"pos1", "pos2"}
      ), @LuaMethodOverload(
         argumentTypes = {Double.class, Double.class, Double.class, Double.class, Double.class, Double.class},
         argumentNames = {"x1", "y1", "z1", "x2", "y2", "z2"}
      )},
      value = "world.get_entities"
   )
   public static List<EntityAPI<?>> getEntities(Object x1, Object y1, Double z1, Double x2, Double y2, Double z2) {
      Pair<FiguraVec3, FiguraVec3> pair = LuaUtils.parse2Vec3("getEntities", x1, y1, z1, x2, y2, z2, 1);
      FiguraVec3 pos1 = (FiguraVec3)pair.getFirst();
      FiguraVec3 pos2 = (FiguraVec3)pair.getSecond();
      class_238 aabb = new class_238(pos1.asVec3(), pos2.asVec3());
      return getCurrentWorld().method_18467(class_1297.class, aabb).stream().map(EntityAPI::wrap).collect(Collectors.toList());
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"UUID"}
      )},
      value = "world.get_entity"
   )
   public static EntityAPI<?> getEntity(@LuaNotNil String uuid) {
      try {
         return EntityAPI.wrap(EntityUtils.getEntityByUUID(UUID.fromString(uuid)));
      } catch (Exception var2) {
         throw new LuaError("Invalid UUID");
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("world.avatar_vars")
   public static Map<String, LuaTable> avatarVars() {
      HashMap<String, LuaTable> varList = new HashMap<>();

      for (Avatar avatar : AvatarManager.getLoadedAvatars()) {
         LuaTable tbl = avatar.luaRuntime == null ? new LuaTable() : avatar.luaRuntime.avatar_meta.storedStuff;
         varList.put(avatar.owner.toString(), new ReadOnlyLuaTable(tbl));
      }

      return varList;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"block"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, FiguraVec3.class},
         argumentNames = {"block", "pos"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, Double.class, Double.class, Double.class},
         argumentNames = {"block", "x", "y", "z"}
      )},
      value = "world.new_block"
   )
   public static BlockStateAPI newBlock(@LuaNotNil String string, Object x, Double y, Double z) {
      class_2338 pos = LuaUtils.parseVec3("newBlock", x, y, z).asBlockPos();

      try {
         class_1937 level = getCurrentWorld();
         class_2680 block = class_2257.method_9653(class_7157.method_46722(level.method_30349(), level.method_45162()))
            .method_9654(new StringReader(string))
            .method_9494();
         return new BlockStateAPI(block, pos);
      } catch (Exception var7) {
         throw new LuaError("Could not parse block state from string: " + string);
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"item"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, Integer.class},
         argumentNames = {"item", "count"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, Integer.class, Integer.class},
         argumentNames = {"item", "count", "damage"}
      )},
      value = "world.new_item"
   )
   public static ItemStackAPI newItem(@LuaNotNil String string, Integer count, Integer damage) {
      try {
         class_1937 level = getCurrentWorld();
         ItemStackAPI item = LuaUtils.parseItemStackMap("newItem", string);
         if (count != null) {
            item.itemStack.method_7939(count);
         }

         if (damage != null) {
            item.itemStack.method_7974(damage);
         }

         return item;
      } catch (Exception var5) {
         throw new LuaError("Could not parse item stack from string: " + string);
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("world.exists")
   public static boolean exists() {
      return getCurrentWorld() != null;
   }

   @LuaWhitelist
   @LuaMethodDoc("world.get_build_height")
   public static int[] getBuildHeight() {
      class_1937 world = getCurrentWorld();
      return new int[]{world.method_31607(), world.method_31600()};
   }

   @LuaWhitelist
   @LuaMethodDoc("world.get_spawn_point")
   public static FiguraVec3 getSpawnPoint() {
      class_1937 world = getCurrentWorld();
      return FiguraVec3.fromBlockPos(world.method_43126());
   }

   @Override
   public String toString() {
      return "WorldAPI";
   }
}
