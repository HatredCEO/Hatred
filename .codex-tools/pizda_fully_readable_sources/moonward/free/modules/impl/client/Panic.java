package moonward.free.modules.impl.client;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.KeyboardEvent;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.settings.api.Bind;
import moonward.free.modules.settings.impl.BindSetting;
import moonward.free.utils.network.ChatUtil;

public class Panic extends Module {
   public final BindSetting bindSetting = new BindSetting("Кнопка возврата", new Bind(-1, false));
   public final List<Module> list = new ArrayList();

   public Panic() {
      super("Panic", ModuleCategory.CLIENT);
   }

   public void onEnable() {
      super.onEnable();
      if (((Bind)this.bindSetting.getObject()).isIndex()) {
         ChatUtil.sendClientMessage("Кнопка возврата не забинжена!");
         this.setEnabled(false);
      } else {
         Moonward.instance.panic = true;
         if (!isInputBlocked()) {
            ChatUtil.sendClientMessage("Через 10 секунд клиент анхукнется и очистится чат, нажмите PAGE_DOWN чтобы вернуть клиент.");

            for(Module var2 : Moonward.instance.moduleManager.getList()) {
               if (var2 != this && var2.isEnabled()) {
                  this.list.add(var2);
                  var2.setEnabled(false);
               }
            }

            (new Thread(() -> {
               try {
                  Thread.sleep(10000L);
               } catch (Exception var9) {
                  var9.printStackTrace();
               }

               client.inGameHud.getChatHud().clear(false);

               try {
                  if (!Moonward.instance.waypointManager.isWaypoint()) {
                     Moonward.instance.waypointManager.setWaypoint();
                  }

                  if (!Moonward.instance.waypointManager.isWaypoint2()) {
                     Moonward.instance.waypointManager.setWaypoint2();
                  }

                  File var0 = new File(String.valueOf(client.runDirectory) + "/logs/latest.log");
                  if (!var0.exists()) {
                     return;
                  }

                  FileInputStream var1 = new FileInputStream(var0);
                  BufferedReader var2 = new BufferedReader(new InputStreamReader(var1, StandardCharsets.UTF_8));
                  ArrayList var3 = new ArrayList();

                  String var4;
                  while((var4 = var2.readLine()) != null) {
                     if (!var4.contains("Javelin")) {
                        var3.add(var4);
                     }
                  }

                  var1.close();

                  try {
                     BufferedWriter var5 = new BufferedWriter(new FileWriter(var0, StandardCharsets.UTF_8));

                     try {
                        for(String var7 : var3) {
                           var5.write(var7 + "\n");
                        }
                     } catch (Throwable var10) {
                        try {
                           var5.close();
                        } catch (Throwable var8) {
                           var10.addSuppressed(var8);
                        }

                        throw var10;
                     }

                     var5.close();
                  } catch (Exception var11) {
                  }
               } catch (Exception var12) {
               }

            })).start();
         }
      }
   }

   @EventHandler
   public void getBindSetting(MouseButtonEvent e) {
      if (!isInputBlocked()) {
         if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex() && ((Bind)this.bindSetting.getObject()).isFlag() && e.getIndex2() == 1 && Moonward.instance.panic) {
            for(Module var3 : this.list) {
               if (var3 != this && !var3.isEnabled()) {
                  var3.setEnabled(true);
               }
            }

            this.list.clear();
            ChatUtil.sendClientMessage("Клиент успешно возвращен.");
            Moonward.instance.panic = false;
            this.setEnabled(false);
         }

      }
   }

   @EventHandler
   public void getBindSetting(KeyboardEvent e) {
      if (!isInputBlocked()) {
         if (e.getIndex() == ((Bind)this.bindSetting.getObject()).getIndex() && !((Bind)this.bindSetting.getObject()).isFlag() && e.getIndex2() == 1 && Moonward.instance.panic) {
            for(Module var3 : this.list) {
               if (var3 != this && !var3.isEnabled()) {
                  var3.setEnabled(true);
               }
            }

            this.list.clear();
            ChatUtil.sendClientMessage("Клиент успешно возвращен.");
            Moonward.instance.panic = false;
            this.setEnabled(false);
         }

      }
   }
}
