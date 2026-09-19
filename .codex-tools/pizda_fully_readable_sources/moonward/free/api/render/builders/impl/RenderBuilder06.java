package moonward.free.api.render.builders.impl;

import moonward.free.api.render.builders.states.RenderState01;
import moonward.free.api.render.builders.states.RenderState02;
import moonward.free.api.render.builders.states.RenderState03;
import moonward.free.api.render.renderers.impl.Renderer06;
import net.minecraft.client.texture.AbstractTexture;

public final class RenderBuilder06 extends moonward.free.api.render.builders.RenderBuilder02<Renderer06> {
   public RenderState03 renderState03;
   public RenderState02 renderState02;
   public RenderState01 renderState01;
   public float floatValue;
   public float floatValue2;
   public float floatValue3;
   public float floatValue4;
   public float floatValue5;
   public int index;

   public RenderBuilder06 setRenderState03(RenderState03 size) {
      this.renderState03 = size;
      return this;
   }

   public RenderBuilder06 setRenderState02(RenderState02 radius) {
      this.renderState02 = radius;
      return this;
   }

   public RenderBuilder06 setRenderState01(RenderState01 color) {
      this.renderState01 = color;
      return this;
   }

   public RenderBuilder06 setFloatValue(float smoothness) {
      this.floatValue = smoothness;
      return this;
   }

   public RenderBuilder06 createRenderBuilder0601(float u, float v, float texWidth, float texHeight, AbstractTexture texture) {
      return texture == null ? null : this.setFloatValue2(u, v, texWidth, texHeight, texture.getGlId());
   }

   public RenderBuilder06 setFloatValue2(float u, float v, float texWidth, float texHeight, int textureId) {
      this.floatValue2 = u;
      this.floatValue3 = v;
      this.floatValue4 = texWidth;
      this.floatValue5 = texHeight;
      this.index = textureId;
      return this;
   }

   public Renderer06 getRenderState03() {
      return new Renderer06(this.renderState03, this.renderState02, this.renderState01, this.floatValue, this.floatValue2, this.floatValue3, this.floatValue4, this.floatValue5, this.index);
   }

   public void render01() {
      this.renderState03 = RenderState03.renderState03;
      this.renderState02 = RenderState02.renderState02;
      this.renderState01 = RenderState01.renderState012;
      this.floatValue = 1.0F;
      this.floatValue2 = 0.0F;
      this.floatValue3 = 0.0F;
      this.floatValue4 = 0.0F;
      this.floatValue5 = 0.0F;
      this.index = 0;
   }
}
