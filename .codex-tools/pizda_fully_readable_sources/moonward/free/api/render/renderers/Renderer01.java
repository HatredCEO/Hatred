package moonward.free.api.render.renderers;

import org.joml.Matrix4f;

public interface Renderer01 {
   Matrix4f matrix4f = new Matrix4f();

   default void render01(double x, double y) {
      this.getMatrix4f((float)x, (float)y);
   }

   default void getMatrix4f(float x, float y) {
      this.render03(matrix4f, x, y);
   }

   default void render02(Matrix4f matrix, double x, double y) {
      this.render03(matrix, (float)x, (float)y);
   }

   default void render03(Matrix4f matrix, float x, float y) {
      this.render(matrix, x, y, 0.0F);
   }

   default void render04(double x, double y, double z) {
      this.getMatrix4f((float)x, (float)y, (float)z);
   }

   default void getMatrix4f(float x, float y, float z) {
      this.render(matrix4f, x, y, z);
   }

   default void render05(Matrix4f matrix, double x, double y, double z) {
      this.render(matrix, (float)x, (float)y, (float)z);
   }

   void render(Matrix4f var1, float var2, float var3, float var4);
}
