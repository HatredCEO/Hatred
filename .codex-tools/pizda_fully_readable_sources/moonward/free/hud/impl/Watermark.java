package moonward.free.hud.impl;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.hud.HudAnchor;
import moonward.free.hud.HudElement;
import moonward.free.modules.impl.render.HUD;
import moonward.free.modules.settings.api.FloatRange;
import moonward.free.utils.math.MathUtil01;
import moonward.free.utils.math.MathUtil02;
import moonward.free.utils.network.EntityNetworkUtil;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.RenderUtil07;
import moonward.free.utils.render.fonts.Font01;

public class Watermark extends HudElement {
   public final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm");
   public final DateTimeFormatter dateTimeFormatter2 = DateTimeFormatter.ofPattern("HH:mm:ss");
   public final DateTimeFormatter dateTimeFormatter3 = DateTimeFormatter.ofPattern("HH:mm");
   public long timestamp = System.currentTimeMillis();
   public float floatValue = 0.0F;

   public Watermark() {
      super("Watermark");
      ((FloatRange)this.rangeSetting.getObject()).setFloatValue(0.5F);
      ((FloatRange)this.rangeSetting.getObject()).setFloatValue2(0.5F);
   }

   public void getAnimation(HudRenderPostEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         HUD var2 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         if (var2 != null && var2.settingGroup.getObject() == HudAnchor.VALUE_2) {
            this.getTimestamp(e);
         } else {
            this.getDateTimeFormatter(e);
         }

         super.getAnimation(e);
      }
   }

   public void perform02() {
   }

   public void getDateTimeFormatter(HudRenderPostEvent e) {
      float var2 = this.getRangeSetting();
      float var3 = this.getRangeSetting2();
      float var4 = this.animation2.getTimestamp();
      if (!(var4 <= 0.0F)) {
         MathUtil01.getIndex();
         String var5 = MathUtil01.getIndex() + " FPS";
         String var6 = this.dateTimeFormatter.format(LocalTime.now());
         String var7 = EntityNetworkUtil.getPlayerPing(client.player) + "ms";
         String var8 = String.format("%.1f TPS", Moonward.instance.tpsGetter.getFloatValue());
         String var9 = String.format("%.1f BPS", MathUtil02.calculateValue08(client.player));
         int var10000 = (int)client.player.getX();
         String var10 = var10000 + " " + (int)client.player.getY() + " " + (int)client.player.getZ();
         float var11 = 3.0F;
         float var12 = 14.0F;
         float var13 = 7.5F;
         float var14 = 8.0F;
         float var15 = 18.0F;
         float var16 = 9.0F;
         float var17 = 3.5F;
         float var18 = 16.0F + Font01.fontRenderer4.getWidth("Moonward", var14) + 3.0F;
         float var19 = 14.0F + Font01.fontRenderer4.getWidth(var5, var13) + 3.0F;
         float var20 = 14.0F + Font01.fontRenderer4.getWidth(var6, var13) + 3.0F;
         this.perform01(var2, var3, var18, var12, var17, var4);
         this.perform01(var2 + var18 + var11, var3, var19, var12, var17, var4);
         this.perform01(var2 + var18 + var11 + var19 + var11, var3, var20, var12, var17, var4);
         int var21 = RenderUtil01.calculateValue06(230, 230, 230, (double)((int)(255.0F * var4)));
         int var22 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue15(), (int)(255.0F * var4));
         RenderUtil02.render33(Font01.fontRenderer6.getFont(var15), "\ue900", var2 + 1.0F, var3 - 0.75F, var22);
         RenderUtil02.render33(Font01.fontRenderer4.getFont(var14), "Moonward", var2 + 15.0F, var3 + 3.0F, var21);
         float var23 = var2 + var18 + var11;
         float var24 = var23 + var19 + var11;
         RenderUtil02.render33(Font01.fontRenderer9.getFont(var16), "\ue156", var23 + 3.0F, var3 + 3.25F, var22);
         RenderUtil02.render33(Font01.fontRenderer4.getFont(var13), var5, var23 + 13.0F, var3 + 3.5F, var21);
         RenderUtil02.render33(Font01.fontRenderer9.getFont(var16), "\ue19a", var24 + 3.0F, var3 + 3.25F, var22);
         RenderUtil02.render33(Font01.fontRenderer4.getFont(var13), var6, var24 + 13.0F, var3 + 3.5F, var21);
         float var25 = var3 + var12 + var11;
         float var26 = 14.0F + Font01.fontRenderer4.getWidth(var10, var13) + 3.0F;
         float var27 = 14.0F + Font01.fontRenderer4.getWidth(var7, var13) + 3.0F;
         float var28 = 14.0F + Font01.fontRenderer4.getWidth(var8, var13) + 3.0F;
         float var29 = 14.0F + Font01.fontRenderer4.getWidth(var9, var13) + 3.0F;
         this.perform01(var2, var25, var26, var12, var17, var4);
         RenderUtil02.render33(Font01.fontRenderer9.getFont(var16), "\ue1c8", var2 + 3.0F, var25 + 3.25F, var22);
         RenderUtil02.render33(Font01.fontRenderer4.getFont(var13), var10, var2 + 13.0F, var25 + 3.5F, var21);
         float var30 = var2 + var26 + var11;
         this.perform01(var30, var25, var27, var12, var17, var4);
         RenderUtil02.render33(Font01.fontRenderer9.getFont(var16), "\ue098", var30 + 3.0F, var25 + 3.25F, var22);
         RenderUtil02.render33(Font01.fontRenderer4.getFont(var13), var7, var30 + 12.0F, var25 + 3.5F, var21);
         var30 += var27 + var11;
         this.perform01(var30, var25, var29, var12, var17, var4);
         RenderUtil02.render33(Font01.fontRenderer9.getFont(var16), "\uee74", var30 + 3.0F, var25 + 3.25F, var22);
         RenderUtil02.render33(Font01.fontRenderer4.getFont(var13), var9, var30 + 13.0F, var25 + 3.5F, var21);
         float var31 = var18 + var11 + var19 + var11 + var20;
         float var32 = var26 + var11 + var27 + var11 + var28 + var11 + var29;
         this.setFloatValue3(var2, var3, Math.max(var31, var32), var12 * 2.0F + var11);
      }
   }

   public void getTimestamp(HudRenderPostEvent e) {
      float var2 = this.getRangeSetting();
      float var3 = this.getRangeSetting2();
      float var4 = this.animation2.getTimestamp();
      int var5 = (int)(255.0F * var4);
      long var6 = System.currentTimeMillis();
      float var8 = (float)(var6 - this.timestamp) / 1000.0F;
      this.timestamp = var6;
      this.floatValue += 0.15F * var8;
      if (this.floatValue > 1.0F) {
         --this.floatValue;
      }

      String var9 = this.dateTimeFormatter3.format(LocalTime.now());
      String var10 = "Moonward [free] | " + var9;
      float var11 = 7.0F;
      float var12 = Font01.fontRenderer13.getWidth(var10, var11);
      float var13 = 5.0F;
      float var14 = var12 + var13 * 2.0F;
      float var15 = 18.0F;
      RenderUtil02.render01(var2 - 1.0F, var3 - 1.0F, var14 + 2.0F, var15 + 2.0F, 0.0F, RenderUtil01.calculateValue06(28, 28, 28, (double)var5));
      RenderUtil02.render01(var2, var3, var14, var15, 0.0F, RenderUtil01.calculateValue06(47, 48, 46, (double)var5));
      RenderUtil02.render01(var2 + 1.0F, var3 + 1.0F, var14 - 2.0F, var15 - 2.0F, 0.0F, RenderUtil01.calculateValue06(21, 24, 21, (double)var5));
      int[] var16 = RenderUtil07.getValues02(var4);
      int var17 = var16[0];
      int var18 = var16[1];
      int var19 = var16[2];
      int var20 = var16[3];
      int var21 = (int)(50.0F * ((float)var5 / 255.0F));
      int[] var22 = RenderUtil07.getValues01();
      int var23 = RenderUtil01.calculateValue36(var22[0], var21);
      int var24 = RenderUtil01.calculateValue36(var22[1], var21);
      int var25 = RenderUtil01.calculateValue36(var22[0], var21);
      int var26 = RenderUtil01.calculateValue36(var22[1], var21);
      RenderUtil02.render04(var2 + 2.0F, var3 + 2.0F, var14 - 4.0F, 1.5F, 0.0F, 2.5F, var23, var24, var25, var26);
      RenderUtil02.render16(var2 + 2.0F, var3 + 2.0F, var14 - 4.0F, 1.5F, 0.0F, var17, var18, var19, var20);
      float var27 = var3 + 6.0F;
      RenderUtil02.render33(Font01.fontRenderer13.getFont(var11), var10, var2 + var13, var27, RenderUtil01.calculateValue06(255, 255, 255, (double)var5));
      this.setFloatValue3(var2 - 1.0F, var3 - 1.0F, var14 + 2.0F, var15 + 2.0F);
   }
}
