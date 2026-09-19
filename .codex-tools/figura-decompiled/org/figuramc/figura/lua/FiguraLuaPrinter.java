package org.figuramc.figura.lua;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.class_124;
import net.minecraft.class_1299;
import net.minecraft.class_2561;
import net.minecraft.class_2568;
import net.minecraft.class_2583;
import net.minecraft.class_5250;
import net.minecraft.class_2568.class_5247;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.config.Configs;
import org.figuramc.figura.permissions.Permissions;
import org.figuramc.figura.utils.ColorUtils;
import org.figuramc.figura.utils.TextUtils;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class FiguraLuaPrinter {
   public static DecimalFormat df;
   private static final Function<FiguraLuaRuntime, LuaValue> PRINT_FUNCTION = runtime -> new VarArgFunction() {
      public Varargs invoke(Varargs args) {
         if (!Configs.LOG_OTHERS.value && !FiguraMod.isLocal(runtime.owner.owner)) {
            return NIL;
         } else {
            class_5250 text = class_2561.method_43473();

            for (int i = 0; i < args.narg(); i++) {
               text.method_10852(FiguraLuaPrinter.getPrintText(runtime.typeManager, args.arg(i + 1), true, false)).method_27693("\t");
            }

            FiguraLuaPrinter.sendLuaMessage(text, runtime.owner.entityName);
            return LuaValue.valueOf(text.getString());
         }
      }

      public String tojstring() {
         return "function: print";
      }
   };
   private static final Function<FiguraLuaRuntime, LuaValue> PRINT_JSON_FUNCTION = runtime -> new VarArgFunction() {
      public Varargs invoke(Varargs args) {
         boolean local = FiguraMod.isLocal(runtime.owner.owner);
         if (!Configs.LOG_OTHERS.value && !local) {
            return NIL;
         } else {
            TextUtils.allowScriptEvents = true;
            class_5250 text = class_2561.method_43473();

            for (int i = 0; i < args.narg(); i++) {
               text.method_10852(TextUtils.tryParseJson(args.arg(i + 1).tojstring()));
            }

            TextUtils.allowScriptEvents = false;
            if (!local) {
               FiguraLuaPrinter.sendLuaChatMessage(TextUtils.removeClickableObjects(text));
            } else {
               FiguraLuaPrinter.sendLuaChatMessage(text);
            }

            return LuaValue.valueOf(text.getString());
         }
      }

      public String tojstring() {
         return "function: printJson";
      }
   };
   private static final Function<FiguraLuaRuntime, LuaValue> PRINT_TABLE_FUNCTION = runtime -> new VarArgFunction() {
      public Varargs invoke(Varargs args) {
         if (!Configs.LOG_OTHERS.value && !FiguraMod.isLocal(runtime.owner.owner)) {
            return NIL;
         } else {
            boolean silent = false;
            class_5250 text = class_2561.method_43473();
            if (args.narg() > 0) {
               int depth = args.arg(2).isnumber() ? args.arg(2).checkint() : 1;
               text.method_10852(FiguraLuaPrinter.tableToText(runtime.typeManager, args.arg(1), depth, 1, true));
               silent = args.arg(3).isboolean() && args.arg(3).checkboolean();
            }

            if (!silent) {
               FiguraLuaPrinter.sendLuaMessage(text, runtime.owner.entityName);
            }

            return LuaValue.valueOf(text.getString());
         }
      }

      public String tojstring() {
         return "function: printTable";
      }
   };
   private static final LinkedList<class_2561> chatQueue = new LinkedList<>();
   private static final int MAX_CHARS_QUEUED = 10000000;
   private static int charsQueued = 0;
   private static final int MAX_CHARS_PER_TICK = 10000;

   public static void updateDecimalFormatting() {
      int config = Configs.LOG_NUMBER_LENGTH.value;
      df = new DecimalFormat("0" + (config > 0 ? "." + "#".repeat(config) : ""));
      df.setRoundingMode(RoundingMode.DOWN);
   }

   public static void loadPrintFunctions(FiguraLuaRuntime runtime) {
      LuaValue print = PRINT_FUNCTION.apply(runtime);
      runtime.setGlobal("print", print);
      runtime.setGlobal("log", print);
      LuaValue printJson = PRINT_JSON_FUNCTION.apply(runtime);
      runtime.setGlobal("printJson", printJson);
      runtime.setGlobal("logJson", printJson);
      LuaValue printTable = PRINT_TABLE_FUNCTION.apply(runtime);
      runtime.setGlobal("printTable", printTable);
      runtime.setGlobal("logTable", printTable);
   }

   public static void sendLuaMessage(Object message, String owner) {
      class_5250 component = class_2561.method_43473()
         .method_10852(class_2561.method_43470("[lua] ").method_27696(ColorUtils.Colors.LUA_LOG.style))
         .method_10852(class_2561.method_43470(owner))
         .method_10852(class_2561.method_43470(" : ").method_27696(ColorUtils.Colors.LUA_LOG.style))
         .method_10852((class_2561)(message instanceof class_2561 c ? c : class_2561.method_43470(message.toString())))
         .method_10852(class_2561.method_43470("\n"));
      if (Configs.LOG_LOCATION.value == 0) {
         sendLuaChatMessage(component);
      } else {
         FiguraMod.LOGGER.info(component.getString());
      }
   }

   public static void sendLuaError(LuaError error, Avatar owner) {
      String message = error.toString()
         .replace("org.luaj.vm2.LuaError: ", "")
         .replace("\n\t[Java]: in ?", "")
         .replace("'<eos>' expected", "Expected end of script");
      if (owner.minify) {
         message = message + "\nscript:\n\tscript heavily minified! - cannot look for line numbers!";
      } else {
         try {
            String[] split = message.split(":", 2);
            if (split.length > 1 && owner.luaRuntime != null) {
               String left = "[string \"";
               int sub = split[0].indexOf(left);
               String name = sub == -1 ? split[0] : split[0].substring(sub + left.length(), split[0].indexOf("\"]"));
               String src = owner.luaRuntime.scripts.get(name);
               if (src != null) {
                  int line = Integer.parseInt(split[1].split("\\D", 2)[0]);
                  String str = src.split("\n")[line - 1].trim();
                  if (str.length() > 96) {
                     str = str.substring(0, 96) + " [...]";
                  }

                  message = message + "\nscript:\n\t" + str;
               }
            }
         } catch (Exception var10) {
         }
      }

      class_5250 component = class_2561.method_43473()
         .method_10852(class_2561.method_43470("[error] ").method_27696(ColorUtils.Colors.LUA_ERROR.style))
         .method_10852(class_2561.method_43470(owner.entityName))
         .method_10852(class_2561.method_43470(" : " + message).method_27696(ColorUtils.Colors.LUA_ERROR.style))
         .method_10852(class_2561.method_43470("\n"));
      owner.errorText = TextUtils.replaceTabs(class_2561.method_43470(message).method_27696(ColorUtils.Colors.LUA_ERROR.style));
      if ((owner.entityType != class_1299.field_6097 || Configs.LOG_OTHERS.value || FiguraMod.isLocal(owner.owner))
         && owner.permissions.getCategory() != Permissions.Category.BLOCKED) {
         chatQueue.offer(component);
         FiguraMod.LOGGER.error("", error);
      }
   }

   public static void sendPingMessage(Avatar owner, String ping, int size, LuaValue[] args) {
      int config = Configs.LOG_PINGS.value;
      if (config != 0 && (config != 1 || owner.isHost)) {
         class_5250 text = class_2561.method_43473()
            .method_10852(class_2561.method_43470("[ping] ").method_27696(ColorUtils.Colors.LUA_PING.style))
            .method_10852(class_2561.method_43470(owner.entityName))
            .method_10852(class_2561.method_43470(" : ").method_27696(ColorUtils.Colors.LUA_PING.style))
            .method_27693(ping)
            .method_10852(class_2561.method_43470(" :: ").method_27696(ColorUtils.Colors.LUA_PING.style))
            .method_27693(size + " bytes")
            .method_10852(class_2561.method_43470(" :: ").method_27696(ColorUtils.Colors.LUA_PING.style));

         for (LuaValue arg : args) {
            text.method_10852(getPrintText(owner.luaRuntime.typeManager, arg, true, false)).method_27693("\t");
         }

         text.method_10852(class_2561.method_43470("\n"));
         if (Configs.LOG_LOCATION.value == 0) {
            sendLuaChatMessage(text);
         } else {
            FiguraMod.LOGGER.info(text.getString());
         }
      }
   }

   private static class_2561 tableToText(LuaTypeManager typeManager, LuaValue value, int depth, int indent, boolean hasTooltip) {
      if (value.isuserdata()) {
         return userdataToText(typeManager, value, depth, indent, hasTooltip);
      } else if (value.istable() && depth > 0) {
         class_5250 text = class_2561.method_43473()
            .method_10852(class_2561.method_43470("table:").method_27696(getTypeColor(value)))
            .method_10852(class_2561.method_43470(" {\n").method_27692(class_124.field_1080));
         String spacing = "\t".repeat(indent - 1);
         LuaTable table = value.checktable();

         for (LuaValue key : table.keys()) {
            text.method_10852(getTableEntry(typeManager, spacing, key, table.get(key), hasTooltip, depth, indent));
         }

         text.method_27693(spacing).method_10852(class_2561.method_43470("}").method_27692(class_124.field_1080));
         return text;
      } else {
         return getPrintText(typeManager, value, hasTooltip, true);
      }
   }

   private static class_2561 userdataToText(LuaTypeManager typeManager, LuaValue value, int depth, int indent, boolean hasTooltip) {
      if (value.isuserdata() && depth > 0) {
         class_5250 text = class_2561.method_43473()
            .method_10852(class_2561.method_43470("userdata:").method_27696(getTypeColor(value)))
            .method_10852(class_2561.method_43470(" {\n").method_27692(class_124.field_1080));
         String spacing = "\t".repeat(indent - 1);
         Object data = value.checkuserdata();
         Class<?> clazz = data.getClass();
         if (clazz.isAnnotationPresent(LuaWhitelist.class)) {
            Set<String> fields = new HashSet<>();

            for (Field field : clazz.getFields()) {
               String name = field.getName();
               if (field.isAnnotationPresent(LuaWhitelist.class) && !fields.contains(name)) {
                  try {
                     Object obj = field.get(data);
                     text.method_10852(
                        getTableEntry(typeManager, spacing, LuaValue.valueOf(name), typeManager.javaToLua(obj).arg1(), hasTooltip, depth, indent)
                     );
                     fields.add(name);
                  } catch (Exception var16) {
                     FiguraMod.LOGGER.error("", var16);
                  }
               }
            }

            Set<String> methods = new HashSet<>();

            for (Method method : clazz.getMethods()) {
               String name = method.getName();
               if (method.isAnnotationPresent(LuaWhitelist.class) && !name.startsWith("__") && !methods.contains(name)) {
                  text.method_10852(getTableEntry(typeManager, spacing, LuaValue.valueOf(name), typeManager.getWrapper(method), hasTooltip, depth, indent));
                  methods.add(name);
               }
            }
         }

         text.method_27693(spacing).method_10852(class_2561.method_43470("}").method_27692(class_124.field_1080));
         return text;
      } else {
         return getPrintText(typeManager, value, hasTooltip, true);
      }
   }

   private static class_5250 getTableEntry(LuaTypeManager typeManager, String spacing, LuaValue key, LuaValue value, boolean hasTooltip, int depth, int indent) {
      class_5250 text = class_2561.method_43473().method_27693(spacing).method_27693("\t");
      text.method_10852(class_2561.method_43470("[").method_27692(class_124.field_1080))
         .method_10852(getPrintText(typeManager, key, hasTooltip, true))
         .method_10852(class_2561.method_43470("] = ").method_27692(class_124.field_1080));
      if (!value.istable() && !value.isuserdata()) {
         text.method_10852(getPrintText(typeManager, value, hasTooltip, true));
      } else {
         text.method_10852(tableToText(typeManager, value, depth - 1, indent + 1, hasTooltip));
      }

      text.method_27693("\n");
      return text;
   }

   private static class_5250 getPrintText(LuaTypeManager typeManager, LuaValue value, boolean hasTooltip, boolean quoteStrings) {
      String ret;
      if (!(value instanceof LuaString) && value.isnumber()) {
         Double d = value.checkdouble();
         ret = d == Math.rint(d) ? value.tojstring() : df.format(d);
      } else {
         ret = value.tojstring();
         if (value.isstring() && quoteStrings) {
            ret = "\"" + ret + "\"";
         }
      }

      class_5250 text = class_2561.method_43470(ret).method_27696(getTypeColor(value));
      if (hasTooltip && (value.istable() || value.isuserdata())) {
         class_2561 table = TextUtils.replaceTabs(tableToText(typeManager, value, 1, 1, false));
         text.method_27696(class_2583.field_24360.method_10949(new class_2568(class_5247.field_24342, table)));
      }

      return text;
   }

   private static class_2583 getTypeColor(LuaValue value) {
      if (value.istable()) {
         return ColorUtils.Colors.AWESOME_BLUE.style;
      } else if (!(value instanceof LuaString) && value.isnumber()) {
         return ColorUtils.Colors.FIGURA_BLUE.style;
      } else if (value.isnil()) {
         return ColorUtils.Colors.LUA_ERROR.style;
      } else if (value.isboolean()) {
         return ColorUtils.Colors.LUA_PING.style;
      } else if (value.isfunction()) {
         return class_2583.field_24360.method_10977(class_124.field_1060);
      } else if (value.isuserdata()) {
         return class_2583.field_24360.method_10977(class_124.field_1054);
      } else {
         return value.isthread() ? class_2583.field_24360.method_10977(class_124.field_1065) : class_2583.field_24360.method_10977(class_124.field_1068);
      }
   }

   private static void sendLuaChatMessage(class_2561 message) throws LuaError {
      charsQueued = charsQueued + message.getString().length();
      if (charsQueued > 10000000) {
         chatQueue.clear();
         charsQueued = 0;
         throw new LuaError("Chat overflow: printing too much!");
      } else {
         chatQueue.offer(message);
      }
   }

   public static void clearPrintQueue() {
      chatQueue.clear();
   }

   public static void printChatFromQueue() {
      if (!chatQueue.isEmpty()) {
         class_5250 toPrint = class_2561.method_43473();
         int i = 10000;

         while (i > 0) {
            class_2561 text = chatQueue.poll();
            if (text == null) {
               break;
            }

            int len = text.getString().length();
            if (len <= i) {
               i -= len;
               toPrint.method_10852(text);
            } else {
               chatQueue.offerFirst(TextUtils.substring(text, i, len));
               chatQueue.offerFirst(TextUtils.substring(text, 0, i));
            }
         }

         String print = toPrint.getString();
         if (!print.isEmpty()) {
            charsQueued = charsQueued - print.length();
            FiguraMod.sendChatMessage((class_2561)(print.endsWith("\n") ? TextUtils.substring(toPrint, 0, print.length() - 1) : toPrint));
         }
      }
   }

   static {
      updateDecimalFormatting();
   }
}
