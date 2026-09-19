package moonward.free.hud.impl;

import moonward.free.api.events.impl.HudRenderPostEvent;
import moonward.free.hud.HudElement;
import moonward.free.modules.settings.api.FloatRange;
import moonward.free.utils.render.RenderUtil01;
import moonward.free.utils.render.RenderUtil02;
import moonward.free.utils.render.fonts.Font01;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class TotemCounter extends HudElement {
   public TotemCounter() {
      super("TotemCounter");
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue(0.65F);
      ((FloatRange)this.getRangeSetting().getObject()).setFloatValue2(0.35F);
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
      int var4 = 0;

      for(int var5 = 0; var5 < client.player.getInventory().size(); ++var5) {
         ItemStack var6 = client.player.getInventory().getStack(var5);
         if (var6.getItem() == Items.TOTEM_OF_UNDYING) {
            var4 += var6.getCount();
         }
      }

      String var10 = var4 + "x";
      float var11 = Font01.fontRenderer4.getWidth(var10, 9.0F) + 15.0F;
      float var7 = 16.0F;
      float var8 = this.animation2.getTimestamp();
      DrawContext var9 = e.getDrawContext();
      var9.getMatrices().push();
      var9.getMatrices().translate(var2 + 2.0F, var3 + 1.5F, 0.0F);
      var9.getMatrices().scale(0.79F, 0.79F, 0.79F);
      var9.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), 0, 0);
      var9.getMatrices().pop();
      RenderUtil02.render33(Font01.fontRenderer4.getFont(9.0F), var10, var2 + 12.0F, var3 + 3.0F, RenderUtil01.calculateValue06(222, 222, 222, (double)((int)(255.0F * var8))));
      this.setFloatValue3(var2, var3, var11, var7);
   }

   public void perform02() {
   }
}
