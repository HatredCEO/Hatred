package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class FireworkVelocityEvent extends Event {
   public Vec3d vec3d;
   public LivingEntity livingEntity;
   public float floatValue;
   public float floatValue2;

   @Generated
   public void setVec3d(Vec3d pos) {
      this.vec3d = pos;
   }

   @Generated
   public void setLivingEntity(LivingEntity shooter) {
      this.livingEntity = shooter;
   }

   @Generated
   public void setFloatValue(float speed) {
      this.floatValue = speed;
   }

   @Generated
   public void setFloatValue2(float ySpeed) {
      this.floatValue2 = ySpeed;
   }

   @Generated
   public Vec3d getVec3d() {
      return this.vec3d;
   }

   @Generated
   public LivingEntity getLivingEntity() {
      return this.livingEntity;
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
   public FireworkVelocityEvent(Vec3d pos, LivingEntity shooter, float speed, float ySpeed) {
      this.vec3d = pos;
      this.livingEntity = shooter;
      this.floatValue = speed;
      this.floatValue2 = ySpeed;
   }
}
