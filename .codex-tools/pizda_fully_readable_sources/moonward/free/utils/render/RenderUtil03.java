package moonward.free.utils.render;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import moonward.free.api.mixins.accessors.IWorldRenderer;
import moonward.free.utils.MinecraftAccess;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

public final class RenderUtil03 implements MinecraftAccess {
   public static boolean flag = false;
   public static List<Inner01> list = new ArrayList();
   public static List<Inner01> list2 = new ArrayList();
   public static List<Inner01> list3 = new ArrayList();
   public static List<Inner01> list4 = new ArrayList();

   public static void render01(MatrixStack matrices, Vec3d vec3d, double size, boolean fill, Color fillColor, boolean outline, Color outlineColor) {
      if (outline) {
         render04(matrices, new Box(vec3d.add(-0.5 * size, -0.5 * size, -0.5 * size), vec3d.add(0.5 * size, 0.5 * size, 0.5 * size)), outlineColor);
      }

      if (fill) {
         render03(matrices, new Box(vec3d.add(-0.5 * size, -0.5 * size, -0.5 * size), vec3d.add(0.5 * size, 0.5 * size, 0.5 * size)), fillColor);
      }

   }

   public static void render02(MatrixStack matrices, Box box, boolean fill, Color fillColor, boolean outline, Color outlineColor) {
      if (outline) {
         render04(matrices, box, outlineColor);
      }

      if (fill) {
         render03(matrices, box, fillColor);
      }

   }

   public static void render03(MatrixStack matrices, Box box, Color color) {
      getFlag(matrices, box, color, color);
   }

   public static void render04(MatrixStack matrices, Box box, Color color) {
      getFlag2(matrices, box, color, color);
   }

   public static void getFlag(MatrixStack matrices, Box box, Color startColor, Color endColor) {
      if (flag) {
         if (checkCondition01(box)) {
            Matrix4f var4 = matrices.peek().getPositionMatrix();
            box = createBox01(box);
            list.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.minZ, startColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.maxZ, startColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.maxZ, startColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.minZ, startColor.getRGB())}));
            list.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.maxZ, startColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.maxZ, startColor.getRGB())}));
            list.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.maxZ, startColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.minZ, startColor.getRGB())}));
            list.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.minZ, startColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.minZ, startColor.getRGB())}));
            list.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.minZ, startColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.maxZ, startColor.getRGB())}));
            list.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.maxZ, endColor.getRGB())}));
         }
      }
   }

   public static void getFlag2(MatrixStack matrices, Box box, Color startColor, Color endColor) {
      if (flag) {
         if (checkCondition01(box)) {
            Matrix4f var4 = matrices.peek().getPositionMatrix();
            box = createBox01(box);
            list2.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.maxZ, endColor.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.minZ, endColor.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.minZ, startColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.maxZ, startColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.maxZ, startColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.maxZ, startColor.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.maxZ, startColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.minZ, startColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.minZ, startColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.minZ, startColor.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.minZ, startColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.minZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.minZ, startColor.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var4, (float)box.maxX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.maxX, (float)box.maxY, (float)box.maxZ, startColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.minY, (float)box.maxZ, endColor.getRGB()), new Inner02(var4, (float)box.minX, (float)box.maxY, (float)box.maxZ, startColor.getRGB())}));
         }
      }
   }

   public static void getFlag(MatrixStack matrices, Vec3d start, Vec3d end, Color startColor, Color endColor) {
      if (flag) {
         Matrix4f var5 = matrices.peek().getPositionMatrix();
         start = createVec3d01(start);
         end = createVec3d01(end);
         list2.add(new Inner01(new Inner02[]{new Inner02(var5, (float)start.x, (float)start.y, (float)start.z, startColor.getRGB()), new Inner02(var5, (float)end.x, (float)end.y, (float)end.z, endColor.getRGB())}));
      }
   }

   public static void getFlag(MatrixStack matrices, Box box, Color color) {
      if (flag) {
         if (checkCondition01(box)) {
            Matrix4f var3 = matrices.peek().getPositionMatrix();
            box = createBox01(box);
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.maxZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.minZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.maxZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.maxY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.minX, (float)box.minY, (float)box.maxZ, color.getRGB())}));
            list2.add(new Inner01(new Inner02[]{new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.maxZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.maxY, (float)box.minZ, color.getRGB()), new Inner02(var3, (float)box.maxX, (float)box.minY, (float)box.maxZ, color.getRGB())}));
         }
      }
   }

   public static void setList() {
      list = new ArrayList();
      list2 = new ArrayList();
      list3 = new ArrayList();
      list4 = new ArrayList();
      flag = true;
   }

   public static void render05(List<Inner01> quads, List<Inner01> debugLines, boolean shine) {
      RenderSystem.enableBlend();
      if (shine) {
         RenderSystem.blendFunc(770, 32772);
      } else {
         RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ONE, DstFactor.ZERO);
      }

      RenderSystem.disableDepthTest();
      if (!quads.isEmpty()) {
         BufferBuilder var3 = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);

         for(Inner01 var5 : quads) {
            var5.vertex(var3);
         }

         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         RenderSystem.disableCull();
         BufferRenderer.drawWithGlobalProgram(var3.end());
         RenderSystem.enableCull();
      }

      if (!debugLines.isEmpty()) {
         BufferBuilder var6 = RenderSystem.renderThreadTesselator().begin(DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

         for(Inner01 var8 : debugLines) {
            var8.vertex(var6);
         }

         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         GL11.glHint(3154, 4354);
         GL11.glEnable(2848);
         BufferRenderer.drawWithGlobalProgram(var6.end());
         GL11.glDisable(2848);
      }

      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static boolean checkCondition01(Box box) {
      return ((IWorldRenderer)client.worldRenderer).getFrustum().isVisible(box);
   }

   public static Vec3d createVec3d01(Vec3d vec3d) {
      Vec3d var1 = client.gameRenderer.getCamera().getPos();
      Vector4f var2 = new Vector4f((float)(vec3d.x - var1.x), (float)(vec3d.y - var1.y), (float)(vec3d.z - var1.z), 1.0F);
      var2.mul((new MatrixStack()).peek().getPositionMatrix());
      return new Vec3d((double)var2.x(), (double)var2.y(), (double)var2.z());
   }

   public static Box createBox01(Box box) {
      Vec3d var1 = createVec3d01(new Vec3d(box.minX, box.minY, box.minZ));
      Vec3d var2 = createVec3d01(new Vec3d(box.maxX, box.maxY, box.maxZ));
      return new Box(var1, var2);
   }

   @Generated
   public RenderUtil03() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static record Inner01(Inner02... vertices) {
      public final Inner02[] values;

      public void vertex(BufferBuilder buffer) {
         for(Inner02 var5 : this.values) {
            buffer.vertex(var5.matrix4f, var5.floatValue, var5.floatValue2, var5.floatValue3).color(var5.index);
         }

      }

      public Inner02[] vertices() {
         return this.values;
      }
   }

   public static record Inner02(Matrix4f matrix, float x, float y, float z, int color) {
      public final Matrix4f matrix4f;
      public final float floatValue;
      public final float floatValue2;
      public final float floatValue3;
      public final int index;

      public Inner02(Matrix4f matrix, float x, float y, float z, int color) {
         this.matrix4f = matrix;
         this.floatValue = x;
         this.floatValue2 = y;
         this.floatValue3 = z;
         this.index = color;
      }

      public Matrix4f matrix() {
         return this.matrix4f;
      }

      public float x() {
         return this.floatValue;
      }

      public float y() {
         return this.floatValue2;
      }

      public float z() {
         return this.floatValue3;
      }

      public int color() {
         return this.index;
      }
   }
}
