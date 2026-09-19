package moonward.free.hud.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.hud.HudAnchor;
import moonward.free.hud.HudElement;
import moonward.free.modules.api.Module;
import moonward.free.modules.impl.render.HUD;
import moonward.free.modules.settings.Setting;
import moonward.free.modules.settings.api.FloatRange;
import moonward.free.modules.settings.impl.BooleanSetting;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.RenderUtil07;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.render.fonts.Font02;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.resource.language.I18n;

public class Keybinds extends HudElement {
   public long timestamp = System.currentTimeMillis();
   public float floatValue = 0.0F;
   public final InfinityAnimation infinityAnimation;
   public final InfinityAnimation infinityAnimation2;
   public final InfinityAnimation infinityAnimation3;
   public final InfinityAnimation infinityAnimation4;
   public final InfinityAnimation infinityAnimation5;

   public Keybinds() {
      super("Keybinds");
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_30);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_30);
      this.infinityAnimation3 = new InfinityAnimation(Easing.VALUE_30);
      this.infinityAnimation4 = new InfinityAnimation(Easing.VALUE_30);
      this.infinityAnimation5 = new InfinityAnimation(Easing.VALUE_30);
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue(0.5F);
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue2(0.05F);
   }

   public void getAnimation(HudRenderPostEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         ArrayList var2 = new ArrayList();
         ArrayList var3 = new ArrayList();

         for(Module var5 : Moonward.instance.moduleManager.getList()) {
            if (var5.getBind().getIndex() != -1 && var5.getToggleAnimation().getTimestamp() > 0.0F) {
               var2.add(var5);
            }

            for(Setting var7 : var5.getSettings()) {
               if (var7 instanceof BooleanSetting) {
                  BooleanSetting var8 = (BooleanSetting)var7;
                  if (!var8.bind.isIndex() && var8.infinityAnimation.getDoubleValue3() > 0.0F) {
                     var3.add(var8);
                  }
               }
            }
         }

         HUD var9 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         if (var9 != null && var9.settingGroup.getObject() == HudAnchor.VALUE_2) {
            this.getInfinityAnimation(e, var2, var3);
         } else {
            this.getInfinityAnimation3(e, var2, var3);
         }

         super.getAnimation(e);
      }
   }

   public void perform02() {
   }

   public void getInfinityAnimation3(HudRenderPostEvent e, List<Module> activeModules, List<BooleanSetting> activeOptions) {
      float var4 = this.getRangeSetting();
      float var5 = this.getRangeSetting2();
      float var6 = 55.0F;
      float var7 = 17.0F;
      boolean var8 = !activeModules.isEmpty() || !activeOptions.isEmpty();
      boolean var9 = client.currentScreen instanceof ChatScreen;
      if (!var8 && !var9) {
         this.infinityAnimation3.setTimestamp(0.0, 200L);
      } else {
         this.infinityAnimation3.setTimestamp(1.0, 200L);
      }

      float var10 = this.infinityAnimation3.getDoubleValue3();
      if (var10 <= 0.05F) {
         this.setFloatValue3(var4, var5, 0.0F, 0.0F);
      } else {
         float var11 = 0.0F;

         for(Module var13 : activeModules) {
            float var14 = var13.getToggleAnimation().getTimestamp();
            if (!(var14 <= 0.001F) && var13.getBind().getIndex() != -1) {
               float var15 = Font01.fontRenderer4.getWidth(var13.getBind().getIndex(), 7.25F);
               var11 = Math.max(var11, var15);
            }
         }

         for(BooleanSetting var28 : activeOptions) {
            float var32 = var28.infinityAnimation.getDoubleValue3();
            if (!(var32 <= 0.001F) && !var28.bind.isIndex()) {
               float var36 = Font01.fontRenderer4.getWidth(var28.bind.getIndex(), 7.25F);
               var11 = Math.max(var11, var36);
            }
         }

         this.infinityAnimation4.setTimestamp((double)var11, 170L);

         for(Module var29 : activeModules) {
            float var33 = var29.getToggleAnimation().getTimestamp();
            if (!(var33 <= 0.001F) && var29.getBind().getIndex() != -1) {
               var7 += 10.25F * Math.min(1.0F, var33);
               String var37 = var29.getBind().getIndex();
               String var16 = var29.getName();
               float var17 = Font01.fontRenderer4.getWidth(var16, 6.75F) + Font01.fontRenderer4.getWidth(var37, 7.25F) + 30.0F;
               var6 = Math.max(var6, var17);
            }
         }

         for(BooleanSetting var30 : activeOptions) {
            float var34 = var30.infinityAnimation.getDoubleValue3();
            if (!(var34 <= 0.001F) && !var30.bind.isIndex()) {
               var7 += 10.25F * Math.min(1.0F, var34);
               String var38 = var30.bind.getIndex();
               String var41 = I18n.translate(var30.getText(), new Object[0]);
               float var44 = Font01.fontRenderer4.getWidth(var41, 6.75F) + Font01.fontRenderer4.getWidth(var38, 7.25F) + 30.0F;
               var6 = Math.max(var6, var44);
            }
         }

         this.infinityAnimation2.setTimestamp((double)var6, 200L);
         float var27 = this.infinityAnimation2.getDoubleValue3();
         this.perform01(var4, var5, var27, var7, 4.0F, var10);
         int var31 = (int)Math.min(255.0F, Math.max(0.0F, 255.0F * var10));
         RenderUtil02.render33(Font01.fontRenderer9.getFont(10.0F), "\ue2e2", var4 + 4.0F, var5 + 4.0F, RenderUtil01.calculateValue36(RenderUtil01.calculateValue31(), var31));
         RenderUtil02.render33(Font01.fontRenderer2.getFont(7.85F), " Hotkeys", var4 + 14.0F, var5 + 4.0F, RenderUtil01.calculateValue06(222, 222, 222, (double)var31));
         float var35 = var5 + 12.5F;

         for(Module var42 : activeModules) {
            float var45 = var42.getToggleAnimation().getTimestamp();
            if (!(var45 <= 0.001F) && var42.getBind().getIndex() != -1) {
               float var18 = 10.25F * Math.min(1.0F, var45);
               int var19 = (int)(255.0F * var45 * var10);
               if (var19 < 5) {
                  var35 += var18;
               } else {
                  String var20 = "[" + var42.getBind().getIndex() + "]";
                  String var21 = var42.getName();
                  float var22 = var18 / 2.0F - 3.0F;
                  RenderUtil02.render33(Font01.fontRenderer4.getFont(7.0F), var21, var4 + 4.0F, var35 + var22, RenderUtil01.calculateValue06(222, 222, 222, (double)var19));
                  float var23 = var4 + var27 - 5.5F - this.infinityAnimation4.getDoubleValue3() - Font01.fontRenderer4.getWidth(var20, 7.25F) / 2.0F + this.infinityAnimation4.getDoubleValue3() / 2.0F - 0.25F;
                  RenderUtil02.render33(Font01.fontRenderer4.getFont(7.0F), var20, var23, var35 + var22, RenderUtil01.calculateValue06(222, 222, 222, (double)var19));
                  var35 += var18;
               }
            }
         }

         for(BooleanSetting var43 : activeOptions) {
            float var46 = var43.infinityAnimation.getDoubleValue3();
            if (!(var46 <= 0.001F) && !var43.bind.isIndex()) {
               float var47 = 10.25F * Math.min(1.0F, var46);
               int var48 = (int)(255.0F * var46 * var10);
               if (var48 < 5) {
                  var35 += var47;
               } else {
                  String var49 = "[" + var43.bind.getIndex() + "]";
                  String var50 = I18n.translate(var43.getText(), new Object[0]);
                  float var51 = var47 / 2.0F - 3.0F;
                  RenderUtil02.render33(Font01.fontRenderer4.getFont(7.0F), var50, var4 + 4.0F, var35 + var51, RenderUtil01.calculateValue06(222, 222, 222, (double)var48));
                  float var52 = var4 + var27 - 5.5F - this.infinityAnimation4.getDoubleValue3() - Font01.fontRenderer4.getWidth(var49, 7.25F) / 2.0F + this.infinityAnimation4.getDoubleValue3() / 2.0F - 0.25F;
                  RenderUtil02.render33(Font01.fontRenderer4.getFont(7.0F), var49, var52, var35 + var51, RenderUtil01.calculateValue06(222, 222, 222, (double)var48));
                  var35 += var47;
               }
            }
         }

         this.setFloatValue3(var4, var5, var27, var7);
      }
   }

   public void getInfinityAnimation(HudRenderPostEvent e, List<Module> activeModules, List<BooleanSetting> activeOptions) {
      float var4 = this.getRangeSetting();
      float var5 = this.getRangeSetting2();
      boolean var6 = !activeModules.isEmpty() || !activeOptions.isEmpty();
      boolean var7 = client.currentScreen instanceof ChatScreen;
      this.infinityAnimation.setTimestamp(!var6 && !var7 ? 0.0 : 1.0, 200L);
      float var8 = this.animation2.getTimestamp() * this.infinityAnimation.getDoubleValue3();
      if (var8 <= 0.05F) {
         this.setFloatValue3(var4, var5, 0.0F, 0.0F);
      } else {
         long var9 = System.currentTimeMillis();
         float var11 = (float)(var9 - this.timestamp) / 1000.0F;
         this.timestamp = var9;
         this.floatValue += 0.15F * var11;
         if (this.floatValue > 1.0F) {
            --this.floatValue;
         }

         activeModules.sort(Comparator.comparing((m) -> m.getName().toLowerCase()));
         activeOptions.sort(Comparator.comparing((b) -> I18n.translate(b.getText(), new Object[0]).toLowerCase()));
         float var12 = 0.0F;
         float var13 = 65.0F;
         float var14 = 7.0F;

         for(Module var16 : activeModules) {
            float var17 = var16.getToggleAnimation().getTimestamp();
            if (!(var17 <= 0.01F)) {
               var12 += 10.0F * var17;
               String var18 = var16.getName().toLowerCase();
               String var19 = "[" + var16.getBind().getIndex() + "]";
               float var20 = Font01.fontRenderer2.getWidth(var18, var14) + Font01.fontRenderer2.getWidth(var19, var14) + 14.0F;
               if (var20 > var13) {
                  var13 = var20;
               }
            }
         }

         for(BooleanSetting var42 : activeOptions) {
            float var44 = var42.infinityAnimation.getDoubleValue3();
            if (!(var44 <= 0.01F)) {
               var12 += 10.0F * var44;
               String var46 = I18n.translate(var42.getText(), new Object[0]).toLowerCase();
               String var48 = "[" + var42.bind.getIndex() + "]";
               float var50 = Font01.fontRenderer2.getWidth(var46, var14) + Font01.fontRenderer2.getWidth(var48, var14) + 14.0F;
               if (var50 > var13) {
                  var13 = var50;
               }
            }
         }

         this.infinityAnimation5.setTimestamp((double)var13, 150L);
         float var41 = this.infinityAnimation5.getDoubleValue3();
         float var43 = var12 + 19.0F;
         int var45 = (int)(255.0F * var8);
         RenderUtil02.render01(var4 - 1.0F, var5 - 1.0F, var41 + 2.0F, var43 + 2.0F, 0.0F, RenderUtil01.calculateValue06(28, 28, 28, (double)var45));
         RenderUtil02.render01(var4, var5, var41, var43, 0.0F, RenderUtil01.calculateValue06(47, 48, 46, (double)var45));
         RenderUtil02.render01(var4 + 1.0F, var5 + 1.0F, var41 - 2.0F, var43 - 2.0F, 0.0F, RenderUtil01.calculateValue06(21, 24, 21, (double)var45));
         int[] var47 = RenderUtil07.getValues02(var8);
         int var49 = var47[0];
         int var51 = var47[1];
         int var21 = var47[2];
         int var22 = var47[3];
         int var23 = (int)(60.0F * ((float)var45 / 255.0F));
         int[] var24 = RenderUtil07.getValues01();
         int var25 = RenderUtil01.calculateValue36(var24[0], var23);
         int var26 = RenderUtil01.calculateValue36(var24[1], var23);
         int var27 = RenderUtil01.calculateValue36(var24[0], var23);
         int var28 = RenderUtil01.calculateValue36(var24[1], var23);
         RenderUtil02.render04(var4 + 2.0F, var5 + 2.0F, var41 - 4.0F, 1.5F, 0.0F, 3.0F, var25, var26, var27, var28);
         RenderUtil02.render16(var4 + 2.0F, var5 + 2.0F, var41 - 4.0F, 1.5F, 0.0F, var49, var51, var21, var22);
         int var29 = RenderUtil01.calculateValue06(255, 255, 255, (double)var45);
         RenderUtil02.render33(Font01.fontRenderer10.getFont(7.0F), Font02.text11, var4 + 4.0F, var5 + 5.5F, var29);
         RenderUtil02.render33(Font01.fontRenderer2.getFont(var14), "  Keybinds", var4 + 12.0F, var5 + 5.0F, var29);
         float var30 = var5 + 6.7F;

         for(Module var32 : activeModules) {
            float var33 = var32.getToggleAnimation().getTimestamp();
            if (!(var33 <= 0.01F)) {
               var30 += 10.0F * var33;
               int var34 = (int)(255.0F * var8 * var33);
               int var35 = RenderUtil01.calculateValue06(255, 255, 255, (double)var34);
               int var36 = RenderUtil01.calculateValue06(200, 200, 200, (double)var34);
               String var37 = var32.getName().toLowerCase();
               String var38 = "[" + var32.getBind().getIndex() + "]";
               RenderUtil02.render33(Font01.fontRenderer2.getFont(var14), var37, var4 + 3.55F, var30, var35);
               float var39 = Font01.fontRenderer2.getWidth(var38, var14);
               RenderUtil02.render33(Font01.fontRenderer2.getFont(var14), var38, var4 + var41 - 3.0F - var39, var30, var36);
            }
         }

         for(BooleanSetting var53 : activeOptions) {
            float var54 = var53.infinityAnimation.getDoubleValue3();
            if (!(var54 <= 0.01F)) {
               var30 += 10.0F * var54;
               int var55 = (int)(255.0F * var8 * var54);
               int var56 = RenderUtil01.calculateValue06(255, 255, 255, (double)var55);
               int var57 = RenderUtil01.calculateValue06(200, 200, 200, (double)var55);
               String var58 = I18n.translate(var53.getText(), new Object[0]).toLowerCase();
               String var59 = "[" + var53.bind.getIndex() + "]";
               RenderUtil02.render33(Font01.fontRenderer2.getFont(var14), var58, var4 + 12.0F, var30, var56);
               float var60 = Font01.fontRenderer2.getWidth(var59, var14);
               RenderUtil02.render33(Font01.fontRenderer2.getFont(var14), var59, var4 + var41 - 3.0F - var60, var30, var57);
            }
         }

         this.setFloatValue3(var4 - 1.0F, var5 - 1.0F, var41 + 2.0F, var43 + 2.0F);
      }
   }
}
