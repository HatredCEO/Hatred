package org.figuramc.figura.avatar;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_7923;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.local.LocalAvatarLoader;
import org.figuramc.figura.backend2.NetworkStuff;
import org.figuramc.figura.ducks.FiguraEntityRenderStateExtension;
import org.figuramc.figura.gui.FiguraToast;
import org.figuramc.figura.gui.widgets.lists.AvatarList;
import org.figuramc.figura.lua.api.particle.ParticleAPI;
import org.figuramc.figura.lua.api.sound.SoundAPI;
import org.figuramc.figura.lua.api.world.WorldAPI;
import org.figuramc.figura.utils.EntityUtils;
import org.figuramc.figura.utils.FiguraClientCommandSource;
import org.figuramc.figura.utils.FiguraResourceListener;
import org.figuramc.figura.utils.FiguraText;

public class AvatarManager {
   private static final Map<UUID, UserData> LOADED_USERS = new ConcurrentHashMap<>();
   private static final Set<UUID> FETCHED_USERS = new HashSet<>();
   private static final Int2ObjectMap<Avatar> LOADED_CEM = new Int2ObjectOpenHashMap();
   public static final FiguraResourceListener RESOURCE_RELOAD_EVENT = FiguraResourceListener.createResourceListener(
      "resource_reload_event", manager -> executeAll("resourceReloadEvent", Avatar::resourceReloadEvent)
   );
   public static boolean localUploaded = true;
   public static boolean panic = false;
   public static Int2ObjectMap<class_1297> ENTITY_CACHE = new Int2ObjectOpenHashMap();

   public static void togglePanic() {
      panic = !panic;
      FiguraToast.sendToast(FiguraText.of(panic ? "toast.panic_enabled" : "toast.panic_disabled"), FiguraToast.ToastType.WARNING);
      SoundAPI.getSoundEngine().figura$stopAllSounds();
      ParticleAPI.getParticleEngine().figura$clearParticles(null);
   }

   public static void tickLoadedAvatars() {
      if (!panic) {
         for (UserData user : LOADED_USERS.values()) {
            Avatar avatar = user.getMainAvatar();
            if (avatar != null) {
               FiguraMod.pushProfiler(avatar);
               avatar.tick();
               FiguraMod.popProfiler();
            }
         }

         if (!LOADED_CEM.isEmpty()) {
            IntSet toBeRemoved = new IntOpenHashSet();
            IntIterator var5 = LOADED_CEM.keySet().iterator();

            while (var5.hasNext()) {
               int entityId = (Integer)var5.next();
               class_1297 entity = class_310.method_1551().field_1687.method_8469(entityId);
               if (entity != null && entity.method_31481()) {
                  toBeRemoved.add(entityId);
                  ENTITY_CACHE.remove(entityId);
               } else if (entity == null) {
                  ENTITY_CACHE.remove(entityId);
               }
            }

            var5 = toBeRemoved.iterator();

            while (var5.hasNext()) {
               int entity = (Integer)var5.next();
               LOADED_CEM.remove(entity);
            }

            ObjectIterator var7 = LOADED_CEM.values().iterator();

            while (var7.hasNext()) {
               Avatar avatar = (Avatar)var7.next();
               if (avatar != null) {
                  FiguraMod.pushProfiler(avatar);
                  avatar.tick();
                  FiguraMod.popProfiler();
               }
            }
         }
      }
   }

   public static void executeAll(String src, Consumer<Avatar> consumer) {
      if (!panic) {
         FiguraMod.pushProfiler("figura");
         FiguraMod.pushProfiler(src);

         for (UserData user : LOADED_USERS.values()) {
            Avatar avatar = user.getMainAvatar();
            if (avatar != null) {
               FiguraMod.pushProfiler(avatar);
               consumer.accept(avatar);
               FiguraMod.popProfiler();
            }
         }

         ObjectIterator var5 = LOADED_CEM.values().iterator();

         while (var5.hasNext()) {
            Avatar avatar = (Avatar)var5.next();
            if (avatar != null) {
               FiguraMod.pushProfiler(avatar);
               consumer.accept(avatar);
               FiguraMod.popProfiler();
            }
         }

         FiguraMod.popProfiler(2);
      }
   }

   public static Avatar getAvatarForPlayer(UUID player) {
      if (!panic && class_310.method_1551().field_1687 != null) {
         fetchBackend(player);
         UserData user = LOADED_USERS.get(player);
         return user == null ? null : user.getMainAvatar();
      } else {
         return null;
      }
   }

   private static Avatar getAvatarForEntity(class_1297 entity) {
      Avatar loaded = (Avatar)LOADED_CEM.get(entity.method_5628());
      if (loaded != null) {
         return loaded;
      } else {
         class_2960 type = class_7923.field_41177.method_10221(entity.method_5864());
         class_2487 nbt = LocalAvatarLoader.CEM_AVATARS.get(type);
         return nbt == null ? null : loadEntityAvatar(entity, nbt);
      }
   }

   public static Avatar getAvatar(class_10017 state) {
      if (panic || class_310.method_1551().field_1687 == null || state == null) {
         return null;
      } else if (state instanceof class_10055 playerRenderState) {
         return getAvatar(class_310.method_1551().field_1687.method_8469(playerRenderState.field_53528));
      } else {
         Integer id = ((FiguraEntityRenderStateExtension)state).figura$getEntityId();
         class_1297 entity = id != null ? class_310.method_1551().field_1687.method_8469(id) : null;
         return getAvatar(entity);
      }
   }

   public static class_1297 getEntity(class_10017 state) {
      if (class_310.method_1551().field_1687 == null || state == null) {
         return null;
      } else if (state instanceof class_10055 playerRenderState) {
         return class_310.method_1551().field_1687.method_8469(playerRenderState.field_53528);
      } else {
         Integer id = ((FiguraEntityRenderStateExtension)state).figura$getEntityId();
         return id != null ? class_310.method_1551().field_1687.method_8469(id) : null;
      }
   }

   public static Avatar getAvatar(class_1297 entity) {
      if (!panic && class_310.method_1551().field_1687 != null && entity != null) {
         UUID uuid = entity.method_5667();
         if (entity instanceof class_1657) {
            Avatar avatar = getAvatarForPlayer(uuid);
            if (avatar != null) {
               return avatar;
            }
         }

         return getAvatarForEntity(entity);
      } else {
         return null;
      }
   }

   public static Avatar getLoadedAvatar(UUID owner) {
      if (!panic && class_310.method_1551().field_1687 != null) {
         UserData user = LOADED_USERS.get(owner);
         return user == null ? null : user.getMainAvatar();
      } else {
         return null;
      }
   }

   public static List<Avatar> getLoadedAvatars() {
      List<Avatar> list = new ArrayList<>();

      for (UserData user : LOADED_USERS.values()) {
         Avatar avatar = user.getMainAvatar();
         if (avatar != null && avatar.nbt != null) {
            list.add(avatar);
         }
      }

      return list;
   }

   public static void clearAvatars(UUID id) {
      FETCHED_USERS.remove(id);
      UserData user = LOADED_USERS.get(id);
      if (user != null) {
         user.clear();
      }

      NetworkStuff.clear(id);
      FiguraMod.debug("Cleared avatars of " + id);
   }

   public static void clearCEMAvatars() {
      ObjectIterator var0 = LOADED_CEM.values().iterator();

      while (var0.hasNext()) {
         Avatar avatar = (Avatar)var0.next();
         avatar.clean();
      }

      LOADED_CEM.clear();
   }

   public static void clearAllAvatars() {
      for (UUID id : LOADED_USERS.keySet()) {
         clearAvatars(id);
      }

      LOADED_USERS.clear();
      FETCHED_USERS.clear();
      ENTITY_CACHE.clear();
      clearCEMAvatars();
      localUploaded = true;
      AvatarList.selectedEntry = null;
      LocalAvatarLoader.loadAvatar(null, null);
      FiguraMod.LOGGER.info("Cleared all avatars");
   }

   public static void reloadAvatar(UUID id) {
      if (!localUploaded && FiguraMod.isLocal(id)) {
         loadLocalAvatar(LocalAvatarLoader.getLastLoadedPath());
      } else {
         clearAvatars(id);
      }
   }

   public static void loadLocalAvatar(Path path) {
      UUID id = FiguraMod.getLocalPlayerUUID();
      clearAvatars(id);
      FETCHED_USERS.add(id);
      UserData user = LOADED_USERS.computeIfAbsent(id, UserData::new);
      LocalAvatarLoader.loadAvatar(path, user);
      localUploaded = false;
   }

   public static Avatar loadEntityAvatar(class_1297 entity, class_2487 nbt) {
      Avatar targetAvatar = new Avatar(entity);
      targetAvatar.load(nbt);
      LOADED_CEM.put(entity.method_5628(), targetAvatar);
      ENTITY_CACHE.putIfAbsent(entity.method_5628(), entity);
      return targetAvatar;
   }

   public static Avatar loadEntityAvatar(class_10017 entity, class_2487 nbt) {
      Avatar targetAvatar = new Avatar(entity);
      targetAvatar.load(nbt);
      Integer id = entity instanceof class_10055 playerRenderState
         ? playerRenderState.field_53528
         : ((FiguraEntityRenderStateExtension)entity).figura$getEntityId();
      LOADED_CEM.put(id, targetAvatar);
      ENTITY_CACHE.putIfAbsent(id, WorldAPI.getCurrentWorld().method_8469(id));
      return targetAvatar;
   }

   public static void setAvatar(UUID id, class_2487 nbt) {
      try {
         UserData user = LOADED_USERS.computeIfAbsent(id, UserData::new);
         clearAvatars(id);
         user.loadAvatar(nbt);
      } catch (Exception var3) {
         FiguraMod.LOGGER.error("Failed to set avatar for " + id, var3);
      }
   }

   private static void fetchBackend(UUID id) {
      if (!FETCHED_USERS.contains(id)) {
         FETCHED_USERS.add(id);
         if (EntityUtils.checkInvalidPlayer(id)) {
            FiguraMod.debug("Voiding userdata for " + id);
         } else {
            UserData user = LOADED_USERS.computeIfAbsent(id, UserData::new);
            FiguraMod.debug("Getting userdata for " + id);
            NetworkStuff.getUser(user);
         }
      }
   }

   public static Pair<BitSet, BitSet> getBadges(UUID id) {
      UserData user = LOADED_USERS.get(id);
      if (user == null) {
         return null;
      } else {
         Pair<BitSet, BitSet> badges = user.getBadges();
         if (badges != null) {
            return badges;
         } else {
            badges = Badges.emptyBadges();
            user.loadBadges(badges);
            return badges;
         }
      }
   }

   public static LiteralArgumentBuilder<FiguraClientCommandSource> getCommand() {
      LiteralArgumentBuilder<FiguraClientCommandSource> root = LiteralArgumentBuilder.literal("set_avatar");
      RequiredArgumentBuilder<FiguraClientCommandSource, String> target = RequiredArgumentBuilder.argument("target", StringArgumentType.word());
      RequiredArgumentBuilder<FiguraClientCommandSource, String> source = RequiredArgumentBuilder.argument("source", StringArgumentType.word());
      source.executes(
         context -> {
            String s = StringArgumentType.getString(context, "source");
            String t = StringArgumentType.getString(context, "target");

            UUID sourceUUID;
            UUID targetUUID;
            try {
               sourceUUID = UUID.fromString(s);
               targetUUID = UUID.fromString(t);
            } catch (Exception var8) {
               ((FiguraClientCommandSource)context.getSource()).figura$sendError(class_2561.method_43470("Failed to parse uuids"));
               return 0;
            }

            UserData user = LOADED_USERS.get(sourceUUID);
            Avatar avatar = user == null ? null : user.getMainAvatar();
            if (avatar == null || avatar.nbt == null) {
               ((FiguraClientCommandSource)context.getSource()).figura$sendError(class_2561.method_43470("No source Avatar found"));
               return 0;
            } else if (LOADED_USERS.get(targetUUID) == null) {
               class_1297 targetEntity = EntityUtils.getEntityByUUID(targetUUID);
               if (targetEntity == null) {
                  ((FiguraClientCommandSource)context.getSource()).figura$sendError(class_2561.method_43470("Target entity not found"));
                  return 0;
               } else {
                  loadEntityAvatar(targetEntity, avatar.nbt);
                  return 1;
               }
            } else if (FiguraMod.isLocal(targetUUID)) {
               ((FiguraClientCommandSource)context.getSource())
                  .figura$sendError(class_2561.method_43470("Cannot set your own avatar this way; use '/figura load' instead"));
               return 0;
            } else {
               setAvatar(targetUUID, avatar.nbt);
               ((FiguraClientCommandSource)context.getSource()).figura$sendFeedback(class_2561.method_43470("Set avatar for " + t));
               return 1;
            }
         }
      );
      target.then(source);
      root.then(target);
      return root;
   }
}
