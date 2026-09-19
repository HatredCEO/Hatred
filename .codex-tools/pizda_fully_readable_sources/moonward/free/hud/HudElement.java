package moonward.free.hud;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import meteordevelopment.orbit.EventHandler;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderEvent;
import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.api.events.impl.MouseButtonEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.hud.windows.HudWindow01;
import moonward.free.modules.api.Module;
import moonward.free.modules.api.ModuleCategory;
import moonward.free.modules.impl.render.HUD;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.FloatRange;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.modules.settings.impl.RangeSetting;
import moonward.free.utils.animations.Animation;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import net.minecraft.client.gui.screen.ChatScreen;

public abstract class HudElement extends Module {
   public final RangeSetting rangeSetting = new RangeSetting("Position", new FloatRange(0.0F, 0.0F));
   public final Animation animation;
   public final Animation animation2;
   public float floatValue;
   public float floatValue2;
   public float floatValue3;
   public float floatValue4;
   public boolean flag;
   public boolean flag2;
   public final List<Setting<?>> list;
   public HudWindow01 hudWindow01;

   public HudElement(String name) {
      super(name, ModuleCategory.HUD);
      this.animation = new Animation(300L, 1.0, false, Easing.VALUE_33);
      this.animation2 = new Animation(300L, 1.0, false, Easing.VALUE_30);
      this.list = new ArrayList();
      this.list.add(this.rangeSetting);
      this.setEnabled(true);
   }

   @EventHandler
   public void setFlag2(PlayerMotionEvent e) {
      if (!(client.currentScreen instanceof ChatScreen)) {
         this.flag2 = false;
         this.flag = false;
         Moonward.instance.hudManager.setHudElement((HudElement)null);
      }

   }

   @EventHandler(
      priority = 200
   )
   public void getAnimation(HudRenderPostEvent e) {
      if (!isInputBlocked()) {
         this.animation.getFlag(MathUtil02.checkCondition01(this.getRangeSetting(), this.getRangeSetting2(), this.getFloatValue3(), this.getFloatValue4(), (float)this.calculateValue01(), (float)this.calculateValue02()) && this.hudWindow01 == null || this.flag2 || this.flag);
         if (this.flag2 && client.currentScreen instanceof ChatScreen) {
            if (!this.flag && MathUtil02.checkCondition01(this.getRangeSetting(), this.getRangeSetting2(), this.getFloatValue3(), this.getFloatValue4(), (float)this.calculateValue01(), (float)this.calculateValue02())) {
               if (Moonward.instance.hudManager.getHudElement() != null && Moonward.instance.hudManager.getHudElement() != this) {
                  Moonward.instance.hudManager.getHudElement().setFlag(false);
                  Moonward.instance.hudManager.getHudElement().setFlag2(false);
               }

               this.floatValue = (float)this.calculateValue01() - this.getRangeSetting();
               this.floatValue2 = (float)this.calculateValue02() - this.getRangeSetting2();
               this.flag = true;
               Moonward.instance.hudManager.setHudElement(this);
            }

            if (this.flag) {
               float var2 = Math.min(Math.max((float)this.calculateValue01() - this.floatValue, 0.0F), (float)client.getWindow().getScaledWidth() - this.floatValue3);
               float var3 = Math.min(Math.max((float)this.calculateValue02() - this.floatValue2, 0.0F), (float)client.getWindow().getScaledHeight() - this.floatValue4);
               ((FloatRange)this.rangeSetting.getObject()).setFloatValue(var2 / (float)client.getWindow().getScaledWidth());
               ((FloatRange)this.rangeSetting.getObject()).setFloatValue2(var3 / (float)client.getWindow().getScaledHeight());
            }
         } else {
            this.flag = false;
         }

         if (client.currentScreen instanceof ChatScreen) {
            float var9 = 8.0F;
            float var10 = 2.0F;
            int var4 = RenderUtil01.calculateValue08(RenderUtil01.calculateValue31(), (int)(255.0F * this.animation.getTimestamp()));
            float var5 = this.getRangeSetting() - 2.0F;
            float var6 = this.getRangeSetting2() - 2.0F;
            float var7 = this.getFloatValue3() + 4.0F;
            float var8 = this.getFloatValue4() + 4.0F;
            RenderUtil02.render01(var5, var6, var9, var10, 0.0F, var4);
            RenderUtil02.render01(var5, var6, var10, var9, 0.0F, var4);
            RenderUtil02.render01(var5 + var7 - var9, var6, var9, var10, 0.0F, var4);
            RenderUtil02.render01(var5 + var7 - var10, var6, var10, var9, 0.0F, var4);
            RenderUtil02.render01(var5, var6 + var8 - var10, var9, var10, 0.0F, var4);
            RenderUtil02.render01(var5, var6 + var8 - var9, var10, var9, 0.0F, var4);
            RenderUtil02.render01(var5 + var7 - var9, var6 + var8 - var10, var9, var10, 0.0F, var4);
            RenderUtil02.render01(var5 + var7 - var10, var6 + var8 - var9, var10, var9, 0.0F, var4);
         }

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
   public void getAnimation2(HudRenderEvent e) {
      if (!isInputBlocked()) {
         HUD var2 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         if (var2 != null) {
            BooleanSetting var3 = var2.getMap(this.getName());
            boolean var4 = var3 == null || (Boolean)var3.getObject();
            this.animation2.getFlag(var2.isEnabled() && var4);
         }
      }
   }

   @EventHandler
   public void setFlag2(MouseButtonEvent e) {
      if (client.currentScreen instanceof ChatScreen && !isInputBlocked()) {
         if (e.getIndex2() == 0) {
            this.flag2 = false;
            this.flag = false;
            Moonward.instance.hudManager.setHudElement((HudElement)null);
         } else if (e.getIndex2() == 1) {
            if (e.getIndex() == 0 && MathUtil02.checkCondition01(this.getRangeSetting(), this.getRangeSetting2(), this.getFloatValue3(), this.getFloatValue4(), (float)this.calculateValue01(), (float)this.calculateValue02()) && Moonward.instance.hudManager.getHudElement() == null) {
               this.flag2 = true;
            }

            if (this.hudWindow01 != null) {
               if (MathUtil02.checkCondition01(this.hudWindow01.getFloatValue(), this.hudWindow01.getFloatValue2(), this.hudWindow01.getFloatValue3(), this.hudWindow01.getList2(), (float)this.calculateValue01(), (float)this.calculateValue02())) {
                  this.hudWindow01.getList2((double)this.calculateValue01(), (double)this.calculateValue02(), e.getIndex());
                  return;
               }

               this.hudWindow01.getAnimation();
            }

            if (e.getIndex() == 1) {
            }
         }

      }
   }

   public float getRangeSetting() {
      return (float)client.getWindow().getScaledWidth() * ((FloatRange)this.rangeSetting.getObject()).getFloatValue();
   }

   public float getRangeSetting2() {
      return (float)client.getWindow().getScaledHeight() * ((FloatRange)this.rangeSetting.getObject()).getFloatValue2();
   }

   public int calculateValue01() {
      return (int)(client.mouse.getX() / client.getWindow().getScaleFactor());
   }

   public int calculateValue02() {
      return (int)(client.mouse.getY() / client.getWindow().getScaleFactor());
   }

   public void setFloatValue3(float x, float y, float width, float height) {
      this.floatValue3 = width;
      this.floatValue4 = height;
   }

   public void setFloatValue3(float width, float height) {
      this.floatValue3 = width;
      this.floatValue4 = height;
   }

   public boolean isAnimation2() {
      return this.animation2.getTimestamp() <= 0.0F;
   }

   public void perform01(float x, float y, float width, float height, float radius, float animAlpha) {
      if (!(animAlpha <= 0.0F)) {
         int var7 = (int)(255.0F * animAlpha);
         int var8 = (int)(75.0F * animAlpha);
         int var9 = RenderUtil01.calculateValue06(35, 35, 35, (double)var8);
         int var10 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue31(), var8);
         int var11 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue33(), var8);
         RenderUtil02.render07(x, y, width, height, radius, 15.0F, RenderUtil01.calculateValue36(RenderUtil01.calculateValue06(155, 155, 155, 255.0), var7));
      }
   }

   public void onEnable() {
      super.onEnable();
   }

   public void onDisable() {
      super.onDisable();
   }

   public abstract void perform02();

   @Generated
   public RangeSetting getRangeSetting() {
      return this.rangeSetting;
   }

   @Generated
   public Animation getAnimation() {
      return this.animation;
   }

   @Generated
   public Animation getAnimation2() {
      return this.animation2;
   }

   @Generated
   public float getFloatValue() {
      return this.floatValue;
   }

   @Generated
   public float getFloatValue2() {
      return this.floatValue2;
   }

   @Generated
   public float getFloatValue3() {
      return this.floatValue3;
   }

   @Generated
   public float getFloatValue4() {
      return this.floatValue4;
   }

   @Generated
   public boolean isFlag() {
      return this.flag;
   }

   @Generated
   public boolean isFlag2() {
      return this.flag2;
   }

   @Generated
   public List<Setting<?>> getSettings() {
      return this.list;
   }

   @Generated
   public HudWindow01 getHudWindow01() {
      return this.hudWindow01;
   }

   @Generated
   public void setFloatValue(float dragX) {
      this.floatValue = dragX;
   }

   @Generated
   public void setFloatValue2(float dragY) {
      this.floatValue2 = dragY;
   }

   @Generated
   public void setFloatValue3(float width) {
      this.floatValue3 = width;
   }

   @Generated
   public void setFloatValue4(float height) {
      this.floatValue4 = height;
   }

   @Generated
   public void setFlag(boolean dragging) {
      this.flag = dragging;
   }

   @Generated
   public void setFlag2(boolean button) {
      this.flag2 = button;
   }

   @Generated
   public void setHudWindow01(HudWindow01 window) {
      this.hudWindow01 = window;
   }
}
