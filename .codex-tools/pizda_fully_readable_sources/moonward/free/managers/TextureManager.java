package moonward.free.managers;

import com.mojang.blaze3d.systems.RenderSystem;
import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.modules.api.Module;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.RenderUtil04;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.waypoint.Waypoint;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class TextureManager implements MinecraftAccess {
   public Waypoint waypoint = null;
   public Waypoint waypoint2 = null;

   public TextureManager() {
      Moonward.instance.eventHandler.subscribe(this);
   }

   public void setWaypoint(Waypoint waypoint) {
      this.waypoint = waypoint;
   }

   public void getWaypoint(Waypoint waypoint) {
      if (this.waypoint != null && this.waypoint.equals(waypoint)) {
         this.waypoint = null;
      }

   }

   public void setWaypoint() {
      this.waypoint = null;
   }

   public boolean isWaypoint() {
      return this.waypoint == null;
   }

   public void setWaypoint2(Waypoint waypoint) {
      this.waypoint2 = waypoint;
   }

   public void getWaypoint2(Waypoint waypoint) {
      if (this.waypoint2 != null && this.waypoint.equals(waypoint)) {
         this.waypoint2 = null;
      }

   }

   public void setWaypoint2() {
      this.waypoint2 = null;
   }

   public boolean isWaypoint2() {
      return this.waypoint2 == null;
   }

   @EventHandler
   public void getWaypoint(HudRenderEvent e) {
      if (!Module.isInputBlocked()) {
         if (this.waypoint != null) {
            float var2 = (float)client.getWindow().getScaledWidth() / 2.0F;
            float var3 = (float)client.getWindow().getScaledHeight() / 4.0F;
            float var4 = 16.0F;
            e.getDrawContext().getMatrices().push();
            double var5 = this.waypoint.getDoubleValue() - client.player.getX();
            double var7 = this.waypoint.getDoubleValue2() - client.player.getZ();
            int var9 = (int)MathUtil02.calculateValue03(MathHelper.sqrt((float)(var5 * var5 + var7 * var7)));
            float var10 = (float)(-(Math.atan2(var5, var7) * 57.29577951308232)) - client.gameRenderer.getCamera().getYaw();
            RenderUtil02.render33(Font01.fontRenderer.getFont(7.0F), var9 + "m", var2 - Font01.fontRenderer.getWidth(var9 + "m", 7.0F) / 2.0F, var3 + 7.0F, -1);
            e.getDrawContext().getMatrices().translate(var2, var3, 0.0F);
            e.getDrawContext().getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var10));
            e.getDrawContext().getMatrices().translate(-var2, -var3, 0.0F);
            this.perform01(e.getDrawContext().getMatrices(), var2 - var4 / 2.0F, var3 - var4 / 2.0F, var4, var4, RenderUtil01.calculateValue15());
            e.getDrawContext().getMatrices().pop();
         }

         if (this.waypoint2 != null) {
            float var11 = (float)client.getWindow().getScaledWidth() / 2.0F;
            float var12 = (float)client.getWindow().getScaledHeight() / 3.35F;
            float var13 = 16.0F;
            e.getDrawContext().getMatrices().push();
            double var14 = this.waypoint2.getDoubleValue() - client.player.getX();
            double var15 = this.waypoint2.getDoubleValue2() - client.player.getZ();
            int var16 = (int)MathUtil02.calculateValue03(MathHelper.sqrt((float)(var14 * var14 + var15 * var15)));
            float var17 = (float)(-(Math.atan2(var14, var15) * 57.29577951308232)) - client.gameRenderer.getCamera().getYaw();
            RenderUtil02.render33(Font01.fontRenderer.getFont(7.0F), this.waypoint2.getText(), var11 - Font01.fontRenderer.getWidth(this.waypoint2.getText(), 7.0F) / 2.0F, var12 + 7.0F, -1);
            RenderUtil02.render33(Font01.fontRenderer.getFont(7.0F), var16 + "m", var11 - Font01.fontRenderer.getWidth(var16 + "m", 7.0F) / 2.0F, var12 + 14.0F, -1);
            e.getDrawContext().getMatrices().translate(var11, var12, 0.0F);
            e.getDrawContext().getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(var17));
            e.getDrawContext().getMatrices().translate(-var11, -var12, 0.0F);
            this.perform01(e.getDrawContext().getMatrices(), var11 - var13 / 2.0F, var12 - var13 / 2.0F, var13, var13, RenderUtil01.calculateValue06(255, 0, 0, 255.0));
            e.getDrawContext().getMatrices().pop();
         }

      }
   }

   public void perform01(MatrixStack matrices, float x, float y, float width, float height, int color) {
      Matrix4f var7 = matrices.peek().getPositionMatrix();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      RenderSystem.setShaderTexture(0, Moonward.id("hud/arrow.png"));
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      BufferBuilder var8 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      var8.vertex(var7, x, y + height, 0.0F).texture(0.0F, 1.0F).color(color);
      var8.vertex(var7, x + width, y + height, 0.0F).texture(1.0F, 1.0F).color(color);
      var8.vertex(var7, x + width, y, 0.0F).texture(1.0F, 0.0F).color(color);
      var8.vertex(var7, x, y, 0.0F).texture(0.0F, 0.0F).color(color);
      BufferRenderer.drawWithGlobalProgram(var8.end());
      float var9 = 1.6F;
      float var10 = width * var9;
      float var11 = height * var9;
      float var12 = x - (var10 - width) / 2.0F;
      float var13 = y - (var11 - height) / 2.0F;
      int var14 = RenderUtil01.calculateValue08(color, 120);
      RenderUtil04.render01(Moonward.id("hud/glow.png"));
      BufferBuilder var15 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      var15.vertex(var7, var12, var13 + var11, 0.0F).texture(0.0F, 1.0F).color(var14);
      var15.vertex(var7, var12 + var10, var13 + var11, 0.0F).texture(1.0F, 1.0F).color(var14);
      var15.vertex(var7, var12 + var10, var13, 0.0F).texture(1.0F, 0.0F).color(var14);
      var15.vertex(var7, var12, var13, 0.0F).texture(0.0F, 0.0F).color(var14);
      BufferRenderer.drawWithGlobalProgram(var15.end());
      RenderUtil04.render02();
   }

   @Generated
   public Waypoint getWaypoint() {
      return this.waypoint;
   }

   @Generated
   public Waypoint getWaypoint2() {
      return this.waypoint2;
   }
}
