package moonward.free.utils.other;

import java.util.HashMap;
import java.util.Map;

public class ClientUtil02 {
   public static final Map<String, Integer> map = new HashMap();
   public static final Map<Integer, String> map2 = new HashMap();

   public static int getMap(String keyName) {
      return map.containsKey(keyName) ? (Integer)map.get(keyName) : 0;
   }

   public static void getMap() {
      map.put("A", 65);
      map.put("B", 66);
      map.put("C", 67);
      map.put("D", 68);
      map.put("E", 69);
      map.put("F", 70);
      map.put("G", 71);
      map.put("H", 72);
      map.put("I", 73);
      map.put("J", 74);
      map.put("K", 75);
      map.put("L", 76);
      map.put("M", 77);
      map.put("N", 78);
      map.put("O", 79);
      map.put("P", 80);
      map.put("Q", 81);
      map.put("R", 82);
      map.put("S", 83);
      map.put("T", 84);
      map.put("U", 85);
      map.put("V", 86);
      map.put("W", 87);
      map.put("X", 88);
      map.put("Y", 89);
      map.put("Z", 90);
      map.put("0", 48);
      map.put("1", 49);
      map.put("2", 50);
      map.put("3", 51);
      map.put("4", 52);
      map.put("5", 53);
      map.put("6", 54);
      map.put("7", 55);
      map.put("8", 56);
      map.put("9", 57);
      map.put("F1", 290);
      map.put("F2", 291);
      map.put("F3", 292);
      map.put("F4", 293);
      map.put("F5", 294);
      map.put("F6", 295);
      map.put("F7", 296);
      map.put("F8", 297);
      map.put("F9", 298);
      map.put("F10", 299);
      map.put("F11", 300);
      map.put("F12", 301);
      map.put("N1", 321);
      map.put("N2", 322);
      map.put("N3", 323);
      map.put("N4", 324);
      map.put("N5", 325);
      map.put("N6", 326);
      map.put("N7", 327);
      map.put("N8", 328);
      map.put("N9", 329);
      map.put("SPACE", 32);
      map.put("ENTER", 257);
      map.put("ESC", 256);
      map.put("HOME", 268);
      map.put("INS", 260);
      map.put("DEL", 261);
      map.put("END", 269);
      map.put("PUP", 266);
      map.put("PDOWN", 267);
      map.put("RIGHT", 262);
      map.put("LEFT", 263);
      map.put("DOWN", 264);
      map.put("UP", 265);
      map.put("RSHFT", 344);
      map.put("LSHFT", 340);
      map.put("RCTRL", 345);
      map.put("LCTRL", 341);
      map.put("RALT", 346);
      map.put("LALT", 342);
      map.put("RSUPER", 347);
      map.put("LSUPER", 343);
      map.put("MENU", 348);
      map.put("CAPS", 280);
      map.put("TAB", 258);
      map.put("NLOCK", 282);
      map.put("SLOCK", 281);
      map.put("'", 39);
      map.put("/", 47);
      map.put("-", 45);
      map.put("+", 61);
      map.put("BACK", 259);
      map.put("\\", 92);
      map.put(".", 46);
      map.put(",", 44);
      map.put("PAUSE", 284);
      map.put("`", 96);
      map.put("MOUSE1", -1);
      map.put("MOUSE2", -2);
      map.put("MOUSE3", -3);
      map.put("MOUSE4", -4);
      map.put("MOUSE5", -5);
   }

   public static void getMap2() {
      for(Map.Entry var1 : map.entrySet()) {
         map2.put((Integer)var1.getValue(), (String)var1.getKey());
      }

   }

   static {
      getMap();
      getMap2();
   }
}
