package moonward.free.utils.math;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class MathUtil02 implements MinecraftAccess {
   public static boolean checkCondition01(float x, float y, float width, float height, float mouseX, float mouseY) {
      return mouseX > x && mouseX < x + width && mouseY > y && mouseY < y + height;
   }

   public static float calculateValue01(float min, float max) {
      return (float)(Math.random() * (double)(max - min) + (double)min);
   }

   public static int calculateValue02(int min, int max) {
      return (int)(Math.random() * (double)(max - min) + (double)min);
   }

   public static float calculateValue03(float number) {
      return (float)Math.round(number * 10.0F) / 10.0F;
   }

   public static float calculateValue04(float num, float increment) {
      float var2 = (float)Math.round(num / increment) * increment;
      BigDecimal var3 = new BigDecimal((double)var2);
      var3 = var3.setScale(2, RoundingMode.HALF_UP);
      return var3.floatValue();
   }

   public static float calculateValue05(float prev, float to, float value) {
      return prev + (to - prev) * value;
   }

   public static float calculateValue06(double input) {
      return (float)(Math.sin(input) + Math.sin(input * 2.1) * 0.5 + Math.sin(input * 4.3) * 0.25);
   }

   public static Vec3d createVec3d01(Vec3d end, Vec3d start, float multiple) {
      return new Vec3d(calculateValue07(end.getX(), start.getX(), (double)multiple), calculateValue07(end.getY(), start.getY(), (double)multiple), calculateValue07(end.getZ(), start.getZ(), (double)multiple));
   }

   public static double calculateValue07(double current, double old, double scale) {
      return old + (current - old) * scale;
   }

   public static double calculateValue08(Entity player) {
      double var1 = player.getX() - player.prevX;
      double var3 = player.getY() - player.prevY;
      double var5 = player.getZ() - player.prevZ;
      double var7 = Math.sqrt(var1 * var1 + var3 * var3 + var5 * var5);
      return 20.0 * var7;
   }

   public static Vec3d createVec3d02(Matrix4f matrix, float x, float y, float z) {
      Vector3f var4 = matrix.transformPosition(x, y, z, new Vector3f());
      return new Vec3d((double)var4.x(), (double)var4.y(), (double)var4.z());
   }

   public static String createString01() {
      ZonedDateTime var0 = ZonedDateTime.ofInstant(Instant.ofEpochMilli(System.currentTimeMillis()), ZoneId.of("Europe/Moscow"));
      return var0.format(DateTimeFormatter.ofPattern("HH:mm"));
   }

   public static float calculateValue09(float min, float max) {
      SecureRandom var2 = new SecureRandom();
      double var3 = var2.nextDouble();
      double var5 = var2.nextDouble();
      double var7 = var2.nextGaussian() * 0.019999999552965164;
      double var9 = Math.pow(var3, 1.0 + var2.nextDouble() * 0.7);
      double var11 = (var5 * 0.8 + 0.1) * (Math.log1p(var3 * 3.0) * 0.5 + 0.5);
      return (float)((double)min + (double)(max - min) * var9 * var11 + var7);
   }

   public static float calculateValue10(Vec3d pos, float yaw) {
      double var2 = pos.getX() - client.player.getX();
      double var4 = pos.getZ() - client.player.getZ();
      float var6 = (float)Math.toDegrees(Math.atan2(var4, var2)) - 90.0F;
      float var7 = MathHelper.wrapDegrees(var6 - yaw);
      return Math.abs(var7);
   }

   public static float calculateValue11(Vec3d pos, float pitch) {
      Vec3d var2 = client.player.getEyePos();
      double var3 = pos.getX() - var2.getX();
      double var5 = pos.getY() - var2.getY();
      double var7 = pos.getZ() - var2.getZ();
      double var9 = Math.sqrt(var3 * var3 + var7 * var7);
      float var11 = (float)(-Math.toDegrees(Math.atan2(var5, var9)));
      float var12 = MathHelper.wrapDegrees(var11 - pitch);
      return Math.abs(var12);
   }

   public static boolean checkCondition02(Vec3d pos, float fov, float yaw) {
      double var3 = pos.getX() - client.player.getX();
      double var5 = pos.getZ() - client.player.getZ();
      float var7 = (float)Math.toDegrees(Math.atan2(var5, var3)) - 90.0F;
      float var8 = MathHelper.wrapDegrees(var7 - yaw);
      return Math.abs(var8) <= fov;
   }

   public static boolean checkCondition03(Vec3d pos, float fov, float pitch) {
      Vec3d var3 = client.player.getEyePos();
      double var4 = pos.getX() - var3.getX();
      double var6 = pos.getY() - var3.getY();
      double var8 = pos.getZ() - var3.getZ();
      double var10 = Math.sqrt(var4 * var4 + var8 * var8);
      float var12 = (float)(-Math.toDegrees(Math.atan2(var6, var10)));
      float var13 = MathHelper.wrapDegrees(var12 - pitch);
      return Math.abs(var13) <= fov;
   }

   public static float calculateValue12(float current, float target, float step) {
      float var3 = MathHelper.wrapDegrees(target - current);
      return current + var3 * step;
   }

   @Generated
   public MathUtil02() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
