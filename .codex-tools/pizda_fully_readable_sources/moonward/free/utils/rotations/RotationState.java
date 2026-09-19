package moonward.free.utils.rotations;

import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.rotations.MoveVectorEvent;
import moonward.free.api.events.impl.rotations.RotationEvent;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.util.math.MathHelper;

public class RotationState implements MinecraftAccess {
   public static boolean flag;
   public static float floatValue;
   public static float floatValue2;

   public RotationState() {
      Moonward.instance.eventHandler.subscribe(this);
   }

   @EventHandler
   public void getFlag(MoveVectorEvent event) {
      if (flag) {
         this.getFloatValue2(event.getDoubleValue(), event.getDoubleValue2());
         event.cancel();
      }

   }

   @EventHandler
   public void getFlag(RotationEvent event) {
      if (flag) {
         event.setFloatValue(floatValue);
         event.setFloatValue2(floatValue2);
      } else {
         floatValue = event.getFloatValue();
         floatValue2 = event.getFloatValue2();
      }

   }

   public void getFloatValue2(double targetYaw, double targetPitch) {
      floatValue2 = MathHelper.clamp((float)((double)floatValue2 + targetPitch * 0.15), -90.0F, 90.0F);
      floatValue = (float)((double)floatValue + targetYaw * 0.15);
   }

   @Generated
   public static void setFlag(boolean active) {
      flag = active;
   }

   @Generated
   public static float getFloatValue() {
      return floatValue;
   }

   @Generated
   public static float getFloatValue2() {
      return floatValue2;
   }

   @Generated
   public static void setFloatValue(float freeYaw) {
      floatValue = freeYaw;
   }

   @Generated
   public static void setFloatValue2(float freePitch) {
      floatValue2 = freePitch;
   }
}
