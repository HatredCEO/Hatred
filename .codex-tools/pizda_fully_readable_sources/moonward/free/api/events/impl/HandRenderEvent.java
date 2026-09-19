package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;

public class HandRenderEvent extends Event {
   public final MatrixStack matrixStack;
   public final Hand hand;
   public final float floatValue;

   @Generated
   public HandRenderEvent(MatrixStack matrices, Hand hand, float tickDelta) {
      this.matrixStack = matrices;
      this.hand = hand;
      this.floatValue = tickDelta;
   }

   @Generated
   public MatrixStack getMatrixStack() {
      return this.matrixStack;
   }

   @Generated
   public Hand getHand() {
      return this.hand;
   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }
}
