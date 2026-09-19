package moonward.free.utils.render;

import java.awt.image.BufferedImage;
import lombok.Generated;
import moonward.free.api.render.builders.RenderBuilder01;
import moonward.free.api.render.builders.states.RenderState01;
import moonward.free.api.render.builders.states.RenderState02;
import moonward.free.api.render.builders.states.RenderState03;
import moonward.free.api.render.renderers.Renderer01;
import moonward.free.api.render.renderers.impl.Renderer02;
import moonward.free.api.render.renderers.impl.Renderer03;
import moonward.free.api.render.renderers.impl.Renderer04;
import moonward.free.api.render.renderers.impl.Renderer05;
import moonward.free.api.render.renderers.impl.Renderer06;
import moonward.free.api.render.renderers.impl.Renderer07;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.render.fonts.FontLoader;
import moonward.free.utils.render.fonts.FontRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class RenderUtil02 implements MinecraftAccess {
   public static Matrix4f matrix4f;

   public static void setMatrix4f(Matrix4f matrix) {
      matrix4f = matrix;
   }

   public static void setMatrix4f() {
      matrix4f = null;
   }

   public static void getMatrix4f(Renderer01 renderer, float x, float y) {
      if (matrix4f != null) {
         renderer.render03(matrix4f, x, y);
      } else {
         renderer.getMatrix4f(x, y);
      }

   }

   public static void render01(float x, float y, float width, float height, float radius, int color) {
      Renderer04 var6 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setRenderState01(new RenderState01(color)).createObject01();
      getMatrix4f(var6, x, y);
   }

   public static void render02(float x, float y, float width, float height, int color) {
      Renderer04 var5 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(0.0F)).setRenderState01(new RenderState01(color)).createObject01();
      getMatrix4f(var5, x, y);
   }

   public static void render03(float x, float y, float width, float height, float radius, float glowWidth, int color) {
      Renderer02 var7 = new Renderer02(new RenderState03(width, height), new RenderState02(radius), new RenderState01(color), 2.0F, glowWidth);
      getMatrix4f(var7, x, y);
   }

   public static void render04(float x, float y, float width, float height, float radius, float glowWidth, int color1, int color2, int color3, int color4) {
      Renderer02 var10 = new Renderer02(new RenderState03(width, height), new RenderState02(radius), new RenderState01(color1, color2, color3, color4), 2.0F, glowWidth);
      getMatrix4f(var10, x, y);
   }

   public static void render05(float x, float y, float width, float height, float radius, float glowWidth, float smoothness, int color1, int color2, int color3, int color4) {
      Renderer02 var11 = new Renderer02(new RenderState03(width, height), new RenderState02(radius), new RenderState01(color1, color2, color3, color4), smoothness, glowWidth);
      getMatrix4f(var11, x, y);
   }

   public static void render06(float x, float y, float radius, int color) {
      render01(x - radius / 2.0F, y - radius / 2.0F, radius, radius, radius / 2.0F - 0.5F, color);
   }

   public static void render07(float x, float y, float width, float height, float radius, float blurRadius, int color) {
      Renderer07 var7 = (Renderer07)RenderBuilder01.getRenderBuilder01().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setFloatValue2(blurRadius).setRenderState01(new RenderState01(color)).createObject01();
      getMatrix4f(var7, x, y);
   }

   public static void render08(float x, float y, float width, float height, float radius, float internalSmoothness, float externalSmoothness, int color) {
      moonward.free.api.render.renderers.impl.Renderer01 var8 = (moonward.free.api.render.renderers.impl.Renderer01)RenderBuilder01.getRenderBuilder02().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setFloatValue2(internalSmoothness, externalSmoothness).setRenderState01(new RenderState01(color)).createObject01();
      getMatrix4f(var8, x, y);
   }

   public static void render09(float x, float y, float width, float height, float radius, int color, int blurAlpha) {
      render07(x, y, width, height, radius, 10.0F, RenderUtil01.calculateValue06(255, 255, 255, (double)blurAlpha));
      render01(x, y, width, height, radius, color);
   }

   public static void render10(float x, float y, float width, float height, float radius, float smoothness, int color) {
      Renderer04 var7 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setRenderState01(new RenderState01(color)).setFloatValue(smoothness).createObject01();
      getMatrix4f(var7, x, y);
   }

   public static void render11(float x, float y, float width, float height, float radius, float smoothness, int color, int color2, int color3, int color4) {
      Renderer04 var10 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setRenderState01(new RenderState01(color, color2, color3, color4)).setFloatValue(smoothness).createObject01();
      getMatrix4f(var10, x, y);
   }

   public static void render12(float x, float y, float width, float height, float radius, int color, int color2) {
      Renderer04 var7 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setRenderState01(new RenderState01(color, color, color2, color2)).createObject01();
      getMatrix4f(var7, x, y);
   }

   public static void render13(float x, float y, float width, float height, float radius, float blurRadius, int color, int color2) {
      Renderer07 var8 = (Renderer07)RenderBuilder01.getRenderBuilder01().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setFloatValue2(blurRadius).setRenderState01(new RenderState01(color, color, color2, color2)).createObject01();
      getMatrix4f(var8, x, y);
   }

   public static void render14(float x, float y, float width, float height, float radius, float internalSmoothness, float externalSmoothness, int color, int color2) {
      moonward.free.api.render.renderers.impl.Renderer01 var9 = (moonward.free.api.render.renderers.impl.Renderer01)RenderBuilder01.getRenderBuilder02().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setFloatValue2(internalSmoothness, externalSmoothness).setRenderState01(new RenderState01(color, color, color2, color2)).createObject01();
      getMatrix4f(var9, x, y);
   }

   public static void render15(float x, float y, float width, float height, float radius, int color, int color2, int blurAlpha) {
      render07(x, y, width, height, radius, 10.0F, RenderUtil01.calculateValue06(255, 255, 255, (double)blurAlpha));
      render12(x, y, width, height, radius, color, color2);
   }

   public static void render16(float x, float y, float width, float height, float radius, int color, int color2, int color3, int color4) {
      Renderer04 var9 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setRenderState01(new RenderState01(color, color2, color3, color4)).createObject01();
      getMatrix4f(var9, x, y);
   }

   public static void render17(float x, float y, float width, float height, float radius, float blurRadius, int color, int color2, int color3, int color4) {
      Renderer07 var10 = (Renderer07)RenderBuilder01.getRenderBuilder01().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setFloatValue2(blurRadius).setRenderState01(new RenderState01(color, color2, color3, color4)).createObject01();
      getMatrix4f(var10, x, y);
   }

   public static void render18(float x, float y, float width, float height, float radius, float internalSmoothness, float externalSmoothness, int color, int color2, int color3, int color4) {
      moonward.free.api.render.renderers.impl.Renderer01 var11 = (moonward.free.api.render.renderers.impl.Renderer01)RenderBuilder01.getRenderBuilder02().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).setFloatValue2(internalSmoothness, externalSmoothness).setRenderState01(new RenderState01(color, color2, color3, color4)).createObject01();
      getMatrix4f(var11, x, y);
   }

   public static void render19(float x, float y, float width, float height, float radius, int color, int color2, int color3, int color4, int blurAlpha) {
      render07(x, y, width, height, radius, 10.0F, RenderUtil01.calculateValue06(255, 255, 255, (double)blurAlpha));
      render16(x, y, width, height, radius, color, color2, color3, color4);
   }

   public static void render20(float x, float y, float width, float height, Vector4f radius, int color) {
      Renderer04 var6 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius.x, radius.y, radius.z, radius.w)).setRenderState01(new RenderState01(color)).createObject01();
      getMatrix4f(var6, x, y);
   }

   public static void render21(float x, float y, float width, float height, Vector4f radius, float blurRadius, int color) {
      Renderer07 var7 = (Renderer07)RenderBuilder01.getRenderBuilder01().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius.x, radius.y, radius.z, radius.w)).setFloatValue2(blurRadius).setRenderState01(new RenderState01(color)).createObject01();
      getMatrix4f(var7, x, y);
   }

   public static void render22(float x, float y, float width, float height, Vector4f radius, float internalSmoothness, float externalSmoothness, int color) {
      moonward.free.api.render.renderers.impl.Renderer01 var8 = (moonward.free.api.render.renderers.impl.Renderer01)RenderBuilder01.getRenderBuilder02().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius.x, radius.y, radius.z, radius.w)).setFloatValue2(internalSmoothness, externalSmoothness).setRenderState01(new RenderState01(color)).createObject01();
      getMatrix4f(var8, x, y);
   }

   public static void render23(float x, float y, float width, float height, Vector4f radius, int color, int blurAlpha) {
      render21(x, y, width, height, radius, 10.0F, RenderUtil01.calculateValue06(255, 255, 255, (double)blurAlpha));
      render20(x, y, width, height, radius, color);
   }

   public static void render24(float x, float y, float width, float height, Vector4f radius, int color, int color2) {
      Renderer04 var7 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius.x, radius.y, radius.z, radius.w)).setRenderState01(new RenderState01(color, color, color2, color2)).createObject01();
      getMatrix4f(var7, x, y);
   }

   public static void render25(float x, float y, float width, float height, Vector4f radius, float blurRadius, int color, int color2) {
      Renderer07 var8 = (Renderer07)RenderBuilder01.getRenderBuilder01().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius.x, radius.y, radius.z, radius.w)).setFloatValue2(blurRadius).setRenderState01(new RenderState01(color, color, color2, color2)).createObject01();
      getMatrix4f(var8, x, y);
   }

   public static void render26(float x, float y, float width, float height, Vector4f radius, float internalSmoothness, float externalSmoothness, int color, int color2) {
      moonward.free.api.render.renderers.impl.Renderer01 var9 = (moonward.free.api.render.renderers.impl.Renderer01)RenderBuilder01.getRenderBuilder02().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius.x, radius.y, radius.z, radius.w)).setFloatValue2(internalSmoothness, externalSmoothness).setRenderState01(new RenderState01(color, color, color2, color2)).createObject01();
      getMatrix4f(var9, x, y);
   }

   public static void render27(float x, float y, float width, float height, Vector4f radius, int color, int color2, int blurAlpha) {
      render21(x, y, width, height, radius, 10.0F, RenderUtil01.calculateValue06(255, 255, 255, (double)blurAlpha));
      render24(x, y, width, height, radius, color, color2);
   }

   public static void render28(float x, float y, float width, float height, Vector4f radius, int color, int color2, int color3, int color4) {
      Renderer04 var9 = (Renderer04)RenderBuilder01.getRenderBuilder04().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius.x, radius.y, radius.z, radius.w)).setRenderState01(new RenderState01(color, color2, color3, color4)).createObject01();
      getMatrix4f(var9, x, y);
   }

   public static void render29(float x, float y, float width, float height, Vector4f radius, float blurRadius, int color, int color2, int color3, int color4) {
      Renderer07 var10 = (Renderer07)RenderBuilder01.getRenderBuilder01().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius.x, radius.y, radius.z, radius.w)).setFloatValue2(blurRadius).setRenderState01(new RenderState01(color, color2, color3, color4)).createObject01();
      getMatrix4f(var10, x, y);
   }

   public static void render30(float x, float y, float width, float height, Vector4f radius, float internalSmoothness, float externalSmoothness, int color, int color2, int color3, int color4) {
      moonward.free.api.render.renderers.impl.Renderer01 var11 = (moonward.free.api.render.renderers.impl.Renderer01)RenderBuilder01.getRenderBuilder02().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius.x, radius.y, radius.z, radius.w)).setFloatValue2(internalSmoothness, externalSmoothness).setRenderState01(new RenderState01(color, color2, color3, color4)).createObject01();
      getMatrix4f(var11, x, y);
   }

   public static void render31(float x, float y, float width, float height, Vector4f radius, int color, int color2, int color3, int color4, int blurAlpha) {
      render21(x, y, width, height, radius, 10.0F, RenderUtil01.calculateValue06(255, 255, 255, (double)blurAlpha));
      render28(x, y, width, height, radius, color, color2, color3, color4);
   }

   public static void render32(FontLoader instance, Text text, float x, float y, int alpha) {
      Renderer03 var5 = (Renderer03)RenderBuilder01.getRenderBuilder03().setMsdf02(instance.font()).setFloatValue(instance.size()).setText(text).setFloatValue2(0.05F).setIndex3(alpha).createObject01();
      getMatrix4f(var5, x, y);
   }

   public static void render33(FontLoader instance, String text, float x, float y, int color) {
      Renderer05 var5 = (Renderer05)RenderBuilder01.getRenderBuilder05().setFloatValue(instance.size()).setMsdf02(instance.font()).setText(text).setFloatValue2(0.05F).setFloatValue3(0.5F).setIndex(color).createObject01();
      getMatrix4f(var5, x, y);
   }

   public static void render34(FontLoader instance, String text, float x, float y, int color) {
      render35(instance, text, x, y, color, 0.5F, 0.5F, 150);
   }

   public static void render35(FontLoader instance, String text, float x, float y, int color, float shadowOffsetX, float shadowOffsetY, int shadowAlpha) {
      int var8 = Math.max(0, Math.min(shadowAlpha, 255));
      int var9 = RenderUtil01.calculateValue05(color);
      int var10 = var9 * var8 / 255;
      int var11 = RenderUtil01.calculateValue06(0, 0, 0, (double)var10);
      render33(instance, text, x + shadowOffsetX, y + shadowOffsetY, var11);
      render33(instance, text, x, y, color);
   }

   public static void render36(FontRenderer font, float size, String text, float x, float y, int color) {
      render34(font.getFont(size), text, x, y, color);
   }

   public static void render37(FontLoader instance, String text, float x, float y, int color, float smoothness) {
      Renderer05 var6 = (Renderer05)RenderBuilder01.getRenderBuilder05().setFloatValue(instance.size()).setMsdf02(instance.font()).setText(text).setFloatValue2(0.05F).setFloatValue3(smoothness).setIndex(color).createObject01();
      getMatrix4f(var6, x, y);
   }

   public static void render38(FontLoader instance, String text, float x, float y, int color, float fadeoutStart, float fadeoutEnd) {
      float var7 = instance.font().getMap(text, instance.size());
      Renderer05 var8 = (Renderer05)RenderBuilder01.getRenderBuilder05().setFloatValue(instance.size()).setMsdf02(instance.font()).setText(text).setFloatValue2(0.05F).setFloatValue3(0.5F).setIndex(color).setFlag(fadeoutStart, fadeoutEnd, var7).createObject01();
      getMatrix4f(var8, x, y);
   }

   public static void render39(FontLoader instance, String text, float x, float y, int color, float fadeoutStart, float fadeoutEnd) {
      render40(instance, text, x, y, color, fadeoutStart, fadeoutEnd, 0.5F, 0.5F, 150);
   }

   public static void render40(FontLoader instance, String text, float x, float y, int color, float fadeoutStart, float fadeoutEnd, float shadowOffsetX, float shadowOffsetY, int shadowAlpha) {
      float var10 = instance.font().getMap(text, instance.size());
      render43(instance, text, x, y, color, fadeoutStart, fadeoutEnd, var10, shadowOffsetX, shadowOffsetY, shadowAlpha);
   }

   public static void render41(FontLoader instance, String text, float x, float y, int color, float fadeoutStart, float fadeoutEnd, float maxWidth) {
      Renderer05 var8 = (Renderer05)RenderBuilder01.getRenderBuilder05().setFloatValue(instance.size()).setMsdf02(instance.font()).setText(text).setFloatValue2(0.05F).setFloatValue3(0.5F).setIndex(color).setFlag(fadeoutStart, fadeoutEnd, maxWidth).createObject01();
      getMatrix4f(var8, x, y);
   }

   public static void render42(FontLoader instance, String text, float x, float y, int color, float fadeoutStart, float fadeoutEnd, float maxWidth) {
      render43(instance, text, x, y, color, fadeoutStart, fadeoutEnd, maxWidth, 0.5F, 0.5F, 150);
   }

   public static void render43(FontLoader instance, String text, float x, float y, int color, float fadeoutStart, float fadeoutEnd, float maxWidth, float shadowOffsetX, float shadowOffsetY, int shadowAlpha) {
      int var11 = Math.max(0, Math.min(shadowAlpha, 255));
      int var12 = RenderUtil01.calculateValue05(color);
      int var13 = var12 * var11 / 255;
      int var14 = RenderUtil01.calculateValue06(0, 0, 0, (double)var13);
      render41(instance, text, x + shadowOffsetX, y + shadowOffsetY, var14, fadeoutStart, fadeoutEnd, maxWidth);
      render41(instance, text, x, y, color, fadeoutStart, fadeoutEnd, maxWidth);
   }

   public static void render44(MatrixStack matrixStack, float x, float y, float width, float height, float radius, Identifier texture, int color) {
      render45(matrixStack, x, y, width, height, radius, client.getTextureManager().getTexture(texture), color);
   }

   public static void render45(MatrixStack matrixStack, float x, float y, float width, float height, float radius, AbstractTexture texture, int color) {
      Renderer06 var8 = (Renderer06)RenderBuilder01.getRenderBuilder06().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).createRenderBuilder0601(1.0F, 1.0F, 1.0F, 1.0F, texture).setRenderState01(new RenderState01(color)).createObject01();
      var8.render03(matrixStack.peek().getPositionMatrix(), x, y);
   }

   public static void render46(float x, float y, float width, float height, float radius, Identifier texture, int color) {
      render47(x, y, width, height, radius, client.getTextureManager().getTexture(texture), color);
   }

   public static void render47(float x, float y, float width, float height, float radius, AbstractTexture texture, int color) {
      Renderer06 var7 = (Renderer06)RenderBuilder01.getRenderBuilder06().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).createRenderBuilder0601(1.0F, 1.0F, 1.0F, 1.0F, texture).setRenderState01(new RenderState01(color)).createObject01();
      getMatrix4f(var7, x, y);
   }

   public static void render48(float x, float y, float width, float height, float radius, float u, float v, float textWidth, float texHeight, Identifier texture, int color) {
      Renderer06 var11 = (Renderer06)RenderBuilder01.getRenderBuilder06().setRenderState03(new RenderState03(width, height)).setRenderState02(new RenderState02(radius)).createRenderBuilder0601(u, v, textWidth, texHeight, client.getTextureManager().getTexture(texture)).setRenderState01(new RenderState01(color)).createObject01();
      getMatrix4f(var11, x, y);
   }

   public static void render49(DrawContext context, float x, float y, float width, float height) {
      context.enableScissor((int)x, (int)y, (int)(x + width), (int)(y + height));
   }

   public static void render50(DrawContext context) {
      context.disableScissor();
   }

   public static AbstractTexture createAbstractTexture01(BufferedImage image) {
      int var1 = image.getWidth();
      int var2 = image.getHeight();
      NativeImage var3 = new NativeImage(var1, var2, false);

      for(int var4 = 0; var4 < var2; ++var4) {
         for(int var5 = 0; var5 < var1; ++var5) {
            var3.setColorArgb(var5, var4, image.getRGB(var5, var4));
         }
      }

      return new NativeImageBackedTexture(var3);
   }

   public static void render51(int posX, int posY, int scale, float mouseX, float mouseY, LivingEntity ent) {
      render52((float)posX, (float)posY, (float)scale, mouseX, mouseY, ent, false);
   }

   public static void render52(float posX, float posY, float scale, float mouseX, float mouseY, LivingEntity ent, boolean showHeadPitch) {
      float var7 = (float)Math.atan((double)((posX - mouseX) / 40.0F));
      float var8 = (float)Math.atan((double)((posY - mouseY) / 40.0F));
      render53(posX, posY, scale, var7 * 20.0F, var8 * -20.0F, ent);
   }

   public static void render53(float x, float y, float scale, float yawAngle, float pitchAngle, LivingEntity entity) {
      MatrixStack var6 = new MatrixStack();
      var6.push();
      var6.translate((double)x, (double)y, 50.0);
      var6.scale(-scale, scale, scale);
      var6.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
      var6.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yawAngle));
      var6.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitchAngle));
      float var7 = entity.bodyYaw;
      float var8 = entity.prevBodyYaw;
      float var9 = entity.headYaw;
      float var10 = entity.prevHeadYaw;
      float var11 = entity.getYaw();
      float var12 = entity.prevYaw;
      float var13 = entity.getPitch();
      float var14 = entity.prevPitch;
      entity.bodyYaw = 0.0F;
      entity.prevBodyYaw = 0.0F;
      entity.headYaw = 0.0F;
      entity.prevHeadYaw = 0.0F;
      entity.setYaw(0.0F);
      entity.prevYaw = 0.0F;
      entity.setPitch(0.0F);
      entity.prevPitch = 0.0F;
      DiffuseLighting.disableGuiDepthLighting();
      VertexConsumerProvider.Immediate var15 = client.getBufferBuilders().getEntityVertexConsumers();
      float var16 = client.getRenderTickCounter().getTickDelta(true);
      client.getEntityRenderDispatcher().render(entity, 0.0, 0.0, 0.0, var16, var6, var15, 15728880);
      var15.draw();
      DiffuseLighting.enableGuiDepthLighting();
      entity.bodyYaw = var7;
      entity.prevBodyYaw = var8;
      entity.headYaw = var9;
      entity.prevHeadYaw = var10;
      entity.setYaw(var11);
      entity.prevYaw = var12;
      entity.setPitch(var13);
      entity.prevPitch = var14;
      var6.pop();
   }

   public static void render54(float x, float y, float x2, float y2, int color) {
      render01(x, y, x2 - x, y2 - y, 0.0F, color);
   }

   public static void render55(float x, float y, float width, float height, float blurRadius, int color1, int color2, int color3, int color4) {
      render17(x - blurRadius, y - blurRadius, width + blurRadius * 2.0F, height + blurRadius * 2.0F, 0.0F, blurRadius, color1, color2, color3, color4);
   }

   public static void render56(float x, float y, float width, float height, float radius, int color1, int color2, int color3, int color4) {
      render16(x, y, width, height, radius, color1, color2, color3, color4);
   }

   public static void render57(float x, float y, float width, float height, float radius, int color) {
      render01(x, y, width, height, radius, color);
   }

   @Generated
   public RenderUtil02() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
