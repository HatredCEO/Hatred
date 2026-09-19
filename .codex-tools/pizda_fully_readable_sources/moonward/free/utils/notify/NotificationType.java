package moonward.free.utils.notify;

public record NotificationType(String icon) {
   public final String text;

   public String icon() {
      return this.text;
   }
}
