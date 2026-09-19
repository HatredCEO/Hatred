package moonward.free.utils.render;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.LivingEntity;

public class RenderUtil09 {
   public static final Map<Integer, Float> map = new HashMap();
   public static final Map<Integer, Float> map2 = new HashMap();

   public static float getMap(LivingEntity entity) {
      return (Float)map.getOrDefault(entity.getId(), entity.getPitch());
   }

   public static float getMap2(LivingEntity entity) {
      return (Float)map2.getOrDefault(entity.getId(), entity.getYaw());
   }

   public static void getMap(int entityId, float pitch) {
      map.put(entityId, pitch);
   }

   public static void getMap2(int entityId, float yaw) {
      map2.put(entityId, yaw);
   }
}
