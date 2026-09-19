package moonward.free.utils.world;

import lombok.Generated;
import moonward.free.api.mixins.accessors.IGameRenderer;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

public final class WorldUtil04 implements MinecraftAccess {
   public static final Matrix4f matrix4f = new Matrix4f();
   public static final Matrix4f matrix4f2 = new Matrix4f();
   public static final Matrix4f matrix4f3 = new Matrix4f();

   public static Vec3d getMatrix4f(Vec3d pos) {
      Camera var1 = client.getEntityRenderDispatcher().camera;
      int[] var2 = new int[4];
      GL11.glGetIntegerv(2978, var2);
      Vector3f var3 = new Vector3f();
      double var4 = pos.x - var1.getPos().x;
      double var6 = pos.y - var1.getPos().y;
      double var8 = pos.z - var1.getPos().z;
      Vector4f var10 = (new Vector4f((float)var4, (float)var6, (float)var8, 1.0F)).mul(matrix4f);
      Matrix4f var11 = new Matrix4f(matrix4f2);
      Matrix4f var12 = new Matrix4f(matrix4f3);
      var11.mul(var12).project(var10.x(), var10.y(), var10.z(), var2, var3);
      return new Vec3d((double)var3.x / client.getWindow().getScaleFactor(), (double)((float)client.getWindow().getHeight() - var3.y) / client.getWindow().getScaleFactor(), (double)var3.z);
   }

   public static double calculateValue01(Vec3d position, double size) {
      Vec3d var3 = client.gameRenderer.getCamera().getPos();
      double var4 = var3.distanceTo(position);
      double var6 = (double)((IGameRenderer)client.gameRenderer).getFov$drug(client.gameRenderer.getCamera(), client.getRenderTickCounter().getTickDelta(true), true);
      return Math.max(10.0, 1000.0 / var4) * (size / 30.0) / (var6 == 70.0 ? 1.0 : var6 / 70.0);
   }

   @Generated
   public WorldUtil04() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
