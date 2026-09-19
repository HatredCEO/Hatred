package moonward.free.utils.collector;

import java.io.FileWriter;
import java.io.IOException;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

public class DataCollector01 {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static FileWriter fileWriter;

   public static void getMinecraftClient(Entity target) {
      if (minecraftClient.player != null && target != null) {
         try {
            double var1 = minecraftClient.player.getX();
            double var3 = minecraftClient.player.getY();
            double var5 = minecraftClient.player.getZ();
            double var7 = target.getX();
            double var9 = target.getY();
            double var11 = target.getZ();
            float var13 = minecraftClient.player.getYaw();
            float var14 = minecraftClient.player.getPitch();
            fileWriter.write(var1 + "," + var3 + "," + var5 + "," + var7 + "," + var9 + "," + var11 + "," + var13 + "," + var14 + "\n");
            fileWriter.flush();
         } catch (IOException var15) {
            var15.printStackTrace();
         }

      }
   }

   static {
      try {
         fileWriter = new FileWriter("rotation_data.csv", true);
         fileWriter.write("px,py,pz,tx,ty,tz,yaw,pitch\n");
      } catch (IOException var1) {
         var1.printStackTrace();
      }

   }
}
