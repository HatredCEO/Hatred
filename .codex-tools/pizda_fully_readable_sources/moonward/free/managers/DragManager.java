package moonward.free.managers;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.hud.HudElement;
import moonward.free.hud.impl.Coords;
import moonward.free.hud.impl.Keybinds;
import moonward.free.hud.impl.Potions;
import moonward.free.hud.impl.StaffList;
import moonward.free.hud.impl.TargetHud;
import moonward.free.hud.impl.TotemCounter;
import moonward.free.hud.impl.Watermark;
import moonward.free.hud.windows.HudWindow01;
import moonward.free.modules.api.Module;
import moonward.free.modules.settings.Setting;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.math.MathUtil02;
import net.minecraft.client.gui.screen.ChatScreen;

public class DragManager implements MinecraftAccess {
   public HudElement hudElement;
   public final List<HudElement> list = new ArrayList();
   public HudWindow01 hudWindow01;

   public DragManager() {
      Moonward.instance.eventHandler.subscribe(this);
      this.getList(new Watermark(), new TargetHud(), new Keybinds(), new StaffList(), new TotemCounter(), new Potions(), new Coords());

      for(HudElement var2 : this.list) {
         try {
            for(Field var6 : var2.getClass().getDeclaredFields()) {
               if (Setting.class.isAssignableFrom(var6.getType())) {
                  var6.setAccessible(true);
                  Setting var7 = (Setting)var6.get(var2);
                  if (var7 != null && !var2.getSettings().contains(var7)) {
                     var2.getSettings().add(var7);
                  }
               }
            }
         } catch (Exception var8) {
         }
      }

   }

   @EventHandler(
      priority = -200
   )
   public void getHudWindow01(HudRenderEvent e) {
      if (!Module.isInputBlocked()) {
         if (this.hudWindow01 != null) {
            if (!(client.currentScreen instanceof ChatScreen)) {
               this.hudWindow01.getAnimation();
            }

            if (this.hudWindow01.isAnimation()) {
               this.hudWindow01 = null;
               return;
            }

            this.hudWindow01.getAnimation(e.getDrawContext(), this.calculateValue01(), this.calculateValue02());
         }

      }
   }

   @EventHandler
   public void getHudWindow01(MouseButtonEvent e) {
      if (client.currentScreen instanceof ChatScreen && !Module.isInputBlocked()) {
         if (e.getIndex2() == 1) {
            if (this.hudWindow01 != null) {
               if (MathUtil02.checkCondition01(this.hudWindow01.getFloatValue(), this.hudWindow01.getFloatValue2(), this.hudWindow01.getFloatValue3(), this.hudWindow01.getList2(), (float)this.calculateValue01(), (float)this.calculateValue02())) {
                  this.hudWindow01.getList2((double)this.calculateValue01(), (double)this.calculateValue02(), e.getIndex());
                  return;
               }

               this.hudWindow01.getAnimation();
            }

            if (e.getIndex() == 1) {
               for(HudElement var3 : this.list) {
                  if (var3.getHudWindow01() != null) {
                     if (var3.getSettings().size() == 1) {
                        return;
                     }

                     var3.getHudWindow01().getAnimation();
                  }
               }
            }
         }

      }
   }

   public int calculateValue01() {
      return (int)(client.mouse.getX() / client.getWindow().getScaleFactor());
   }

   public int calculateValue02() {
      return (int)(client.mouse.getY() / client.getWindow().getScaleFactor());
   }

   public void getList(HudElement... element) {
      this.list.addAll(List.of(element));
   }

   @Generated
   public HudElement getHudElement() {
      return this.hudElement;
   }

   @Generated
   public List<HudElement> getList() {
      return this.list;
   }

   @Generated
   public HudWindow01 getHudWindow01() {
      return this.hudWindow01;
   }

   @Generated
   public void setHudElement(HudElement currentDragging) {
      this.hudElement = currentDragging;
   }

   @Generated
   public void setHudWindow01(HudWindow01 window) {
      this.hudWindow01 = window;
   }
}
