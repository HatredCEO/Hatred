package moonward.free.utils.rotations;

import lombok.Generated;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Rotation implements MinecraftAccess {
   public float floatValue;
   public float floatValue2;

   public Rotation(Entity entity) {
      this.floatValue = entity.getYaw();
      this.floatValue2 = entity.getPitch();
   }

   public float getFloatValue(Rotation target) {
      float var2 = MathHelper.wrapDegrees(target.getFloatValue() - this.floatValue);
      float var3 = target.getFloatValue2() - this.floatValue2;
      return (float)Math.hypot((double)Math.abs(var2), (double)Math.abs(var3));
   }

   public double getFloatValue(Rotation target) {
      double var2 = (double)MathHelper.wrapDegrees(target.getFloatValue() - this.floatValue);
      double var4 = (double)MathHelper.wrapDegrees(target.getFloatValue2() - this.floatValue2);
      return Math.hypot(var2, var4);
   }

   public static Vector2f createVector2f01() {
      return new Vector2f(calculateValue01(), calculateValue02());
   }

   public static float calculateValue01() {
      return MathHelper.wrapDegrees(client.gameRenderer.getCamera().getYaw() + (float)(client.gameRenderer.getCamera().isThirdPerson() ? 180 : 0));
   }

   public static float calculateValue02() {
      return (float)(client.gameRenderer.getCamera().isThirdPerson() ? -1 : 1) * client.gameRenderer.getCamera().getPitch();
   }

   public static Rotation createRotation01(PlayerEntity player, Entity target) {
      Vec3d var2 = player.getCameraPosVec(0.0F);
      Vec3d var3 = target.getPos().add(0.0, (double)target.getHeight() * 0.5, 0.0);
      double var4 = var3.x - var2.x;
      double var6 = var3.y - var2.y;
      double var8 = var3.z - var2.z;
      double var10 = Math.sqrt(var4 * var4 + var8 * var8);
      float var12 = (float)Math.toDegrees(Math.atan2(var8, var4)) - 90.0F;
      float var13 = (float)(-Math.toDegrees(Math.atan2(var6, var10)));
      return new Rotation(var12, var13);
   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }

   @Generated
   public float getFloatValue2() {
      return this.floatValue2;
   }

   @Generated
   public void setFloatValue(float yaw) {
      this.floatValue = yaw;
   }

   @Generated
   public void setFloatValue2(float pitch) {
      this.floatValue2 = pitch;
   }

   @Generated
   public boolean checkCondition01(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof Rotation)) {
         return false;
      } else {
         Rotation var2 = (Rotation)o;
         if (!var2.checkCondition02(this)) {
            return false;
         } else if (Float.compare(this.getFloatValue(), var2.getFloatValue()) != 0) {
            return false;
         } else {
            return Float.compare(this.getFloatValue2(), var2.getFloatValue2()) == 0;
         }
      }
   }

   @Generated
   public boolean checkCondition02(Object other) {
      return other instanceof Rotation;
   }

   @Generated
   public int calculateValue03() {
      boolean var1 = true;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getFloatValue());
      var2 = var2 * 59 + Float.floatToIntBits(this.getFloatValue2());
      return var2;
   }

   @Generated
   public String createString01() {
      float var10000 = this.getFloatValue();
      return "Rotation(yaw=" + var10000 + ", pitch=" + this.getFloatValue2() + ")";
   }

   @Generated
   public Rotation() {
   }

   @Generated
   public Rotation(float yaw, float pitch) {
      this.floatValue = yaw;
      this.floatValue2 = pitch;
   }
}
