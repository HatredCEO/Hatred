package moonward.free.api.render.builders.states;

import java.awt.Color;

public record RenderState01(int color1, int color2, int color3, int color4) {
   public final int index;
   public final int index2;
   public final int index3;
   public final int index4;
   public static final RenderState01 renderState01 = new RenderState01(0, 0, 0, 0);
   public static final RenderState01 renderState012 = new RenderState01(-1, -1, -1, -1);

   public RenderState01(Color color1, Color color2, Color color3, Color color4) {
      this(color1.getRGB(), color2.getRGB(), color3.getRGB(), color4.getRGB());
   }

   public RenderState01(Color color) {
      this(color, color, color, color);
   }

   public RenderState01(int color) {
      this(color, color, color, color);
   }

   public RenderState01(int color1, int color2, int color3, int color4) {
      this.index = color1;
      this.index2 = color2;
      this.index3 = color3;
      this.index4 = color4;
   }

   public int color1() {
      return this.index;
   }

   public int color2() {
      return this.index2;
   }

   public int color3() {
      return this.index3;
   }

   public int color4() {
      return this.index4;
   }
}
