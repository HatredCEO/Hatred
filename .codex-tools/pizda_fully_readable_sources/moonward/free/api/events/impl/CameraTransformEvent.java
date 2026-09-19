package moonward.free.api.events.impl;

import moonward.free.api.events.Event;
import net.minecraft.client.util.math.MatrixStack;

public class CameraTransformEvent extends Event {
   public final MatrixStack matrixStack;
   public final float floatValue;

   public CameraTransformEvent(MatrixStack matrixStack, float tickDelta) {
      this.matrixStack = matrixStack;
      this.floatValue = tickDelta;
   }

   public MatrixStack getMatrixStack() {
      return this.matrixStack;
   }

   public float getFloatValue() {
      return this.floatValue;
   }
}
