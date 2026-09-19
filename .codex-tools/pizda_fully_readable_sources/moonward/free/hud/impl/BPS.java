package moonward.free.hud.impl;

import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderPostEvent;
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

public class BPS extends HudElement {
   public long timestamp = System.currentTimeMillis();
   public float floatValue = 0.0F;
   public final InfinityAnimation infinityAnimation;
   public final InfinityAnimation infinityAnimation2;

   public BPS() {
      super("BPS");
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_30);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_30);
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue(0.05F);
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue2(0.75F);
   }

   public void getAnimation(HudRenderPostEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         HUD var2 = (HUD)Moonward.instance.moduleManager.getList(HUD.class);
         if (var2 != null && var2.settingGroup.getObject() == HudAnchor.VALUE_2) {
            this.getInfinityAnimation2(e);
            super.getAnimation(e);
         } else {
            this.setFloatValue3(this.getRangeSetting(), this.getRangeSetting2(), 0.0F, 0.0F);
         }
      }
   }

   public void perform02() {
   }

   public void getInfinityAnimation2(HudRenderPostEvent e) {
      if (client.player != null) {
         float var2 = this.getRangeSetting();
         float var3 = this.getRangeSetting2();
         this.infinityAnimation2.setTimestamp(1.0, 150L);
         float var4 = this.animation2.getTimestamp() * this.infinityAnimation2.getDoubleValue3();
         if (var4 <= 0.0F) {
            this.setFloatValue3(var2, var3, 0.0F, 0.0F);
         } else {
            long var5 = System.currentTimeMillis();
            float var7 = (float)(var5 - this.timestamp) / 1000.0F;
            this.timestamp = var5;
            this.floatValue += 0.15F * var7;
            if (this.floatValue > 1.0F) {
               --this.floatValue;
            }

            double var8 = Math.hypot(client.player.prevX - client.player.getX(), client.player.prevZ - client.player.getZ()) * 20.0;
            String var10 = String.format("%.1f", var8);
            float var11 = 6.5F;
            float var12 = Font01.fontRenderer2.getWidth(var10, var11);
            float var13 = Font01.fontRenderer2.getWidth("bps", 7.0F);
            float var14 = Math.max(var12, var13) + 10.0F;
            this.infinityAnimation.setTimestamp((double)var14, 150L);
            float var15 = this.infinityAnimation.getDoubleValue3();
            float var16 = 27.0F;
            int var17 = (int)(255.0F * var4);
            RenderUtil02.render01(var2 - 1.0F, var3 - 1.0F, var15 + 2.0F, var16 + 2.0F, 0.0F, RenderUtil01.calculateValue06(28, 28, 28, (double)var17));
            RenderUtil02.render01(var2, var3, var15, var16, 0.0F, RenderUtil01.calculateValue06(47, 48, 46, (double)var17));
            RenderUtil02.render01(var2 + 1.0F, var3 + 1.0F, var15 - 2.0F, var16 - 2.0F, 0.0F, RenderUtil01.calculateValue06(21, 24, 21, (double)var17));
            int[] var18 = RenderUtil07.getValues02(var4);
            int var19 = var18[0];
            int var20 = var18[1];
            int var21 = var18[2];
            int var22 = var18[3];
            int var23 = (int)(50.0F * ((float)var17 / 255.0F));
            int[] var24 = RenderUtil07.getValues01();
            int var25 = RenderUtil01.calculateValue36(var24[0], var23);
            int var26 = RenderUtil01.calculateValue36(var24[1], var23);
            int var27 = RenderUtil01.calculateValue36(var24[0], var23);
            int var28 = RenderUtil01.calculateValue36(var24[1], var23);
            RenderUtil02.render04(var2 + 2.0F, var3 + 2.0F, var15 - 4.0F, 1.5F, 0.0F, 2.5F, var25, var26, var27, var28);
            RenderUtil02.render16(var2 + 2.0F, var3 + 2.0F, var15 - 4.0F, 1.5F, 0.0F, var19, var20, var21, var22);
            int var29 = RenderUtil01.calculateValue06(255, 255, 255, (double)var17);
            float var30 = var2 + (var15 - var13) / 2.0F;
            RenderUtil02.render33(Font01.fontRenderer2.getFont(7.0F), "bps", var30, var3 + 5.0F, var29);
            int var31 = RenderUtil01.calculateValue06(255, 255, 255, (double)var17);
            float var32 = var2 + (var15 - var12) / 2.0F;
            RenderUtil02.render33(Font01.fontRenderer2.getFont(var11), var10, var32, var3 + 17.0F, var31);
            this.setFloatValue3(var2 - 1.0F, var3 - 1.0F, var15 + 2.0F, var16 + 2.0F);
         }
      }
   }
}
