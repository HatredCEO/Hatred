package moonward.free.api.render.builders.states;

public record RenderState02(float radius1, float radius2, float radius3, float radius4) {
   public final float floatValue;
   public final float floatValue2;
   public final float floatValue3;
   public final float floatValue4;
   public static final RenderState02 renderState02 = new RenderState02(0.0F, 0.0F, 0.0F, 0.0F);

   public RenderState02(double radius1, double radius2, double radius3, double radius4) {
      this((float)radius1, (float)radius2, (float)radius3, (float)radius4);
   }

   public RenderState02(double radius) {
      this(radius, radius, radius, radius);
   }

   public RenderState02(float radius) {
      this(radius, radius, radius, radius);
   }

   public RenderState02(float radius1, float radius2, float radius3, float radius4) {
      this.floatValue = radius1;
      this.floatValue2 = radius2;
      this.floatValue3 = radius3;
      this.floatValue4 = radius4;
   }

   public float radius1() {
      return this.floatValue;
   }

   public float radius2() {
      return this.floatValue2;
   }

   public float radius3() {
      return this.floatValue3;
   }

   public float radius4() {
      return this.floatValue4;
   }
}
