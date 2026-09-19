package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.util.math.MathHelper;

public class MovementInputEvent extends Event {
   public float floatValue;
   public float floatValue2;

   public void perform01(float yaw, float yaw2) {
      float var3 = this.getFloatValue();
      float var4 = this.getFloatValue2();
      double var5 = MathHelper.wrapDegrees(Math.toDegrees(this.calculateValue01(yaw2, (double)var3, (double)var4)));
      if (var3 != 0.0F || var4 != 0.0F) {
         float var7 = 0.0F;
         float var8 = 0.0F;
         float var9 = 3.4028235E38F;

         for(float var10 = -1.0F; var10 <= 1.0F; ++var10) {
            for(float var11 = -1.0F; var11 <= 1.0F; ++var11) {
               if (var11 != 0.0F || var10 != 0.0F) {
                  double var12 = MathHelper.wrapDegrees(Math.toDegrees(this.calculateValue01(yaw, (double)var10, (double)var11)));
                  double var14 = Math.abs(var5 - var12);
                  if (var14 < (double)var9) {
                     var9 = (float)var14;
                     var7 = var10;
                     var8 = var11;
                  }
               }
            }
         }

         this.setFloatValue(var7);
         this.setFloatValue2(var8);
      }
   }

   public double calculateValue01(float yaw, double movementForward, double movementSideways) {
      if (movementForward < 0.0) {
         yaw += 180.0F;
      }

      float var6 = 1.0F;
      if (movementForward < 0.0) {
         var6 = -0.5F;
      } else if (movementForward > 0.0) {
         var6 = 0.5F;
      }

      if (movementSideways > 0.0) {
         yaw -= 90.0F * var6;
      }

      if (movementSideways < 0.0) {
         yaw += 90.0F * var6;
      }

      return Math.toRadians((double)yaw);
   }

   @Generated
   public MovementInputEvent(float movementForward, float movementSideways) {
      this.floatValue = movementForward;
      this.floatValue2 = movementSideways;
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
   public void setFloatValue(float movementForward) {
      this.floatValue = movementForward;
   }

   @Generated
   public void setFloatValue2(float movementSideways) {
      this.floatValue2 = movementSideways;
   }
}
