package moonward.free.utils.notify;

import lombok.Generated;
import moonward.free.Moonward;
import moonward.free.hud.HudAnchor;
import moonward.free.modules.impl.render.HUD;
import moonward.free.utils.MinecraftAccess;
import moonward.free.utils.animations.Easing;
import moonward.free.utils.animations.infinity.InfinityAnimation;
import moonward.free.utils.math.MathUtil03;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.render.fonts.Font02;
import moonward.free.utils.render.fonts.Font04;
import moonward.free.utils.render.fonts.FontRenderer;

public class Notification01 implements MinecraftAccess {
   public static final float floatValue = 1.0F;
   public static final float floatValue2 = 6.0F;
   public static final float floatValue3 = 12.5F;
   public static final float floatValue4 = 7.5F;
   public final NotificationType notificationType;
   public String text;
   public long timestamp;
   public float floatValue5;
   public final InfinityAnimation infinityAnimation;
   public final InfinityAnimation infinityAnimation2;
   public final InfinityAnimation infinityAnimation3;
   public double doubleValue;
   public final InfinityAnimation infinityAnimation4;
   public final InfinityAnimation infinityAnimation5;
   public final InfinityAnimation infinityAnimation6;
   public String text2;
   public final MathUtil03 mathUtil03;

   public Notification01(NotificationType icon, String notify, long delay) {
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_30, 400L);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_7, 400L);
      this.infinityAnimation3 = new InfinityAnimation(Easing.VALUE_30, 550L);
      this.doubleValue = 0.5;
      this.infinityAnimation4 = new InfinityAnimation(Easing.VALUE_30, 220L);
      this.infinityAnimation5 = new InfinityAnimation(Easing.VALUE_30, 200L);
      this.infinityAnimation6 = new InfinityAnimation(Easing.VALUE_30, 200L);
      this.text2 = "";
      this.mathUtil03 = new MathUtil03();
      this.notificationType = icon;
      this.text = notify;
      this.timestamp = delay;
      this.floatValue5 = (float)client.getWindow().getScaledHeight() / 2.0F + 10.0F;
      this.infinityAnimation2.setDoubleValue3((double)this.floatValue5);
      this.infinityAnimation.setDoubleValue3(0.0);
      this.doubleValue = this.calculateValue02(notify);
      if (this.doubleValue >= 0.99) {
         this.infinityAnimation3.setDoubleValue3(0.0);
      } else if (this.doubleValue <= 0.01) {
         this.infinityAnimation3.setDoubleValue3(1.0);
      } else {
         this.infinityAnimation3.setDoubleValue3(0.5);
      }

      this.infinityAnimation3.setDoubleValue2((double)this.infinityAnimation3.getDoubleValue3());
      this.text2 = this.createString01(notify);
      this.infinityAnimation6.setDoubleValue3(this.text2.isEmpty() ? 0.0 : 1.0);
      this.infinityAnimation5.setDoubleValue3(this.text2.isEmpty() ? 0.0 : 4.0);
      this.mathUtil03.setTimestamp();
   }

   public static float calculateValue01(float v) {
      return (float)Math.round(v * 2.0F) / 2.0F;
   }

   public void perform01(float x, float y, float w, float h, float a) {
      if (!(a <= 0.0F)) {
         int var6 = (int)(255.0F * a);
         int var7 = (int)(75.0F * a);
         int var8 = RenderUtil01.calculateValue06(35, 35, 35, (double)var7);
         int var9 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue31(), var7);
         int var10 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue33(), var7);
         RenderUtil02.render07(x, y, w, h, 3.0F, 10.0F, RenderUtil01.calculateValue36(RenderUtil01.calculateValue06(135, 135, 135, 255.0), var6));
      }
   }

   public double calculateValue02(String text) {
      String var2 = text.toLowerCase();
      boolean var3 = var2.contains("enabled") || var2.contains("has enabled");
      boolean var4 = var2.contains("disabled") || var2.contains("has disabled");
      boolean var5 = var2.contains("включен") || var2.contains("включена") || var2.contains("включено");
      boolean var6 = var2.contains("выключен") || var2.contains("выключена") || var2.contains("выключено");
      if (!var3 && !var5) {
         return !var4 && !var6 ? 0.5 : 0.0;
      } else {
         return 1.0;
      }
   }

   public String createString01(String text) {
      String var2 = text.toLowerCase();
      if (!var2.contains("включен") && !var2.contains("включена") && !var2.contains("включено")) {
         if (!var2.contains("выключен") && !var2.contains("выключена") && !var2.contains("выключено")) {
            if (!var2.contains("has enabled") && !var2.contains("enabled")) {
               return !var2.contains("has disabled") && !var2.contains("disabled") ? "" : "has disabled";
            } else {
               return "has enabled";
            }
         } else {
            return "выключена";
         }
      } else {
         return "включена";
      }
   }

   public void perform02(float picunY) {
      HUD var2 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
      if (var2 != null && var2.settingGroup.getObject() == HudAnchor.VALUE_2) {
         this.getInfinityAnimation22(picunY);
      } else {
         this.getInfinityAnimation2(picunY);
      }

   }

   public void getInfinityAnimation2(float picunY) {
      this.infinityAnimation2.setTimestamp2((double)(picunY + (float)(this.getMathUtil03().isTimestamp(this.getTimestamp() + 50L) ? 3 : 0)));
      this.floatValue5 = this.infinityAnimation2.getDoubleValue3();
      float var2 = 7.5F;
      FontRenderer var3 = Font01.fontRenderer4;
      String var4 = this.text.replace("выключена", "").replace("выключен", "").replace("выключено", "").replace("включена", "").replace("включен", "").replace("включено", "").replace("has enabled", "").replace("has disabled", "").replace("enabled", "").replace("disabled", "").trim().replaceAll("\\s{2,}", " ");
      float var5 = var3.getWidth(var4, var2);
      float var6 = this.text2.isEmpty() ? 0.0F : var3.getWidth(this.text2, var2);
      this.infinityAnimation3.setTimestamp(this.doubleValue, 550L);
      this.infinityAnimation6.setTimestamp(this.text2.isEmpty() ? 0.0 : 1.0, 200L);
      this.infinityAnimation5.setTimestamp(this.text2.isEmpty() ? 0.0 : 4.0, 200L);
      float var7 = 7.5F;
      float var8 = 1.0F + var7 + 6.0F + var5 + (this.text2.isEmpty() ? 0.0F : this.infinityAnimation5.getDoubleValue3() + var6) + 1.0F;
      this.infinityAnimation4.setDoubleValue3((double)var8);
      float var9 = this.infinityAnimation4.getDoubleValue3();
      float var10 = calculateValue01((float)client.getWindow().getScaledWidth() / 2.0F - var9 / 2.0F);
      float var11 = 12.5F;
      if (this.mathUtil03.isTimestamp(this.timestamp)) {
         this.infinityAnimation.setTimestamp2(0.0);
      } else {
         int var12 = Moonward.instance.notifyManager.list.indexOf(this);
         int var13 = Moonward.instance.notifyManager.list.size();
         this.infinityAnimation.setTimestamp2(var12 < var13 - 10 ? 0.0 : 1.0);
      }

      float var23 = this.infinityAnimation.getDoubleValue3();
      int var24 = (int)(255.0F * var23);
      float var14 = calculateValue01(var10 - 3.0F);
      float var15 = calculateValue01(this.floatValue5 - 1.5F);
      float var16 = var9 + 6.0F;
      if (var23 > 0.01F) {
         this.perform01(var14, var15, var16, var11, var23);
      }

      float var18 = var15 + var11 / 2.0F;
      if (var23 > 0.01F) {
         if (this.text.contains("Просит о наблюдении")) {
            RenderUtil02.render33(Font01.fontRenderer10.getFont(6.5F), Font02.text17, calculateValue01(var10), calculateValue01(var18 - 3.5F), RenderUtil01.calculateValue06(255, 216, 62, (double)var24));
         }

         if (!this.text2.isEmpty()) {
            boolean var19 = this.doubleValue > 0.5;
            String var20 = var19 ? "\ue676" : "\ue674";
            int var21 = var19 ? RenderUtil01.calculateValue36(RenderUtil01.calculateValue15(), var24) : RenderUtil01.calculateValue06(255, 92, 92, (double)var24);
            RenderUtil02.render33(Font01.fontRenderer9.getFont(10.0F), var20, calculateValue01(var10), calculateValue01(var18 - 5.0F), var21);
         }
      }

      float var25 = var10 + 1.0F + var7 + 6.0F;
      if (var23 > 0.01F) {
         int var26 = RenderUtil01.calculateValue06(222, 222, 222, (double)var24);
         RenderUtil02.render33(var3.getFont(var2), var4, var25, this.floatValue5 + 0.25F, var26);
      }

      if (!this.text2.isEmpty() && var23 > 0.01F) {
         float var27 = this.infinityAnimation6.getDoubleValue3();
         int var28 = !this.text2.equals("выключена") && !this.text2.equals("has disabled") ? RenderUtil01.calculateValue36(RenderUtil01.calculateValue15(), (int)((float)var24 * var27)) : RenderUtil01.calculateValue06(255, 92, 92, (double)((int)((float)var24 * var27)));
         float var22 = calculateValue01(var25 + var3.getWidth(var4, var2) + this.infinityAnimation5.getDoubleValue3());
         RenderUtil02.render33(var3.getFont(var2), this.text2, var22, this.floatValue5 + 0.25F, var28);
      }

   }

   public boolean isMathUtil03() {
      return this.mathUtil03.isTimestamp(this.timestamp) && this.infinityAnimation.getDoubleValue3() < 0.01F;
   }

   public void getInfinityAnimation22(float targetY) {
      this.infinityAnimation2.setTimestamp2((double)targetY);
      this.floatValue5 = this.infinityAnimation2.getDoubleValue3();
      float var2 = 7.5F;
      float var3 = 6.5F;
      float var4 = 14.0F;
      FontRenderer var5 = Font01.fontRenderer11;
      FontRenderer var6 = Font01.fontRenderer11;
      String var7 = this.text;
      boolean var8 = this.text.toLowerCase().contains("spec") || this.text.contains("Просит о наблюдении");
      String var9;
      if (var8) {
         var9 = "Warning!";
         boolean var11 = true;
      } else {
         var9 = !this.text.contains("Функция") && !this.text.contains("Module") && !this.text.contains("включена") && !this.text.contains("выключена") && !this.text.contains("enabled") && !this.text.contains("disabled") ? "Notify" : "Modules";
         boolean var38 = true;
      }

      String var10 = Font04.text25;
      float var12 = Font01.fontRenderer15.getWidth(var10, var4);
      float var13 = var5.getWidth(var9, var2);
      float var14 = var6.getWidth(var7, var3);
      float var15 = Math.max(var13, var14) + var12 + 24.0F;
      float var16 = 22.0F;
      if (this.mathUtil03.isTimestamp(this.timestamp)) {
         this.infinityAnimation.setTimestamp2(0.0);
      } else {
         this.infinityAnimation.setTimestamp2(1.0);
      }

      float var17 = this.infinityAnimation.getDoubleValue3();
      int var18 = (int)(255.0F * var17);
      if (!(var17 < 0.01F)) {
         int var19 = client.getWindow().getScaledWidth();
         float var20 = (float)var19 - var15 - 5.0F;
         float var21 = var20 + var15 / 2.0F;
         float var22 = this.floatValue5 + var16 / 2.0F;
         float var23 = 0.5F + var17 * 0.5F;
         float var24 = var15 * var23;
         float var25 = var16 * var23;
         float var26 = var21 - var24 / 2.0F;
         float var27 = var22 - var25 / 2.0F;
         RenderUtil02.render01(var26 - 1.0F * var23, var27 - 1.0F * var23, var24 + 2.0F * var23, var25 + 2.0F * var23, 0.0F, RenderUtil01.calculateValue06(28, 28, 28, (double)var18));
         RenderUtil02.render01(var26, var27, var24, var25, 0.0F, RenderUtil01.calculateValue06(47, 48, 46, (double)var18));
         RenderUtil02.render01(var26 + 1.0F * var23, var27 + 1.0F * var23, var24 - 2.0F * var23, var25 - 2.0F * var23, 0.0F, RenderUtil01.calculateValue06(21, 24, 21, (double)var18));
         int[] var28 = this.getValues01();
         int var29 = RenderUtil01.calculateValue36(var28[0], var18);
         int var30 = RenderUtil01.calculateValue36(var28[1], var18);
         int var31 = RenderUtil01.calculateValue36(var28[2], var18);
         int var32 = RenderUtil01.calculateValue36(var28[3], var18);
         int var33 = (int)(50.0F * ((float)var18 / 255.0F));
         int var34 = RenderUtil01.calculateValue36(var28[0], var33);
         int var35 = RenderUtil01.calculateValue36(var28[1], var33);
         int var36 = RenderUtil01.calculateValue36(var28[2], var33);
         int var37 = RenderUtil01.calculateValue36(var28[3], var33);
         RenderUtil02.render04(var26 + 2.0F * var23, var27 + 2.0F * var23, var24 - 4.0F * var23, 1.5F * var23, 0.0F, 2.5F * var23, var34, var35, var36, var37);
         RenderUtil02.render16(var26 + 2.0F * var23, var27 + 2.0F * var23, var24 - 4.0F * var23, 1.5F * var23, 0.0F, var29, var30, var31, var32);
         int var39 = RenderUtil01.calculateValue06(143, 19, 14, (double)var18);
         RenderUtil02.render33(Font01.fontRenderer15.getFont(var4 * var23), var10, var26 + 3.5F * var23, var27 + 6.5F * var23, var39);
         RenderUtil02.render33(var5.getFont(var2 * var23), var9, var26 + (var12 + 6.0F) * var23, var27 + 4.0F * var23, RenderUtil01.calculateValue06(255, 255, 255, (double)var18));
         RenderUtil02.render33(var6.getFont(var3 * var23), var7, var26 + (var12 + 6.0F) * var23, var27 + 12.0F * var23, RenderUtil01.calculateValue06(200, 200, 200, (double)var18));
      }
   }

   public String createString02(String text) {
      return text.replace("выключена", "").replace("выключен", "").replace("выключено", "").replace("включена", "").replace("включен", "").replace("включено", "").replace("has enabled", "").replace("has disabled", "").replace("enabled", "").replace("disabled", "").replace("Функция", "").replace("Module", "").trim().replaceAll("\\s{2,}", " ");
   }

   public int[] getValues01() {
      HUD var1 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);

      try {
         return new int[]{var1.modeSetting.getTheme().getInfinityAnimation(), var1.modeSetting.getTheme().getInfinityAnimation2(), var1.modeSetting.getTheme().calculateValue01(), var1.modeSetting.getTheme().calculateValue02()};
      } catch (Throwable var4) {
         int var3 = RenderUtil01.calculateValue31();
         return new int[]{var3, var3, var3, var3};
      }
   }

   @Generated
   public NotificationType getNotificationType() {
      return this.notificationType;
   }

   @Generated
   public String getText() {
      return this.text;
   }

   @Generated
   public long getTimestamp() {
      return this.timestamp;
   }

   @Generated
   public float getFloatValue5() {
      return this.floatValue5;
   }

   @Generated
   public InfinityAnimation getInfinityAnimation() {
      return this.infinityAnimation;
   }

   @Generated
   public InfinityAnimation getInfinityAnimation2() {
      return this.infinityAnimation2;
   }

   @Generated
   public InfinityAnimation getInfinityAnimation3() {
      return this.infinityAnimation3;
   }

   @Generated
   public double getDoubleValue() {
      return this.doubleValue;
   }

   @Generated
   public InfinityAnimation getInfinityAnimation4() {
      return this.infinityAnimation4;
   }

   @Generated
   public InfinityAnimation getInfinityAnimation5() {
      return this.infinityAnimation5;
   }

   @Generated
   public InfinityAnimation getInfinityAnimation6() {
      return this.infinityAnimation6;
   }

   @Generated
   public String getText2() {
      return this.text2;
   }

   @Generated
   public MathUtil03 getMathUtil03() {
      return this.mathUtil03;
   }
}
