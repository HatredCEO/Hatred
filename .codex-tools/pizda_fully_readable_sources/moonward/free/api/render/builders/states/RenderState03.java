package moonward.free.api.render.builders.states;

public record RenderState03(float width, float height) {
   public final float floatValue;
   public final float floatValue2;
   public static final RenderState03 renderState03 = new RenderState03(0.0F, 0.0F);

   public RenderState03(double width, double height) {
      this((float)width, (float)height);
   }

   public RenderState03(float width, float height) {
      this.floatValue = width;
      this.floatValue2 = height;
   }

   public float width() {
      return this.floatValue;
   }

   public float height() {
      return this.floatValue2;
   }
}
