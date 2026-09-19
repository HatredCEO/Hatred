package moonward.free.api.render.builders.impl;

import moonward.free.api.render.builders.states.RenderState01;
import moonward.free.api.render.builders.states.RenderState02;
import moonward.free.api.render.builders.states.RenderState03;
import moonward.free.api.render.renderers.impl.Renderer07;

public final class RenderBuilder01 extends moonward.free.api.render.builders.RenderBuilder02<Renderer07> {
   public RenderState03 renderState03;
   public RenderState02 renderState02;
   public RenderState01 renderState01;
   public float floatValue;
   public float floatValue2;

   public RenderBuilder01 setRenderState03(RenderState03 size) {
      this.renderState03 = size;
      return this;
   }

   public RenderBuilder01 setRenderState02(RenderState02 radius) {
      this.renderState02 = radius;
      return this;
   }

   public RenderBuilder01 setRenderState01(RenderState01 color) {
      this.renderState01 = color;
      return this;
   }

   public RenderBuilder01 setFloatValue(float smoothness) {
      this.floatValue = smoothness;
      return this;
   }

   public RenderBuilder01 setFloatValue2(float blurRadius) {
      this.floatValue2 = blurRadius;
      return this;
   }

   public Renderer07 getRenderState03() {
      return new Renderer07(this.renderState03, this.renderState02, this.renderState01, this.floatValue, this.floatValue2);
   }

   public void render01() {
      this.renderState03 = RenderState03.renderState03;
      this.renderState02 = RenderState02.renderState02;
      this.renderState01 = RenderState01.renderState012;
      this.floatValue = 1.0F;
      this.floatValue2 = 0.0F;
   }
}
