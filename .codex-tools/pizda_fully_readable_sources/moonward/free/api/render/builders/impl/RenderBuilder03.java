package moonward.free.api.render.builders.impl;

import java.awt.Color;
import moonward.free.api.render.msdf.Msdf02;
import moonward.free.api.render.renderers.impl.Renderer03;
import net.minecraft.text.Text;

public final class RenderBuilder03 extends moonward.free.api.render.builders.RenderBuilder02<Renderer03> {
   public Msdf02 msdf02;
   public Text text;
   public float floatValue;
   public float floatValue2;
   public int index;
   public float floatValue3;
   public float floatValue4;
   public int index2;
   public float floatValue5;
   public int index3;

   public RenderBuilder03 setMsdf02(Msdf02 font) {
      this.msdf02 = font;
      return this;
   }

   public RenderBuilder03 setText(Text text) {
      this.text = text;
      return this;
   }

   public RenderBuilder03 setFloatValue(float size) {
      this.floatValue = size;
      return this;
   }

   public RenderBuilder03 setFloatValue2(float thickness) {
      this.floatValue2 = thickness;
      return this;
   }

   public RenderBuilder03 setFloatValue3(float smoothness) {
      this.floatValue3 = smoothness;
      return this;
   }

   public RenderBuilder03 setFloatValue4(float spacing) {
      this.floatValue4 = spacing;
      return this;
   }

   public RenderBuilder03 createRenderBuilder0301(Color color, float thickness) {
      return this.setIndex2(color.getRGB(), thickness);
   }

   public RenderBuilder03 setIndex2(int color, float thickness) {
      this.index2 = color;
      this.floatValue5 = thickness;
      return this;
   }

   public RenderBuilder03 setIndex3(int alpha) {
      this.index3 = alpha;
      return this;
   }

   public Renderer03 getMsdf02() {
      return new Renderer03(this.msdf02, this.text, this.floatValue, this.floatValue2, this.index, this.floatValue3, this.floatValue4, this.index2, this.floatValue5, this.index3);
   }

   public void render01() {
      this.msdf02 = null;
      this.text = null;
      this.floatValue = 0.0F;
      this.floatValue2 = 0.05F;
      this.index = -1;
      this.floatValue3 = 0.5F;
      this.floatValue4 = 0.0F;
      this.index2 = 0;
      this.floatValue5 = 0.0F;
   }
}
