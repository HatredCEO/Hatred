package moonward.free.hud.impl;

import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.hud.HudElement;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorHud extends HudElement {
   public boolean flag = false;

   public ArmorHud() {
      super("ArmorHud");
   }

   public void getAnimation(HudRenderPostEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         float var2 = 16.0F;
         float var3 = 3.0F;
         float var4 = 8.0F;
         DrawContext var5 = e.getDrawContext();
         ItemStack[] var6 = new ItemStack[]{client.player.getEquippedStack(EquipmentSlot.HEAD), client.player.getEquippedStack(EquipmentSlot.CHEST), client.player.getEquippedStack(EquipmentSlot.LEGS), client.player.getEquippedStack(EquipmentSlot.FEET)};
         int var7 = 0;

         for(ItemStack var11 : var6) {
            if (!var11.isEmpty()) {
               ++var7;
            }
         }

         if (var7 != 0) {
            float var26 = var2 + var3 * 2.0F;
            float var27 = var2 * (float)var7 + var3 * (float)(var7 + 1);
            int var28 = client.getWindow().getScaledWidth();
            int var29 = client.getWindow().getScaledHeight();
            float var12 = this.getRangeSetting();
            float var13 = this.getRangeSetting2();
            if (!this.flag && var12 == 0.0F && var13 == 0.0F) {
               var12 = ((float)var28 - var26) / 2.0F;
               var13 = ((float)var29 - var27) / 2.0F;
               this.flag = true;
               this.setFloatValue3(var12, var13, var26, var27);
            }

            var12 = Math.max(0.0F, Math.min(var12, (float)var28 - var26));
            var13 = Math.max(0.0F, Math.min(var13, (float)var29 - var27));
            this.setFloatValue3(var12, var13, var26, var27);
            float var14 = var12 + var3;
            float var15 = var13 + var3;
            int var16 = 0;

            for(int var17 = 0; var17 < var6.length; ++var17) {
               ItemStack var18 = var6[var17];
               if (!var18.isEmpty()) {
                  float var20 = var15 + (float)var16 * (var2 + var3);
                  if (var18.isDamageable()) {
                     int var21 = var18.getMaxDamage();
                     int var22 = var21 - var18.getDamage();
                     String var23 = String.valueOf(var22);
                     int var24 = RenderUtil01.calculateValue06(211, 211, 211, 255.0);
                     if ((float)var22 / (float)var21 <= 0.2F) {
                        var24 = RenderUtil01.calculateValue06(212, 45, 43, 255.0);
                     }

                     float var25 = Font01.fontRenderer4.getWidth(var23, 7.0F);
                     RenderUtil02.render33(Font01.fontRenderer4.getFont(7.0F), var23, var14 + var2 + 2.0F, var20 + (var2 - var4) / 2.0F + 1.0F, var24);
                  }

                  var5.drawItem(var18, (int)var14, (int)var20);
                  var5.drawStackOverlay(client.textRenderer, var18, (int)var14, (int)var20);
                  ++var16;
               }
            }

            super.getAnimation(e);
         }
      }
   }

   public void perform02() {
   }
}
