package moonward.free.utils.render.fonts;

import moonward.free.api.render.msdf.Msdf02;

public record FontRenderer(Msdf02 font) {
   public final Msdf02 msdf02;

   public FontLoader getFont(float size) {
      return new FontLoader(this.msdf02, size);
   }

   public float getWidth(String text, float size) {
      return this.msdf02.getMap(text, size);
   }

   public float getHeight(float size) {
      return this.msdf02.getInner02(size);
   }

   public Msdf02 font() {
      return this.msdf02;
   }
}
