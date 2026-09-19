package moonward.free.utils.render.fonts;

import moonward.free.api.render.msdf.Msdf02;

public record FontLoader(Msdf02 font, float size) {
   public final Msdf02 msdf02;
   public final float floatValue;

   public FontLoader(Msdf02 font, float size) {
      this.msdf02 = font;
      this.floatValue = size;
   }

   public float getWidth(String text) {
      return this.msdf02.getMap(text, this.floatValue);
   }

   public float getHeight() {
      return this.msdf02.getInner02(this.floatValue);
   }

   public Msdf02 font() {
      return this.msdf02;
   }

   public float size() {
      return this.floatValue;
   }
}
