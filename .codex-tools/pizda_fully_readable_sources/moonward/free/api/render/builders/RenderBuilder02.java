package moonward.free.api.render.builders;

public abstract class RenderBuilder02<T> {
   public RenderBuilder02() {
      this.render01();
   }

   public final T createObject01() {
      Object var1 = this.createObject02();
      this.render01();
      return (T)var1;
   }

   public abstract void render01();

   public abstract T createObject02();
}
