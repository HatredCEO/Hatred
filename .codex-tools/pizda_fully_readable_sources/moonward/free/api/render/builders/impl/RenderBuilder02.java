package moonward.free.api.render.builders.impl;

import moonward.free.api.render.builders.states.RenderState01;
import moonward.free.api.render.builders.states.RenderState02;
import moonward.free.api.render.builders.states.RenderState03;
import moonward.free.api.render.renderers.impl.Renderer01;

public final class RenderBuilder02 extends moonward.free.api.render.builders.RenderBuilder02<Renderer01> {
   public RenderState03 renderState03;
   public RenderState02 renderState02;
   public RenderState01 renderState01;
   public float floatValue;
   public float floatValue2;
   public float floatValue3;

   public RenderBuilder02 setRenderState03(RenderState03 size) {
      this.renderState03 = size;
      return this;
   }

   public RenderBuilder02 setRenderState02(RenderState02 radius) {
      this.renderState02 = radius;
      return this;
   }

   public RenderBuilder02 setRenderState01(RenderState01 color) {
      this.renderState01 = color;
      return this;
   }

   public RenderBuilder02 setFloatValue(float thickness) {
      this.floatValue = thickness;
      return this;
   }

   public RenderBuilder02 setFloatValue2(float internalSmoothness, float externalSmoothness) {
      this.floatValue2 = internalSmoothness;
      this.floatValue3 = externalSmoothness;
      return this;
   }

   public Renderer01 getRenderState03() {
      return new Renderer01(this.renderState03, this.renderState02, this.renderState01, this.floatValue, this.floatValue2, this.floatValue3);
   }

   public void render01() {
      this.renderState03 = RenderState03.renderState03;
      this.renderState02 = RenderState02.renderState02;
      this.renderState01 = RenderState01.renderState01;
      this.floatValue = 0.0F;
      this.floatValue2 = 1.0F;
      this.floatValue3 = 1.0F;
   }
}
