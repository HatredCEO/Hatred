package moonward.free.api.render.renderers.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import moonward.free.api.render.msdf.Msdf02;
import moonward.free.api.render.providers.RenderProvider01;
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

public record Renderer05(Msdf02 font, String text, float size, float thickness, int color, float smoothness, float spacing, int outlineColor, float outlineThickness, boolean enableFadeout, float fadeoutStart, float fadeoutEnd, float maxWidth) implements moonward.free.api.render.renderers.Renderer01 {
   public final Msdf02 msdf02;
   public final String text;
   public final float floatValue;
   public final float floatValue2;
   public final int index;
   public final float floatValue3;
   public final float floatValue4;
   public final int index2;
   public final float floatValue5;
   public final boolean flag;
   public final float floatValue6;
   public final float floatValue7;
   public final float floatValue8;
   public static final ShaderProgramKey shaderProgramKey;

   public Renderer05(Msdf02 font, String text, float size, float thickness, int color, float smoothness, float spacing, int outlineColor, float outlineThickness, boolean enableFadeout, float fadeoutStart, float fadeoutEnd, float maxWidth) {
      this.msdf02 = font;
      this.text = text;
      this.floatValue = size;
      this.floatValue2 = thickness;
      this.index = color;
      this.floatValue3 = smoothness;
      this.floatValue4 = spacing;
      this.index2 = outlineColor;
      this.floatValue5 = outlineThickness;
      this.flag = enableFadeout;
      this.floatValue6 = fadeoutStart;
      this.floatValue7 = fadeoutEnd;
      this.floatValue8 = maxWidth;
   }

   public void render(Matrix4f matrix, float x, float y, float z) {
      try {
         if (this.text.isEmpty()) {
            return;
         }

         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.setShaderTexture(0, this.msdf02.getAbstractTexture());
         boolean var5 = this.floatValue5 > 0.0F;
         ShaderProgram var6 = RenderSystem.setShader(shaderProgramKey);
         var6.getUniform("Range").set(this.msdf02.getInner01().getFloatValue());
         var6.getUniform("Thickness").set(this.floatValue2);
         var6.getUniform("Smoothness").set(this.floatValue3);
         var6.getUniform("Outline").set(var5 ? 1 : 0);
         var6.getUniform("EnableFadeout").set(this.flag ? 1 : 0);
         var6.getUniform("FadeoutStart").set(this.floatValue6);
         var6.getUniform("FadeoutEnd").set(this.floatValue7);
         var6.getUniform("MaxWidth").set(this.floatValue8);
         var6.getUniform("TextPosX").set(x);
         if (var5) {
            var6.getUniform("OutlineThickness").set(this.floatValue5);
            float[] var7 = RenderProvider01.getValues04(this.index2);
            var6.getUniform("OutlineColor").set(var7[0], var7[1], var7[2], var7[3]);
         }

         BufferBuilder var9 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
         this.msdf02.getMap(matrix, var9, this.text, this.floatValue, (this.floatValue2 + this.floatValue5 * 0.5F) * 0.5F * this.floatValue, this.floatValue4, x, y + this.msdf02.getInner02().getFloatValue4() * this.floatValue, z, this.index);
         BufferRenderer.drawWithGlobalProgram(var9.end());
         RenderSystem.setShaderTexture(0, 0);
         RenderSystem.enableDepthTest();
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      } catch (IllegalStateException var8) {
      }

   }

   public Msdf02 font() {
      return this.msdf02;
   }

   public float size() {
      return this.floatValue;
   }

   public float thickness() {
      return this.floatValue2;
   }

   public int color() {
      return this.index;
   }

   public float smoothness() {
      return this.floatValue3;
   }

   public float spacing() {
      return this.floatValue4;
   }

   public int outlineColor() {
      return this.index2;
   }

   public float outlineThickness() {
      return this.floatValue5;
   }

   public boolean enableFadeout() {
      return this.flag;
   }

   public float fadeoutStart() {
      return this.floatValue6;
   }

   public float fadeoutEnd() {
      return this.floatValue7;
   }

   public float maxWidth() {
      return this.floatValue8;
   }

   static {
      shaderProgramKey = new ShaderProgramKey(RenderProvider02.createIdentifier01("msdf_font"), VertexFormats.POSITION_TEXTURE_COLOR, Defines.EMPTY);
   }
}
