package moonward.free.api.render.builders.impl;

import moonward.free.api.render.builders.states.RenderState01;
import moonward.free.api.render.builders.states.RenderState02;
import moonward.free.api.render.builders.states.RenderState03;
import moonward.free.api.render.renderers.impl.Renderer04;

public final class RenderBuilder04 extends moonward.free.api.render.builders.RenderBuilder02<Renderer04> {
   public RenderState03 renderState03;
   public RenderState02 renderState02;
   public RenderState01 renderState01;
   public float floatValue;

   public RenderBuilder04 setRenderState03(RenderState03 size) {
      this.renderState03 = size;
      return this;
   }

   public RenderBuilder04 setRenderState02(RenderState02 radius) {
      this.renderState02 = radius;
      return this;
   }

   public RenderBuilder04 setRenderState01(RenderState01 color) {
      this.renderState01 = color;
      return this;
   }

   public RenderBuilder04 setFloatValue(float smoothness) {
      this.floatValue = smoothness;
      return this;
   }

   public Renderer04 getRenderState03() {
      return new Renderer04(this.renderState03, this.renderState02, this.renderState01, this.floatValue);
   }

   public void render01() {
      this.renderState03 = RenderState03.renderState03;
      this.renderState02 = RenderState02.renderState02;
      this.renderState01 = RenderState01.renderState01;
      this.floatValue = 1.0F;
   }
}
