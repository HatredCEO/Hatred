package moonward.free.api.render.renderers.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import moonward.free.api.render.builders.states.RenderState01;
import moonward.free.api.render.builders.states.RenderState02;
import moonward.free.api.render.builders.states.RenderState03;
import moonward.free.api.render.providers.RenderProvider02;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import org.joml.Matrix4f;

public record Renderer06(RenderState03 size, RenderState02 radius, RenderState01 color, float smoothness, float u, float v, float texWidth, float texHeight, int textureId) implements moonward.free.api.render.renderers.Renderer01 {
   public final RenderState03 renderState03;
   public final RenderState02 renderState02;
   public final RenderState01 renderState01;
   public final float floatValue;
   public final float floatValue2;
   public final float floatValue3;
   public final float floatValue4;
   public final float floatValue5;
   public final int index;
   public static final ShaderProgramKey shaderProgramKey;

   public Renderer06(RenderState03 size, RenderState02 radius, RenderState01 color, float smoothness, float u, float v, float texWidth, float texHeight, int textureId) {
      this.renderState03 = size;
      this.renderState02 = radius;
      this.renderState01 = color;
      this.floatValue = smoothness;
      this.floatValue2 = u;
      this.floatValue3 = v;
      this.floatValue4 = texWidth;
      this.floatValue5 = texHeight;
      this.index = textureId;
   }

   public void render(Matrix4f matrix, float x, float y, float z) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.setShaderTexture(0, this.index);
      float var5 = this.renderState03.width();
      float var6 = this.renderState03.height();
      ShaderProgram var7 = RenderSystem.setShader(shaderProgramKey);
      var7.getUniform("Size").set(var5, var6);
      var7.getUniform("Radius").set(this.renderState02.radius1(), this.renderState02.radius2(), this.renderState02.radius3(), this.renderState02.radius4());
      var7.getUniform("Smoothness").set(this.floatValue);
      BufferBuilder var8 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
      var8.vertex(matrix, x, y, z).texture(this.floatValue2, this.floatValue3).color(this.renderState01.color1());
      var8.vertex(matrix, x, y + var6, z).texture(this.floatValue2, this.floatValue3 + this.floatValue5).color(this.renderState01.color2());
      var8.vertex(matrix, x + var5, y + var6, z).texture(this.floatValue2 + this.floatValue4, this.floatValue3 + this.floatValue5).color(this.renderState01.color3());
      var8.vertex(matrix, x + var5, y, z).texture(this.floatValue2 + this.floatValue4, this.floatValue3).color(this.renderState01.color4());
      BufferRenderer.drawWithGlobalProgram(var8.end());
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

   public float u() {
      return this.floatValue2;
   }

   public float v() {
      return this.floatValue3;
   }

   public float texWidth() {
      return this.floatValue4;
   }

   public float texHeight() {
      return this.floatValue5;
   }

   public int textureId() {
      return this.index;
   }

   static {
      shaderProgramKey = new ShaderProgramKey(RenderProvider02.createIdentifier01("texture"), VertexFormats.POSITION_TEXTURE_COLOR, Defines.EMPTY);
   }
}
