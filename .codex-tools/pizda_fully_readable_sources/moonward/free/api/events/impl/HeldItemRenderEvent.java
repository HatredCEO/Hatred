package moonward.free.api.events.impl;

import moonward.free.api.events.Event;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;

public class HeldItemRenderEvent extends Event {
   public final Inner01 inner01;
   public final MatrixStack matrixStack;
   public final Arm arm;
   public final float floatValue;

   public HeldItemRenderEvent(MatrixStack matrices, Arm arm, float swingProgress, Inner01 type) {
      this.matrixStack = matrices;
      this.arm = arm;
      this.floatValue = swingProgress;
      this.inner01 = type;
   }

   public static enum Inner01 {
      VALUE_1,
      VALUE_2,
      VALUE_3;
   }
}
