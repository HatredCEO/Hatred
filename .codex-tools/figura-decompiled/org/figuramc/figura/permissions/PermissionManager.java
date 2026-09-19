package org.figuramc.figura.permissions;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.entries.FiguraPermissions;
import org.figuramc.figura.utils.IOUtils;

public class PermissionManager {
   public static final Map<Permissions.Category, PermissionPack.CategoryPermissionPack> CATEGORIES = new LinkedHashMap<>();
   private static final Map<UUID, PermissionPack.PlayerPermissionPack> PLAYERS = new HashMap<>();
   private static final Set<UUID> BACKEND_CHECKED = new HashSet<>();
   public static final Map<String, Collection<Permissions>> CUSTOM_PERMISSIONS = new HashMap<>();

   public static void init() {
      for (Permissions.Category category : Permissions.Category.values()) {
         PermissionPack.CategoryPermissionPack container = new PermissionPack.CategoryPermissionPack(category);
         CATEGORIES.put(category, container);
      }

      IOUtils.readCacheFile("permissions", PermissionManager::readNbt);
   }

   public static void reinit() {
      BACKEND_CHECKED.clear();
      CATEGORIES.clear();
      PLAYERS.clear();
      init();
   }

   public static void initEntryPoints(Set<FiguraPermissions> set) {
      for (FiguraPermissions figuraPermissions : set) {
         CUSTOM_PERMISSIONS.put(figuraPermissions.getTitle(), figuraPermissions.getPermissions());
      }
   }

   private static void readNbt(class_2487 nbt) {
      class_2499 groupList = nbt.method_10554("groups", 10);
      class_2499 playerList = nbt.method_10554("players", 10);

      for (class_2520 nbtElement : groupList) {
         class_2487 compound = (class_2487)nbtElement;
         String name = compound.method_10558("name");

         try {
            Permissions.Category category = Permissions.Category.valueOf(name);
            PermissionPack pack = CATEGORIES.get(category);
            pack.loadNbt(compound);
         } catch (Exception var13) {
            FiguraMod.LOGGER.warn("Failed to load permissions for \"{}\"", name);
         }
      }

      for (class_2520 value : playerList) {
         class_2487 compound = (class_2487)value;
         String name = compound.method_10558("name");

         try {
            UUID uuid = UUID.fromString(name);
            String parent = compound.method_10558("category");
            Permissions.Category category = Permissions.Category.valueOf(parent);
            PermissionPack.CategoryPermissionPack parentPack = CATEGORIES.get(category);
            PermissionPack.PlayerPermissionPack pack = new PermissionPack.PlayerPermissionPack(parentPack, name);
            pack.loadNbt(compound);
            PLAYERS.put(uuid, pack);
         } catch (Exception var12) {
            FiguraMod.LOGGER.warn("Failed to load permissions for \"{}\"", name);
         }
      }
   }

   public static void saveToDisk() {
      IOUtils.saveCacheFile("permissions", nbt -> {
         class_2499 groupList = new class_2499();
         class_2499 playerList = new class_2499();

         for (PermissionPack group : CATEGORIES.values()) {
            if (group.hasChanges()) {
               class_2487 container = new class_2487();
               group.writeNbt(container);
               groupList.add(container);
            }
         }

         for (PermissionPack.PlayerPermissionPack pack : PLAYERS.values()) {
            Permissions.Category category = getDefaultCategory();
            if (category == null) {
               category = Permissions.Category.DEFAULT;
            }

            if (pack.hasChanges() || pack.getCategory() != category) {
               class_2487 container = new class_2487();
               pack.writeNbt(container);
               playerList.add(container);
            }
         }

         nbt.method_10566("groups", groupList);
         nbt.method_10566("players", playerList);
         FiguraMod.debug("Saved Permissions");
      });
   }

   public static PermissionPack.PlayerPermissionPack get(UUID id) {
      if (PLAYERS.containsKey(id)) {
         return PLAYERS.get(id);
      } else {
         Permissions.Category category = getDefaultCategory();
         if (FiguraMod.isLocal(id)) {
            category = Permissions.Category.MAX;
         } else if (category == null) {
            category = Permissions.Category.DEFAULT;
         }

         PermissionPack.PlayerPermissionPack pack = new PermissionPack.PlayerPermissionPack(CATEGORIES.get(category), id.toString());
         PLAYERS.put(id, pack);
         FiguraMod.debug("Created Permissions for: " + id);
         return pack;
      }
   }

   public static PermissionPack.PlayerPermissionPack getMobPermissions(UUID id) {
      PermissionPack.PlayerPermissionPack pack = new PermissionPack.PlayerPermissionPack(CATEGORIES.get(Permissions.Category.MAX), id.toString());
      pack.insert(Permissions.OFFSCREEN_RENDERING, 0, "figura");
      return pack;
   }

   public static boolean increaseCategory(PermissionPack container) {
      return changeCategory(container, container.getCategory().index + 1);
   }

   public static boolean decreaseCategory(PermissionPack container) {
      return changeCategory(container, container.getCategory().index - 1);
   }

   private static boolean changeCategory(PermissionPack container, int index) {
      Permissions.Category newCategory = Permissions.Category.indexOf(index);
      if (newCategory == null) {
         return false;
      } else {
         container.setCategory(CATEGORIES.get(newCategory));
         saveToDisk();
         return true;
      }
   }

   public static void setDefaultFor(UUID id, Permissions.Category defaultCat) {
      if (!BACKEND_CHECKED.contains(id)) {
         boolean canAdd;
         if (!PLAYERS.containsKey(id)) {
            canAdd = true;
         } else {
            PermissionPack.PlayerPermissionPack pack = PLAYERS.get(id);
            Permissions.Category def = getDefaultCategory();
            if (def == null) {
               def = Permissions.Category.DEFAULT;
            }

            canAdd = !pack.hasChanges() && pack.getCategory() == def;
         }

         if (canAdd) {
            PermissionPack.PlayerPermissionPack pack = new PermissionPack.PlayerPermissionPack(CATEGORIES.get(defaultCat), id.toString());
            PLAYERS.put(id, pack);
            FiguraMod.debug("Set permissions of {} to {} based on backend userdata", id, defaultCat.name());
         }

         BACKEND_CHECKED.add(id);
      }
   }

   public static Permissions.Category getDefaultCategory() {
      return Permissions.Category.indexOf(Configs.DEFAULT_PERMISSION_LEVEL.value);
   }
}
