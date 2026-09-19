package moonward.free.api.render.msdf;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public final class Msdf01 {
   @SerializedName("atlas")
   public Inner01 inner01;
   @SerializedName("metrics")
   public Inner02 inner02;
   @SerializedName("glyphs")
   public List<Inner04> list;
   @SerializedName("kerning")
   public List<Inner05> list2;

   @SerializedName("atlas")
   public Inner01 getInner01() {
      return this.inner01;
   }

   @SerializedName("metrics")
   public Inner02 getInner02() {
      return this.inner02;
   }

   @SerializedName("glyphs")
   public List<Inner04> getList() {
      return this.list;
   }

   @SerializedName("kerning")
   public List<Inner05> getList2() {
      return this.list2;
   }

   public static final class Inner01 {
      @SerializedName("distanceRange")
      public float floatValue;
      @SerializedName("width")
      public float floatValue2;
      @SerializedName("height")
      public float floatValue3;

      @SerializedName("distanceRange")
      public float getFloatValue() {
         return this.floatValue;
      }

      @SerializedName("width")
      public float getFloatValue2() {
         return this.floatValue2;
      }

      @SerializedName("height")
      public float getFloatValue3() {
         return this.floatValue3;
      }
   }

   public static final class Inner02 {
      @SerializedName("lineHeight")
      public float floatValue;
      @SerializedName("ascender")
      public float floatValue2;
      @SerializedName("descender")
      public float floatValue3;

      @SerializedName("lineHeight")
      public float getFloatValue() {
         return this.floatValue;
      }

      @SerializedName("ascender")
      public float getFloatValue2() {
         return this.floatValue2;
      }

      @SerializedName("descender")
      public float getFloatValue3() {
         return this.floatValue3;
      }

      public float getFloatValue4() {
         return this.floatValue + this.floatValue3;
      }
   }

   public static final class Inner03 {
      @SerializedName("left")
      public float floatValue;
      @SerializedName("top")
      public float floatValue2;
      @SerializedName("right")
      public float floatValue3;
      @SerializedName("bottom")
      public float floatValue4;

      @SerializedName("left")
      public float getFloatValue() {
         return this.floatValue;
      }

      @SerializedName("top")
      public float getFloatValue2() {
         return this.floatValue2;
      }

      @SerializedName("right")
      public float getFloatValue3() {
         return this.floatValue3;
      }

      @SerializedName("bottom")
      public float getFloatValue4() {
         return this.floatValue4;
      }
   }

   public static final class Inner04 {
      @SerializedName("unicode")
      public int index;
      @SerializedName("advance")
      public float floatValue;
      @SerializedName("planeBounds")
      public Inner03 inner03;
      @SerializedName("atlasBounds")
      public Inner03 inner032;

      @SerializedName("unicode")
      public int getIndex() {
         return this.index;
      }

      @SerializedName("advance")
      public float getFloatValue() {
         return this.floatValue;
      }

      @SerializedName("planeBounds")
      public Inner03 getInner03() {
         return this.inner03;
      }

      @SerializedName("atlasBounds")
      public Inner03 getInner032() {
         return this.inner032;
      }
   }

   public static final class Inner05 {
      @SerializedName("unicode1")
      public int index;
      @SerializedName("unicode2")
      public int index2;
      @SerializedName("advance")
      public float floatValue;

      @SerializedName("unicode1")
      public int getIndex() {
         return this.index;
      }

      @SerializedName("unicode2")
      public int getIndex2() {
         return this.index2;
      }

      @SerializedName("advance")
      public float getFloatValue() {
         return this.floatValue;
      }
   }
}
