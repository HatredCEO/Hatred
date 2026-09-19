package moonward.free.api.render.msdf;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

public final class Msdf03 {
   public final int index;
   public final float floatValue;
   public final float floatValue2;
   public final float floatValue3;
   public final float floatValue4;
   public final float floatValue5;
   public final float floatValue6;
   public final float floatValue7;
   public final float floatValue8;

   public Msdf03(Msdf01.Inner04 data, float atlasWidth, float atlasHeight) {
      this.index = data.getIndex();
      this.floatValue5 = data.getFloatValue();
      Msdf01.Inner03 var4 = data.getInner032();
      if (var4 != null) {
         this.floatValue = var4.getFloatValue() / atlasWidth;
         this.floatValue2 = var4.getFloatValue3() / atlasWidth;
         this.floatValue3 = 1.0F - var4.getFloatValue2() / atlasHeight;
         this.floatValue4 = 1.0F - var4.getFloatValue4() / atlasHeight;
      } else {
         this.floatValue = this.floatValue2 = this.floatValue3 = this.floatValue4 = 0.0F;
      }

      Msdf01.Inner03 var5 = data.getInner03();
      if (var5 != null) {
         this.floatValue7 = var5.getFloatValue3() - var5.getFloatValue();
         this.floatValue8 = var5.getFloatValue2() - var5.getFloatValue4();
         this.floatValue6 = var5.getFloatValue2();
      } else {
         this.floatValue7 = this.floatValue8 = this.floatValue6 = 0.0F;
      }

   }

   public float getFloatValue6(Matrix4f matrix, VertexConsumer consumer, float size, float x, float y, float z, int color) {
      y -= this.floatValue6 * size;
      float var8 = this.floatValue7 * size;
      float var9 = this.floatValue8 * size;
      consumer.vertex(matrix, x, y, z).texture(this.floatValue, this.floatValue3).color(color);
      consumer.vertex(matrix, x, y + var9, z).texture(this.floatValue, this.floatValue4).color(color);
      consumer.vertex(matrix, x + var8, y + var9, z).texture(this.floatValue2, this.floatValue4).color(color);
      consumer.vertex(matrix, x + var8, y, z).texture(this.floatValue2, this.floatValue3).color(color);
      return this.floatValue5 * size;
   }

   public float getFloatValue5(float size) {
      return this.floatValue5 * size;
   }

   public float getFloatValue8(float size) {
      return this.floatValue8 * size;
   }

   public int getIndex() {
      return this.index;
   }
}
