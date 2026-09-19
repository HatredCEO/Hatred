package moonward.free.api.render.renderers.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import moonward.free.api.render.msdf.Msdf02;
import moonward.free.api.render.providers.RenderProvider01;
import moonward.free.api.render.providers.RenderProvider02;
import moonward.free.utils.render.RenderUtil01;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.text.KeybindTextContent;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import org.joml.Matrix4f;

public record Renderer03(Msdf02 font, Text text, float size, float thickness, int color, float smoothness, float spacing, int outlineColor, float outlineThickness, int alpha) implements moonward.free.api.render.renderers.Renderer01 {
   public final Msdf02 msdf02;
   public final Text text;
   public final float floatValue;
   public final float floatValue2;
   public final int index;
   public final float floatValue3;
   public final float floatValue4;
   public final int index2;
   public final float floatValue5;
   public final int index3;
   public static final ShaderProgramKey shaderProgramKey;

   public Renderer03(Msdf02 font, Text text, float size, float thickness, int color, float smoothness, float spacing, int outlineColor, float outlineThickness, int alpha) {
      this.msdf02 = font;
      this.text = text;
      this.floatValue = size;
      this.floatValue2 = thickness;
      this.index = color;
      this.floatValue3 = smoothness;
      this.floatValue4 = spacing;
      this.index2 = outlineColor;
      this.floatValue5 = outlineThickness;
      this.index3 = alpha;
   }

   public List<Msdf02.Inner02> parseTextToColoredGlyphs(Text text) {
      ArrayList var2 = new ArrayList();
      this.getIndex3(text, -1, var2);
      return var2;
   }

   public void getIndex3(Text text, int currentColor, List<Msdf02.Inner02> result) {
      Style var4 = text.getStyle();
      int var5 = var4.getColor() != null ? RenderUtil01.calculateValue08(var4.getColor().getRgb(), this.index3) | RenderUtil01.calculateValue08(-16777216, this.index3) : RenderUtil01.calculateValue08(currentColor, this.index3);
      String var6 = createString01(text);
      int var7 = var6.length();
      int var8 = 0;

      while(var8 < var7) {
         char var9 = var6.charAt(var8);
         if (var9 == 167 && var8 + 1 < var7) {
            char var10 = Character.toLowerCase(var6.charAt(var8 + 1));
            Formatting var11 = Formatting.byCode(var10);
            if (var11 != null && var11.isColor()) {
               var5 = RenderUtil01.calculateValue08(var11.getColorValue(), this.index3) | RenderUtil01.calculateValue08(-16777216, this.index3);
            } else if (var11 == Formatting.RESET) {
               var5 = RenderUtil01.calculateValue08(currentColor, this.index3);
            }

            var8 += 2;
         } else {
            result.add(new Msdf02.Inner02(var9, var5));
            ++var8;
         }
      }

      for(Text var13 : text.getSiblings()) {
         this.getIndex3(var13, var5, result);
      }

   }

   public static String createString01(Text text) {
      TextContent var1 = text.getContent();
      if (var1 instanceof PlainTextContent.Literal var2) {
         return var2.string();
      } else if (var1 instanceof TranslatableTextContent var3) {
         return var3.getKey();
      } else if (var1 instanceof KeybindTextContent var4) {
         return var4.getKey();
      } else {
         return "";
      }
   }

   public void render(Matrix4f matrix, float x, float y, float z) {
      List var5 = this.parseTextToColoredGlyphs(this.text);
      if (!var5.isEmpty()) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.setShaderTexture(0, this.msdf02.getAbstractTexture());
         boolean var6 = this.floatValue5 > 0.0F;
         ShaderProgram var7 = RenderSystem.setShader(shaderProgramKey);
         var7.getUniform("Range").set(this.msdf02.getInner01().getFloatValue());
         var7.getUniform("Thickness").set(this.floatValue2);
         var7.getUniform("Smoothness").set(this.floatValue3);
         var7.getUniform("Outline").set(var6 ? 1 : 0);
         if (var6) {
            var7.getUniform("OutlineThickness").set(this.floatValue5);
            float[] var8 = RenderProvider01.getValues04(this.index2);
            var7.getUniform("OutlineColor").set(var8[0], var8[1], var8[2], var8[3]);
         }

         BufferBuilder var9 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
         this.msdf02.getMap(matrix, var9, this.parseTextToColoredGlyphs(this.text), this.floatValue, (this.floatValue2 + this.floatValue5 * 0.5F) * 0.5F * this.floatValue, this.floatValue4, x, y + this.msdf02.getInner02().getFloatValue4() * this.floatValue, z);
         BufferRenderer.drawWithGlobalProgram(var9.end());
         RenderSystem.setShaderTexture(0, 0);
         RenderSystem.enableDepthTest();
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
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

   public int alpha() {
      return this.index3;
   }

   static {
      shaderProgramKey = new ShaderProgramKey(RenderProvider02.createIdentifier01("msdf_font"), VertexFormats.POSITION_TEXTURE_COLOR, Defines.EMPTY);
   }
}
