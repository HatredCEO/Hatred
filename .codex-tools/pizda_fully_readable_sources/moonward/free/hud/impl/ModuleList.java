package moonward.free.hud.impl;

import java.util.ArrayList;
import java.util.Comparator;
import moonward.free.Moonward;
import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.hud.HudElement;
import moonward.free.modules.api.Module;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.gui.screen.ChatScreen;

public class ModuleList extends HudElement {
   public ModuleList() {
      super("ModuleList");
   }

   public void getAnimation(HudRenderPostEvent e) {
      if (!isInputBlocked() && !this.isAnimation2()) {
         this.perform01(e);
         super.getAnimation(e);
      }
   }

   public void perform01(HudRenderPostEvent e) {
      float var2 = this.getRangeSetting();
      float var3 = this.getRangeSetting2();
      float var4 = this.animation2.getTimestamp();
      if (var4 <= 0.0F) {
         this.setFloatValue3(var2, var3, 0.0F, 0.0F);
      } else {
         ArrayList var5 = new ArrayList(Moonward.instance.moduleManager.getList());
         var5.sort(Comparator.comparingInt((m) -> (int)(-Font01.fontRenderer4.getWidth(m.getName(), 7.5F))));
         float var6 = 9.0F;
         float var7 = 0.0F;

         for(Module var9 : var5) {
            if (var9.getToggleAnimation().getTimestamp() > 0.0F) {
               var7 += var6;
            }
         }

         boolean var18 = client.currentScreen instanceof ChatScreen && var7 == 0.0F;
         if (var18) {
            var7 = var6;
         } else if (var7 == 0.0F) {
            this.setFloatValue3(var2, var3, 0.0F, 0.0F);
            return;
         }

         var7 = Math.max(var7, var6);
         float var19 = 2.0F;
         int var10 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue31(), (int)(255.0F * var4));
         RenderUtil02.render10(var2, var3, var19, var7, 0.0F, 1.0F, var10);
         float var11 = var3;
         float var12 = Font01.fontRenderer4.getHeight(7.5F);

         for(Module var14 : var5) {
            if (var14.getToggleAnimation().getTimestamp() != 0.0F) {
               float var15 = Font01.fontRenderer4.getWidth(var14.getName(), 7.5F);
               float var16 = var15 + 8.0F;
               this.perform01(var2 + var19, var11, var16, var6, 0.0F, var14.getToggleAnimation().getTimestamp() * var4);
               var11 += var6;
            }
         }

         var11 = var3;
         if (var18) {
            float var21 = var3 + (var6 - var12) / 2.0F;
            float var24 = Font01.fontRenderer4.getWidth("Modules", 7.5F);
            RenderUtil02.render33(Font01.fontRenderer4.getFont(7.5F), "Modules", var2 + var19 + 4.0F, var21, RenderUtil01.calculateValue06(222, 222, 222, (double)((int)(255.0F * var4))));
         } else {
            for(Module var25 : var5) {
               if (var25.getToggleAnimation().getTimestamp() != 0.0F) {
                  float var26 = var11 + (var6 - var12) / 2.0F;
                  float var27 = Font01.fontRenderer4.getWidth(var25.getName(), 7.5F);
                  RenderUtil02.render33(Font01.fontRenderer4.getFont(7.5F), var25.getName(), var2 + var19 + 4.0F, var26, RenderUtil01.calculateValue06(222, 222, 222, (double)((int)(var25.getToggleAnimation().getTimestamp() * 255.0F * var4))));
                  var11 += var6;
               }
            }
         }

         float var23 = var18 ? Font01.fontRenderer4.getWidth("Modules", 7.5F) + 8.0F + var19 : (var5.isEmpty() ? 50.0F : Font01.fontRenderer4.getWidth(((Module)var5.get(0)).getName(), 7.5F) + 8.0F + var19);
         this.setFloatValue3(var2, var3, var23, var7);
      }
   }

   public void perform02() {
   }
}
