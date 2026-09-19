package moonward.free.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.PlayerEvent;
import moonward.free.api.events.impl.WorldRenderEvent;
import moonward.free.managers.theme.Theme;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.utils.render.RenderUtil01;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class SoulESP extends Module {
   public static final float floatValue = 3.0F;
   public static final float floatValue2 = 3.5F;
   public static final boolean flag = true;
   public final List<Inner01> list = new ArrayList();

   public SoulESP() {
      super("SoulESP", ModuleCategory.RENDER);
   }

   @EventHandler
   public void getList(PlayerEvent e) {
      if (!isInputBlocked()) {
         PlayerEntity var2 = e.getPlayerEntity();
         this.list.add(new Inner01(var2.getPos(), var2.getBodyYaw(), var2.isSneaking(), (float)var2.age, System.currentTimeMillis()));
      }
   }

   @EventHandler
   public void getList(WorldRenderEvent.Inner02 e) {
      if (!isInputBlocked() && !this.list.isEmpty()) {
         long var2 = System.currentTimeMillis();
         float var4 = 3000.0F;
         this.list.removeIf((g) -> (float)(var2 - g.timestamp) >= var4);
         Vec3d var5 = client.gameRenderer.getCamera().getPos();
         MatrixStack var6 = e.getMatrixStack();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         RenderSystem.disableCull();
         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         Theme var7 = null;
         if (Moonward.instance.moduleManager != null) {
            HUD var8 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
            if (var8 != null) {
               var7 = var8.modeSetting.getTheme();
            }
         }

         for(Inner01 var9 : this.list) {
            float var10 = (float)(var2 - var9.timestamp) / var4;
            if (!(var10 >= 1.0F)) {
               float var11 = (1.0F - var10) * 0.6F;
               float var12 = 3.5F * this.calculateValue01(var10);
               int var13;
               if (var7 != null) {
                  var13 = RenderUtil01.calculateValue29(var7.getInfinityAnimation(), var7.getInfinityAnimation2(), var10);
               } else {
                  var13 = RenderUtil01.calculateValue15();
               }

               float var14 = (float)RenderUtil01.calculateValue02(var13) / 255.0F;
               float var15 = (float)RenderUtil01.calculateValue03(var13) / 255.0F;
               float var16 = (float)RenderUtil01.calculateValue04(var13) / 255.0F;
               var6.push();
               var6.translate(var9.vec3d.x - var5.x, var9.vec3d.y - var5.y + (double)var12, var9.vec3d.z - var5.z);
               var6.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - var9.floatValue));
               var6.scale(-1.0F, -1.0F, 1.0F);
               var6.translate(0.0, -1.5, 0.0);
               if (var9.flag) {
                  var6.translate(0.0, 0.2, 0.0);
                  var6.multiply(RotationAxis.POSITIVE_X.rotationDegrees(28.0F));
               }

               Matrix4f var17 = var6.peek().getPositionMatrix();
               BufferBuilder var18 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
               float var19 = 0.0625F;
               float var20 = MathHelper.sin(var9.floatValue2 * 0.6662F) * 0.6F;
               this.render01(var18, var17, -4.0F * var19, 0.0F, -2.0F * var19, 8.0F * var19, 12.0F * var19, 4.0F * var19, var14, var15, var16, var11);
               this.render01(var18, var17, -4.0F * var19, -8.0F * var19, -4.0F * var19, 8.0F * var19, 8.0F * var19, 8.0F * var19, var14, var15, var16, var11);
               var6.push();
               var6.translate(-6.0F * var19, 2.0F * var19, 0.0F);
               var6.multiply(RotationAxis.POSITIVE_X.rotation(-var20));
               var6.translate(6.0F * var19, -2.0F * var19, 0.0F);
               this.render01(var18, var6.peek().getPositionMatrix(), -8.0F * var19, -2.0F * var19, -2.0F * var19, 4.0F * var19, 12.0F * var19, 4.0F * var19, var14, var15, var16, var11);
               var6.pop();
               var6.push();
               var6.translate(6.0F * var19, 2.0F * var19, 0.0F);
               var6.multiply(RotationAxis.POSITIVE_X.rotation(var20));
               var6.translate(-6.0F * var19, -2.0F * var19, 0.0F);
               this.render01(var18, var6.peek().getPositionMatrix(), 4.0F * var19, -2.0F * var19, -2.0F * var19, 4.0F * var19, 12.0F * var19, 4.0F * var19, var14, var15, var16, var11);
               var6.pop();
               var6.push();
               var6.translate(-2.0F * var19, 12.0F * var19, 0.0F);
               var6.multiply(RotationAxis.POSITIVE_X.rotation(var20));
               var6.translate(2.0F * var19, -12.0F * var19, 0.0F);
               this.render01(var18, var6.peek().getPositionMatrix(), -4.0F * var19, 12.0F * var19, -2.0F * var19, 4.0F * var19, 12.0F * var19, 4.0F * var19, var14, var15, var16, var11);
               var6.pop();
               var6.push();
               var6.translate(2.0F * var19, 12.0F * var19, 0.0F);
               var6.multiply(RotationAxis.POSITIVE_X.rotation(-var20));
               var6.translate(-2.0F * var19, -12.0F * var19, 0.0F);
               this.render01(var18, var6.peek().getPositionMatrix(), 0.0F, 12.0F * var19, -2.0F * var19, 4.0F * var19, 12.0F * var19, 4.0F * var19, var14, var15, var16, var11);
               var6.pop();
               BufferRenderer.drawWithGlobalProgram(var18.end());
               var6.pop();
            }
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
      }
   }

   public void render01(BufferBuilder b, Matrix4f m, float x, float y, float z, float sx, float sy, float sz, float r, float g, float bl, float a) {
      float var13 = x + sx;
      float var14 = y + sy;
      float var15 = z + sz;
      b.vertex(m, x, y, var15).color(r, g, bl, a);
      b.vertex(m, var13, y, var15).color(r, g, bl, a);
      b.vertex(m, var13, var14, var15).color(r, g, bl, a);
      b.vertex(m, x, var14, var15).color(r, g, bl, a);
      b.vertex(m, var13, y, z).color(r, g, bl, a);
      b.vertex(m, x, y, z).color(r, g, bl, a);
      b.vertex(m, x, var14, z).color(r, g, bl, a);
      b.vertex(m, var13, var14, z).color(r, g, bl, a);
      b.vertex(m, x, y, z).color(r, g, bl, a);
      b.vertex(m, x, y, var15).color(r, g, bl, a);
      b.vertex(m, x, var14, var15).color(r, g, bl, a);
      b.vertex(m, x, var14, z).color(r, g, bl, a);
      b.vertex(m, var13, y, var15).color(r, g, bl, a);
      b.vertex(m, var13, y, z).color(r, g, bl, a);
      b.vertex(m, var13, var14, z).color(r, g, bl, a);
      b.vertex(m, var13, var14, var15).color(r, g, bl, a);
      b.vertex(m, x, var14, var15).color(r, g, bl, a);
      b.vertex(m, var13, var14, var15).color(r, g, bl, a);
      b.vertex(m, var13, var14, z).color(r, g, bl, a);
      b.vertex(m, x, var14, z).color(r, g, bl, a);
      b.vertex(m, x, y, z).color(r, g, bl, a);
      b.vertex(m, var13, y, z).color(r, g, bl, a);
      b.vertex(m, var13, y, var15).color(r, g, bl, a);
      b.vertex(m, x, y, var15).color(r, g, bl, a);
   }

   public float calculateValue01(float t) {
      return 1.0F - (float)Math.pow((double)(1.0F - MathHelper.clamp(t, 0.0F, 1.0F)), 3.0);
   }

   public void onDisable() {
      super.onDisable();
      this.list.clear();
   }

   public static class Inner01 {
      public Vec3d vec3d;
      public float floatValue;
      public boolean flag;
      public float floatValue2;
      public long timestamp;

      public Inner01(Vec3d pos, float yaw, boolean sneak, float phase, long time) {
         this.vec3d = pos;
         this.floatValue = yaw;
         this.flag = sneak;
         this.floatValue2 = phase;
         this.timestamp = time;
      }
   }
}
