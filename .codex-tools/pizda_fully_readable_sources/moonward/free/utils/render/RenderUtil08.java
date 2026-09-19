package moonward.free.utils.render;

import java.awt.Color;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class RenderUtil08 {
   public static void render01(@NotNull MatrixStack matrices, @NotNull VertexConsumer buffer, float x1, float y1, float z1, float x2, float y2, float z2, @NotNull Color lineColor) {
      Matrix4f var9 = matrices.peek().getPositionMatrix();
      MatrixStack.Entry var10 = matrices.peek();
      Vector3f var11 = createVector3f01(x1, y1, z1, x2, y2, z2);
      buffer.vertex(var9, x1, y1, z1).color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), lineColor.getAlpha()).normal(var10, var11.x(), var11.y(), var11.z());
      buffer.vertex(var9, x2, y2, z2).color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), lineColor.getAlpha()).normal(var10, var11.x(), var11.y(), var11.z());
   }

   public static @NotNull Vector3f createVector3f01(float x1, float y1, float z1, float x2, float y2, float z2) {
      float var6 = x2 - x1;
      float var7 = y2 - y1;
      float var8 = z2 - z1;
      float var9 = MathHelper.sqrt(var6 * var6 + var7 * var7 + var8 * var8);
      return new Vector3f(var6 / var9, var7 / var9, var8 / var9);
   }
}
