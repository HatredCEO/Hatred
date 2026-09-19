package moonward.free.hud.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.api.events.impl.PlayerMotionEvent;
import moonward.free.hud.HudAnchor;
import moonward.free.hud.HudElement;
import moonward.free.modules.impl.render.HUD;
import moonward.free.modules.settings.api.FloatRange;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.RenderUtil07;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.render.fonts.Font02;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;

public class Potions extends HudElement {
   public long timestamp = System.currentTimeMillis();
   public float floatValue = 0.0F;
   public final InfinityAnimation infinityAnimation;
   public final InfinityAnimation infinityAnimation2;
   public final List<Inner01> list;

   public Potions() {
      super("Potions");
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_30);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_30);
      this.list = new CopyOnWriteArrayList();
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue(0.5F);
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue2(0.05F);
   }

   public void setFlag2(PlayerMotionEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         this.getList();
      }
   }

   public void getAnimation(HudRenderPostEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         HUD var2 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         if (var2 != null && var2.settingGroup.getObject() == HudAnchor.VALUE_2) {
            this.getList2(e);
         } else {
            this.getList(e);
         }

         super.getAnimation(e);
      }
   }

   public void perform02() {
   }

   public void getList(HudRenderPostEvent e) {
      float var2 = this.getRangeSetting();
      float var3 = this.getRangeSetting2();
      float var4 = 75.0F;
      float var5 = 17.0F;
      this.list.sort(Comparator.comparing((item) -> item.text));
      boolean var6 = false;
      float var7 = 0.0F;

      for(Inner01 var9 : this.list) {
         var9.infinityAnimation.setTimestamp(var9.flag ? 1.0 : 0.0, 233L);
         float var10 = var9.infinityAnimation.getDoubleValue3();
         if (var10 > 0.001F) {
            var6 = true;
         }

         int var11 = var9.index2 / 20;
         int var12 = var11 / 60;
         int var13 = var11 % 60;
         String var14 = String.format("%d:%02d", var12, var13);
         var7 = Math.max(var7, Font01.fontRenderer4.getWidth(var14, 7.25F));
      }

      if (!var6 && !(client.currentScreen instanceof ChatScreen)) {
         this.infinityAnimation2.setTimestamp(0.0, 200L);
      } else {
         this.infinityAnimation2.setTimestamp(1.0, 200L);
      }

      float var39 = this.infinityAnimation2.getDoubleValue3();
      if (var39 <= 0.05F) {
         this.setFloatValue3(var2, var3, 0.0F, 0.0F);
      } else {
         float var40 = 10.25F;
         float var41 = 9.0F;
         float var42 = 4.0F;
         float var43 = 5.5F;
         float var44 = 4.0F;
         float var45 = 0.5F;
         float var15 = 3.0F;

         for(Inner01 var17 : this.list) {
            float var18 = var17.infinityAnimation.getDoubleValue3();
            if (!(var18 <= 0.001F)) {
               float var19 = 10.25F * Math.min(1.0F, var18);
               var5 += var19;
               float var20 = Font01.fontRenderer4.getWidth(var17.text, 7.0F);
               float var21 = var17.index >= 1 ? Font01.fontRenderer4.getWidth(" " + (var17.index + 1), 7.0F) : 0.0F;
               float var22 = 13.0F + var7 + 0.5F + 6.0F;
               float var23 = 4.0F + var20 + var21 + 10.0F + var22 + 5.5F;
               var4 = Math.max(var4, var23);
            }
         }

         this.infinityAnimation.setTimestamp((double)var4, 200L);
         float var46 = this.infinityAnimation.getDoubleValue3();
         this.perform01(var2, var3, var46, var5, 4.0F, var39);
         int var47 = (int)Math.min(255.0F, Math.max(0.0F, 255.0F * var39));
         RenderUtil02.render33(Font01.fontRenderer9.getFont(10.0F), "\ue79e", var2 + 4.0F, var3 + 4.0F, RenderUtil01.calculateValue36(RenderUtil01.calculateValue31(), var47));
         RenderUtil02.render33(Font01.fontRenderer2.getFont(7.85F), "Active Potions", var2 + 14.0F, var3 + 4.0F, RenderUtil01.calculateValue06(222, 222, 222, (double)var47));
         float var48 = var3 + 12.5F;

         for(Inner01 var50 : this.list) {
            float var51 = var50.infinityAnimation.getDoubleValue3();
            if (!(var51 <= 0.001F)) {
               float var52 = Math.min(1.0F, var51);
               float var53 = 10.25F * var52;
               int var24 = (int)(255.0F * var51 * var39);
               if (var24 < 5) {
                  var48 += var53;
               } else {
                  int var25 = var50.index2 / 20;
                  int var26 = var25 / 60;
                  int var27 = var25 % 60;
                  String var28 = String.format("%d:%02d", var26, var27);
                  float var29 = var53 / 2.0F - 3.0F;
                  RenderUtil02.render33(Font01.fontRenderer4.getFont(7.0F), var50.text, var2 + 4.0F, var48 + var29, RenderUtil01.calculateValue06(222, 222, 222, (double)var24));
                  if (var50.index >= 1) {
                     String var30 = String.valueOf(var50.index + 1);
                     float var31 = Font01.fontRenderer4.getWidth(var50.text, 7.0F);
                     RenderUtil02.render33(Font01.fontRenderer4.getFont(7.0F), var30, var2 + 4.0F + var31 + 2.0F, var48 + var29, RenderUtil01.calculateValue36(RenderUtil01.calculateValue31(), var24));
                  }

                  float var54 = var2 + var46 - 5.5F - 9.0F;
                  float var55 = var48 + (var53 - 9.0F) / 2.0F + 1.0F;
                  float var32 = Font01.fontRenderer4.getWidth(var28, 7.25F);
                  float var33 = var54 - 4.0F - 0.5F;
                  float var34 = var33 - 3.0F - var32;
                  float var35 = var53 - 4.0F;
                  float var36 = var48 + 2.0F;
                  RenderUtil02.render01(var33, var36, 0.5F, var35, 0.0F, RenderUtil01.calculateValue06(88, 88, 88, (double)var24));
                  RenderUtil02.render33(Font01.fontRenderer4.getFont(7.0F), var28, var34, var48 + var29, RenderUtil01.calculateValue06(222, 222, 222, (double)var24));
                  Sprite var37 = client.getStatusEffectSpriteManager().getSprite(var50.registryEntry);
                  if (var37 != null) {
                     RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)var24 / 255.0F);
                     int var38 = var24 << 24 | 16777215;
                     e.getDrawContext().drawSpriteStretched(RenderLayer::getGuiTextured, var37, (int)var54, (int)var55, 9, 9, var38);
                     RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  }

                  var48 += var53;
               }
            }
         }

         this.setFloatValue3(var2, var3, var46, var5);
      }
   }

   public String createString01(String translationKey) {
      if (translationKey == null) {
         return "unknown";
      } else {
         String var2 = translationKey.replace("effect.minecraft.", "").replace("potion.minecraft.", "");
         String[] var3 = var2.split("\\.");
         if (var3.length > 0) {
            var2 = var3[var3.length - 1];
         }

         String[] var4 = var2.split("_");
         StringBuilder var5 = new StringBuilder();

         for(int var6 = 0; var6 < var4.length; ++var6) {
            if (var6 > 0) {
               var5.append(" ");
            }

            if (!var4[var6].isEmpty()) {
               var5.append(var4[var6].substring(0, 1).toUpperCase());
               if (var4[var6].length() > 1) {
                  var5.append(var4[var6].substring(1).toLowerCase());
               }
            }
         }

         return var5.toString();
      }
   }

   public void getList() {
      if (!isInputBlocked()) {
         Map var1 = (Map)client.player.getStatusEffects().stream().collect(Collectors.toMap((e) -> {
            String var10000 = this.createString01(e.getTranslationKey());
            return var10000 + ":" + e.getAmplifier();
         }, (e) -> e, (e1, e2) -> e1));
         this.list.forEach((item) -> {
            String var2 = item.text + ":" + item.index;
            StatusEffectInstance var3 = (StatusEffectInstance)var1.get(var2);
            if (var3 != null) {
               item.index2 = var3.getDuration();
               if (!item.flag) {
                  item.infinityAnimation.setDoubleValue3(1.0);
               }

               item.flag = true;
               var1.remove(var2);
            } else {
               item.flag = false;
            }

         });
         var1.forEach((key, effect) -> {
            String var3 = this.createString01(effect.getTranslationKey());
            this.list.add(new Inner01(effect.getEffectType(), var3, effect.getAmplifier(), effect.getDuration()));
         });
         this.list.removeIf((item) -> !item.flag && item.infinityAnimation.getDoubleValue3() == 0.0F);
      }
   }

   public void getList2(HudRenderPostEvent e) {
      float var2 = this.getRangeSetting();
      float var3 = this.getRangeSetting2();
      ArrayList var4 = new ArrayList();

      for(Inner01 var6 : this.list) {
         var6.infinityAnimation.setTimestamp(var6.flag ? 1.0 : 0.0, 250L);
         if ((double)var6.infinityAnimation.getDoubleValue3() > 0.01) {
            var4.add(var6);
         }
      }

      boolean var43 = client.currentScreen instanceof ChatScreen;
      this.infinityAnimation2.setTimestamp(var4.isEmpty() && !var43 ? 0.0 : 1.0, 200L);
      float var44 = this.animation2.getTimestamp() * this.infinityAnimation2.getDoubleValue3();
      if (var44 <= 0.05F) {
         this.setFloatValue3(var2, var3, 0.0F, 0.0F);
      } else {
         long var7 = System.currentTimeMillis();
         float var9 = (float)(var7 - this.timestamp) / 1000.0F;
         this.timestamp = var7;
         this.floatValue += 0.15F * var9;
         if (this.floatValue > 1.0F) {
            --this.floatValue;
         }

         this.list.sort(Comparator.comparing((pi) -> pi.text));
         float var10 = 0.0F;
         float var11 = 65.0F;
         float var12 = 7.0F;

         for(Inner01 var14 : var4) {
            float var15 = var14.infinityAnimation.getDoubleValue3();
            if (!(var15 <= 0.01F)) {
               var10 += 10.0F * var15;
               int var16 = var14.index2 / 20;
               int var17 = var16 / 60;
               int var18 = var16 % 60;
               String var19 = String.format("%d:%02d", var17, var18);
               float var20 = Font01.fontRenderer2.getWidth(var14.text, var12) + (var14.index >= 1 ? Font01.fontRenderer2.getWidth(" " + (var14.index + 1), var12) : 0.0F) + Font01.fontRenderer2.getWidth(var19, var12) + 14.0F;
               if (var20 > var11) {
                  var11 = var20;
               }
            }
         }

         this.infinityAnimation.setTimestamp((double)var11, 150L);
         float var45 = this.infinityAnimation.getDoubleValue3();
         float var46 = var10 + 19.0F;
         int var47 = (int)(255.0F * var44);
         RenderUtil02.render01(var2 - 1.0F, var3 - 1.0F, var45 + 2.0F, var46 + 2.0F, 0.0F, RenderUtil01.calculateValue06(28, 28, 28, (double)var47));
         RenderUtil02.render01(var2, var3, var45, var46, 0.0F, RenderUtil01.calculateValue06(47, 48, 46, (double)var47));
         RenderUtil02.render01(var2 + 1.0F, var3 + 1.0F, var45 - 2.0F, var46 - 2.0F, 0.0F, RenderUtil01.calculateValue06(21, 24, 21, (double)var47));
         int[] var48 = RenderUtil07.getValues02(var44);
         int var49 = var48[0];
         int var50 = var48[1];
         int var51 = var48[2];
         int var52 = var48[3];
         int var21 = (int)(50.0F * ((float)var47 / 255.0F));
         int[] var22 = RenderUtil07.getValues01();
         int var23 = RenderUtil01.calculateValue36(var22[0], var21);
         int var24 = RenderUtil01.calculateValue36(var22[1], var21);
         int var25 = RenderUtil01.calculateValue36(var22[0], var21);
         int var26 = RenderUtil01.calculateValue36(var22[1], var21);
         RenderUtil02.render04(var2 + 2.0F, var3 + 2.0F, var45 - 4.0F, 1.5F, 0.0F, 2.5F, var23, var24, var25, var26);
         RenderUtil02.render16(var2 + 2.0F, var3 + 2.0F, var45 - 4.0F, 1.5F, 0.0F, var49, var50, var51, var52);
         int var27 = (int)(255.0F * var44);
         int var28 = RenderUtil01.calculateValue06(255, 255, 255, (double)var27);
         RenderUtil02.render33(Font01.fontRenderer10.getFont(7.0F), Font02.text13, var2 + 4.0F, var3 + 5.5F, var28);
         RenderUtil02.render33(Font01.fontRenderer2.getFont(var12), "Potions", var2 + 12.0F, var3 + 5.0F, var28);
         float var29 = var3 + 6.7F;

         for(Inner01 var31 : var4) {
            float var32 = var31.infinityAnimation.getDoubleValue3();
            if (!(var32 <= 0.01F)) {
               var29 += 10.0F * var32;
               int var33 = (int)(255.0F * var44 * var32);
               int var34 = RenderUtil01.calculateValue06(255, 255, 255, (double)var33);
               int var35 = RenderUtil01.calculateValue06(200, 200, 200, (double)var33);
               int var36 = var31.index2 / 20;
               int var37 = var36 / 60;
               int var38 = var36 % 60;
               String var39 = String.format("%d:%02d", var37, var38);
               RenderUtil02.render33(Font01.fontRenderer2.getFont(var12), var31.text.toLowerCase(), var2 + 4.1F, var29, var34);
               if (var31.index >= 1) {
                  String var40 = " " + (var31.index + 1);
                  float var41 = Font01.fontRenderer2.getWidth(var31.text, var12);
                  int var42 = RenderUtil01.calculateValue06(125, 210, 55, (double)var33);
                  RenderUtil02.render33(Font01.fontRenderer2.getFont(var12), var40, var2 + 5.2F + var41, var29, var42);
               }

               float var53 = Font01.fontRenderer2.getWidth(var39, var12);
               RenderUtil02.render33(Font01.fontRenderer2.getFont(var12), var39, var2 + var45 - 3.0F - var53, var29, var35);
            }
         }

         this.setFloatValue3(var2 - 1.0F, var3 - 1.0F, var45 + 2.0F, var46 + 2.0F);
      }
   }

   public static class Inner01 {
      public RegistryEntry<StatusEffect> registryEntry;
      public String text;
      public int index;
      public int index2;
      public boolean flag;
      public InfinityAnimation infinityAnimation;

      public Inner01(RegistryEntry<StatusEffect> effect, String name, int amplifier, int durationTicks) {
         this.infinityAnimation = new InfinityAnimation(Easing.VALUE_7);
         this.registryEntry = effect;
         this.text = name;
         this.index = amplifier;
         this.index2 = durationTicks;
         this.flag = true;
      }
   }
}
