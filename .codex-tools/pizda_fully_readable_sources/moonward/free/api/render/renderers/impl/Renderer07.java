package moonward.free.api.render.renderers.impl;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.blaze3d.systems.RenderSystem;
import moonward.free.api.render.builders.states.RenderState01;
import moonward.free.api.render.builders.states.RenderState02;
import moonward.free.api.render.builders.states.RenderState03;
import moonward.free.api.render.providers.RenderProvider02;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import org.joml.Matrix4f;

public record Renderer07(RenderState03 size, RenderState02 radius, RenderState01 color, float smoothness, float blurRadius) implements moonward.free.api.render.renderers.Renderer01 {
   public final RenderState03 renderState03;
   public final RenderState02 renderState02;
   public final RenderState01 renderState01;
   public final float floatValue;
   public final float floatValue2;
   public static final Supplier<SimpleFramebuffer> supplier = Suppliers.memoize(() -> new SimpleFramebuffer(1920, 1024, false));
   public static final Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
   public static final ShaderProgramKey shaderProgramKey;

   public Renderer07(RenderState03 size, RenderState02 radius, RenderState01 color, float smoothness, float blurRadius) {
      this.renderState03 = size;
      this.renderState02 = radius;
      this.renderState01 = color;
      this.floatValue = smoothness;
      this.floatValue2 = blurRadius;
   }

   public void render(Matrix4f matrix, float x, float y, float z) {
      SimpleFramebuffer var5 = (SimpleFramebuffer)supplier.get();
      if (var5.textureWidth != framebuffer.textureWidth || var5.textureHeight != framebuffer.textureHeight) {
         var5.resize(framebuffer.textureWidth, framebuffer.textureHeight);
      }

      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      var5.beginWrite(false);
      framebuffer.draw(var5.textureWidth, var5.textureHeight);
      framebuffer.beginWrite(false);
      RenderSystem.setShaderTexture(0, var5.getColorAttachment());
      float var6 = this.renderState03.width();
      float var7 = this.renderState03.height();
      ShaderProgram var8 = RenderSystem.setShader(shaderProgramKey);
      if (var8 != null) {
         var8.getUniform("Size").set(var6, var7);
         var8.getUniform("Radius").set(this.renderState02.radius1(), this.renderState02.radius2(), this.renderState02.radius3(), this.renderState02.radius4());
         var8.getUniform("Smoothness").set(this.floatValue);
         var8.getUniform("BlurRadius").set(this.floatValue2);
      }

      BufferBuilder var9 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      var9.vertex(matrix, x, y, z).texture(0.0F, 1.0F).color(this.renderState01.color1());
      var9.vertex(matrix, x, y + var7, z).texture(0.0F, 0.0F).color(this.renderState01.color2());
      var9.vertex(matrix, x + var6, y + var7, z).texture(1.0F, 0.0F).color(this.renderState01.color3());
      var9.vertex(matrix, x + var6, y, z).texture(1.0F, 1.0F).color(this.renderState01.color4());
      BufferRenderer.drawWithGlobalProgram(var9.end());
      RenderSystem.setShaderTexture(0, 0);
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
   }

   public RenderState03 size() {
      return this.renderState03;
   }

   public RenderState02 radius() {
      return this.renderState02;
   }

   public RenderState01 color() {
      return this.renderState01;
   }

   public float smoothness() {
      return this.floatValue;
   }

   public float blurRadius() {
      return this.floatValue2;
   }

   static {
      shaderProgramKey = new ShaderProgramKey(RenderProvider02.createIdentifier01("blur"), VertexFormats.POSITION_TEXTURE_COLOR, Defines.EMPTY);
   }
}
