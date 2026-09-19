package moonward.free.managers;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import moonward.free.Moonward;
import moonward.free.hud.HudElement;
import moonward.free.managers.theme.Theme;
import moonward.free.modules.api.Module;
import moonward.free.modules.impl.client.UI;
import moonward.free.modules.impl.misc.ScoreBoardHealth;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.api.FloatRange;
import moonward.free.modules.settings.api.SettingVisibility;
import moonward.free.modules.settings.impl.BindSetting;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.ModeSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.modules.settings.impl.RangeSetting;
import moonward.free.modules.settings.impl.SettingGroup;
import moonward.free.modules.settings.impl.SliderSetting;
import moonward.free.modules.settings.impl.StringSetting;
import moonward.free.utils.macro.Macro;
import moonward.free.utils.other.ClientUtil01;

public class ConfigManager {
   public String text = "default";
   public final String text2 = ".moon";

   public ConfigManager() {
      this.getText();
      Runtime.getRuntime().addShutdownHook(new Thread(this::getText2));
   }

   public void getText() {
      try {
         this.setText();
         this.setText2(this.text);
      } catch (Exception var2) {
         var2.printStackTrace(System.err);
      }

   }

   public void getText2() {
      try {
         this.getText3();
         this.setText(this.text);
      } catch (Exception var2) {
         var2.printStackTrace(System.err);
      }

   }

   public void setText(String config) throws Exception {
      File var2 = new File(Moonward.instance.configsDir, config + ".moon");
      JsonObject var3 = new JsonObject();
      var3.add("config", new JsonPrimitive(config));
      var3.add("modules", this.createJsonObject01());
      OutputStreamWriter var4 = new OutputStreamWriter(new FileOutputStream(var2, false), StandardCharsets.UTF_8);

      try {
         ((Writer)var4).write((new GsonBuilder()).setPrettyPrinting().create().toJson(var3));
      } catch (Throwable var8) {
         try {
            ((Writer)var4).close();
         } catch (Throwable var7) {
            var8.addSuppressed(var7);
         }

         throw var8;
      }

      ((Writer)var4).close();
      this.text = config;
   }

   public void setText2(String config) throws Exception {
      String var10000 = String.valueOf(Moonward.instance.configsDir);
      if (ClientUtil01.checkCondition01(var10000 + "/" + config + ".moon")) {
         InputStream var2 = Files.newInputStream(Paths.get(String.valueOf(Moonward.instance.configsDir) + "/" + config + ".moon"));
         JsonObject var3 = JsonParser.parseReader(new InputStreamReader(var2)).getAsJsonObject();
         if (var3.has("modules")) {
            this.perform01(var3.get("modules").getAsJsonObject());
         }

         this.text = config;
      }
   }

   public void getText3() throws Exception {
      File var1 = new File(Moonward.instance.globalsDir, "globals.moon");
      JsonObject var2 = new JsonObject();
      var2.add("config", new JsonPrimitive(this.text));
      JsonArray var3 = new JsonArray();
      FriendManager var10000 = Moonward.instance.friendManager;
      List var11 = FriendManager.getList();
      Objects.requireNonNull(var3);
      var11.forEach(var3::add);
      var2.add("friends", var3);
      JsonArray var4 = new JsonArray();
      var11 = Moonward.instance.staffManager.getList();
      Objects.requireNonNull(var4);
      var11.forEach(var4::add);
      var2.add("staff", var4);
      JsonArray var5 = new JsonArray();
      Moonward.instance.macroManager.getList().forEach((macro) -> {
         String var10001 = macro.getText();
         var5.add(var10001 + ":" + macro.getText2() + ":" + macro.getBind().getIndex());
      });
      var2.add("macros", var5);
      OutputStreamWriter var6 = new OutputStreamWriter(new FileOutputStream(var1, false), StandardCharsets.UTF_8);

      try {
         ((Writer)var6).write((new GsonBuilder()).setPrettyPrinting().create().toJson(var2));
      } catch (Throwable var10) {
         try {
            ((Writer)var6).close();
         } catch (Throwable var9) {
            var10.addSuppressed(var9);
         }

         throw var10;
      }

      ((Writer)var6).close();
   }

   public void setText() throws Exception {
      if (ClientUtil01.checkCondition01(String.valueOf(Moonward.instance.globalsDir) + "/globals.moon")) {
         InputStream var1 = Files.newInputStream(Paths.get(String.valueOf(Moonward.instance.globalsDir) + "/globals.moon"));
         JsonObject var2 = JsonParser.parseReader(new InputStreamReader(var1)).getAsJsonObject();
         if (var2.has("config")) {
            this.text = var2.get("config").getAsString();
         }

         if (var2.has("friends")) {
            for(JsonElement var4 : var2.get("friends").getAsJsonArray()) {
               FriendManager var10000 = Moonward.instance.friendManager;
               if (!FriendManager.isList(var4.getAsString())) {
                  Moonward.instance.friendManager.getList(var4.getAsString());
               }
            }
         }

         if (var2.has("staff")) {
            for(JsonElement var11 : var2.get("staff").getAsJsonArray()) {
               if (!Moonward.instance.staffManager.isList(var11.getAsString())) {
                  Moonward.instance.staffManager.getList(var11.getAsString());
               }
            }
         }

         if (var2.has("macros")) {
            for(JsonElement var12 : var2.get("macros").getAsJsonArray()) {
               String[] var5 = var12.getAsString().split(":", 3);
               if (var5.length >= 3) {
                  String var6 = var5[0];
                  String var7 = var5[1];
                  Bind var8 = new Bind(Integer.parseInt(var5[2]), false);
                  Moonward.instance.macroManager.getList(new Macro(var6, var7, var8));
               }
            }
         }

      }
   }

   public JsonObject createJsonObject01() {
      JsonObject var1 = new JsonObject();

      for(Module var3 : Moonward.instance.moduleManager.getList()) {
         JsonObject var4 = new JsonObject();
         var4.add("toggled", new JsonPrimitive(var3.isEnabled()));
         int var10004 = var3.getBind().getIndex();
         var4.add("bind", new JsonPrimitive(var10004 + ", " + var3.getBind().isFlag()));
         JsonObject var5 = new JsonObject();

         for(Setting var7 : var3.getSettings()) {
            if (var7 instanceof BooleanSetting) {
               var5.add(var7.getText(), new JsonPrimitive((Boolean)var7.getObject()));
            } else if (var7 instanceof SliderSetting) {
               var5.add(var7.getText(), new JsonPrimitive((Float)var7.getObject()));
            } else if (var7 instanceof StringSetting) {
               var5.add(var7.getText(), new JsonPrimitive((String)var7.getObject()));
            } else if (var7 instanceof SettingGroup) {
               SettingGroup var8 = (SettingGroup)var7;
               var5.add(var7.getText(), new JsonPrimitive(((SettingVisibility)var8.getObject()).getName()));
            } else if (var7 instanceof BindSetting) {
               BindSetting var9 = (BindSetting)var7;
               String var10001 = var7.getText();
               var10004 = ((Bind)var9.getObject()).getIndex();
               var5.add(var10001, new JsonPrimitive(var10004 + ", " + ((Bind)var9.getObject()).isFlag()));
            } else if (!(var7 instanceof MultiBooleanSetting)) {
               if (var7 instanceof ModeSetting) {
                  ModeSetting var11 = (ModeSetting)var7;
                  var5.add(var7.getText(), new JsonPrimitive(var11.getTheme().text));
               }
            } else {
               MultiBooleanSetting var10 = (MultiBooleanSetting)var7;
               JsonObject var12 = new JsonObject();

               for(BooleanSetting var14 : (List)var10.getObject()) {
                  var12.add(var14.getText(), new JsonPrimitive((Boolean)var14.getObject()));
               }

               var5.add(var10.getText(), var12);
            }
         }

         var4.add("settings", var5);
         var1.add(var3.getName(), var4);
      }

      for(HudElement var16 : Moonward.instance.hudManager.getList()) {
         JsonObject var17 = new JsonObject();
         JsonObject var18 = new JsonObject();

         for(Setting var20 : var16.getSettings()) {
            if (var20 instanceof BooleanSetting) {
               var18.add(var20.getText(), new JsonPrimitive((Boolean)var20.getObject()));
            }

            if (var20 instanceof RangeSetting var21) {
               String var22 = var20.getText();
               float var24 = ((FloatRange)var21.getObject()).getFloatValue();
               var18.add(var22, new JsonPrimitive(var24 + ", " + ((FloatRange)var21.getObject()).getFloatValue2()));
            }
         }

         var17.add("settings", var18);
         var1.add(var16.getName(), var17);
      }

      return var1;
   }

   public void perform01(JsonObject modules) {
      for(Module var3 : Moonward.instance.moduleManager.getList()) {
         if (!modules.has(var3.getName())) {
            if (!(var3 instanceof ScoreBoardHealth)) {
               var3.setEnabled(false);
            }

            for(Setting var23 : var3.getSettings()) {
               var23.getObject2();
            }
         } else {
            JsonObject var4 = modules.get(var3.getName()).getAsJsonObject();
            if (!(var3 instanceof UI) && (!var4.get("toggled").getAsBoolean() || !var3.isEnabled())) {
               var3.setEnabled(var4.has("toggled") && var4.get("toggled").getAsBoolean());
            }

            if (var4.has("bind")) {
               String[] var5 = var4.get("bind").getAsString().split(", ");
               if (var5.length == 2) {
                  int var6 = Integer.parseInt(var5[0]);
                  boolean var7 = Boolean.parseBoolean(var5[1]);
                  var3.setBind(new Bind(var6, var7));
               }
            }

            if (!var4.has("settings")) {
               for(Setting var28 : var3.getSettings()) {
                  var28.getObject2();
               }
            } else {
               JsonObject var21 = var4.get("settings").getAsJsonObject();

               for(Setting var31 : var3.getSettings()) {
                  if (!var21.has(var31.getText())) {
                     var31.getObject2();
                  } else {
                     JsonElement var8 = var21.get(var31.getText());
                     if (var31 instanceof BooleanSetting) {
                        ((BooleanSetting)var31).setObject(var8.getAsBoolean());
                     } else if (var31 instanceof SliderSetting) {
                        ((SliderSetting)var31).setObject(var8.getAsFloat());
                     } else if (var31 instanceof SettingGroup) {
                        ((SettingGroup)var31).perform02(var8.getAsString());
                     } else if (var31 instanceof StringSetting) {
                        ((StringSetting)var31).setObject(var8.getAsString());
                     } else if (var31 instanceof BindSetting) {
                        String[] var37 = var8.getAsString().split(", ");
                        if (var37.length == 2) {
                           int var40 = Integer.parseInt(var37[0]);
                           boolean var42 = Boolean.parseBoolean(var37[1]);
                           ((BindSetting)var31).setObject(new Bind(var40, var42));
                        }
                     } else if (var31 instanceof MultiBooleanSetting) {
                        MultiBooleanSetting var9 = (MultiBooleanSetting)var31;
                        JsonObject var36 = var8.getAsJsonObject();

                        for(BooleanSetting var41 : (List)var9.getObject()) {
                           if (var36.has(var41.getText())) {
                              var41.setObject(var36.get(var41.getText()).getAsBoolean());
                           }
                        }
                     } else if (var31 instanceof ModeSetting) {
                        ModeSetting var10 = (ModeSetting)var31;
                        String var11 = var8.getAsString();

                        for(Theme var15 : var10.values) {
                           if (var15.text.equalsIgnoreCase(var11)) {
                              var10.getTheme(var15);
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      for(HudElement var17 : Moonward.instance.hudManager.getList()) {
         if (!modules.has(var17.getName())) {
            for(Setting var26 : var17.getSettings()) {
               var26.getObject2();
            }
         } else {
            JsonObject var19 = modules.get(var17.getName()).getAsJsonObject();
            if (!var19.has("settings")) {
               for(Setting var30 : var17.getSettings()) {
                  var30.getObject2();
               }
            } else {
               JsonObject var24 = var19.get("settings").getAsJsonObject();

               for(Setting var32 : var17.getSettings()) {
                  if (!var24.has(var32.getText())) {
                     var32.getObject2();
                  } else {
                     JsonElement var33 = var24.get(var32.getText());
                     if (var32 instanceof BooleanSetting) {
                        ((BooleanSetting)var32).setObject(var33.getAsBoolean());
                     }

                     if (var32 instanceof RangeSetting) {
                        String[] var34 = var33.getAsString().split(", ");
                        if (var34.length == 2) {
                           float var35 = Float.parseFloat(var34[0]);
                           float var38 = Float.parseFloat(var34[1]);
                           ((RangeSetting)var32).setObject(new FloatRange(var35, var38));
                        }
                     }
                  }
               }
            }
         }
      }

   }
}
