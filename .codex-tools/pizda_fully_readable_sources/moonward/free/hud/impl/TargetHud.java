package moonward.free.hud.impl;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.hud.HudAlignment;
import moonward.free.hud.HudElement;
import moonward.free.modules.impl.combat.Aura;
import moonward.free.modules.impl.misc.NameProtect;
import moonward.free.modules.impl.render.HUD;
import moonward.free.utils.animations.Animation;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.network.EntityNetworkUtil;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.RenderUtil06;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class TargetHud extends HudElement {
   public final Animation animation;
   public final Animation animation2;
   public float floatValue;
   public Entity entity;
   public float floatValue2;
   public float floatValue3;
   public long timestamp;
   public float floatValue4;
   public boolean flag;
   public final List<Inner02> list;
   public float floatValue5;
   public final Inner03 inner03;
   public final Inner03 inner032;

   public TargetHud() {
      super("TargetHud");
      this.animation = new Animation(200L, 1.0, false, Easing.VALUE_30);
      this.animation2 = new Animation(200L, 1.0, false, Easing.VALUE_30);
      this.floatValue = 1.0F;
      this.floatValue2 = 1.0F;
      this.floatValue3 = 0.0F;
      this.timestamp = System.currentTimeMillis();
      this.floatValue4 = 0.0F;
      this.flag = false;
      this.list = new ArrayList();
      this.floatValue5 = -1.0F;
      this.inner03 = new Inner03();
      this.inner032 = new Inner03();
   }

   public String createString01(String text) {
      if (text == null) {
         return "";
      } else {
         StringBuilder var2 = new StringBuilder();

         for(char var6 : text.toCharArray()) {
            String var10000;
            switch (var6) {
               case 'Ё':
               case 'ё':
                  var10000 = var6 == 1025 ? "Yo" : "yo";
                  break;
               case 'Ђ':
               case 'Ѓ':
               case 'Є':
               case 'Ѕ':
               case 'І':
               case 'Ї':
               case 'Ј':
               case 'Љ':
               case 'Њ':
               case 'Ћ':
               case 'Ќ':
               case 'Ѝ':
               case 'Ў':
               case 'Џ':
               case 'ѐ':
               default:
                  var10000 = String.valueOf(var6);
                  break;
               case 'А':
               case 'а':
                  var10000 = var6 == 1040 ? "A" : "a";
                  break;
               case 'Б':
               case 'б':
                  var10000 = var6 == 1041 ? "B" : "b";
                  break;
               case 'В':
               case 'в':
                  var10000 = var6 == 1042 ? "V" : "v";
                  break;
               case 'Г':
               case 'г':
                  var10000 = var6 == 1043 ? "G" : "g";
                  break;
               case 'Д':
               case 'д':
                  var10000 = var6 == 1044 ? "D" : "d";
                  break;
               case 'Е':
               case 'е':
                  var10000 = var6 == 1045 ? "E" : "e";
                  break;
               case 'Ж':
               case 'ж':
                  var10000 = var6 == 1046 ? "Zh" : "zh";
                  break;
               case 'З':
               case 'з':
                  var10000 = var6 == 1047 ? "Z" : "z";
                  break;
               case 'И':
               case 'и':
                  var10000 = var6 == 1048 ? "I" : "i";
                  break;
               case 'Й':
               case 'й':
                  var10000 = var6 == 1049 ? "Y" : "y";
                  break;
               case 'К':
               case 'к':
                  var10000 = var6 == 1050 ? "K" : "k";
                  break;
               case 'Л':
               case 'л':
                  var10000 = var6 == 1051 ? "L" : "l";
                  break;
               case 'М':
               case 'м':
                  var10000 = var6 == 1052 ? "M" : "m";
                  break;
               case 'Н':
               case 'н':
                  var10000 = var6 == 1053 ? "N" : "n";
                  break;
               case 'О':
               case 'о':
                  var10000 = var6 == 1054 ? "O" : "o";
                  break;
               case 'П':
               case 'п':
                  var10000 = var6 == 1055 ? "P" : "p";
                  break;
               case 'Р':
               case 'р':
                  var10000 = var6 == 1056 ? "R" : "r";
                  break;
               case 'С':
               case 'с':
                  var10000 = var6 == 1057 ? "S" : "s";
                  break;
               case 'Т':
               case 'т':
                  var10000 = var6 == 1058 ? "T" : "t";
                  break;
               case 'У':
               case 'у':
                  var10000 = var6 == 1059 ? "U" : "u";
                  break;
               case 'Ф':
               case 'ф':
                  var10000 = var6 == 1060 ? "F" : "f";
                  break;
               case 'Х':
               case 'х':
                  var10000 = var6 == 1061 ? "Kh" : "kh";
                  break;
               case 'Ц':
               case 'ц':
                  var10000 = var6 == 1062 ? "Ts" : "ts";
                  break;
               case 'Ч':
               case 'ч':
                  var10000 = var6 == 1063 ? "Ch" : "ch";
                  break;
               case 'Ш':
               case 'ш':
                  var10000 = var6 == 1064 ? "Sh" : "sh";
                  break;
               case 'Щ':
               case 'щ':
                  var10000 = var6 == 1065 ? "Shch" : "shch";
                  break;
               case 'Ъ':
               case 'ъ':
                  var10000 = "";
                  break;
               case 'Ы':
               case 'ы':
                  var10000 = var6 == 1067 ? "Y" : "y";
                  break;
               case 'Ь':
               case 'ь':
                  var10000 = "";
                  break;
               case 'Э':
               case 'э':
                  var10000 = var6 == 1069 ? "E" : "e";
                  break;
               case 'Ю':
               case 'ю':
                  var10000 = var6 == 1070 ? "Yu" : "yu";
                  break;
               case 'Я':
               case 'я':
                  var10000 = var6 == 1071 ? "Ya" : "ya";
            }

            String var7 = var10000;
            var2.append(var7);
         }

         return var2.toString();
      }
   }

   public String createString02(String originalName) {
      NameProtect var2 = (NameProtect)Moonward.instance.moduleManager.getList(NameProtect.class);
      return var2 != null && var2.isEnabled() ? var2.getBooleanSetting(originalName) : originalName;
   }

   public void getAnimation(HudRenderPostEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         Aura var2 = (Aura)Moonward.instance.moduleManager.getList(Aura.class);
         boolean var3 = client.currentScreen instanceof ChatScreen;
         Object var4 = null;
         if (var2 != null && var2.isEnabled() && var2.getTarget() != null && var2.getTarget().isAlive()) {
            var4 = var2.getTarget();
         } else {
            label68: {
               Entity var6 = client.targetedEntity;
               if (var6 instanceof LivingEntity) {
                  LivingEntity var5 = (LivingEntity)var6;
                  if (var5.isAlive()) {
                     var4 = var5;
                     break label68;
                  }
               }

               if (var3) {
                  var4 = client.player;
               }
            }
         }

         this.flag = var4 != null;
         if (var4 != null) {
            this.entity = (Entity)var4;
            this.animation.getFlag(true);
            this.animation2.getFlag(true);
         } else {
            this.animation.getFlag(false);
            this.animation2.getFlag(false);
         }

         if (!(this.animation.getTimestamp() <= 0.05F) && this.entity != null && this.entity instanceof LivingEntity) {
            HUD var7 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
            HudAlignment var8 = var7 != null ? (HudAlignment)var7.settingGroup2.getObject() : HudAlignment.VALUE_1;
            switch (var8) {
               case VALUE_2 -> this.getTimestamp(e);
               case VALUE_1 -> this.getAnimation2(e);
            }

            super.getAnimation(e);
         } else {
            this.setFloatValue3(this.getRangeSetting(), this.getRangeSetting2(), 0.0F, 0.0F);
         }
      }
   }

   public void perform02() {
   }

   public Color createColor01(Color a, Color b, float t) {
      t = MathHelper.clamp(t, 0.0F, 1.0F);
      int var4 = (int)((float)a.getRed() + t * (float)(b.getRed() - a.getRed()));
      int var5 = (int)((float)a.getGreen() + t * (float)(b.getGreen() - a.getGreen()));
      int var6 = (int)((float)a.getBlue() + t * (float)(b.getBlue() - a.getBlue()));
      int var7 = (int)((float)a.getAlpha() + t * (float)(b.getAlpha() - a.getAlpha()));
      return new Color(var4, var5, var6, var7);
   }

   public Color createColor02(float currentHp, float maxHp) {
      Color var3 = new Color(44, 246, 53);
      Color var4 = new Color(149, 228, 69);
      Color var5 = new Color(233, 175, 79);
      Color var6 = new Color(255, 160, 87);
      Color var7 = new Color(255, 111, 98);
      if (currentHp >= 11.3F) {
         float var11 = MathHelper.clamp((maxHp - currentHp) / (maxHp - 11.3F), 0.0F, 1.0F);
         return this.createColor01(var3, var4, var11);
      } else if (currentHp >= 7.6F) {
         float var10 = MathHelper.clamp((11.3F - currentHp) / 3.7000003F, 0.0F, 1.0F);
         return this.createColor01(var4, var5, var10);
      } else if (currentHp >= 6.5F) {
         float var9 = MathHelper.clamp((7.6F - currentHp) / 1.0999999F, 0.0F, 1.0F);
         return this.createColor01(var5, var6, var9);
      } else if (currentHp >= 2.3F) {
         float var8 = MathHelper.clamp((6.5F - currentHp) / 4.2F, 0.0F, 1.0F);
         return this.createColor01(var6, var7, var8);
      } else {
         return var7;
      }
   }

   public Color createColor03(Color original) {
      float var2 = 0.25F;
      return new Color((int)((float)original.getRed() * var2), (int)((float)original.getGreen() * var2), (int)((float)original.getBlue() * var2));
   }

   public void getTimestamp(HudRenderPostEvent e) {
      float var2 = this.getRangeSetting();
      float var3 = this.getRangeSetting2();
      float var4 = 148.0F;
      float var5 = 58.0F;
      long var6 = System.currentTimeMillis();
      float var8 = (float)(var6 - this.timestamp) / 1000.0F;
      this.timestamp = var6;
      this.floatValue4 += 0.15F * var8;
      if (this.floatValue4 > 1.0F) {
         --this.floatValue4;
      }

      float var9 = MathUtil02.calculateValue03(EntityNetworkUtil.getEffectiveHealth((LivingEntity)this.entity, false));
      float var10 = Math.max(1.0F, MathUtil02.calculateValue03(((LivingEntity)this.entity).getMaxHealth()));
      float var11 = MathUtil02.calculateValue03(((LivingEntity)this.entity).getAbsorptionAmount());
      float var12 = MathHelper.clamp(var9, 0.0F, var10) / var10;
      float var13 = MathHelper.clamp(var11, 0.0F, var10) / var10;
      float var14 = this.animation.getTimestamp() * this.animation2.getTimestamp();
      float var15 = this.getAnimation2();
      if (!(var14 <= 0.0F) && !(var15 <= 0.0F)) {
         float var16 = var2 + var4 / 2.0F;
         float var17 = var3 + var5 / 2.0F;
         this.perform01(var16, var17, var15);
         int var18 = (int)(255.0F * var14);
         RenderUtil02.render01(var2 + 0.5F, var3 + 0.5F, var4, var5, 0.0F, RenderUtil01.calculateValue06(40, 40, 40, (double)var18));
         RenderUtil02.render01(var2 + 5.0F, var3 + 4.5F, var4 - 10.0F, var5 - 9.0F, 0.0F, RenderUtil01.calculateValue06(14, 14, 14, (double)var18));
         this.getFloatValue4(var2 + 0.5F, var3 + 0.5F, var4, 2.0F, var18);
         RenderUtil02.render01(var2 + 8.0F, var3 + 8.9F, 44.0F, 41.0F, 0.0F, RenderUtil01.calculateValue06(40, 40, 40, (double)var18));
         RenderUtil02.render01(var2 + 9.0F, var3 + 9.9F, 42.0F, 39.0F, 0.0F, RenderUtil01.calculateValue06(22, 22, 22, (double)var18));
         int var19 = Math.round(var16 + (var2 + 9.0F - var16) * var15);
         int var20 = Math.round(var17 + (var3 + 9.9F - var17) * var15);
         int var21 = Math.round(var16 + (var2 + 51.0F - var16) * var15);
         int var22 = Math.round(var17 + (var3 + 48.9F - var17) * var15);
         e.getDrawContext().enableScissor(var19, var20, var21, var22);
         RenderSystem.enableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var14);
         int var23 = Math.round(this.calculateValue01(var2 + 30.0F, var16, var15));
         int var24 = Math.round(this.calculateValue02(var3 + 47.0F, var17, var15));
         int var25 = Math.max(1, Math.round(19.0F * var15));
         this.perform04(var23, var24, var25, 0.0F, 0.0F, (LivingEntity)this.entity, true);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         e.getDrawContext().disableScissor();
         if (var14 > 0.5F) {
            String var26 = this.entity.getName().getString();
            RenderUtil02.render33(Font01.fontRenderer13.getFont(8.0F), var26, var2 + 55.0F, var3 + 10.0F, RenderUtil01.calculateValue06(255, 255, 255, (double)var18));
         }

         float var66 = var2 + 55.0F;
         float var27 = var3 + 22.0F;
         float var28 = 83.8F;
         float var29 = 5.7F;
         float var30 = Math.min(1.0F, var12 + var13);
         float var31 = (float)this.inner03.getDoubleValue((double)(var28 * var30), 150L);
         float var32 = (float)this.inner032.getDoubleValue((double)(var28 * var13), 150L);
         float var33 = Math.max(0.0F, var31 - var32);
         float var34;
         if (var9 >= 13.0F) {
            var34 = 0.285F;
         } else if (var9 >= 6.5F) {
            var34 = 0.16F;
         } else {
            var34 = 0.0F;
         }

         int var35 = Color.HSBtoRGB(var34, 1.0F, 1.0F);
         int var36 = RenderUtil01.calculateValue36(var35, var18);
         int var37 = RenderUtil01.calculateValue06(0, 0, 0, (double)Math.min(200, var18));
         RenderUtil02.render01(var66, var27, var28, var29, 0.0F, var37);
         float var38 = Math.max(0.0F, Math.min(var28, var33));
         RenderUtil02.render01(var66, var27, var38, var29, 0.0F, var36);
         if (var38 > 0.0F) {
            Color var39 = new Color(var35);
            int var40 = (int)(60.0F * var14);
            int var41 = RenderUtil01.calculateValue06(var39.getRed(), var39.getGreen(), var39.getBlue(), (double)var40);
            RenderUtil02.render04(var66, var27, var38, var29, 0.0F, 3.0F, var41, var41, var41, var41);
         }

         int var67 = RenderUtil01.calculateValue06(10, 10, 10, (double)var18);
         float var68 = 1.5F;
         float var69 = var28 / 10.0F;

         for(int var42 = 1; var42 <= 9; ++var42) {
            float var43 = var66 + (float)var42 * var69 - var68 / 2.0F;
            RenderUtil02.render01(var43, var27, var68, var29, 0.0F, var67);
         }

         if (var32 > 0.5F) {
            float var70 = 3.0F;
            int var72 = (int)(80.0F * var14);
            Color var44 = new Color(255, 215, 0, var72);
            RenderUtil02.render04(var66, var27 - 2.0F, var32, 2.0F, 0.0F, var70, var44.getRGB(), var44.getRGB(), var44.getRGB(), var44.getRGB());
            RenderUtil02.render01(var66, var27 - 2.0F, var32, 2.0F, 0.0F, RenderUtil01.calculateValue06(255, 215, 0, (double)var18));
         } else {
            this.inner032.setDoubleValue(0.0);
         }

         float var71 = client.player != null ? client.player.distanceTo((LivingEntity)this.entity) : 0.0F;
         String var73 = String.format("HP: %.1f | Dist: %.1f", var9, var71);
         RenderUtil02.render33(Font01.fontRenderer13.getFont(7.2F), var73, var2 + 55.0F, var3 + 29.0F, RenderUtil01.calculateValue06(255, 255, 255, (double)var18));
         Entity var45 = this.entity;
         if (var45 instanceof PlayerEntity) {
            PlayerEntity var74 = (PlayerEntity)var45;
            float var75 = 0.75F;
            float var46 = 16.0F * var75;
            float var47 = var2 + 55.0F;
            float var48 = var3 + 37.0F;
            float var49 = 13.0F;
            RenderSystem.enableBlend();
            EquipmentSlot[] var50 = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

            for(EquipmentSlot var54 : var50) {
               ItemStack var55 = var74.getEquippedStack(var54);
               if (!var55.isEmpty()) {
                  e.getDrawContext().getMatrices().push();
                  float var56 = this.calculateValue01(var47, var16, var15);
                  float var57 = this.calculateValue02(var48, var17, var15);
                  float var58 = var75 * var15;
                  e.getDrawContext().getMatrices().scale(var58, var58, var58);
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var14);
                  e.getDrawContext().drawItem(var55, (int)(var56 / var58), (int)(var57 / var58));
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  e.getDrawContext().getMatrices().pop();
                  if (var55.isDamageable()) {
                     float var59 = 1.0F - (float)var55.getDamage() / (float)var55.getMaxDamage();
                     float var61 = 2.0F;
                     float var63 = var48 + var46;
                     RenderUtil02.render01(var47, var63, var46, var61, 0.0F, RenderUtil01.calculateValue06(0, 0, 0, (double)((int)(180.0F * var14))));
                     int var64 = RenderUtil01.calculateValue06((int)(255.0F * (1.0F - var59)), (int)(255.0F * var59), 0, (double)var18);
                     RenderUtil02.render01(var47, var63, var46 * var59, var61, 0.0F, var64);
                  }
               }

               var47 += var49;
            }

            float var76 = var47 + 6.0F;
            ItemStack[] var77 = new ItemStack[]{var74.getMainHandStack(), var74.getOffHandStack()};

            for(ItemStack var81 : var77) {
               if (!var81.isEmpty()) {
                  e.getDrawContext().getMatrices().push();
                  float var82 = this.calculateValue01(var76, var16, var15);
                  float var83 = this.calculateValue02(var48, var17, var15);
                  float var84 = var75 * var15;
                  e.getDrawContext().getMatrices().scale(var84, var84, var84);
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var14);
                  e.getDrawContext().drawItem(var81, (int)(var82 / var84), (int)(var83 / var84));
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  e.getDrawContext().getMatrices().pop();
                  if (var81.isDamageable()) {
                     float var60 = 1.0F - (float)var81.getDamage() / (float)var81.getMaxDamage();
                     float var62 = 2.0F;
                     float var85 = var48 + var46;
                     RenderUtil02.render01(var76, var85, var46, var62, 0.0F, RenderUtil01.calculateValue06(0, 0, 0, (double)((int)(180.0F * var14))));
                     int var65 = RenderUtil01.calculateValue06((int)(255.0F * (1.0F - var60)), (int)(255.0F * var60), 0, (double)var18);
                     RenderUtil02.render01(var76, var85, var46 * var60, var62, 0.0F, var65);
                  }
               }

               var76 += var49;
            }

            RenderSystem.disableBlend();
         }

         this.perform022();
         this.setFloatValue3(var2, var3, var4, var5);
      } else {
         this.setFloatValue3(var2, var3, 0.0F, 0.0F);
      }
   }

   public float getAnimation2() {
      float var1 = MathHelper.clamp(this.animation2.getTimestamp(), 0.0F, 1.0F);
      if (!this.flag) {
         return var1;
      } else {
         float var2 = var1 - 1.0F;
         return 1.0F + var2 * var2 * (1.0F * var2 + 1.0F);
      }
   }

   public void perform01(float centerX, float centerY, float scale) {
      Matrix4f var4 = (new Matrix4f()).translate(centerX, centerY, 0.0F).scale(scale, scale, 1.0F).translate(-centerX, -centerY, 0.0F);
      RenderUtil02.setMatrix4f(var4);
   }

   public void perform022() {
      RenderUtil02.setMatrix4f();
   }

   public float calculateValue01(float x, float centerX, float scale) {
      return centerX + (x - centerX) * scale;
   }

   public float calculateValue02(float y, float centerY, float scale) {
      return centerY + (y - centerY) * scale;
   }

   public void getFloatValue4(float x, float y, float width, float height, int alpha) {
      int var6 = (int)width;
      float var7 = width / (float)var6;

      for(int var8 = 0; var8 < var6; ++var8) {
         float var9 = (float)var8 / (float)var6 - this.floatValue4;
         if (var9 < 0.0F) {
            ++var9;
         }

         Color var10 = Color.getHSBColor(var9, 0.59F, 1.0F);
         int var11 = RenderUtil01.calculateValue06(var10.getRed(), var10.getGreen(), var10.getBlue(), (double)alpha);
         float var12 = Math.min(var7 + 2.0F, width - (float)var8 * var7);
         RenderUtil02.render01(x + (float)var8 * var7, y, var12, height, 0.0F, var11);
      }

   }

   public void getAnimation2(HudRenderPostEvent e) {
      float var2 = this.getRangeSetting();
      float var3 = this.getRangeSetting2();
      float var4 = 105.0F;
      float var5 = 36.5F;
      float var6 = 6.0F;
      float var7 = this.animation.getTimestamp() * this.animation2.getTimestamp();
      float var8 = this.getAnimation2();
      if (!(var7 <= 0.0F) && !(var8 <= 0.0F)) {
         LivingEntity var9 = (LivingEntity)this.entity;
         float var10 = var2 + var4 / 2.0F;
         float var11 = var3 + var5 / 2.0F;
         this.perform01(var10, var11, var8);
         this.perform01(var2, var3, var4, var5, var6, var7);
         float var12 = 28.0F;
         float var13 = var2 + var4 - var12 - 4.0F;
         float var14 = var3 + (var5 - var12) / 2.0F;
         float var15 = var12 / 2.0F;
         e.getDrawContext().draw();
         RenderUtil06.render02();
         RenderUtil02.render06(var13 + var15, var14 + var15, var12, RenderUtil01.calculateValue06(255, 255, 255, 255.0));
         e.getDrawContext().draw();
         RenderUtil06.render03();
         float var16 = var12 / 1.3F;
         if (var16 > 0.1F) {
            float var17 = this.calculateValue01(var13 + var12 / 2.0F, var10, var8);
            float var18 = this.calculateValue02(var14 + var12 + 15.0F, var11, var8);
            float var19 = var16 * var8;
            if (var9.isGliding()) {
               var18 -= 20.0F * var8;
            }

            e.getDrawContext().getMatrices().push();
            RenderUtil02.render53(var17, var18, var19, -33.0F, 0.0F, var9);
            e.getDrawContext().getMatrices().pop();
         }

         e.getDrawContext().draw();
         RenderUtil06.render04();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         DiffuseLighting.disableGuiDepthLighting();
         RenderUtil02.render08(var13 - 0.75F, var14 - 0.75F, var12 + 1.5F, var12 + 1.5F, var15, 1.0F, 1.5F, RenderUtil01.calculateValue06(60, 60, 60, (double)((int)(255.0F * var7))));
         float var67 = var2 + 6.0F;
         float var68 = var3 + 7.0F;
         String var69 = this.createString01(this.createString02(var9.getName().getString()));
         int var20 = RenderUtil01.calculateValue06(222, 222, 222, (double)((int)(255.0F * var7)));
         float var21 = var13 - 3.0F;
         RenderUtil02.render41(Font01.fontRenderer4.getFont(8.25F), var69, var67 - 0.5F, var68 - 2.0F, var20, 0.6F, 1.0F, var21 - (var67 + 0.5F));
         float var22 = Math.max(0.0F, EntityNetworkUtil.getEffectiveHealth(var9, false));
         float var23 = Math.max(0.0F, var9.getAbsorptionAmount());
         float var24 = Math.max(1.0F, var9.getMaxHealth());
         String var25 = String.format(Locale.US, "%.1f", var22);
         String var26 = String.format(Locale.US, "%.1f", var23);
         RenderUtil02.render41(Font01.fontRenderer4.getFont(7.5F), "HP: " + var25, var67 - 0.5F, var68 + 10.0F, var20, 0.6F, 1.0F, var21 - (var67 + 0.5F));
         if (var23 > 0.0F) {
            int var27 = RenderUtil01.calculateValue06(222, 222, 0, (double)((int)(255.0F * var7)));
            RenderUtil02.render41(Font01.fontRenderer4.getFont(7.5F), "(+" + var26 + ")", var67 + 35.0F, var68 + 10.0F, var27, 0.6F, 1.0F, var21 - (var67 + 35.0F));
         }

         float var70 = client.player.getHealth() + client.player.getAbsorptionAmount();
         float var28 = var22 + var23;
         float var29 = 1.0F;
         ItemStack var30 = client.player.getMainHandStack();
         if (var30 != null && !var30.isEmpty()) {
            String var31 = Registries.ITEM.getId(var30.getItem()).getPath();
            if (var31.contains("netherite_sword")) {
               var29 += 7.0F;
            } else if (var31.contains("diamond_sword")) {
               var29 += 6.0F;
            } else if (var31.contains("iron_sword")) {
               var29 += 5.0F;
            } else if (var31.contains("stone_sword")) {
               var29 += 4.0F;
            } else if (!var31.contains("golden_sword") && !var31.contains("wooden_sword")) {
               if (var31.contains("netherite_axe")) {
                  var29 += 9.0F;
               } else if (!var31.contains("diamond_axe") && !var31.contains("iron_axe") && !var31.contains("stone_axe")) {
                  if (!var31.contains("golden_axe") && !var31.contains("wooden_axe")) {
                     if (var31.contains("trident")) {
                        var29 += 8.0F;
                     } else if (var31.contains("mace")) {
                        var29 += 5.0F;
                     }
                  } else {
                     var29 += 6.0F;
                  }
               } else {
                  var29 += 8.0F;
               }
            } else {
               var29 += 3.0F;
            }

            if (var30.hasGlint()) {
               var29 += 3.0F;
            }
         }

         if (client.player.hasStatusEffect(StatusEffects.STRENGTH)) {
            var29 += 3.0F * (float)(client.player.getStatusEffect(StatusEffects.STRENGTH).getAmplifier() + 1);
         }

         if (client.player.hasStatusEffect(StatusEffects.WEAKNESS)) {
            var29 -= 4.0F * (float)(client.player.getStatusEffect(StatusEffects.WEAKNESS).getAmplifier() + 1);
         }

         float var71 = var29 * 1.5F;
         float var32 = (float)var9.getArmor();
         float var33 = (float)var9.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);
         float var34 = 2.0F + var33 / 4.0F;
         float var35 = MathHelper.clamp(var32 - var71 / var34, var32 * 0.2F, 20.0F);
         var71 *= 1.0F - var35 / 25.0F;
         int var36 = 0;

         for(ItemStack var38 : var9.getArmorItems()) {
            if (!var38.isEmpty() && var38.hasGlint()) {
               var36 += 4;
            }
         }

         var36 = Math.min(20, var36);
         if (var36 > 0) {
            var71 *= 1.0F - (float)var36 * 0.04F;
         }

         String var74;
         int var75;
         if (var28 <= var71 - 1.0F && var28 > 0.0F) {
            var74 = "1 HIT";
            var75 = RenderUtil01.calculateValue06(255, 40, 40, (double)((int)(255.0F * var7)));
         } else {
            var74 = var70 >= var28 ? "WINNING" : "LOSING";
            var75 = RenderUtil01.calculateValue06(255, 255, 255, (double)((int)(255.0F * var7)));
         }

         float var39 = Font01.fontRenderer4.getFont(7.0F).getWidth(var74);
         RenderUtil02.render42(Font01.fontRenderer4.getFont(7.0F), var74, var2 + var4 / 2.0F - var39 / 2.0F, var3 - 20.0F, var75, 0.6F, 1.0F, var4);
         float var40 = var67 - 1.0F;
         float var41 = var3 + 27.0F;
         float var42 = var4 - var12 - 12.0F;
         float var43 = 5.0F;
         if (this.floatValue5 == -1.0F || this.entity != var9) {
            this.floatValue5 = var22;
            this.list.clear();
         }

         if (var22 < this.floatValue5) {
            int var44 = MathHelper.clamp((int)((this.floatValue5 - var22) * 4.0F), 10, 25);
            Color var45 = this.createColor02(var22, var24);
            int var46 = var45.getRGB();
            float var47 = var42 * MathHelper.clamp((this.floatValue5 - var22) / var24, 0.0F, 1.0F);
            float var48 = var42 * MathHelper.clamp(var22 / var24, 0.0F, 1.0F);

            for(int var49 = 0; var49 < var44; ++var49) {
               float var50 = var40 + var48 + (float)(Math.random() * (double)var47);
               float var51 = var41 + var43 / 2.0F;
               this.list.add(new Inner02(var50, var51, var46));
            }

            this.floatValue5 = var22;
         } else if (var22 > this.floatValue5) {
            this.floatValue5 = var22;
         }

         this.list.removeIf((p) -> p.getTimestamp() <= 0.0F);
         if (!this.list.isEmpty()) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(SrcFactor.SRC_ALPHA, DstFactor.ONE);
            RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
            RenderSystem.setShaderTexture(0, Moonward.id("hud/glow.png"));
            BufferBuilder var76 = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            Matrix4f var78 = e.getDrawContext().getMatrices().peek().getPositionMatrix();

            for(Inner02 var82 : this.list) {
               var82.getFloatValue();
               float var84 = var82.getTimestamp() * var7;
               int var86 = RenderUtil01.calculateValue08(var82.index, (int)(var84 * 255.0F));
               float var88 = this.calculateValue01(var82.floatValue, var10, var8);
               float var90 = this.calculateValue02(var82.floatValue2, var11, var8);
               float var52 = var82.getFloatValue5() * var8 / 2.0F;
               var76.vertex(var78, var88 - var52, var90 - var52, 0.0F).texture(0.0F, 0.0F).color(var86);
               var76.vertex(var78, var88 - var52, var90 + var52, 0.0F).texture(0.0F, 1.0F).color(var86);
               var76.vertex(var78, var88 + var52, var90 + var52, 0.0F).texture(1.0F, 1.0F).color(var86);
               var76.vertex(var78, var88 + var52, var90 - var52, 0.0F).texture(1.0F, 0.0F).color(var86);
            }

            BufferRenderer.drawWithGlobalProgram(var76.end());
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableBlend();
         }

         RenderUtil02.render10(var40, var41, var42, var43, 1.0F, 1.5F, RenderUtil01.calculateValue06(60, 60, 60, (double)((int)(255.0F * var7))));
         float var77 = MathHelper.clamp(var22 / var24, 0.0F, 1.0F);
         float var79 = MathHelper.clamp(var23 / var24, 0.0F, 1.0F);
         this.floatValue2 += (var77 - this.floatValue2) * 0.25F;
         this.floatValue3 += (var79 - this.floatValue3) * 0.15F;
         this.floatValue += (this.floatValue2 - this.floatValue) * 0.05F;
         float var81 = var42 * this.floatValue2;
         float var83 = var42 * this.floatValue;
         float var85 = var42 * this.floatValue3;
         HUD var87 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         int var89;
         int var91;
         if (var87 != null && (Boolean)var87.booleanSetting.getObject()) {
            var89 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue31(), (int)(255.0F * var7));
            var91 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue33(), (int)(255.0F * var7));
         } else {
            Color var92 = this.createColor02(var22, var24);
            var89 = RenderUtil01.calculateValue36(this.createColor03(var92).getRGB(), (int)(255.0F * var7));
            var91 = RenderUtil01.calculateValue36(var92.getRGB(), (int)(255.0F * var7));
         }

         if (var83 > var81) {
            RenderUtil02.render10(var40, var41, var83, var43, 1.0F, 1.5F, RenderUtil01.calculateValue06(220, 20, 60, (double)((int)(200.0F * var7))));
         }

         RenderUtil02.render11(var40, var41, var81, var43, 1.0F, 1.5F, var89, var89, var91, var91);
         int var93 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue06(255, 222, 0, 255.0), (int)(255.0F * var7));
         int var53 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue06(180, 155, 0, 255.0), (int)(255.0F * var7));
         RenderUtil02.render11(var40, var41, Math.max(0.0F, var85 - 0.2F), var43, 1.5F, 1.0F, var53, var53, var93, var93);
         if (var7 > 0.05F) {
            ArrayList var54 = new ArrayList();
            var54.add(var9.getEquippedStack(EquipmentSlot.HEAD));
            var54.add(var9.getEquippedStack(EquipmentSlot.CHEST));
            var54.add(var9.getEquippedStack(EquipmentSlot.LEGS));
            var54.add(var9.getEquippedStack(EquipmentSlot.FEET));
            var54.add(var9.getMainHandStack());
            var54.add(var9.getOffHandStack());
            var54.removeIf(ItemStack::isEmpty);
            if (!var54.isEmpty()) {
               float var55 = 0.7F;
               float var56 = 14.0F * var55;
               float var57 = 2.0F;
               float var58 = (float)var54.size() * var56 + (float)(var54.size() - 1) * var57;
               float var59 = var2 + (var4 - var58) / 2.0F - 18.0F;
               float var60 = var3 - var56 - 2.0F;
               DrawContext var61 = e.getDrawContext();
               var61.getMatrices().push();
               var61.getMatrices().translate(0.0F, 0.0F, 100.0F);

               for(ItemStack var63 : var54) {
                  float var64 = this.calculateValue01(var59, var10, var8);
                  float var65 = this.calculateValue02(var60, var11, var8);
                  float var66 = var55 * var8;
                  var61.getMatrices().push();
                  var61.getMatrices().translate(var64, var65, 0.0F);
                  var61.getMatrices().scale(var66, var66, 1.0F);
                  var61.drawItem(var63, 0, 0);
                  var61.drawStackOverlay(client.textRenderer, var63, 0, 0);
                  var61.getMatrices().pop();
                  var59 += var56 + var57;
               }

               var61.getMatrices().pop();
            }
         }

         e.getDrawContext().draw();
         this.perform022();
         this.setFloatValue3(var2, var3, var4, var5);
      } else {
         this.setFloatValue3(var2, var3, 0.0F, 0.0F);
      }
   }

   public void perform03(int posX, int posY, int scale, float mouseX, float mouseY, LivingEntity ent) {
      this.perform04(posX, posY, scale, mouseX, mouseY, ent, false);
   }

   public void perform04(int posX, int posY, int scale, float mouseX, float mouseY, LivingEntity ent, boolean showHeadPitch) {
      MatrixStack var8 = new MatrixStack();
      var8.push();
      var8.translate((float)posX, (float)posY, 50.0F);
      var8.scale((float)(-scale), (float)scale, (float)scale);
      var8.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
      float var9 = ent.bodyYaw;
      float var10 = ent.getYaw();
      float var11 = ent.getPitch();
      float var12 = ent.prevHeadYaw;
      float var13 = ent.headYaw;
      float var14 = ent.prevBodyYaw;
      float var15 = ent.prevYaw;
      float var16 = ent.prevPitch;
      ent.bodyYaw = 0.0F;
      ent.setYaw(0.0F);
      ent.headYaw = 0.0F;
      ent.prevHeadYaw = 0.0F;
      ent.prevBodyYaw = 0.0F;
      ent.prevYaw = 0.0F;
      if (!showHeadPitch) {
         ent.setPitch(0.0F);
         ent.prevPitch = 0.0F;
      }

      var8.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-33.0F));
      var8.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(0.0F));
      var8.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(0.0F));
      var8.translate(0.0F, 0.0F, 0.0F);
      EntityRenderDispatcher var17 = client.getEntityRenderDispatcher();
      var17.setRenderShadows(false);
      VertexConsumerProvider.Immediate var18 = client.getBufferBuilders().getEntityVertexConsumers();
      var17.render(ent, 0.0, 0.0, 0.0, 0.0F, var8, var18, 15728880);
      var18.draw();
      var17.setRenderShadows(true);
      ent.bodyYaw = var9;
      ent.setYaw(var10);
      ent.setPitch(var11);
      ent.prevHeadYaw = var12;
      ent.headYaw = var13;
      ent.prevBodyYaw = var14;
      ent.prevYaw = var15;
      ent.prevPitch = var16;
      var8.pop();
   }

   public static class Inner02 {
      public float floatValue;
      public float floatValue2;
      public float floatValue3;
      public float floatValue4;
      public float floatValue5;
      public long timestamp;
      public long timestamp2;
      public int index;

      public Inner02(float x, float y, int color) {
         this.floatValue = x;
         this.floatValue2 = y;
         double var4 = Math.random() * 3.141592653589793 * 2.0;
         double var6 = Math.random() * 2.0 + 0.5;
         this.floatValue3 = (float)(Math.cos(var4) * var6);
         this.floatValue4 = (float)(Math.sin(var4) * var6);
         this.floatValue5 = (float)(Math.random() * 12.0 + 6.0);
         this.timestamp = System.currentTimeMillis();
         this.timestamp2 = (long)(Math.random() * 700.0 + 800.0);
         this.index = color;
      }

      public void getFloatValue() {
         this.floatValue += this.floatValue3;
         this.floatValue2 += this.floatValue4;
         this.floatValue3 *= 0.85F;
         this.floatValue4 *= 0.85F;
      }

      public float getTimestamp() {
         long var1 = System.currentTimeMillis() - this.timestamp;
         return var1 >= this.timestamp2 ? 0.0F : 1.0F - (float)var1 / (float)this.timestamp2;
      }

      public float getFloatValue5() {
         return this.floatValue5 * this.getTimestamp();
      }
   }

   public static class Inner03 {
      public double doubleValue;

      public double getDoubleValue(double target, long duration) {
         double var5 = 10.0 / Math.max(1.0, (double)duration);
         this.doubleValue += (target - this.doubleValue) * var5;
         return this.doubleValue;
      }

      public void setDoubleValue(double value) {
         this.doubleValue = value;
      }
   }
}
