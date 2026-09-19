package moonward.free.api.render.builders.impl;

import java.awt.Color;
import moonward.free.api.render.msdf.Msdf02;
import moonward.free.api.render.renderers.impl.Renderer05;

public final class RenderBuilder05 extends moonward.free.api.render.builders.RenderBuilder02<Renderer05> {
   public Msdf02 msdf02;
   public String text;
   public float floatValue;
   public float floatValue2;
   public int index;
   public float floatValue3;
   public float floatValue4;
   public int index2;
   public float floatValue5;
   public boolean flag;
   public float floatValue6;
   public float floatValue7;
   public float floatValue8;

   public RenderBuilder05 setMsdf02(Msdf02 font) {
      this.msdf02 = font;
      return this;
   }

   public RenderBuilder05 setText(String text) {
      this.text = text;
      return this;
   }

   public RenderBuilder05 setFloatValue(float size) {
      this.floatValue = size;
      return this;
   }

   public RenderBuilder05 setFloatValue2(float thickness) {
      this.floatValue2 = thickness;
      return this;
   }

   public RenderBuilder05 createRenderBuilder0501(Color color) {
      return this.setIndex(color.getRGB());
   }

   public RenderBuilder05 setIndex(int color) {
      this.index = color;
      return this;
   }

   public RenderBuilder05 setFloatValue3(float smoothness) {
      this.floatValue3 = smoothness;
      return this;
   }

   public RenderBuilder05 setFloatValue4(float spacing) {
      this.floatValue4 = spacing;
      return this;
   }

   public RenderBuilder05 createRenderBuilder0502(Color color, float thickness) {
      return this.setIndex2(color.getRGB(), thickness);
   }

   public RenderBuilder05 setIndex2(int color, float thickness) {
      this.index2 = color;
      this.floatValue5 = thickness;
      return this;
   }

   public RenderBuilder05 setFlag(float fadeoutStart, float fadeoutEnd, float maxWidth) {
      this.flag = true;
      this.floatValue6 = fadeoutStart;
      this.floatValue7 = fadeoutEnd;
      this.floatValue8 = maxWidth;
      return this;
   }

   public Renderer05 getMsdf02() {
      return new Renderer05(this.msdf02, this.text, this.floatValue, this.floatValue2, this.index, this.floatValue3, this.floatValue4, this.index2, this.floatValue5, this.flag, this.floatValue6, this.floatValue7, this.floatValue8);
   }

   public void render01() {
      this.msdf02 = null;
      this.text = "";
      this.floatValue = 0.0F;
      this.floatValue2 = 0.05F;
      this.index = -1;
      this.floatValue3 = 0.5F;
      this.floatValue4 = 0.0F;
      this.index2 = 0;
      this.floatValue5 = 0.0F;
      this.flag = false;
      this.floatValue6 = 0.7F;
      this.floatValue7 = 1.0F;
      this.floatValue8 = 0.0F;
   }
}
