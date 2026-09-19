package moonward.free.utils.other;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import lombok.Generated;

public final class ClientUtil01 {
   public static void perform01(String str) throws IOException {
      Path var1 = Paths.get(str);
      if (Files.exists(var1, new LinkOption[0])) {
         (new File(str)).delete();
      }

      Files.createFile(var1);
   }

   public static boolean checkCondition01(String str) {
      return Files.exists(Paths.get(str), new LinkOption[0]);
   }

   @Generated
   public ClientUtil01() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
