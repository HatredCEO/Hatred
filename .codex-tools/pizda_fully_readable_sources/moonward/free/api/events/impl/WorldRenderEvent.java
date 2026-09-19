package moonward.free.api.events.impl;

import lombok.Generated;
import moonward.free.api.events.Event;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class WorldRenderEvent extends Event {
   public static class Inner01 extends Event {
      public final Camera camera;
      public final Matrix4f matrix4f;
      public final RenderTickCounter renderTickCounter;

      @Generated
      public Inner01(Camera camera, Matrix4f positionMatrix, RenderTickCounter tickCounter) {
         this.camera = camera;
         this.matrix4f = positionMatrix;
         this.renderTickCounter = tickCounter;
      }

      @Generated
      public Camera getCamera() {
         return this.camera;
      }

      @Generated
      public Matrix4f getMatrix4f() {
         return this.matrix4f;
      }

      @Generated
      public RenderTickCounter getRenderTickCounter() {
         return this.renderTickCounter;
      }
   }

   public static class Inner02 extends Event {
      public final RenderTickCounter renderTickCounter;
      public final MatrixStack matrixStack;

      @Generated
      public Inner02(RenderTickCounter tickCounter, MatrixStack matrixStack) {
         this.renderTickCounter = tickCounter;
         this.matrixStack = matrixStack;
      }

      @Generated
      public RenderTickCounter getRenderTickCounter() {
         return this.renderTickCounter;
      }

      @Generated
      public MatrixStack getMatrixStack() {
         return this.matrixStack;
      }
   }
}
