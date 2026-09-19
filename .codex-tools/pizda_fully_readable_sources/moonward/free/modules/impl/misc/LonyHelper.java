package moonward.free.modules.impl.misc;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import meteordevelopment.orbit.EventHandler;
import moonward.free.api.events.impl.ClientStopEvent;
import moonward.free.api.events.impl.KeyboardEvent;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.api.events.impl.PacketSendEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.impl.BindSetting;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.MultiBooleanSetting;
import moonward.free.utils.world.WorldUtil02;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;

public class LonyHelper extends Module {
   public final BindSetting bindSetting = new BindSetting("Трапка", new Bind(-1, false));
   public final BindSetting bindSetting2 = new BindSetting("Ливалка", new Bind(-1, false));
   public final BooleanSetting booleanSetting = new BooleanSetting("Префиксы при /pvp", true);
   public final BooleanSetting booleanSetting2 = new BooleanSetting("Префиксы при /near", true);
   public final BooleanSetting booleanSetting3 = new BooleanSetting("Авто пример", true);
   public final BooleanSetting booleanSetting4 = new BooleanSetting("Авто гпс при /rtp near", true);
   public final BooleanSetting booleanSetting5 = new BooleanSetting("Авто пвп", true);
   public final MultiBooleanSetting multiBooleanSetting;
   public boolean flag;
   public boolean flag2;

   public LonyHelper() {
      super("LonyHelper", ModuleCategory.MISC);
      BooleanSetting var10004 = this.booleanSetting5;
      Objects.requireNonNull(var10004);
      this.multiBooleanSetting = new MultiBooleanSetting("Авто пвп если донат", var10004::getObject, new BooleanSetting[]{new BooleanSetting("Игрок", true), new BooleanSetting("Легенда", true), new BooleanSetting("Феникс", true), new BooleanSetting("Император", true), new BooleanSetting("Правитель", true), new BooleanSetting("Повелитель", true), new BooleanSetting("Д.Админ", true), new BooleanSetting("Оверлорд", true), new BooleanSetting("Этернити", true)});
   }

   @EventHandler
   public void getBindSetting(KeyboardEvent e) {
      if (client.currentScreen == null && e.getIndex2() != 0 && e.getIndex2() != 2) {
         if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex()) {
            this.flag = true;
         }

         if (e.getIndex() == ((Bind)this.bindSetting2.getObject()).getIndex()) {
            this.flag2 = true;
         }

      }
   }

   @EventHandler
   public void getBindSetting(MouseButtonEvent e) {
      if (client.currentScreen == null && e.getIndex2() != 0 && e.getIndex2() != 2) {
         if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex()) {
            this.flag = true;
         }

         if (e.getIndex() == ((Bind)this.bindSetting2.getObject()).getIndex()) {
            this.flag2 = true;
         }

      }
   }

   @EventHandler
   public void getFlag(ClientStopEvent e) {
      if (!isInputBlocked()) {
         if (this.flag) {
            WorldUtil02.perform08(Items.CRYING_OBSIDIAN);
            this.flag = false;
         }

         if (this.flag2) {
            int var2 = WorldUtil02.calculateValue08(Items.CLAY_BALL);
            int var3 = WorldUtil02.calculateValue09(Items.CLAY_BALL);
            if ((var2 == -1 || client.player.getItemCooldownManager().isCoolingDown(client.player.getInventory().getStack(var2))) && (var3 == -1 || client.player.getItemCooldownManager().isCoolingDown(client.player.getInventory().getStack(var3)))) {
               int var4 = WorldUtil02.calculateValue08(Items.MAGMA_CREAM);
               int var5 = WorldUtil02.calculateValue09(Items.MAGMA_CREAM);
               if (var4 != -1 && !client.player.getItemCooldownManager().isCoolingDown(client.player.getInventory().getStack(var4)) || var5 != -1 && !client.player.getItemCooldownManager().isCoolingDown(client.player.getInventory().getStack(var5))) {
                  WorldUtil02.perform08(Items.MAGMA_CREAM);
               }
            } else {
               WorldUtil02.perform08(Items.CLAY_BALL);
            }

            this.flag2 = false;
         }

      }
   }

   @EventHandler
   public void getBooleanSetting4(PacketSendEvent e) {
      if (!isInputBlocked()) {
         Packet var3 = e.getPacket();
         if (var3 instanceof GameMessageS2CPacket) {
            GameMessageS2CPacket var2 = (GameMessageS2CPacket)var3;
            String var21 = var2.content().getString();
            Pattern var4 = Pattern.compile("игроком\\s+(\\S+)!\\s+Его координаты:\\s+(-?\\d+(?:\\.\\d+)?)\\.\\s+(-?\\d+(?:\\.\\d+)?)\\.\\s+(-?\\d+(?:\\.\\d+)?)");
            Matcher var5 = var4.matcher(var21);
            if (var21.contains("Вы успешно телепортировались рядом с игроком") && var5.find() && (Boolean)this.booleanSetting4.getObject()) {
               String var6 = var5.group(1);
               String var7 = var5.group(2);
               String var8 = var5.group(4);
               client.getNetworkHandler().sendChatMessage(".gps player " + var6 + " " + var7 + " " + var8);
            }

            Text var22 = var2.content();
            String var23 = var22.getString();
            String var24 = "ʟᴏɴʏɢʀɪᴇꜰ › Игрок ";
            String var9 = " ищет себе соперника!";
            if ((Boolean)this.booleanSetting3.getObject() && var23.contains("Пример:")) {
               try {
                  String var10 = var23.split("Пример:")[1].replace("?", "").trim();
                  double var11;
                  if (!var10.contains("x¹") && !var10.contains("x²") && !var10.contains("x³") && !var10.contains("x⁴") && !var10.contains("x⁵") && !var10.contains("^")) {
                     var11 = this.calculateValue04(var10);
                  } else {
                     String var13 = var10.split(",")[0].trim();
                     int var14 = this.calculateValue02(var13);
                     double var15 = this.calculateValue03(var13);
                     double var17 = Math.pow(var15, 1.0 / (double)var14);
                     int var19 = this.calculateValue02(var10.split(",")[1]);
                     var11 = Math.pow(var17, (double)var19);
                  }

                  client.getNetworkHandler().sendChatMessage(String.format(Locale.US, "%.0f", !var23.contains("sin") && !var23.contains("cos") ? var11 : var11 + 1.0));
               } catch (Exception var20) {
                  System.out.println("[LonyHelper] Ошибка авто-примера: " + var20.getMessage());
               }
            }

            if (var23.startsWith(" §6> §7") && (Boolean)this.booleanSetting2.getObject()) {
               String[] var25 = var23.split(" ");
               if (var25.length >= 3) {
                  String var28 = var25[2].replace("§7", "");
                  Text var12 = this.createText01(var28);
                  if (var12 != null && !var12.getString().isEmpty()) {
                     Text var35 = this.createText02(var22, var12, var28);
                     MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(var35);
                     e.cancel();
                     return;
                  }
               }
            }

            if ((Boolean)this.booleanSetting5.getObject()) {
               Screen var29 = client.currentScreen;
               if (var29 instanceof GenericContainerScreen) {
                  GenericContainerScreen var26 = (GenericContainerScreen)var29;
                  if (var26.getTitle().getString().contains("Поиск поединка") && var21.contains("ʟᴏɴʏɢʀɪᴇꜰ › Игрок ") && var21.contains("ищет себе соперника!")) {
                     String var30 = var23.substring("ʟᴏɴʏɢʀɪᴇꜰ › Игрок ".length(), var23.indexOf(" ищет себе соперника!")).replaceAll("^\\s+", "");
                     if (!var30.isEmpty()) {
                        Text var32 = this.createText01(var30);
                        if (var32 != null && !var32.getString().isEmpty()) {
                           Text var34 = this.createText02(var22, var32, var30);
                           if (var34.getString().contains("ᴘʟᴀʏᴇʀ") && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Игрок").getObject() || var34.getString().contains("ʟᴇɢᴇɴᴅᴀ") && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Легенда").getObject() || var34.getString().contains("ᴘʜᴏᴇɴɪx") && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Феникс").getObject() || var34.getString().contains("ɪᴍᴘᴇʀᴀᴛᴏʀ") && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Император").getObject() || var34.getString().contains("ᴘʀᴀᴠɪᴛᴇʟ") && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Правитель").getObject() || var34.getString().contains("ᴘᴏᴠᴇʟɪᴛᴇʟ") && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Повелитель").getObject() || var34.getString().contains("ᴅ.ᴀᴅᴍɪɴ") && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Д.Админ").getObject() || var34.getString().contains("ᴏᴠᴇʀʟᴏʀᴅ") && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Оверлорд").getObject() || var34.getString().contains("ᴇᴛᴇʀɴɪᴛʏ") && (Boolean)this.multiBooleanSetting.createBooleanSetting01("Этернити").getObject()) {
                              client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, 20, 0, SlotActionType.PICKUP, client.player);
                           }
                        }
                     }
                  }
               }
            }

            if (var23.startsWith("ʟᴏɴʏɢʀɪᴇꜰ › Игрок ") && var23.contains(" ищет себе соперника!") && (Boolean)this.booleanSetting.getObject()) {
               String var27 = var23.substring("ʟᴏɴʏɢʀɪᴇꜰ › Игрок ".length(), var23.indexOf(" ищет себе соперника!")).replaceAll("^\\s+", "");
               if (!var27.isEmpty()) {
                  Text var31 = this.createText01(var27);
                  if (var31 != null && !var31.getString().isEmpty()) {
                     Text var33 = this.createText02(var22, var31, var27);
                     MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(var33);
                     e.cancel();
                  }
               }
            }
         }
      }
   }

   public Text createText01(String playerName) {
      ClientPlayNetworkHandler var2 = MinecraftClient.getInstance().getNetworkHandler();
      if (var2 == null) {
         return Text.empty();
      } else {
         for(PlayerListEntry var4 : var2.getPlayerList()) {
            if (var4.getProfile().getName().equalsIgnoreCase(playerName)) {
               Text var5 = var4.getDisplayName();
               if (var5 == null) {
                  return Text.empty();
               }

               String var6 = var5.getString();
               int var7 = calculateValue01(var6, playerName);
               if (var7 == -1) {
                  return Text.empty();
               }

               MutableText var8 = Text.empty();
               int[] var9 = new int[]{0};
               AtomicBoolean var10 = new AtomicBoolean(false);
               this.perform01(var8, var5, var7, var9, var10);
               return var8;
            }
         }

         return Text.empty();
      }
   }

   public static int calculateValue01(String hay, String needle) {
      return hay.toLowerCase(Locale.ROOT).indexOf(needle.toLowerCase(Locale.ROOT));
   }

   public void perform01(MutableText result, Text current, int stopPos, int[] count, AtomicBoolean done) {
      if (!done.get()) {
         TextContent var6 = current.getContent();
         if (var6 instanceof PlainTextContent.Literal) {
            PlainTextContent.Literal var7 = (PlainTextContent.Literal)var6;
            String var8 = var7.string();
            int var9 = var8.length();
            if (count[0] + var9 > stopPos) {
               int var10 = Math.max(0, stopPos - count[0]);
               if (var10 > 0) {
                  result.append(Text.literal(var8.substring(0, var10)).setStyle(current.getStyle()));
               }

               done.set(true);
               return;
            }

            result.append(Text.literal(var8).setStyle(current.getStyle()));
            count[0] += var9;
         }

         for(Text var12 : current.getSiblings()) {
            this.perform01(result, var12, stopPos, count, done);
            if (done.get()) {
               return;
            }
         }

      }
   }

   public Text createText02(Text original, Text prefix, String playerName) {
      String var4 = original.getString();
      int var5 = calculateValue01(var4, playerName);
      if (var5 == -1) {
         return original;
      } else {
         MutableText var6 = Text.empty();
         int[] var7 = new int[]{0};
         AtomicInteger var8 = new AtomicInteger(playerName.length());
         AtomicBoolean var9 = new AtomicBoolean(false);
         this.perform02(var6, original, prefix, playerName, var5, var7, var8, var9);
         return var6;
      }
   }

   public void perform02(MutableText result, Text current, Text prefix, String playerName, int targetPos, int[] count, AtomicInteger toSkip, AtomicBoolean inserted) {
      TextContent var9 = current.getContent();
      if (var9 instanceof PlainTextContent.Literal var10) {
         String var11 = var10.string();
         int var12 = var11.length();
         if (!inserted.get()) {
            if (count[0] + var12 < targetPos) {
               result.append(Text.literal(var11).setStyle(current.getStyle()));
            } else {
               int var13 = Math.max(0, targetPos - count[0]);
               String var14 = var11.substring(0, var13);
               String var15 = var11.substring(var13);
               if (var15.startsWith(" ")) {
                  var15 = var15.substring(1);
               }

               if (!var14.isEmpty()) {
                  result.append(Text.literal(var14).setStyle(current.getStyle()));
               }

               result.append(prefix);
               if (!var15.isEmpty()) {
                  result.append(Text.literal(var15).setStyle(current.getStyle()));
               }

               inserted.set(true);
            }
         } else {
            result.append(Text.literal(var11).setStyle(current.getStyle()));
         }

         count[0] += var12;
      }

      for(Text var17 : current.getSiblings()) {
         this.perform02(result, var17, prefix, playerName, targetPos, count, (AtomicInteger)null, inserted);
      }

   }

   public int calculateValue02(String s) {
      s = s.replaceAll("\\s+", "");
      if (s.contains("⁰")) {
         return 0;
      } else if (s.contains("¹")) {
         return 1;
      } else if (s.contains("²")) {
         return 2;
      } else if (s.contains("³")) {
         return 3;
      } else if (s.contains("⁴")) {
         return 4;
      } else if (s.contains("⁵")) {
         return 5;
      } else if (s.contains("⁶")) {
         return 6;
      } else if (s.contains("⁷")) {
         return 7;
      } else if (s.contains("⁸")) {
         return 8;
      } else if (s.contains("⁹")) {
         return 9;
      } else {
         return s.matches(".*\\^(\\d+).*") ? Integer.parseInt(s.replaceAll(".*\\^(\\d+).*", "$1")) : 1;
      }
   }

   public double calculateValue03(String s) {
      s = s.replaceAll(",", ".");
      String[] var2 = s.split("=");
      return var2.length < 2 ? 0.0 : Double.parseDouble(var2[1].replaceAll("[^0-9.\\-]", ""));
   }

   public double calculateValue04(final String expr) {
      expr = expr.replaceAll(",", ".").replaceAll("\\s+", "");
      expr = expr.replace("⁰", "^0").replace("¹", "^1").replace("²", "^2").replace("³", "^3").replace("⁴", "^4").replace("⁵", "^5").replace("⁶", "^6").replace("⁷", "^7").replace("⁸", "^8").replace("⁹", "^9");

      try {
         return ((<undefinedtype>)(new Object() {
            public int index = -1;
            public int index2;

            public void getIndex() {
               this.index2 = ++this.index < expr.length() ? expr.charAt(this.index) : -1;
            }

            public boolean isIndex2(int charToEat) {
               while(this.index2 == 32) {
                  this.getIndex();
               }

               if (this.index2 == charToEat) {
                  this.getIndex();
                  return true;
               } else {
                  return false;
               }
            }

            public double getIndex() {
               this.getIndex();
               double var1 = this.calculateValue01();
               if (this.index < expr.length()) {
                  throw new RuntimeException("Неожиданный символ: " + (char)this.index2);
               } else {
                  return var1;
               }
            }

            public double calculateValue01() {
               double var1 = this.calculateValue02();

               while(true) {
                  while(!this.isIndex2(43)) {
                     if (!this.isIndex2(45)) {
                        return var1;
                     }

                     var1 -= this.calculateValue02();
                  }

                  var1 += this.calculateValue02();
               }
            }

            public double calculateValue02() {
               double var1 = this.getIndex2();

               while(true) {
                  while(!this.isIndex2(42)) {
                     if (!this.isIndex2(47)) {
                        return var1;
                     }

                     var1 /= this.getIndex2();
                  }

                  var1 *= this.getIndex2();
               }
            }

            public double getIndex2() {
               if (this.isIndex2(43)) {
                  return this.getIndex2();
               } else if (this.isIndex2(45)) {
                  return -this.getIndex2();
               } else {
                  int var3 = this.index;
                  double var1;
                  if (this.isIndex2(40)) {
                     var1 = this.calculateValue01();
                     this.isIndex2(41);
                  } else if ((this.index2 < 48 || this.index2 > 57) && this.index2 != 46) {
                     if (!Character.isLetter(this.index2)) {
                        throw new RuntimeException("Неожиданное: " + (char)this.index2);
                     }

                     while(Character.isLetter(this.index2)) {
                        this.getIndex();
                     }

                     String var4 = expr.substring(var3, this.index);
                     var1 = this.getIndex2();
                     switch (var4.toLowerCase()) {
                        case "sin" -> var1 = Math.sin(Math.toRadians(var1));
                        case "cos" -> var1 = Math.cos(Math.toRadians(var1));
                        case "tan" -> var1 = Math.tan(Math.toRadians(var1));
                        case "ln" -> var1 = Math.log(var1);
                        case "log" -> var1 = Math.log10(var1);
                        default -> throw new RuntimeException("Неизвестная функция: " + var4);
                     }
                  } else {
                     while(this.index2 >= 48 && this.index2 <= 57 || this.index2 == 46) {
                        this.getIndex();
                     }

                     var1 = Double.parseDouble(expr.substring(var3, this.index));
                  }

                  if (this.isIndex2(176)) {
                  }

                  if (this.isIndex2(94)) {
                     var1 = Math.pow(var1, this.getIndex2());
                  }

                  return var1;
               }
            }
         })).getIndex();
      } catch (Exception var3) {
         System.out.println("[LonyHelper] Ошибка evalMathExpression: " + var3.getMessage());
         return 0.0;
      }
   }
}
