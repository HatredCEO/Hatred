package org.figuramc.figura.lua.api;

import com.google.common.base.Suppliers;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.class_1041;
import net.minecraft.class_1132;
import net.minecraft.class_155;
import net.minecraft.class_2378;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_327;
import net.minecraft.class_3288;
import net.minecraft.class_329;
import net.minecraft.class_4844;
import net.minecraft.class_5321;
import net.minecraft.class_640;
import net.minecraft.class_642;
import net.minecraft.class_7923;
import net.minecraft.class_8646;
import net.minecraft.class_9011;
import net.minecraft.client.ClientBrandRetriever;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.lua.LuaNotNil;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.api.entity.EntityAPI;
import org.figuramc.figura.lua.api.entity.ViewerAPI;
import org.figuramc.figura.lua.api.world.WorldAPI;
import org.figuramc.figura.lua.docs.FiguraListDocs;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.lua.docs.LuaMethodOverload;
import org.figuramc.figura.lua.docs.LuaTypeDoc;
import org.figuramc.figura.math.vector.FiguraVec2;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.mixin.gui.GuiAccessor;
import org.figuramc.figura.mixin.gui.PlayerTabOverlayAccessor;
import org.figuramc.figura.mixin.render.ModelManagerAccessor;
import org.figuramc.figura.utils.EntityUtils;
import org.figuramc.figura.utils.LuaUtils;
import org.figuramc.figura.utils.PlatformUtils;
import org.figuramc.figura.utils.TextUtils;
import org.figuramc.figura.utils.Version;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaValue;

@LuaWhitelist
@LuaTypeDoc(
   name = "ClientAPI",
   value = "client"
)
public class ClientAPI {
   public static final ClientAPI INSTANCE = new ClientAPI();
   private static final HashMap<String, Boolean> LOADED_MODS = new HashMap<>();
   private static final boolean HAS_IRIS = PlatformUtils.isModLoaded("iris") || PlatformUtils.isModLoaded("oculus");
   public static final Supplier<Boolean> OPTIFINE_LOADED = Suppliers.memoize(() -> {
      try {
         Class.forName("net.optifine.Config");
         return true;
      } catch (ClassNotFoundException var1) {
         return false;
      }
   });

   public static boolean hasOptifineShader() {
      try {
         Field shaderPackLoadedField = Class.forName("net.optifine.shaders.Shaders").getField("shaderPackLoaded");
         Class<?> shaderClass = shaderPackLoadedField.getType();
         if (shaderClass == boolean.class) {
            return shaderPackLoadedField.getBoolean(null);
         }
      } catch (NoSuchFieldException | IllegalAccessException | ClassNotFoundException var2) {
      }

      return false;
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_fps")
   public static int getFPS() {
      String s = getFPSString();
      return s.length() == 0 ? 0 : Integer.parseInt(s.split(" ")[0]);
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_fps_string")
   public static String getFPSString() {
      return class_310.method_1551().field_1770;
   }

   @LuaWhitelist
   @LuaMethodDoc("client.is_paused")
   public static boolean isPaused() {
      return class_310.method_1551().method_1493();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_version")
   public static String getVersion() {
      return class_155.method_16673().method_48018();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_version_name")
   public static String getVersionName() {
      return class_155.method_16673().method_48019();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.is_snapshot")
   public static boolean isSnapshot() {
      return !class_155.method_16673().method_48022();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_client_brand")
   public static String getClientBrand() {
      return ClientBrandRetriever.getClientModName();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_server_brand")
   public static String getServerBrand() {
      if (class_310.method_1551().field_1724 == null) {
         return null;
      } else {
         return class_310.method_1551().method_1576() == null ? class_310.method_1551().field_1724.field_3944.method_52790() : "Integrated";
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_chunk_statistics")
   public static String getChunkStatistics() {
      return class_310.method_1551().field_1769.method_3289();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_entity_statistics")
   public static String getEntityStatistics() {
      return class_310.method_1551().field_1769.method_3272();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_sound_statistics")
   public static String getSoundStatistics() {
      return class_310.method_1551().method_1483().method_20305();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_entity_count")
   public static int getEntityCount() {
      return class_310.method_1551().field_1687 == null ? 0 : class_310.method_1551().field_1687.method_18120();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_particle_count")
   public static String getParticleCount() {
      return class_310.method_1551().field_1713.method_3052();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_current_effect")
   public static String getCurrentEffect() {
      return class_310.method_1551().field_1773.method_62906() == null ? null : class_310.method_1551().field_1773.method_62906().toString();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_java_version")
   public static String getJavaVersion() {
      return System.getProperty("java.version");
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_used_memory")
   public static long getUsedMemory() {
      return Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_max_memory")
   public static long getMaxMemory() {
      return Runtime.getRuntime().maxMemory();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_allocated_memory")
   public static long getAllocatedMemory() {
      return Runtime.getRuntime().totalMemory();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.is_window_focused")
   public static boolean isWindowFocused() {
      return class_310.method_1551().method_1569();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.is_hud_enabled")
   public static boolean isHudEnabled() {
      return class_310.method_1498();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.is_debug_overlay_enabled")
   public static boolean isDebugOverlayEnabled() {
      return class_310.method_1551().method_53526().method_53536();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_window_size")
   public static FiguraVec2 getWindowSize() {
      class_1041 window = class_310.method_1551().method_22683();
      return FiguraVec2.of(window.method_4489(), window.method_4506());
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_fov")
   public static double getFOV() {
      return ((Integer)class_310.method_1551().field_1690.method_41808().method_41753()).intValue();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_system_time")
   public static long getSystemTime() {
      return System.currentTimeMillis();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_mouse_pos")
   public static FiguraVec2 getMousePos() {
      class_312 mouse = class_310.method_1551().field_1729;
      return FiguraVec2.of(mouse.method_1603(), mouse.method_1604());
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_scaled_window_size")
   public static FiguraVec2 getScaledWindowSize() {
      class_1041 window = class_310.method_1551().method_22683();
      return FiguraVec2.of(window.method_4486(), window.method_4502());
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_gui_scale")
   public static double getGuiScale() {
      return class_310.method_1551().method_22683().method_4495();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_camera_pos")
   public static FiguraVec3 getCameraPos() {
      class_243 pos = class_310.method_1551().field_1773.method_19418().method_19326();
      return FiguraVec3.fromVec3(pos);
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_camera_rot")
   public static FiguraVec3 getCameraRot() {
      Quaternionf quaternion = class_310.method_1551().field_1773.method_19418().method_23767();
      Vector3f vec = new Vector3f();
      quaternion.getEulerAnglesYXZ(vec);
      double f = 180.0 / Math.PI;
      vec.y = (float)(Math.PI - vec.y);
      if (vec.y > Math.PI) {
         vec.y -= (float) (Math.PI * 2);
      } else if (vec.y < -Math.PI) {
         vec.y += (float) (Math.PI * 2);
      }

      return FiguraVec3.fromVec3f(vec).multiply(-f, f, f);
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_camera_dir")
   public static FiguraVec3 getCameraDir() {
      return FiguraVec3.fromVec3f(class_310.method_1551().field_1773.method_19418().method_19335());
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"text"}
      )},
      value = "client.get_text_width"
   )
   public static int getTextWidth(@LuaNotNil String text) {
      return TextUtils.getWidth(TextUtils.splitText(TextUtils.tryParseJson(text), "\n"), class_310.method_1551().field_1772);
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"text"}
      )},
      value = "client.get_text_height"
   )
   public static int getTextHeight(String text) {
      return TextUtils.getHeight(TextUtils.splitText(TextUtils.tryParseJson(text), "\n"), class_310.method_1551().field_1772);
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"text"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, Integer.class, Boolean.class},
         argumentNames = {"text", "maxWidth", "wrap"}
      )},
      value = "client.get_text_dimensions"
   )
   public static FiguraVec2 getTextDimensions(@LuaNotNil String text, int maxWidth, Boolean wrap) {
      class_2561 component = TextUtils.tryParseJson(text);
      class_327 font = class_310.method_1551().field_1772;
      List<class_2561> list = TextUtils.formatInBounds(component, font, maxWidth, wrap == null || wrap);
      int x = TextUtils.getWidth(list, font);
      int y = TextUtils.getHeight(list, font);
      return FiguraVec2.of(x, y);
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_active_lang")
   public static String getActiveLang() {
      return class_310.method_1551().field_1690.field_1883;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"modID"}
      )},
      value = "client.is_mod_loaded"
   )
   public static boolean isModLoaded(String id) {
      if (!Objects.equals(id, "optifine") && !Objects.equals(id, "optifabric")) {
         LOADED_MODS.putIfAbsent(id, PlatformUtils.isModLoaded(id));
         return LOADED_MODS.get(id);
      } else {
         return OPTIFINE_LOADED.get();
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("client.has_shader_pack_mod")
   public static boolean hasShaderPackMod() {
      return HAS_IRIS || OPTIFINE_LOADED.get();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.has_shader_pack")
   public static boolean hasShaderPack() {
      return HAS_IRIS && IrisApi.getInstance().isShaderPackInUse() || OPTIFINE_LOADED.get() && hasOptifineShader();
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_shader_pack_name")
   public static String getShaderPackName() {
      try {
         if (HAS_IRIS) {
            Method shaderNameField = Class.forName("net.coderbot.iris.Iris").getMethod("getCurrentPackName");
            shaderNameField.setAccessible(true);
            return shaderNameField.invoke(null).toString();
         }

         if (OPTIFINE_LOADED.get()) {
            Field shaderNameField = Class.forName("net.optifine.shaders.Shaders").getField("currentShaderName");
            Class<?> shaderClass = shaderNameField.getType();
            if (shaderClass == String.class) {
               return (String)shaderNameField.get(null);
            }
         }
      } catch (NoSuchFieldException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException var3) {
         try {
            return Iris.getCurrentPackName();
         } catch (Exception var2) {
         }
      }

      return "";
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"path"}
      )},
      value = "client.has_resource"
   )
   public static boolean hasResource(@LuaNotNil String path) {
      class_2960 resource = LuaUtils.parsePath(path);

      try {
         return class_310.method_1551().method_1478().method_14486(resource).isPresent();
      } catch (Exception var3) {
         return false;
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_active_resource_packs")
   public static List<String> getActiveResourcePacks() {
      List<String> list = new ArrayList<>();

      for (class_3288 pack : class_310.method_1551().method_1520().method_14444()) {
         list.add(pack.method_14457().getString());
      }

      return list;
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_figura_version")
   public static String getFiguraVersion() {
      return FiguraMod.VERSION.toString();
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class, String.class},
         argumentNames = {"version1", "version2"}
      )},
      value = "client.compare_versions"
   )
   public static int compareVersions(@LuaNotNil String ver1, @LuaNotNil String ver2) {
      Version v1 = new Version(ver1);
      Version v2 = new Version(ver2);
      if (v1.invalid) {
         throw new LuaError("Cannot parse version \"" + ver1 + "\"");
      } else if (v2.invalid) {
         throw new LuaError("Cannot parse version \"" + ver2 + "\"");
      } else {
         return v1.compareTo(v2);
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("client.generate_uuid")
   public static int[] generateUUID() {
      return class_4844.method_26275(UUID.randomUUID());
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {Integer.class, Integer.class, Integer.class, Integer.class},
         argumentNames = {"a", "b", "c", "d"}
      )},
      value = "client.int_uuid_to_string"
   )
   public static String intUUIDToString(int a, int b, int c, int d) {
      try {
         UUID uuid = class_4844.method_26276(new int[]{a, b, c, d});
         return uuid.toString();
      } catch (Exception var5) {
         throw new LuaError("Failed to parse uuid");
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"uuid"}
      )},
      value = "client.uuid_to_int_array"
   )
   public static int[] uuidToIntArray(String uuid) {
      try {
         UUID id = UUID.fromString(uuid);
         return class_4844.method_26275(id);
      } catch (Exception var2) {
         throw new LuaError("Failed to parse uuid");
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_viewer")
   public static ViewerAPI getViewer() {
      return new ViewerAPI(class_310.method_1551().field_1724);
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_camera_entity")
   public static EntityAPI<?> getCameraEntity() {
      return EntityAPI.wrap(class_310.method_1551().method_1560());
   }

   @LuaWhitelist
   @LuaMethodDoc("client.is_integrated_server")
   public static Boolean isIntegratedServer() {
      return class_310.method_1551().method_1576() != null;
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_server_data")
   public static Map<String, String> getServerData() {
      Map<String, String> map = new HashMap<>();
      class_1132 iServer = class_310.method_1551().method_1576();
      if (iServer != null) {
         map.put("name", iServer.method_27728().method_150());
         map.put("ip", iServer.method_3819());
         map.put("motd", iServer.method_3818());
         return map;
      } else {
         class_642 mServer = class_310.method_1551().method_1558();
         if (mServer != null) {
            if (mServer.field_3752 != null) {
               map.put("name", mServer.field_3752);
            }

            if (mServer.field_3761 != null) {
               map.put("ip", mServer.field_3761);
            }

            if (mServer.field_3757 != null) {
               map.put("motd", mServer.field_3757.getString());
            }
         }

         return map;
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_date")
   public static Map<String, Object> getDate() {
      Map<String, Object> map = new HashMap<>();
      Calendar calendar = FiguraMod.CALENDAR;
      Date date = new Date();
      calendar.setTime(date);
      map.put("day", calendar.get(5));
      map.put("month", calendar.get(2) + 1);
      map.put("year", calendar.get(1));
      map.put("hour", calendar.get(11));
      map.put("minute", calendar.get(12));
      map.put("second", calendar.get(13));
      map.put("millisecond", calendar.get(14));
      map.put("week", calendar.get(3));
      map.put("year_day", calendar.get(6));
      map.put("week_day", calendar.get(7));
      map.put("daylight_saving", calendar.getTimeZone().inDaylightTime(date));
      SimpleDateFormat format = new SimpleDateFormat("Z|zzzz|G|MMMM|EEEE", Locale.US);
      String[] f = format.format(date).split("\\|");
      map.put("timezone", f[0]);
      map.put("timezone_name", f[1]);
      map.put("era", f[2]);
      map.put("month_name", f[3]);
      map.put("day_name", f[4]);
      return map;
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_frame_time")
   public static double getFrameTime() {
      return class_310.method_1551().method_61966().method_60637(false);
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_actionbar")
   public static class_2561 getActionbar() {
      class_329 gui = class_310.method_1551().field_1705;
      return ((GuiAccessor)gui).getActionbarTime() > 0 ? ((GuiAccessor)gui).getActionbar() : null;
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_title")
   public static class_2561 getTitle() {
      class_329 gui = class_310.method_1551().field_1705;
      return ((GuiAccessor)gui).getTime() > 0 ? ((GuiAccessor)gui).getTitle() : null;
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_subtitle")
   public static class_2561 getSubtitle() {
      class_329 gui = class_310.method_1551().field_1705;
      return ((GuiAccessor)gui).getTime() > 0 ? ((GuiAccessor)gui).getSubtitle() : null;
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_scoreboard")
   public static Map<String, Map<String, Object>> getScoreboard() {
      Map<String, Map<String, Object>> map = new HashMap<>();

      assert class_310.method_1551().field_1687 != null;

      class_269 scoreboard = class_310.method_1551().field_1687.method_8428();
      Map<String, class_266> objectives = new HashMap<>();

      assert class_310.method_1551().field_1724 != null;

      class_268 playerTeam = scoreboard.method_1164(class_310.method_1551().field_1724.method_5820());
      if (playerTeam != null) {
         int id = playerTeam.method_1202().method_536();
         if (id >= 0) {
            objectives.put("sidebar_team_" + playerTeam.method_1202().method_537(), scoreboard.method_1189((class_8646)class_8646.field_45176.apply(3 + id)));
         }
      }

      objectives.put("list", scoreboard.method_1189(class_8646.field_45156));
      objectives.put("sidebar", scoreboard.method_1189(class_8646.field_45157));
      objectives.put("below_name", scoreboard.method_1189(class_8646.field_45158));

      for (Entry<String, class_266> entry : objectives.entrySet()) {
         String key = entry.getKey();
         class_266 objective = entry.getValue();
         if (objective != null) {
            Map<String, Object> objectiveMap = new HashMap<>();
            objectiveMap.put("name", objective.method_1113());
            objectiveMap.put("display_name", objective.method_1120());
            objectiveMap.put("criteria", objective.method_1116().method_1225());
            objectiveMap.put("render_type", objective.method_1118().method_15434());
            Map<String, Integer> scoreMap = new HashMap<>();

            for (class_9011 score : scoreboard.method_1184(objective)) {
               scoreMap.put(score.comp_2127(), score.comp_2128());
            }

            objectiveMap.put("scores", scoreMap);
            map.put(key, objectiveMap);
         }
      }

      return map;
   }

   @LuaWhitelist
   @LuaMethodDoc("client.list_atlases")
   public static List<String> listAtlases() {
      List<String> list = new ArrayList<>();

      for (class_2960 res : ModelManagerAccessor.getVanillaAtlases().keySet()) {
         list.add(res.toString());
      }

      return list;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"path"}
      )},
      value = "client.get_atlas"
   )
   public static TextureAtlasAPI getAtlas(@LuaNotNil String atlas) {
      class_2960 path = LuaUtils.parsePath(atlas);

      try {
         return new TextureAtlasAPI(class_310.method_1551().method_1554().method_24153(path));
      } catch (Exception var3) {
         return null;
      }
   }

   @LuaWhitelist
   @LuaMethodDoc("client.get_tab_list")
   public static Map<String, Object> getTabList() {
      Map<String, Object> map = new HashMap<>();
      PlayerTabOverlayAccessor accessor = (PlayerTabOverlayAccessor)class_310.method_1551().field_1705.method_1750();
      class_2561 header = accessor.getHeader();
      if (header != null) {
         map.put("header", header.getString());
         map.put("headerJson", header);
      }

      List<String> list = new ArrayList<>();

      for (class_640 entry : EntityUtils.getTabList()) {
         list.add(entry.method_2971() != null ? entry.method_2971().getString() : entry.method_2966().getName());
      }

      map.put("players", list);
      class_2561 footer = accessor.getFooter();
      if (footer != null) {
         map.put("footer", footer.getString());
         map.put("footerJson", footer);
      }

      return map;
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"text"}
      ), @LuaMethodOverload(
         argumentTypes = {String.class, LuaValue.class},
         argumentNames = {"text", "args"}
      )},
      value = "client.get_translated_string"
   )
   public static String getTranslatedString(@LuaNotNil String text, LuaValue args) {
      class_2561 component;
      if (args == null) {
         component = class_2561.method_43471(text);
      } else if (!args.istable()) {
         component = class_2561.method_43469(text, new Object[]{args.tojstring()});
      } else {
         int len = args.length();
         Object[] arguments = new Object[len];

         for (int i = 0; i < len; i++) {
            arguments[i] = args.get(i + 1).tojstring();
         }

         component = class_2561.method_43469(text, arguments);
      }

      return component.getString();
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"registryName"}
      )},
      value = "client.get_registry"
   )
   public static List<String> getRegistry(@LuaNotNil String registryName) {
      class_2378<?> registry;
      try {
         registry = (class_2378<?>)class_7923.field_41167.method_63535(class_2960.method_60654(registryName));
      } catch (Error var3) {
         throw new LuaError("Registry " + registryName + " does not exist");
      }

      if (registry != null) {
         return registry.method_45919(WorldAPI.getCurrentWorld().method_45162())
            .method_46754()
            .map(class_5321::method_29177)
            .<String>map(class_2960::toString)
            .collect(Collectors.toList());
      } else {
         throw new LuaError("Registry " + registryName + " does not exist");
      }
   }

   @LuaWhitelist
   @LuaMethodDoc(
      overloads = {@LuaMethodOverload(
         argumentTypes = {String.class},
         argumentNames = {"enumName"}
      )},
      value = "client.getEnum"
   )
   public static List<String> getEnum(@LuaNotNil String enumName) {
      try {
         return FiguraListDocs.getEnumValues(enumName);
      } catch (Exception var2) {
         throw new LuaError("Enum " + enumName + " does not exist");
      }
   }

   @Override
   public String toString() {
      return (R)"ClientAPI";
   }
}
