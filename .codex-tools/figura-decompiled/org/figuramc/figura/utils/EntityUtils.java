package org.figuramc.figura.utils;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_1675;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_634;
import net.minecraft.class_640;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.figuramc.figura.mixin.ClientLevelInvoker;
import org.figuramc.figura.mixin.EntityAccessor;
import org.figuramc.figura.mixin.gui.PlayerTabOverlayAccessor;

public class EntityUtils {
   public static class_1297 getEntityByUUID(UUID uuid) {
      return class_310.method_1551().field_1687 == null
         ? null
         : (class_1297)((ClientLevelInvoker)class_310.method_1551().field_1687).getEntityGetter().method_31808(uuid);
   }

   public static class_1297 getViewedEntity(float distance) {
      class_1297 entity = class_310.method_1551().method_1560();
      if (entity == null) {
         return null;
      } else {
         float tickDelta = class_310.method_1551().method_61966().method_60637(false);
         class_243 entityEye = entity.method_5836(tickDelta);
         class_243 viewVec = entity.method_5828(tickDelta).method_1021(distance);
         class_238 box = entity.method_5829().method_18804(viewVec).method_1009(1.0, 1.0, 1.0);
         class_243 raycastEnd = entityEye.method_1019(viewVec);
         class_3965 blockResult = ((EntityAccessor)entity)
            .getLevel()
            .method_17742(new class_3959(entityEye, raycastEnd, class_3960.field_23142, class_242.field_1348, entity));
         double raycastDistanceSquared;
         if (blockResult != null) {
            raycastDistanceSquared = blockResult.method_17784().method_1025(entityEye);
         } else {
            raycastDistanceSquared = distance * distance;
         }

         class_3966 entityHitResult = class_1675.method_18075(
            entity, entityEye, raycastEnd, box, entity1 -> !entity1.method_7325() && entity1.method_5863(), raycastDistanceSquared
         );
         return entityHitResult != null ? entityHitResult.method_17782() : null;
      }
   }

   public static class_640 getPlayerInfo(UUID uuid) {
      class_634 connection = class_310.method_1551().method_1562();
      return connection == null ? null : connection.method_2871(uuid);
   }

   public static String getNameForUUID(UUID uuid) {
      class_640 player = getPlayerInfo(uuid);
      if (player != null) {
         return player.method_2966().getName();
      } else {
         class_1297 e = getEntityByUUID(uuid);
         return e != null ? e.method_5477().getString() : null;
      }
   }

   public static Map<String, UUID> getPlayerList() {
      class_634 connection = class_310.method_1551().method_1562();
      if (connection != null && !connection.method_31363().isEmpty()) {
         Map<String, UUID> playerList = new HashMap<>();

         for (UUID uuid : connection.method_31363()) {
            class_640 player = connection.method_2871(uuid);
            if (player != null) {
               playerList.put(player.method_2966().getName(), uuid);
            }
         }

         return playerList;
      } else {
         return Map.of();
      }
   }

   public static List<class_640> getTabList() {
      return ((PlayerTabOverlayAccessor)class_310.method_1551().field_1705.method_1750()).getThePlayerInfos();
   }

   public static boolean checkInvalidPlayer(UUID id) {
      if (id.version() != 4) {
         return true;
      } else {
         class_640 playerInfo = getPlayerInfo(id);
         if (playerInfo == null) {
            return false;
         } else {
            GameProfile profile = playerInfo.method_2966();
            String name = profile.getName();
            return name != null && (name.isBlank() || name.charAt(0) == 0);
         }
      }
   }
}
