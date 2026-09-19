package moonward.free.managers;

import com.google.gson.JsonObject;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import moonward.free.utils.MinecraftAccess;

public class WaypointManager implements MinecraftAccess {
   public static final String text = "https://www.youtube.com/watch?v=sMJJltSfIxY";
   public String text2 = null;
   public final Map<String, double[]> map = new HashMap();
   public final List<Inner01> list = new ArrayList();
   public final List<String> list2 = new ArrayList();

   public void perform01(String partyName) {
   }

   public void perform02() {
   }

   public void perform03() {
   }

   public void perform04(String target) {
   }

   public void perform05(String partyName) {
   }

   public void perform06() {
   }

   public void perform07() {
   }

   public List<Inner01> getList() {
      synchronized(this.list) {
         return new ArrayList(this.list);
      }
   }

   public void perform08() {
   }

   public int calculateValue01(String path, JsonObject body) throws Exception {
      return 404;
   }

   public HttpURLConnection createHttpURLConnection01(String path, JsonObject body) throws Exception {
      return null;
   }

   public static String createString01(InputStream is) throws Exception {
      return "";
   }

   public static void perform09(HttpURLConnection conn) {
      try {
         if (conn != null) {
            conn.disconnect();
         }
      } catch (Exception var2) {
      }

   }

   public boolean isText2() {
      return this.text2 != null;
   }

   public boolean isText22() {
      return this.text2 != null;
   }

   @Generated
   public String getText2() {
      return this.text2;
   }

   @Generated
   public Map<String, double[]> getMap() {
      return this.map;
   }

   @Generated
   public List<String> getList2() {
      return this.list2;
   }

   public static final class Inner01 {
      public final String text;
      public final double doubleValue;
      public final double doubleValue2;
      public final double doubleValue3;
      public final String text2;

      public Inner01(String name, double x, double y, double z, String owner) {
         this.text = name;
         this.doubleValue = x;
         this.doubleValue2 = y;
         this.doubleValue3 = z;
         this.text2 = owner == null ? "" : owner;
      }
   }
}
