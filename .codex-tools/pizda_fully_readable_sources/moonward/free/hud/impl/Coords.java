package moonward.free.hud.impl;

import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.hud.HudElement;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import moonward.free.utils.render.fonts.Font02;

public class Coords extends HudElement {
   public Coords() {
      super("Coords");
   }

   public void getAnimation(HudRenderPostEvent e) {
      float var2 = 90.0F;
      float var3 = 15.0F;
      this.setFloatValue3(var2, var3);
      if (this.isAnimation2()) {
         super.getAnimation(e);
      } else {
         this.perform01(e);
         super.getAnimation(e);
      }
   }

   public void perform02() {
   }

   public void perform01(HudRenderPostEvent e) {
      float var2 = this.getRangeSetting();
      float var3 = this.getRangeSetting2();
      int var4 = 0;
      int var5 = 0;
      int var6 = 0;
      if (client.player != null) {
         var4 = (int)Math.floor(client.player.getX());
         var5 = (int)Math.floor(client.player.getY());
         var6 = (int)Math.floor(client.player.getZ());
      }

      String var7 = var4 + ", " + var5 + ", " + var6;
      float var8 = 7.25F;
      float var9 = 6.5F;
      float var10 = 5.0F;
      float var11 = 3.0F;
      float var12 = 13.0F;
      float var13 = Font01.fontRenderer10.getWidth(Font02.text9, var9);
      float var14 = Font01.fontRenderer4.getWidth(var7, var8);
      float var15 = var13 + var11 + var14 + var10 * 2.0F;
      this.setFloatValue3(var15, var12);
      float var16 = this.animation2.getTimestamp();
      if (!(var16 <= 0.0F)) {
         this.perform01(var2, var3, var15, var12, 4.0F, var16);
         int var17 = RenderUtil01.calculateValue06(222, 222, 222, (double)((int)(255.0F * var16)));
         int var18 = RenderUtil01.calculateValue36(RenderUtil01.calculateValue15(), (int)(255.0F * var16));
         RenderUtil02.render33(Font01.fontRenderer10.getFont(var9), Font02.text9, var2 + var10, var3 + 3.5F, var18);
         RenderUtil02.render33(Font01.fontRenderer4.getFont(var8), var7, var2 + var10 + var13 + var11, var3 + 3.0F, var17);
      }
   }
}
